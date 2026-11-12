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

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import org.apache.sis.filter.DefaultFilterFactory;
import org.apache.sis.geometry.Envelopes;
import org.apache.sis.storage.FeatureQuery;
import org.apache.sis.temporal.TemporalObjects;
import org.apache.sis.util.Utilities;
import org.locationtech.jts.geom.CoordinateSequence;
import org.locationtech.jts.geom.CoordinateSequenceFilter;
import org.locationtech.jts.geom.Envelope;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.WKBWriter;
import org.opengis.feature.AttributeType;
import org.opengis.feature.Feature;
import org.opengis.feature.PropertyType;
import org.opengis.filter.BetweenComparisonOperator;
import org.opengis.filter.BinaryComparisonOperator;
import org.opengis.filter.ComparisonOperatorName;
import org.opengis.filter.Expression;
import org.opengis.filter.Filter;
import org.opengis.filter.LikeOperator;
import org.opengis.filter.Literal;
import org.opengis.filter.LogicalOperator;
import org.opengis.filter.LogicalOperatorName;
import org.opengis.filter.NullOperator;
import org.opengis.filter.ResourceId;
import org.opengis.filter.SortBy;
import org.opengis.filter.SortOrder;
import org.opengis.filter.SortProperty;
import org.opengis.filter.SpatialOperatorName;
import org.opengis.filter.TemporalOperatorName;
import org.opengis.filter.ValueReference;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;
import org.opengis.temporal.Period;
import org.opengis.util.CodeList;

import static org.geotoolkit.storage.trino.TableStructure.quote;

/**
 * Builds the Trino SQL of a {@link FeatureQuery}: the translatable part of the filter, the sort and
 * the paging go to Trino, the rest is returned as a residual filter evaluated in Java.
 *
 * <p>Nothing from the query reaches the SQL text (ported from Quiver):
 * <ul>
 *   <li>column names come from the table metadata only, double-quoted;</li>
 *   <li>operators come from closed lists;</li>
 *   <li>values are always JDBC parameters, geometries bound as WKB.</li>
 * </ul>
 *
 * @author Quentin Bialota (Geomatys)
 */
final class SqlBuilder {

    /**
     * SQL text and what was not pushed down.
     *
     * @param text     SQL text
     * @param params   values of the {@code ?} placeholders in order: {@code byte[]} for WKB, else JDBC types
     * @param residual filter to evaluate in Java, {@link Filter#include()} if everything was pushed
     * @param sorted   whether the query sort is in the SQL
     * @param paged    whether the query offset and limit are in the SQL
     */
    record Sql(String text, List<Object> params, Filter<? super Feature> residual, boolean sorted, boolean paged) {
    }

    private final TableMapping mapping;
    private final Map<String, String> properties;
    private final List<Object> params = new ArrayList<>();

    private SqlBuilder(TableMapping mapping) {
        this.mapping = mapping;
        this.properties = mapping.propertyToSql();
    }

    /**
     * Builds {@code SELECT <items> FROM <table>}.
     */
    static String aggregate(TableStructure structure, String selectItems) {
        return "SELECT " + selectItems + " FROM " + structure.qualifiedName();
    }

    /**
     * Builds the SELECT of a query.
     *
     * @param query the query, or {@code null} for the whole table
     */
    static Sql select(TableStructure structure, TableMapping mapping, FeatureQuery query) {
        return new SqlBuilder(mapping).build(structure, query);
    }

    /**
     * Builds the {@code SELECT count(*)} of the rows matching the filter of a query, without paging.
     *
     * @return the count query, or {@code null} if part of the filter can only be evaluated in Java
     */
    static Sql count(TableStructure structure, TableMapping mapping, FeatureQuery query) {
        final SqlBuilder builder = new SqlBuilder(mapping);
        final StringBuilder sql = new StringBuilder("SELECT count(*) FROM ").append(structure.qualifiedName());
        final Filter<? super Feature> residual = query == null ? Filter.include() : builder.where(query, sql);
        if (residual != Filter.include()) return null;
        return new Sql(sql.toString(), List.copyOf(builder.params), residual, true, true);
    }

