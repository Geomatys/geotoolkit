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
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.apache.sis.feature.builder.AttributeRole;
import org.apache.sis.feature.builder.AttributeTypeBuilder;
import org.apache.sis.feature.builder.FeatureTypeBuilder;
import org.apache.sis.referencing.CommonCRS;
import org.apache.sis.referencing.crs.AbstractCRS;
import org.apache.sis.referencing.cs.AxesConvention;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.WKBReader;
import org.opengis.feature.Feature;
import org.opengis.feature.FeatureType;
import org.opengis.referencing.crs.CoordinateReferenceSystem;

import static org.geotoolkit.storage.trino.TableStructure.quote;

/**
 * How one Trino table maps to features: which columns are the geometries, the identifier and the
 * primary time, the feature type, and how a result row becomes a feature.
 *
 * @author Quentin Bialota (Geomatys)
 */
final class TableMapping {

    /** CRS of the geometries of a table without CRS information: longitude, latitude. */
    static final CoordinateReferenceSystem DEFAULT_CRS = CommonCRS.defaultGeographic();

    /** One feature property, in select order. */
    private record Property(String name, String sql, Class<?> type, GeometrySource geometry) {
        String select() {
            return geometry != null ? "ST_AsBinary(" + sql + ')' : sql;
        }
    }

    private final TableStructure structure;
    private final List<Property> properties;
    private final GeometrySource primaryGeometry;
    private final String timeColumn;
    private final String idColumn;
    private final CoordinateReferenceSystem crs;
    private final BBoxColumns bbox;
    private final FeatureType type;

    private TableMapping(TableStructure structure, GeometryDetection.Resolved geometries, String timeColumn, String idColumn,
                         BBoxColumns bbox, CoordinateReferenceSystem crs)
    {
        this.structure = structure;
        this.crs = crs;
        this.bbox = bbox;
        this.primaryGeometry = geometries.primary();
        this.timeColumn = timeColumn;
        this.idColumn = idColumn;
        // A geometry takes the place of its first column. A geometry column is not repeated as text or
        // bytes; the coordinates of a point stay attributes, so that filters on them work.
        final Map<String, GeometrySource> byFirstColumn = new HashMap<>();
        final Set<String> consumed = new HashSet<>();
        for (GeometrySource g : geometries.all()) {
            byFirstColumn.put(g.columns().get(0).name(), g);
            if (g instanceof GeometrySource.Column) g.columns().forEach(c -> consumed.add(c.name()));
        }
        properties = new ArrayList<>();
        for (TableStructure.Column c : structure.columns()) {
            final GeometrySource g = byFirstColumn.get(c.name());
            if (g != null) {
                properties.add(new Property(g.name(), g.sql(), Geometry.class, g));
            }
            if (!consumed.contains(c.name())) {
                properties.add(new Property(c.name(), quote(c.name()), javaType(c.type()), null));
            }
        }
        type = buildType(structure, properties, primaryGeometry, idColumn, crs);
    }

    private TableMapping(TableMapping full, List<Property> properties, GeometrySource primaryGeometry) {
        this.structure = full.structure;
        this.properties = properties;
        this.primaryGeometry = primaryGeometry;
        this.timeColumn = full.timeColumn;
        this.idColumn = full.idColumn;
        this.crs = full.crs;
        this.bbox = primaryGeometry != null ? full.bbox : null;
        this.type = buildType(structure, properties, primaryGeometry, idColumn, crs);
    }

    private static FeatureType buildType(TableStructure structure, List<Property> properties, GeometrySource primaryGeometry,
                                         String idColumn, CoordinateReferenceSystem crs)
    {
        final FeatureTypeBuilder builder = new FeatureTypeBuilder().setName(structure.table());
        for (Property p : properties) {
            // Trino columns are nullable, and information_schema nullability is not reliable across connectors.
            final AttributeTypeBuilder<?> attribute = builder.addAttribute(p.type).setName(p.name).setMinimumOccurs(0);
            if (p.geometry != null) {
                attribute.setCRS(crs);
                if (p.geometry == primaryGeometry) attribute.addRole(AttributeRole.DEFAULT_GEOMETRY);
            } else if (p.name.equals(idColumn)) {
                attribute.addRole(AttributeRole.IDENTIFIER_COMPONENT);
            }
        }
        return builder.build();
    }

