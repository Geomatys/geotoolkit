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

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.sis.feature.internal.shared.AttributeConvention;
import org.junit.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.io.WKBWriter;
import org.opengis.feature.Feature;
import org.opengis.feature.FeatureType;
import org.opengis.feature.PropertyNotFoundException;

import static org.geotoolkit.storage.trino.GeometryDetectionTest.t;
import static org.junit.Assert.*;

public class TableMappingTest {

    /**
     * A ResultSet over one row, values in select order. Supports only the getters TableMapping uses.
     */
    static ResultSet row(Object... values) {
        final boolean[] wasNull = new boolean[1];
        return (ResultSet) Proxy.newProxyInstance(ResultSet.class.getClassLoader(), new Class<?>[] {ResultSet.class}, (p, m, a) -> {
            if (m.getName().equals("wasNull")) return wasNull[0];
            final Object v = values[(Integer) a[0] - 1];
            wasNull[0] = v == null;
            switch (m.getName()) {
                case "getObject": case "getBytes": return v;
                case "getString": return v == null ? null : v.toString();
                case "getTimestamp": return v == null ? null : (Timestamp) v;
                case "getDate": return v == null ? null : (java.sql.Date) v;
                default: throw new UnsupportedOperationException(m.getName());
            }
        });
    }

    @Test
    public void typeMapping() {
        assertEquals(Long.class, TableMapping.javaType("bigint"));
        assertEquals(Integer.class, TableMapping.javaType("smallint"));
        assertEquals(Double.class, TableMapping.javaType("double"));
        assertEquals(Float.class, TableMapping.javaType("real"));
        assertEquals(Boolean.class, TableMapping.javaType("boolean"));
        assertEquals(String.class, TableMapping.javaType("varchar(20)"));
        assertEquals(byte[].class, TableMapping.javaType("varbinary"));
        assertEquals(Instant.class, TableMapping.javaType("timestamp(6) with time zone"));
        assertEquals(LocalDateTime.class, TableMapping.javaType("timestamp(3)"));
        assertEquals(LocalDate.class, TableMapping.javaType("date"));
        assertEquals(BigDecimal.class, TableMapping.javaType("decimal(10,2)"));
        assertEquals(String.class, TableMapping.javaType("array(integer)"));
        assertEquals(String.class, TableMapping.javaType("time(3)"));
    }

    @Test
    public void featureType() {
        final TableMapping m = TableMapping.of(t("id:bigint", "lon:double", "lat:double", "obs:timestamp(3)"), null, null, null);
        final FeatureType type = m.type();
        assertEquals("t", type.getName().toString());
        assertNotNull(type.getProperty("sis:identifier"));
        assertNotNull(type.getProperty("sis:geometry"));
        assertNotNull(type.getProperty("lon_lat"));
        // The coordinates stay attributes, so that filters on them work.
        assertEquals(Double.class, ((org.opengis.feature.AttributeType<?>) type.getProperty("lon")).getValueClass());
        assertNotNull(type.getProperty("lat"));
        assertEquals("obs", m.timeColumn());
        assertEquals("id", m.idColumn());
        assertEquals(List.of("\"id\"", "ST_AsBinary(ST_Point(\"lon\", \"lat\"))", "\"lon\"", "\"lat\"", "\"obs\""), m.selectList());
    }

    @Test
    public void attributesAreOptional() {
        final FeatureType type = TableMapping.of(t("id:bigint", "name:varchar", "geom:geometry"), null, null, null).type();
        for (String name : List.of("id", "name", "geom")) {
            assertEquals(name, 0, ((org.opengis.feature.AttributeType<?>) type.getProperty(name)).getMinimumOccurs());
        }
    }

    @Test
    public void overrides() {
        final TableMapping m = TableMapping.of(t("key:varchar", "a:date", "b:timestamp(3)", "geom:geometry"), null, "b", "key");
        assertEquals("b", m.timeColumn());
        assertEquals("key", m.idColumn());
    }