    private Sql build(TableStructure structure, FeatureQuery query) {
        final StringBuilder sql = new StringBuilder("SELECT ").append(String.join(", ", mapping.selectList()))
                .append(" FROM ").append(structure.qualifiedName());
        if (query == null) {
            return new Sql(sql.toString(), List.copyOf(params), Filter.include(), true, true);
        }
        final Filter<? super Feature> rest = where(query, sql);
        // Sort: pushed only if every key is a non-geometry property.
        boolean sorted = true;
        final StringJoiner order = new StringJoiner(", ", " ORDER BY ", "").setEmptyValue("");
        final SortBy<Feature> sortBy = query.getSortBy();
        if (sortBy != null) {
            for (SortProperty<Feature> p : sortBy.getSortProperties()) {
                final String column = column(p.getValueReference());
                if (column == null) {
                    sorted = false;
                    break;
                }
                order.add(column + (p.getSortOrder() == SortOrder.DESCENDING ? " DESC" : ""));
            }
        }
        // Paging: pushed only when Trino returns exactly the rows of the query, in the query order.
        final long offset = query.getOffset();
        boolean paged = rest == Filter.include() && sorted;
        if (paged && offset > 0 && sortBy == null) {
            // Trino returns rows in no fixed order: pages need a total order to neither overlap nor skip rows.
            final List<String> keys = mapping.idColumn() != null ? List.of(quote(mapping.idColumn())) : mapping.orderableColumns();
            if (keys.isEmpty()) paged = false;
            keys.forEach(order::add);
        }
        if (sorted) sql.append(order);
        if (paged) {
            if (offset > 0) sql.append(" OFFSET ").append(offset);
            query.getLimit().ifPresent(n -> sql.append(" LIMIT ").append(n));
        }
        return new Sql(sql.toString(), List.copyOf(params), rest, sorted, paged);
    }