    /**
     * The same mapping reading only some properties, plus the identifier.
     *
     * @param names property names, {@code sis:geometry} standing for the default geometry
     * @return the restricted mapping, or this mapping if a name is unknown
     */
    TableMapping restrict(Set<String> names) {
        final boolean primary = names.contains("sis:geometry") || names.contains("sis:envelope");
        final List<Property> kept = new ArrayList<>();
        for (Property p : properties) {
            if (names.contains(p.name) || p.name.equals(idColumn) || (primary && p.geometry != null && p.geometry == primaryGeometry)) {
                kept.add(p);
            }
        }
        for (String name : names) {
            if (!name.startsWith("sis:") && properties.stream().noneMatch(p -> p.name.equals(name))) return this;
        }
        final GeometrySource geometry = kept.stream().anyMatch(p -> p.geometry != null && p.geometry == primaryGeometry) ? primaryGeometry : null;
        return new TableMapping(this, List.copyOf(kept), geometry);
    }

    /**
     * Resolves the mapping of a table.
     *
     * @param structure        columns of the table
     * @param geometryOverride geometry notation, see {@link GeometryDetection#detect}, or {@code null}
     * @param timeOverride     primary time column, or {@code null} to detect
     * @param idOverride       identifier column, or {@code null} to detect
     * @throws IllegalArgumentException if an override names a missing column
     */
    static TableMapping of(TableStructure structure, String geometryOverride, String timeOverride, String idOverride) {
        return of(structure, geometryOverride, timeOverride, idOverride, DEFAULT_CRS);
    }

    /**
     * Resolves the mapping of a table whose geometries are in the given CRS.
     *
     * @param crs CRS of the geometries, east axis first
     * @throws IllegalArgumentException if an override names a missing column
     */
    static TableMapping of(TableStructure structure, String geometryOverride, String timeOverride, String idOverride,
                           CoordinateReferenceSystem crs)
    {
        return of(structure, geometryOverride, timeOverride, idOverride, null, crs);
    }

    /**
     * Resolves the mapping of a table.
     *
     * @param bboxOverride bbox columns, see {@link BBoxColumns#detect}, or {@code null} to detect
     * @param crs          CRS of the geometries, east axis first
     * @throws IllegalArgumentException if an override does not match the table
     */
    static TableMapping of(TableStructure structure, String geometryOverride, String timeOverride, String idOverride,
                           String bboxOverride, CoordinateReferenceSystem crs)
    {
        final GeometryDetection.Resolved geometries = GeometryDetection.detect(structure, geometryOverride);
        String time = existing(structure, timeOverride);
        if (time == null) {
            final List<TableStructure.Column> temporal = structure.columns().stream().filter(c -> isTemporal(c.type())).toList();
            if (temporal.size() == 1) time = temporal.get(0).name();
        }
        String id = existing(structure, idOverride);
        if (id == null) id = structure.column("id").map(TableStructure.Column::name).orElse(null);
        // A point is its own bbox; another geometry may have bbox columns.
        final BBoxColumns bbox = geometries.primary() == null || geometries.primary() instanceof GeometrySource.Point
                ? null : BBoxColumns.detect(structure, bboxOverride);
        return new TableMapping(structure, geometries, time, id, bbox, crs);
    }

    private static String existing(TableStructure structure, String name) {
        if (name == null || name.isBlank()) return null;
        return structure.column(name.trim()).map(TableStructure.Column::name).orElseThrow(() ->
                new IllegalArgumentException("Unknown column '" + name + "' in table " + structure.table()));
    }

    private static boolean isTemporal(String type) {
        final String t = type.toLowerCase(Locale.ROOT);
        return t.startsWith("date") || t.startsWith("timestamp");
    }

    /**
     * Java class of the values of a Trino type. Types without a mapping are read as text.
     */
    static Class<?> javaType(String trinoType) {
        final String t = trinoType.toLowerCase(Locale.ROOT);
        if (t.startsWith("timestamp")) return t.contains("with time zone") ? Instant.class : LocalDateTime.class;
        if (t.equals("date")) return LocalDate.class;
        if (t.equals("boolean")) return Boolean.class;
        if (t.equals("bigint")) return Long.class;
        if (t.equals("integer") || t.equals("smallint") || t.equals("tinyint")) return Integer.class;
        if (t.equals("double")) return Double.class;
        if (t.equals("real")) return Float.class;
        if (t.startsWith("decimal")) return BigDecimal.class;
        if (t.startsWith("varbinary")) return byte[].class;
        return String.class;
    }

    /**
     * Parses a CRS: an authority code ({@code EPSG:2154}), a bare EPSG number (an SRID) or a WKT.
     * Axes are put east first, the order of the coordinates in WKT, WKB and Trino geometries.
     *
     * @throws IllegalArgumentException if the CRS cannot be built
     */
    static CoordinateReferenceSystem parseCrs(String text) {
        final String t = text.trim();
        try {
            final CoordinateReferenceSystem crs = t.indexOf('[') >= 0 ? org.apache.sis.referencing.CRS.fromWKT(t)
                    : org.apache.sis.referencing.CRS.forCode(t.chars().allMatch(Character::isDigit) ? "EPSG:" + t : t);
            return AbstractCRS.castOrCopy(crs).forConvention(AxesConvention.RIGHT_HANDED);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid CRS '" + t + "': " + e.getMessage(), e);
        }
    }