    @Test
    public void twoTimestampsNoPrimaryTime() {
        assertNull(TableMapping.of(t("a:date", "b:timestamp(3)"), null, null, null).timeColumn());
    }

    @Test
    public void noIdColumn() {
        final TableMapping m = TableMapping.of(t("name:varchar"), null, null, null);
        assertNull(m.idColumn());
        assertThrows(PropertyNotFoundException.class, () -> m.type().getProperty("sis:identifier"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownOverrideColumn() {
        TableMapping.of(t("name:varchar"), null, "nope", null);
    }

    @Test
    public void propertyToSql() {
        final TableMapping m = TableMapping.of(t("id:bigint", "geom_wkt:varchar", "name:varchar"), null, null, null);
        assertEquals("try(ST_GeometryFromText(\"geom_wkt\"))", m.propertyToSql().get("geom_wkt"));
        assertEquals("try(ST_GeometryFromText(\"geom_wkt\"))", m.propertyToSql().get("sis:geometry"));
        assertEquals("\"id\"", m.propertyToSql().get("sis:identifier"));
        assertEquals("\"name\"", m.propertyToSql().get("name"));
        assertNotNull(m.geometry("geom_wkt"));
        assertNull(m.geometry("name"));
    }

    @Test
    public void readsWkbAndNullGeometry() throws SQLException {
        final TableMapping m = TableMapping.of(t("id:bigint", "geom:geometry", "obs:timestamp(3)", "n:smallint"), null, null, null);
        final Geometry point = new GeometryFactory().createPoint(new Coordinate(1, 2));
        final Timestamp ts = Timestamp.valueOf("2026-01-02 03:04:05");
        Feature f = m.read(row(1L, new WKBWriter().write(point), ts, (short) 3));
        assertTrue(point.equalsExact((Geometry) f.getPropertyValue("geom")));
        assertEquals(LocalDateTime.of(2026, 1, 2, 3, 4, 5), f.getPropertyValue("obs"));
        assertEquals(3, f.getPropertyValue("n"));
        assertEquals(1L, f.getPropertyValue("id"));
        f = m.read(row(2L, null, null, null));
        assertNull(f.getPropertyValue("geom"));
        assertNull(f.getPropertyValue("obs"));
    }

    @Test
    public void badWkbFails() {
        final TableMapping m = TableMapping.of(t("geom:geometry"), null, null, null);
        final SQLException e = assertThrows(SQLException.class, () -> m.read(row((Object) new byte[] {1, 2, 3})));
        assertTrue(e.getMessage(), e.getMessage().contains("geom"));
    }

    private static org.opengis.referencing.crs.CoordinateReferenceSystem crsOf(FeatureType type, String property) {
        return AttributeConvention.getCRSCharacteristic(type, type.getProperty(property));
    }

    @Test
    public void crs84ByDefault() {
        assertSame(TableMapping.DEFAULT_CRS, crsOf(TableMapping.of(t("geom:geometry"), null, null, null).type(), "geom"));
    }

    @Test
    public void crsOfTheTable() throws Exception {
        final var utm = TableMapping.parseCrs("EPSG:32631");
        final TableMapping m = TableMapping.of(t("geom:geometry"), null, null, null, utm);
        assertSame(utm, m.crs());
        assertSame(utm, crsOf(m.type(), "geom"));
    }

    /** Geometries are stored x then y: a north-first CRS is turned east-first. */
    @Test
    public void parsedCrsIsEastFirst() throws Exception {
        assertEquals(org.opengis.referencing.cs.AxisDirection.EAST,
                TableMapping.parseCrs("4326").getCoordinateSystem().getAxis(0).getDirection());
        assertEquals("EPSG:3857 from an integer SRID", "WGS 84 / Pseudo-Mercator", TableMapping.parseCrs("3857").getName().getCode());
    }
}
