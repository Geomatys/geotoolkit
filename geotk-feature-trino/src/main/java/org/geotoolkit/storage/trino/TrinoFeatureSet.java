/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2026, Geomatys
 *
 *    This library is free software; you can redistribute it and/or
 *    modify it under the terms of the GNU Lesser General Public
 *    License as published by the Free Software Foundation;
 *    version 2.1 of the License.
 *
 *    This library is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *    Lesser General Public License for more details.
 */
package org.geotoolkit.storage.trino;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.apache.sis.filter.DefaultFilterFactory;
import org.apache.sis.geometry.GeneralEnvelope;
import org.apache.sis.referencing.CRS;
import org.apache.sis.referencing.CommonCRS;
import org.apache.sis.storage.AbstractFeatureSet;
import org.apache.sis.storage.DataStoreException;
import org.apache.sis.storage.FeatureQuery;
import org.apache.sis.storage.FeatureSet;
import org.apache.sis.storage.Query;
import org.apache.sis.util.collection.BackingStoreException;
import org.apache.sis.util.iso.Names;
import org.opengis.feature.Feature;
import org.opengis.feature.FeatureType;
import org.opengis.filter.Expression;
import org.opengis.filter.Filter;
import org.opengis.filter.LogicalOperator;
import org.opengis.filter.ResourceId;
import org.opengis.filter.ValueReference;
import org.opengis.geometry.Envelope;
import org.opengis.util.GenericName;

import static org.geotoolkit.storage.trino.TableStructure.quote;

/**
 * One Trino table as a feature set. A {@link FeatureQuery} subset keeps the query and runs it as
 * one SQL statement; results are streamed from the JDBC result set.
 *
 * @author Quentin Bialota (Geomatys)
 */
final class TrinoFeatureSet extends AbstractFeatureSet {

    private final TrinoStore store;
    private final TableMapping mapping;
    private final FeatureQuery query;
    private Optional<Envelope> envelope;

    TrinoFeatureSet(TrinoStore store, TableMapping mapping) {
        this(store, mapping, null);
    }

    private TrinoFeatureSet(TrinoStore store, TableMapping mapping, FeatureQuery query) {
        super(store);
        this.store = store;
        this.mapping = mapping;
        this.query = query;
    }

    @Override
    public Optional<GenericName> getIdentifier() {
        return query == null ? Optional.of(Names.createLocalName(null, null, mapping.structure().table())) : Optional.empty();
    }

    TableMapping mapping() {
        return mapping;
    }

    @Override
    public FeatureType getType() {
        return mapping.type();
    }

    /**
     * Pushes a {@link FeatureQuery} to Trino. A query on a filtered set without paging is merged
     * with that filter into one SQL statement. The projection is applied in Java by SIS.
     */
    @Override
    public FeatureSet subset(Query q) throws DataStoreException {
        if (!(q instanceof FeatureQuery fq)) return super.subset(q);
        if (query != null) {
            // Filtering or sorting a page is not a page of the filtered rows.
            if (query.getOffset() > 0 || query.getLimit().isPresent()) return super.subset(q);
            fq = merge(query, fq);
        }
        final FeatureQuery pushed = fq.clone();
        final FeatureQuery.NamedExpression[] projection = pushed.getProjection();
        pushed.setProjection((FeatureQuery.NamedExpression[]) null);
        if (projection == null) return new TrinoFeatureSet(store, mapping, pushed);
        // Only the columns of the projection, the filter and the sort are read; SIS computes the projection.
        final Set<String> names = new HashSet<>();
        for (FeatureQuery.NamedExpression e : projection) references(e.expression(), names);
        references(pushed.getSelection(), names);
        if (pushed.getSortBy() != null) pushed.getSortBy().getSortProperties().forEach(p -> references(p.getValueReference(), names));
        final TrinoFeatureSet base = new TrinoFeatureSet(store, mapping.restrict(names), pushed);
        final FeatureQuery project = new FeatureQuery();
        project.setProjection(projection);
        return base.inJava(project);
    }