    /** Bounding box columns of the default geometry, or {@code null}. */
    BBoxColumns bbox() {
        return bbox;
    }

    /** CRS of the geometries. */
    CoordinateReferenceSystem crs() {
        return crs;
    }

    TableStructure structure() {
        return structure;
    }

    FeatureType type() {
        return type;
    }

    /** Primary time column, or {@code null}. */
    String timeColumn() {
        return timeColumn;
    }

    /** Identifier column, or {@code null}. */
    String idColumn() {
        return idColumn;
    }

    /** Default geometry, or {@code null}. */
    GeometrySource primaryGeometry() {
        return primaryGeometry;
    }

    /** Geometry of a property, or {@code null} if the property is not a geometry. */
    GeometrySource geometry(String property) {
        for (Property p : properties) {
            if (p.name.equals(property)) return p.geometry;
        }
        return "sis:geometry".equals(property) ? primaryGeometry : null;
    }

    /** Names of the geometry properties, in property order. */
    List<String> geometryNames() {
        return properties.stream().filter(p -> p.geometry != null).map(Property::name).toList();
    }

    /**
     * Whether a property is a Trino character column ({@code varchar} or {@code char}).
     * Columns of unmapped types are also read as text, but Trino does not compare them with text.
     */
    boolean isText(String property) {
        if ("sis:identifier".equals(property)) property = idColumn;
        if (property == null || geometry(property) != null) return false;
        final String type = structure.column(property).map(c -> c.type().toLowerCase(Locale.ROOT)).orElse("");
        return type.startsWith("varchar") || type.startsWith("char");
    }

    /**
     * Quoted non-geometry columns that Trino can sort: neither binary nor of an unmapped type
     * (array, map, row, json...). Together they give a total order to page a table without identifier.
     */
    List<String> orderableColumns() {
        return properties.stream()
                .filter(p -> p.geometry == null && p.type != byte[].class && (p.type != String.class || isText(p.name)))
                .map(Property::sql).toList();
    }

    /** SQL select items, in property order. */
    List<String> selectList() {
        return properties.stream().map(Property::select).toList();
    }

    /**
     * Property name to SQL expression, a Trino {@code Geometry} for geometries. Includes the
     * {@code sis:geometry} and {@code sis:identifier} aliases when they exist.
     */
    Map<String, String> propertyToSql() {
        final Map<String, String> map = new LinkedHashMap<>();
        properties.forEach(p -> map.put(p.name, p.sql));
        if (primaryGeometry != null) map.put("sis:geometry", primaryGeometry.sql());
        if (idColumn != null) map.put("sis:identifier", quote(idColumn));
        return map;
    }

    /**
     * Reads the current row, selected with {@link #selectList()}, as a feature.
     *
     * @throws SQLException if a value cannot be read, including an invalid WKB geometry
     */
    Feature read(ResultSet rs) throws SQLException {
        final Feature feature = type.newInstance();
        for (int i = 0; i < properties.size(); i++) {
            final Property p = properties.get(i);
            final int c = i + 1;
            final Object value;
            if (p.geometry != null) {
                final byte[] wkb = rs.getBytes(c);
                value = wkb == null ? null : geometry(wkb, p.name);
            } else if (p.type == Instant.class) {
                final Timestamp ts = rs.getTimestamp(c);
                value = ts == null ? null : ts.toInstant();
            } else if (p.type == LocalDateTime.class) {
                final Timestamp ts = rs.getTimestamp(c);
                value = ts == null ? null : ts.toLocalDateTime();
            } else if (p.type == LocalDate.class) {
                final Date d = rs.getDate(c);
                value = d == null ? null : d.toLocalDate();
            } else if (p.type == Integer.class) {
                final Object n = rs.getObject(c);
                value = n == null ? null : ((Number) n).intValue();
            } else if (p.type == String.class) {
                value = rs.getString(c);
            } else {
                value = rs.getObject(c);
            }
            feature.setPropertyValue(p.name, value);
        }
        return feature;
    }

    private Geometry geometry(byte[] wkb, String property) throws SQLException {
        try {
            final Geometry g = new WKBReader().read(wkb);
            g.setUserData(crs);
            return g;
        } catch (ParseException | RuntimeException e) {
            throw new SQLException("Invalid WKB geometry in column " + property, e);
        }
    }
}