    /**
     * Appends the WHERE clause of the translatable part of the query filter: AND operands are
     * pushed one by one, the others stay in Java.
     *
     * @return the filter to evaluate in Java, {@link Filter#include()} if everything was pushed
     */
    private Filter<? super Feature> where(FeatureQuery query, StringBuilder sql) {
        final List<String> where = new ArrayList<>();
        final List<Filter<? super Feature>> residual = new ArrayList<>();
        final Filter<? super Feature> selection = query.getSelection();
        if (selection != null) {
            final List<? extends Filter<? super Feature>> operands = selection.getOperatorType() == LogicalOperatorName.AND
                    ? ((LogicalOperator<? super Feature>) selection).getOperands() : List.of(selection);
            for (Filter<? super Feature> f : operands) {
                final int mark = params.size();
                Optional<String> s;
                try {
                    s = filter(f);
                } catch (IllegalArgumentException e) {
                    s = Optional.empty();       // A literal that cannot match the column type: evaluated in Java.
                }
                if (s.isPresent()) {
                    if (!s.get().isEmpty()) where.add(s.get());
                } else {
                    params.subList(mark, params.size()).clear();
                    residual.add(f);
                }
            }
        }
        if (!where.isEmpty()) sql.append(" WHERE ").append(String.join(" AND ", where));
        return residual.isEmpty() ? Filter.include() : residual.size() == 1 ? residual.get(0) : and(residual);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Filter<? super Feature> and(List<Filter<? super Feature>> filters) {
        return DefaultFilterFactory.forFeatures().and((List) filters);
    }

    /**
     * Translates a filter, or returns empty if any part of it cannot be translated. Parameters of
     * a failed translation are left in {@link #params}; the caller removes them.
     */
    private Optional<String> filter(Filter<? super Feature> f) {
        final CodeList<?> op = f.getOperatorType();
        if (f == Filter.include()) return Optional.of("");
        if (f == Filter.exclude()) return Optional.of("FALSE");
        if (f instanceof LogicalOperator<?> l) return logical((LogicalOperator<? super Feature>) l);
        if (f instanceof ResourceId<?> id) {
            final String column = column(mapping.idColumn());
            if (column == null) return Optional.empty();
            final Class<?> type = type(mapping.idColumn());
            if (type == String.class && !mapping.isText(mapping.idColumn())) {
                // Unmapped type (uuid...): read as text, compared as text.
                return Optional.of("CAST(" + column + " AS varchar) = " + param(id.getIdentifier()));
            }
            return Optional.of(column + " = " + param(coerce(id.getIdentifier(), type)));
        }
        if (f instanceof BinaryComparisonOperator<?> c) return comparison(c);
        if (f instanceof BetweenComparisonOperator<?> b) {
            final String column = column(b.getExpression());
            final Object lo = literal(b.getLowerBoundary()), hi = literal(b.getUpperBoundary());
            if (column == null || lo == null || hi == null) return Optional.empty();
            final Class<?> t = type(name(b.getExpression()));
            return Optional.of(column + " BETWEEN " + param(coerce(lo, t)) + " AND " + param(coerce(hi, t)));
        }
        if (f instanceof LikeOperator<?> l) return like(l);
        if (f instanceof NullOperator<?>) {
            final String column = column(f.getExpressions().get(0));
            return column == null ? Optional.empty() : Optional.of(column + " IS NULL");
        }
        if (op instanceof SpatialOperatorName s) return spatial(s, f.getExpressions());
        if (op instanceof TemporalOperatorName t) return temporal(t, f.getExpressions());
        return Optional.empty();
    }

    private Optional<String> logical(LogicalOperator<? super Feature> l) {
        final List<String> parts = new ArrayList<>();
        for (Filter<? super Feature> operand : l.getOperands()) {
            final Optional<String> s = filter(operand);
            if (s.isEmpty()) return Optional.empty();
            parts.add(s.get().isEmpty() ? "TRUE" : s.get());
        }
        final LogicalOperatorName op = l.getOperatorType();
        // SIS evaluates a predicate on null as false, SQL as unknown: NOT must not drop those rows.
        if (op == LogicalOperatorName.NOT) return Optional.of("NOT COALESCE(" + parts.get(0) + ", FALSE)");
        return Optional.of('(' + String.join(op == LogicalOperatorName.AND ? " AND " : " OR ", parts) + ')');
    }

    private Optional<String> comparison(BinaryComparisonOperator<?> c) {
        final ComparisonOperatorName name = (ComparisonOperatorName) c.getOperatorType();
        String sqlOp = name == ComparisonOperatorName.PROPERTY_IS_EQUAL_TO ? "="
                : name == ComparisonOperatorName.PROPERTY_IS_NOT_EQUAL_TO ? "<>"
                : name == ComparisonOperatorName.PROPERTY_IS_LESS_THAN ? "<"
                : name == ComparisonOperatorName.PROPERTY_IS_GREATER_THAN ? ">"
                : name == ComparisonOperatorName.PROPERTY_IS_LESS_THAN_OR_EQUAL_TO ? "<="
                : name == ComparisonOperatorName.PROPERTY_IS_GREATER_THAN_OR_EQUAL_TO ? ">=" : null;
        if (sqlOp == null) return Optional.empty();
        Expression<?, ?> property = c.getOperand1(), value = c.getOperand2();
        if (!(property instanceof ValueReference)) {
            property = c.getOperand2();
            value = c.getOperand1();
            sqlOp = switch (sqlOp) { case "<" -> ">"; case ">" -> "<"; case "<=" -> ">="; case ">=" -> "<="; default -> sqlOp; };
        }
        final String column = column(property);
        final Object v = literal(value);
        if (column == null || v == null) return Optional.empty();
        final Object bound = coerce(v, type(name(property)));
        if (!c.isMatchingCase() && bound instanceof String) {
            return Optional.of("lower(" + column + ") " + sqlOp + " lower(" + param(bound) + ')');
        }
        return Optional.of(column + ' ' + sqlOp + ' ' + param(bound));
    }

    private Optional<String> like(LikeOperator<?> l) {
        final String column = column(l.getExpressions().get(0));
        final Object pattern = literal(l.getExpressions().get(1));
        if (column == null || !(pattern instanceof String p) || !mapping.isText(name(l.getExpressions().get(0)))) return Optional.empty();
        final StringBuilder sql = new StringBuilder();
        for (int i = 0; i < p.length(); i++) {
            final char ch = p.charAt(i);
            if (ch == l.getEscapeChar() && i + 1 < p.length()) {
                final char next = p.charAt(++i);
                if (next == '%' || next == '_' || next == '\\') sql.append('\\');
                sql.append(next);
            } else if (ch == l.getWildCard()) {
                sql.append('%');
            } else if (ch == l.getSingleChar()) {
                sql.append('_');
            } else {
                if (ch == '%' || ch == '_' || ch == '\\') sql.append('\\');
                sql.append(ch);
            }
        }
        return Optional.of(l.isMatchingCase()
                ? column + " LIKE " + param(sql.toString()) + " ESCAPE '\\'"
                : "lower(" + column + ") LIKE lower(" + param(sql.toString()) + ") ESCAPE '\\'");
    }

    private Optional<String> spatial(SpatialOperatorName op, List<? extends Expression<?, ?>> expressions) {
        if (!(expressions.get(0) instanceof ValueReference<?, ?> ref)) return Optional.empty();
        final GeometrySource source = mapping.geometry(ref.getXPath());
        final Object value = literal(expressions.get(1));
        if (source == null || value == null) return Optional.empty();
        if (op == SpatialOperatorName.BBOX) {
            final Envelope env = envelope(value);
            if (env == null) return Optional.empty();
            if (source instanceof GeometrySource.Point p) {
                return Optional.of('(' + quote(p.x().name()) + " BETWEEN " + param(env.getMinX()) + " AND " + param(env.getMaxX())
                        + " AND " + quote(p.y().name()) + " BETWEEN " + param(env.getMinY()) + " AND " + param(env.getMaxY()) + ')');
            }
            final String prefilter = prefilter(source, env);
            return Optional.of(open(prefilter) + prefilter + "ST_Intersects(" + source.sql() + ", ST_GeomFromBinary("
                    + param(wkb(new GeometryFactory().toGeometry(env))) + "))" + close(prefilter));
        }
        final String function = switch (op.name()) {
            case "EQUALS" -> "ST_Equals";
            case "DISJOINT" -> "ST_Disjoint";
            case "INTERSECTS" -> "ST_Intersects";
            case "TOUCHES" -> "ST_Touches";
            case "CROSSES" -> "ST_Crosses";
            case "WITHIN" -> "ST_Within";
            case "CONTAINS" -> "ST_Contains";
            case "OVERLAPS" -> "ST_Overlaps";
            default -> null;
        };
        if (function == null || !(value instanceof Geometry g)) return Optional.empty();
        final Geometry inTableCrs = toTableCrs(g);
        if (inTableCrs == null) return Optional.empty();
        // Every operator but DISJOINT needs intersecting bounding boxes.
        final String prefilter = function.equals("ST_Disjoint") ? "" : prefilter(source, inTableCrs.getEnvelopeInternal());
        return Optional.of(open(prefilter) + prefilter + function + '(' + source.sql() + ", ST_GeomFromBinary("
                + param(wkb(inTableCrs)) + "))" + close(prefilter));
    }

    /**
     * Comparisons of the bbox columns of the default geometry with an envelope, followed by
     * {@code AND}, or an empty string if the geometry has no bbox columns.
     */
    private String prefilter(GeometrySource source, Envelope env) {
        final BBoxColumns b = mapping.bbox();
        if (b == null || source != mapping.primaryGeometry()) return "";
        return b.xmax() + " >= " + param(env.getMinX()) + " AND " + b.xmin() + " <= " + param(env.getMaxX()) + " AND "
             + b.ymax() + " >= " + param(env.getMinY()) + " AND " + b.ymin() + " <= " + param(env.getMaxY()) + " AND ";
    }

    private static String open(String prefilter) {
        return prefilter.isEmpty() ? "" : "(";
    }

    private static String close(String prefilter) {
        return prefilter.isEmpty() ? "" : ")";
    }

    /** Bound comparisons of each temporal operator: {A edge, operator, B edge}, A being the column instant. */
    private static String[][] temporalBounds(TemporalOperatorName op) {
        return switch (op.name()) {
            case "AFTER" -> new String[][] {{">", "end"}};
            case "BEFORE" -> new String[][] {{"<", "start"}};
            case "BEGINS" -> new String[][] {{"=", "start"}, {"<", "end"}};
            case "BEGUN_BY" -> new String[][] {{"=", "start"}, {">", "end"}};
            case "CONTAINS" -> new String[][] {{"<", "start"}, {">", "end"}};
            case "DURING" -> new String[][] {{">", "start"}, {"<", "end"}};
            case "EQUALS" -> new String[][] {{"=", "start"}, {"=", "end"}};
            case "OVERLAPS" -> new String[][] {{"<", "start"}, {">", "start"}, {"<", "end"}};
            case "MEETS" -> new String[][] {{"=", "start"}};
            case "ENDS" -> new String[][] {{">", "start"}, {"=", "end"}};
            case "OVERLAPPED_BY" -> new String[][] {{">", "start"}, {"<", "end"}, {">", "end"}};
            case "MET_BY" -> new String[][] {{"=", "end"}};
            case "ENDED_BY" -> new String[][] {{"<", "start"}, {"=", "end"}};
            case "ANY_INTERACTS" -> new String[][] {{"<=", "end"}, {">=", "start"}};
            default -> null;
        };
    }

    private Optional<String> temporal(TemporalOperatorName op, List<? extends Expression<?, ?>> expressions) {
        final String column = column(expressions.get(0));
        final Object value = literal(expressions.get(1));
        final String[][] bounds = temporalBounds(op);
        if (column == null || value == null || bounds == null) return Optional.empty();
        final Class<?> type = type(name(expressions.get(0)));
        final Object start, end;
        if (value instanceof Period p) {
            start = TemporalObjects.getInstant(p.getBeginning());
            end = TemporalObjects.getInstant(p.getEnding());
        } else if (value instanceof org.opengis.temporal.Instant i) {
            start = end = i.getPosition();
        } else {
            start = end = value;
        }
        if (start == null || end == null) return Optional.empty();
        final StringJoiner sql = new StringJoiner(" AND ", "(", ")");
        for (String[] b : bounds) {
            sql.add(column + ' ' + b[0] + ' ' + param(coerce(b[1].equals("start") ? start : end, type)));
        }
        return Optional.of(sql.toString());
    }

    // ---- Expressions ----------------------------------------------------------------------

    private static String name(Expression<?, ?> e) {
        return e instanceof ValueReference<?, ?> r ? r.getXPath() : null;
    }

    /**
     * Quoted column of a non-geometry property, or {@code null}. Columns of unmapped Trino types
     * (read as text but not comparable with text in Trino) are not translated.
     */
    private String column(Expression<?, ?> e) {
        final String name = name(e);
        if (name == null || mapping.geometry(name) != null) return null;
        if (type(name) == String.class && !mapping.isText(name)) return null;
        return properties.get(name);
    }

    private String column(String name) {
        return name == null ? null : properties.get(name);
    }

    private static Object literal(Expression<?, ?> e) {
        return e instanceof Literal<?, ?> l ? l.getValue() : null;
    }

    /** Value class of a property, {@code Object} if unknown. */
    private Class<?> type(String property) {
        if (property == null) return Object.class;
        if (property.equals("sis:identifier")) property = mapping.idColumn();
        try {
            final PropertyType p = mapping.type().getProperty(property);
            return p instanceof AttributeType<?> a ? a.getValueClass() : Object.class;
        } catch (RuntimeException e) {
            return Object.class;
        }
    }

    private String param(Object value) {
        params.add(value);
        return "?";
    }

    /**
     * Converts a literal to a JDBC value matching the column: text parsed to numbers and dates,
     * {@code java.time} converted to {@code java.sql} types.
     *
     * @throws IllegalArgumentException if a text cannot be parsed to the column type
     */
    static Object coerce(Object value, Class<?> type) {
        if (value instanceof String s) {
            try {
                if (type == Long.class) return Long.valueOf(s.trim());
                if (type == Integer.class) return Integer.valueOf(s.trim());
                if (type == Double.class) return Double.valueOf(s.trim());
                if (type == Float.class) return Float.valueOf(s.trim());
                if (type == BigDecimal.class) return new BigDecimal(s.trim());
                if (type == Boolean.class) return Boolean.valueOf(s.trim());
                if (type == LocalDate.class) return java.sql.Date.valueOf(LocalDate.parse(s.trim()));
                if (type == LocalDateTime.class || type == Instant.class) return timestamp(s.trim());
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("'" + s + "' is not a " + type.getSimpleName(), e);
            }
            return s;
        }
        if (type == String.class && (value instanceof Number || value instanceof Boolean)) return value.toString();
        if (value instanceof Instant i) return Timestamp.from(i);
        if (value instanceof OffsetDateTime o) return Timestamp.from(o.toInstant());
        if (value instanceof ZonedDateTime z) return Timestamp.from(z.toInstant());
        if (value instanceof LocalDateTime l) return Timestamp.valueOf(l);
        if (value instanceof LocalDate d) return type == LocalDate.class ? java.sql.Date.valueOf(d) : Timestamp.valueOf(d.atStartOfDay());
        if (value instanceof Date d && !(value instanceof java.sql.Date) && !(value instanceof Timestamp)) return new Timestamp(d.getTime());
        if (value instanceof Temporal) return value.toString();
        return value;
    }

    private static Timestamp timestamp(String s) {
        try {
            return Timestamp.from(OffsetDateTime.parse(s).toInstant());
        } catch (RuntimeException e) {
            try {
                return Timestamp.valueOf(LocalDateTime.parse(s));
            } catch (RuntimeException e2) {
                return Timestamp.valueOf(LocalDate.parse(s).atStartOfDay());
            }
        }
    }

    // ---- Geometries -----------------------------------------------------------------------

    /** Whether a literal CRS is the table one; a literal without CRS is taken as in the table CRS. */
    private boolean isTableCrs(Object crs) {
        return crs == null || (crs instanceof CoordinateReferenceSystem c && Utilities.equalsIgnoreMetadata(c, mapping.crs()));
    }

    /** Envelope of a bbox literal in the table CRS, or {@code null} if it cannot be converted. */
    private Envelope envelope(Object value) {
        if (value instanceof org.opengis.geometry.Envelope e) {
            try {
                final CoordinateReferenceSystem crs = e.getCoordinateReferenceSystem();
                if (!isTableCrs(crs)) e = Envelopes.transform(e, mapping.crs());
            } catch (Exception ex) {
                return null;
            }
            return new Envelope(e.getMinimum(0), e.getMaximum(0), e.getMinimum(1), e.getMaximum(1));
        }
        if (value instanceof Geometry g) {
            final Geometry t = toTableCrs(g);
            return t == null ? null : t.getEnvelopeInternal();
        }
        return null;
    }

    /** A geometry literal in the table CRS, or {@code null} if it cannot be converted (evaluated in Java). */
    private Geometry toTableCrs(Geometry g) {
        final Object crs = g.getUserData();
        if (isTableCrs(crs)) return g;
        if (!(crs instanceof CoordinateReferenceSystem source)) return null;
        try {
            final MathTransform mt = org.apache.sis.referencing.CRS.findOperation(source, mapping.crs(), null).getMathTransform();
            final Geometry copy = g.copy();
            final boolean[] failed = {false};
            copy.apply(new CoordinateSequenceFilter() {
                @Override public void filter(CoordinateSequence seq, int i) {
                    final double[] p = {seq.getX(i), seq.getY(i)};
                    try {
                        mt.transform(p, 0, p, 0, 1);
                    } catch (TransformException e) {
                        failed[0] = true;
                    }
                    seq.setOrdinate(i, 0, p[0]);
                    seq.setOrdinate(i, 1, p[1]);
                }
                @Override public boolean isDone() { return failed[0]; }
                @Override public boolean isGeometryChanged() { return true; }
            });
            return failed[0] ? null : copy;
        } catch (Exception e) {
            return null;
        }
    }

    private static byte[] wkb(Geometry g) {
        return new WKBWriter().write(g);
    }
}