    /** Adds the property names referenced by a filter or an expression. */
    private static void references(Object node, Set<String> names) {
        if (node instanceof ValueReference<?, ?> r) {
            names.add(r.getXPath());
        } else if (node instanceof LogicalOperator<?> l) {
            l.getOperands().forEach(o -> references(o, names));
        } else if (node instanceof ResourceId<?>) {
            names.add("sis:identifier");
        } else if (node instanceof Filter<?> f) {
            f.getExpressions().forEach(e -> references(e, names));
        } else if (node instanceof Expression<?, ?> e) {
            e.getParameters().forEach(p -> references(p, names));
        }
    }

    /** Applies a query in Java, through the SIS implementation. */
    private FeatureSet inJava(FeatureQuery q) throws DataStoreException {
        return super.subset(q);
    }

    /**
     * Query of a subset of a subset: both filters, the outer sort (else the inner one), the outer
     * paging and projection.
     */
    @SuppressWarnings("unchecked")
    private static FeatureQuery merge(FeatureQuery inner, FeatureQuery outer) {
        final FeatureQuery merged = outer.clone();
        final Filter<? super Feature> a = inner.getSelection(), b = outer.getSelection();
        if (a != null && b != null) {
            merged.setSelection(DefaultFilterFactory.forFeatures().and((Filter<Feature>) a, (Filter<Feature>) b));
        } else if (a != null) {
            merged.setSelection(a);
        }
        if (outer.getSortBy() == null) merged.setSortBy(inner.getSortBy());
        return merged;
    }

    /**
     * Number of features: counted by Trino when the whole filter is pushed, then reduced by the
     * paging. Empty when part of the filter is evaluated in Java, or when Trino fails.
     */
    @Override
    public OptionalLong getFeatureCount() {
        final SqlBuilder.Sql sql = SqlBuilder.count(mapping.structure(), mapping, query);
        if (sql == null) return OptionalLong.empty();
        long n;
        try (Connection c = store.connect(); PreparedStatement ps = c.prepareStatement(sql.text())) {
            bind(ps, sql);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return OptionalLong.empty();
                n = rs.getLong(1);
            }
        } catch (SQLException e) {
            listeners.warning(new DataStoreException(failure(mapping, e), e));
            return OptionalLong.empty();
        }
        if (query != null) {
            n = Math.max(0, n - query.getOffset());
            if (query.getLimit().isPresent()) n = Math.min(n, query.getLimit().getAsLong());
        }
        return OptionalLong.of(n);
    }

    private static void bind(PreparedStatement ps, SqlBuilder.Sql sql) throws SQLException {
        for (int i = 0; i < sql.params().size(); i++) {
            final Object v = sql.params().get(i);
            if (v instanceof byte[] b) ps.setBytes(i + 1, b);
            else ps.setObject(i + 1, v);
        }
    }

    @Override
    public Stream<Feature> features(boolean parallel) throws DataStoreException {
        final SqlBuilder.Sql sql = SqlBuilder.select(mapping.structure(), mapping, query);
        Connection c = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            c = store.connect();
            ps = c.prepareStatement(sql.text());
            bind(ps, sql);
            rs = ps.executeQuery();
        } catch (SQLException e) {
            closeAll(rs, ps, c);
            throw new DataStoreException(failure(mapping, e), e);
        }
        final AutoCloseable[] resources = {rs, ps, c};
        final Stream<Feature> stream = rows(rs, mapping).onClose(() -> closeAll(resources));
        return postProcess(stream, sql, query);
    }

    /**
     * Streams the features of a result set selected with {@link TableMapping#selectList()}.
     */
    static Stream<Feature> rows(ResultSet results, TableMapping mapping) {
        return StreamSupport.stream(new Spliterators.AbstractSpliterator<Feature>(
                Long.MAX_VALUE, Spliterator.ORDERED | Spliterator.NONNULL) {
            @Override public boolean tryAdvance(Consumer<? super Feature> action) {
                try {
                    if (!results.next()) return false;
                    action.accept(mapping.read(results));
                    return true;
                } catch (SQLException e) {
                    throw new BackingStoreException(new DataStoreException(failure(mapping, e), e));
                }
            }
        }, false);
    }

    /**
     * Error message naming the table and its geometry columns: a malformed WKT or WKB is reported
     * by Trino without naming its column.
     */
    private static String failure(TableMapping mapping, SQLException e) {
        return "Reading " + mapping.structure().qualifiedName() + " failed (geometry columns: "
                + String.join(", ", mapping.geometryNames()) + "): " + e.getMessage();
    }

    /**
     * Applies in Java what the SQL could not: the residual filter, the sort, the paging.
     */
    static Stream<Feature> postProcess(Stream<Feature> stream, SqlBuilder.Sql sql, FeatureQuery query) {
        if (query == null) return stream;
        if (sql.residual() != Filter.include()) stream = stream.filter(sql.residual());
        if (!sql.sorted() && query.getSortBy() != null) stream = stream.sorted(query.getSortBy());
        if (!sql.paged()) {
            if (query.getOffset() > 0) stream = stream.skip(query.getOffset());
            if (query.getLimit().isPresent()) stream = stream.limit(query.getLimit().getAsLong());
        }
        return stream;
    }

    private static void closeAll(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception e) {
                    // Nothing more to release.
                }
            }
        }
    }

    // ---- Envelope ------------------------------------------------------------------------

    /**
     * Spatial extent of the default geometry and temporal extent of the primary time column,
     * from Trino statistics when available, otherwise from {@code min}/{@code max} aggregates
     * (a full scan for WKT, WKB and native geometries). Computed once; empty for a subset, and
     * empty if Trino fails (reported as a warning, not retried).
     */
    @Override
    public synchronized Optional<Envelope> getEnvelope() {
        if (query != null) return Optional.empty();
        if (envelope == null) {
            try {
                envelope = computeEnvelope();
            } catch (DataStoreException e) {
                listeners.warning(e);
                envelope = Optional.empty();
            }
        }
        return envelope;
    }

    private Optional<Envelope> computeEnvelope() throws DataStoreException {
        final GeometrySource geometry = mapping.primaryGeometry();
        final String timeColumn = mapping.timeColumn();
        if (geometry == null && timeColumn == null) return Optional.empty();
        final String table = mapping.structure().qualifiedName();
        double[] xy = null;
        Instant[] t = null;
        try (Connection c = store.connect(); Statement st = c.createStatement()) {
            // Statistics only cover plain columns: coordinate pairs and times.
            final List<Object[]> stats = geometry instanceof GeometrySource.Point || timeColumn != null ? stats(st, table) : List.of();
            if (geometry instanceof GeometrySource.Point p) {
                xy = parse(() -> {
                    final String[] x = statsRange(stats, p.x().name()).orElse(null), y = statsRange(stats, p.y().name()).orElse(null);
                    return x == null || y == null ? null : new double[] {Double.parseDouble(x[0]), Double.parseDouble(y[0]),
                                                                         Double.parseDouble(x[1]), Double.parseDouble(y[1])};
                });
            }
            if (timeColumn != null) {
                t = parse(() -> statsRange(stats, timeColumn).map(r -> new Instant[] {parseInstant(r[0]), parseInstant(r[1])}).orElse(null));
            }
            if (xy == null && geometry != null) {
                final String items;
                if (geometry instanceof GeometrySource.Point p) {
                    final String x = quote(p.x().name()), y = quote(p.y().name());
                    items = "min(" + x + "), min(" + y + "), max(" + x + "), max(" + y + ")";
                } else {
                    final String g = geometry.sql();
                    items = "min(ST_XMin(" + g + ")), min(ST_YMin(" + g + ")), max(ST_XMax(" + g + ")), max(ST_YMax(" + g + "))";
                }
                try (ResultSet rs = st.executeQuery(SqlBuilder.aggregate(mapping.structure(), items))) {
                    if (rs.next() && rs.getObject(1) != null) {
                        xy = new double[] {rs.getDouble(1), rs.getDouble(2), rs.getDouble(3), rs.getDouble(4)};
                    }
                }
            }
            if (t == null && timeColumn != null) {
                final String col = quote(timeColumn);
                try (ResultSet rs = st.executeQuery(SqlBuilder.aggregate(mapping.structure(), "min(" + col + "), max(" + col + ")"))) {
                    if (rs.next() && rs.getObject(1) != null) {
                        t = new Instant[] {instant(rs.getObject(1)), instant(rs.getObject(2))};
                    }
                }
            }
        } catch (SQLException | RuntimeException e) {
            throw new DataStoreException("Cannot compute the envelope of " + table + ": " + e.getMessage(), e);
        }
        if (xy == null && t == null) return Optional.empty();
        final GeneralEnvelope env;
        if (t == null) {
            env = new GeneralEnvelope(mapping.crs());
        } else if (xy == null) {
            env = new GeneralEnvelope(CommonCRS.Temporal.JAVA.crs());
        } else {
            try {
                env = new GeneralEnvelope(CRS.compound(mapping.crs(), CommonCRS.Temporal.JAVA.crs()));
            } catch (Exception e) {
                throw new DataStoreException(e);
            }
        }
        int dim = 0;
        if (xy != null) {
            env.setRange(dim++, xy[0], xy[2]);
            env.setRange(dim++, xy[1], xy[3]);
        }
        if (t != null) env.setRange(dim, t[0].toEpochMilli(), t[1].toEpochMilli());
        return Optional.of(env);
    }

    /** {@code SHOW STATS} rows, empty if the connector has no statistics. */
    private static List<Object[]> stats(Statement st, String table) {
        final List<Object[]> stats = new ArrayList<>();
        try (ResultSet rs = st.executeQuery("SHOW STATS FOR " + table)) {
            final int n = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                final Object[] row = new Object[n];
                for (int i = 0; i < n; i++) row[i] = rs.getObject(i + 1);
                stats.add(row);
            }
        } catch (SQLException e) {
            // Statistics unsupported by the connector: fall back to aggregates.
        }
        return stats;
    }

    /** Value parsed from statistics, {@code null} (aggregates instead) if a statistic cannot be parsed. */
    private static <T> T parse(java.util.function.Supplier<T> parser) {
        try {
            return parser.get();
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * Low and high values of a column in {@code SHOW STATS} rows
     * ({@code column_name, data_size, distinct_values_count, nulls_fraction, row_count, low_value, high_value}).
     */
    static Optional<String[]> statsRange(List<Object[]> rows, String column) {
        for (Object[] row : rows) {
            if (row.length >= 7 && column.equals(row[0]) && row[5] != null && row[6] != null) {
                return Optional.of(new String[] {row[5].toString(), row[6].toString()});
            }
        }
        return Optional.empty();
    }

    /**
     * Parses a Trino date or timestamp as printed by {@code SHOW STATS}: {@code 2026-01-02},
     * {@code 2026-01-02 03:04:05.123} or {@code 2026-01-02 03:04:05.123 UTC}. Without a zone, UTC.
     */
    static Instant parseInstant(String text) {
        final String[] parts = text.trim().split(" ", 3);
        if (parts.length == 1) return LocalDate.parse(parts[0]).atStartOfDay(ZoneOffset.UTC).toInstant();
        final LocalDateTime local = LocalDateTime.parse(parts[0] + 'T' + parts[1]);
        return local.atZone(parts.length == 3 ? ZoneId.of(parts[2]) : ZoneOffset.UTC).toInstant();
    }

    private static Instant instant(Object value) {
        if (value instanceof Timestamp ts) return ts.toInstant();
        if (value instanceof java.sql.Date d) return d.toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant();
        if (value instanceof java.time.temporal.TemporalAccessor ta) return Instant.from(ta);
        return parseInstant(value.toString());
    }
}
