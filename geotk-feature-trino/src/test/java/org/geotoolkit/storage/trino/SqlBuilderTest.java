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

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import org.apache.sis.filter.DefaultFilterFactory;
import org.apache.sis.geometry.GeneralEnvelope;
import org.apache.sis.referencing.CommonCRS;
import org.apache.sis.storage.FeatureQuery;
import org.apache.sis.temporal.TemporalObjects;
import org.junit.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.opengis.feature.Feature;
import org.opengis.filter.Filter;
import org.opengis.filter.FilterFactory;
import org.opengis.filter.SortOrder;
import org.opengis.geometry.Envelope;

import static org.geotoolkit.storage.trino.GeometryDetectionTest.t;
import static org.junit.Assert.*;

public class SqlBuilderTest {

    private static final FilterFactory<Feature, Object, Object> ff = DefaultFilterFactory.forFeatures();

    private static final TableStructure TABLE = t("id:bigint", "name:varchar", "geom:geometry", "obs:timestamp(3)", "My\"Col:varchar");
    private static final TableMapping MAPPING = TableMapping.of(TABLE, null, null, null);
    private static final TableStructure POINTS = t("lon:double", "lat:double");
    private static final TableMapping POINT_MAPPING = TableMapping.of(POINTS, null, null, null);

    private static SqlBuilder.Sql select(FeatureQuery q) {
        return SqlBuilder.select(TABLE, MAPPING, q);
    }

    private static FeatureQuery where(Filter<Feature> f) {
        final FeatureQuery q = new FeatureQuery();
        q.setSelection(f);
        return q;
    }

    private static Envelope env(double x0, double y0, double x1, double y1) {
        final GeneralEnvelope e = new GeneralEnvelope(CommonCRS.defaultGeographic());
        e.setRange(0, x0, x1);
        e.setRange(1, y0, y1);
        return e;
    }

    private static final String SELECT = "SELECT \"id\", \"name\", ST_AsBinary(\"geom\"), \"obs\", \"My\"\"Col\" FROM \"c\".\"s\".\"t\"";

    @Test
    public void noQuery() {
        final SqlBuilder.Sql s = select(null);
        assertEquals(SELECT, s.text());
        assertTrue(s.params().isEmpty());
        assertEquals(Filter.include(), s.residual());
    }

    @Test
    public void comparison() {
        final SqlBuilder.Sql s = select(where(ff.equal(ff.property("name"), ff.literal("x"))));
        assertEquals(SELECT + " WHERE \"name\" = ?", s.text());
        assertEquals(List.of("x"), s.params());
        assertEquals(Filter.include(), s.residual());
    }

    @Test
    public void literalFirstSwapsOperator() {
        assertEquals(SELECT + " WHERE \"id\" > ?", select(where(ff.less(ff.literal(3L), ff.property("id")))).text());
    }

    @Test
    public void stringLiteralCoercedToColumnType() {
        assertEquals(List.of(42L), select(where(ff.equal(ff.property("id"), ff.literal("42")))).params());
    }

    @Test
    public void caseInsensitive() {
        final var f = ff.equal(ff.property("name"), ff.literal("X"), false, org.opengis.filter.MatchAction.ANY);
        assertEquals(SELECT + " WHERE lower(\"name\") = lower(?)", select(where(f)).text());
    }

    @Test
    public void betweenNullLike() {
        assertEquals(SELECT + " WHERE \"id\" BETWEEN ? AND ?", select(where(ff.between(ff.property("id"), ff.literal(1L), ff.literal(5L)))).text());
        assertEquals(SELECT + " WHERE \"name\" IS NULL", select(where(ff.isNull(ff.property("name")))).text());
        final SqlBuilder.Sql like = select(where(ff.like(ff.property("name"), "a*b!*%", '*', '?', '!', true)));
        assertEquals(SELECT + " WHERE \"name\" LIKE ? ESCAPE '\\'", like.text());
        assertEquals(List.of("a%b*\\%"), like.params());
    }

    @Test
    public void logical() {
        final var f = ff.or(ff.equal(ff.property("name"), ff.literal("a")), ff.not(ff.isNull(ff.property("id"))));
        assertEquals(SELECT + " WHERE (\"name\" = ? OR NOT COALESCE(\"id\" IS NULL, FALSE))", select(where(f)).text());
    }

    @Test
    public void notKeepsNullRows() {
        assertEquals(SELECT + " WHERE NOT COALESCE(\"name\" = ?, FALSE)", select(where(ff.not(ff.equal(ff.property("name"), ff.literal("a"))))).text());
    }

    @Test
    public void likeOnNonTextNotPushed() {
        final Filter<Feature> f = ff.like(ff.property("id"), "4%");
        assertEquals(f, select(where(f)).residual());
    }

    @Test
    public void numberLiteralOnVarcharBoundAsText() {
        assertEquals(List.of("42"), select(where(ff.equal(ff.property("name"), ff.literal(42)))).params());
    }

    @Test
    public void unmappedTypeNotPushed() {
        final TableStructure table = t("u:uuid");
        final Filter<Feature> f = ff.equal(ff.property("u"), ff.literal("x"));
        assertEquals(f, SqlBuilder.select(table, TableMapping.of(table, null, null, null), where(f)).residual());
    }

    @Test
    public void bboxGeometry() {
        final SqlBuilder.Sql s = select(where(ff.bbox(ff.property("geom"), env(0, 0, 1, 1))));
        assertEquals(SELECT + " WHERE ST_Intersects(\"geom\", ST_GeomFromBinary(?))", s.text());
        assertTrue(s.params().get(0) instanceof byte[]);
    }

    @Test
    public void bboxOnDefaultGeometryAlias() {
        assertTrue(select(where(ff.bbox(ff.property("sis:geometry"), env(0, 0, 1, 1)))).text().endsWith("ST_Intersects(\"geom\", ST_GeomFromBinary(?))"));
    }

    @Test
    public void bboxPointPair() {
        final SqlBuilder.Sql s = SqlBuilder.select(POINTS, POINT_MAPPING, where(ff.bbox(ff.property("lon_lat"), env(0, 1, 2, 3))));
        assertTrue(s.text(), s.text().endsWith(" WHERE (\"lon\" BETWEEN ? AND ? AND \"lat\" BETWEEN ? AND ?)"));
        assertEquals(List.of(0.0, 2.0, 1.0, 3.0), s.params());
    }

    @Test
    public void filterOnPointCoordinate() {
        final SqlBuilder.Sql s = SqlBuilder.select(POINTS, POINT_MAPPING, where(ff.greater(ff.property("lat"), ff.literal(45))));
        assertTrue(s.text(), s.text().endsWith(" WHERE \"lat\" > ?"));
    }

    @Test
    public void bboxReprojectsLatLonEnvelope() {
        final GeneralEnvelope e = new GeneralEnvelope(CommonCRS.WGS84.geographic());   // EPSG:4326, lat first
        e.setRange(0, 1, 3);
        e.setRange(1, 0, 2);
        final SqlBuilder.Sql s = SqlBuilder.select(POINTS, POINT_MAPPING, where(ff.bbox(ff.property("lon_lat"), e)));
        assertEquals(List.of(0.0, 2.0, 1.0, 3.0), s.params());
    }

    @Test
    public void spatialOperator() {
        final var point = new GeometryFactory().createPoint(new Coordinate(1, 2));
        assertEquals(SELECT + " WHERE ST_Within(\"geom\", ST_GeomFromBinary(?))", select(where(ff.within(ff.property("geom"), ff.literal(point)))).text());
    }

    @Test
    public void resourceId() {
        final SqlBuilder.Sql s = select(where(ff.resourceId("42")));
        assertEquals(SELECT + " WHERE \"id\" = ?", s.text());
        assertEquals(List.of(42L), s.params());
    }

    @Test
    public void temporalDuring() {
        final Instant a = Instant.parse("2026-01-01T00:00:00Z"), b = Instant.parse("2026-02-01T00:00:00Z");
        final SqlBuilder.Sql s = select(where(ff.during(ff.property("obs"), ff.literal(TemporalObjects.createPeriod(a, b)))));
        assertEquals(SELECT + " WHERE (\"obs\" > ? AND \"obs\" < ?)", s.text());
        assertEquals(List.of(Timestamp.from(a), Timestamp.from(b)), s.params());
    }

    @Test
    public void temporalInstant() {
        final Instant a = Instant.parse("2026-01-01T00:00:00Z");
        assertEquals(SELECT + " WHERE (\"obs\" > ?)", select(where(ff.after(ff.property("obs"), ff.literal(a)))).text());
    }

    @Test
    public void temporalOperatorsAsBoundComparisons() {
        final Instant a = Instant.parse("2026-01-01T00:00:00Z"), b = Instant.parse("2026-02-01T00:00:00Z");
        final var period = ff.literal(TemporalObjects.createPeriod(a, b));
        assertEquals(SELECT + " WHERE (\"obs\" < ?)", select(where(ff.before(ff.property("obs"), period))).text());
        assertEquals(SELECT + " WHERE (\"obs\" = ? AND \"obs\" < ?)", select(where(ff.begins(ff.property("obs"), period))).text());
        final SqlBuilder.Sql any = select(where(ff.anyInteracts(ff.property("obs"), period)));
        assertEquals(SELECT + " WHERE (\"obs\" <= ? AND \"obs\" >= ?)", any.text());
        assertEquals(List.of(Timestamp.from(b), Timestamp.from(a)), any.params());
    }

    @Test
    public void partialPushdown() {
        final Filter<Feature> unsupported = ff.equal(ff.property("name"), ff.property("My\"Col"));
        final FeatureQuery q = where(ff.and(ff.equal(ff.property("name"), ff.literal("x")), unsupported));
        q.setOffset(10);
        q.setLimit(5);
        final SqlBuilder.Sql s = select(q);
        assertEquals(SELECT + " WHERE \"name\" = ?", s.text());
        assertFalse(s.paged());
        assertEquals(unsupported, s.residual());
    }

    @Test
    public void orWithUnsupportedStaysInJava() {
        final Filter<Feature> or = ff.or(ff.equal(ff.property("name"), ff.literal("x")),
                                         ff.equal(ff.property("name"), ff.property("My\"Col")));
        final SqlBuilder.Sql s = select(where(or));
        assertEquals(SELECT, s.text());
        assertEquals(or, s.residual());
    }

    @Test
    public void unknownPropertyNotPushed() {
        final Filter<Feature> f = ff.equal(ff.property("nope"), ff.literal("x"));
        assertEquals(f, select(where(f)).residual());
    }

    @Test
    public void paging() {
        final FeatureQuery q = new FeatureQuery();
        q.setOffset(10);
        q.setLimit(5);
        final SqlBuilder.Sql s = select(q);
        assertEquals(SELECT + " ORDER BY \"id\" OFFSET 10 LIMIT 5", s.text());
        assertTrue(s.paged());
    }

    /** Without an identifier, pages are ordered on every orderable column, so that they do not overlap. */
    @Test
    public void pagingWithoutIdOrdersOnEveryColumn() {
        final TableStructure noId = t("name:varchar", "geom:geometry", "n:integer", "tags:array(varchar)", "b:varbinary");
        final FeatureQuery q = new FeatureQuery();
        q.setOffset(10);
        q.setLimit(5);
        final SqlBuilder.Sql s = SqlBuilder.select(noId, TableMapping.of(noId, null, null, null), q);
        assertTrue(s.text(), s.text().endsWith(" ORDER BY \"name\", \"n\" OFFSET 10 LIMIT 5"));
        assertTrue(s.paged());
    }

    @Test
    public void pagingWithoutOrderableColumnStaysInJava() {
        final TableStructure noKey = t("geom:geometry", "b:varbinary");
        final FeatureQuery q = new FeatureQuery();
        q.setOffset(10);
        final SqlBuilder.Sql s = SqlBuilder.select(noKey, TableMapping.of(noKey, null, null, null), q);
        assertFalse(s.text(), s.text().contains("OFFSET"));
        assertFalse(s.paged());
    }

    /** A text literal that is not a number cannot match a numeric column: stays in Java instead of failing in Trino. */
    @Test
    public void unconvertibleLiteralStaysInJava() {
        final Filter<Feature> f = ff.equal(ff.property("id"), ff.literal("n/a"));
        final SqlBuilder.Sql s = select(where(f));
        assertEquals(SELECT, s.text());
        assertEquals(f, s.residual());
    }

    @Test
    public void resourceIdNotConvertibleStaysInJava() {
        final Filter<Feature> f = ff.resourceId("abc");
        final SqlBuilder.Sql s = select(where(f));
        assertEquals(SELECT, s.text());
        assertEquals(f, s.residual());
    }

    @Test
    public void resourceIdOnUnmappedTypeIsCast() {
        final TableStructure uuid = t("id:uuid", "name:varchar");
        final FeatureQuery q = where(ff.resourceId("6f1c1a2e-0000-0000-0000-000000000000"));
        final SqlBuilder.Sql s = SqlBuilder.select(uuid, TableMapping.of(uuid, null, null, null), q);
        assertTrue(s.text(), s.text().endsWith(" WHERE CAST(\"id\" AS varchar) = ?"));
        assertEquals(List.of("6f1c1a2e-0000-0000-0000-000000000000"), s.params());
    }

    @Test
    public void sort() {
        final FeatureQuery q = new FeatureQuery();
        q.setSortBy(ff.sort(ff.property("name"), SortOrder.DESCENDING));
        q.setLimit(5);
        final SqlBuilder.Sql s = select(q);
        assertEquals(SELECT + " ORDER BY \"name\" DESC LIMIT 5", s.text());
        assertTrue(s.sorted());
    }

    @Test
    public void sortOnGeometryNotPushed() {
        final FeatureQuery q = new FeatureQuery();
        q.setSortBy(ff.sort(ff.property("geom"), SortOrder.ASCENDING));
        q.setLimit(5);
        final SqlBuilder.Sql s = select(q);
        assertEquals(SELECT, s.text());
        assertFalse(s.sorted());
        assertFalse(s.paged());
    }

    @Test
    public void quotedIdentifiers() {
        final SqlBuilder.Sql s = select(where(ff.equal(ff.property("My\"Col"), ff.literal("x\"; DROP"))));
        assertEquals(SELECT + " WHERE \"My\"\"Col\" = ?", s.text());
        assertEquals(List.of("x\"; DROP"), s.params());
    }

    @Test
    public void aggregate() {
        assertEquals("SELECT min(\"obs\") FROM \"c\".\"s\".\"t\"", SqlBuilder.aggregate(TABLE, "min(\"obs\")"));
    }

    // ---- Table CRS --------------------------------------------------------------------------

    private static final TableStructure MERCATOR_POINTS = t("x:double", "y:double");

    private static TableMapping mercator(TableStructure s, String geometry) {
        try {
            return TableMapping.of(s, geometry, null, null, TableMapping.parseCrs("EPSG:3857"));
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    /** A CRS84 bbox on a table in another CRS is reprojected, not left to Java. */
    @Test
    public void bboxReprojectedToTableCrs() {
        final SqlBuilder.Sql s = SqlBuilder.select(MERCATOR_POINTS, mercator(MERCATOR_POINTS, "x,y"),
                where(ff.bbox(ff.property("x_y"), env(0, 0, 1, 1))));
        assertTrue(s.text(), s.text().endsWith("WHERE (\"x\" BETWEEN ? AND ? AND \"y\" BETWEEN ? AND ?)"));
        assertEquals(111319.49, (Double) s.params().get(1), 0.01);
    }

    @Test
    public void spatialLiteralReprojectedToTableCrs() throws Exception {
        final var g = new GeometryFactory().createPoint(new Coordinate(1, 0));
        g.setUserData(CommonCRS.defaultGeographic());
        final SqlBuilder.Sql s = SqlBuilder.select(TABLE, mercator(TABLE, null), where(ff.within(ff.property("geom"), ff.literal(g))));
        assertTrue(s.text(), s.text().endsWith(" WHERE ST_Within(\"geom\", ST_GeomFromBinary(?))"));
        final var bound = new org.locationtech.jts.io.WKBReader().read((byte[]) s.params().get(0));
        assertEquals(111319.49, bound.getCoordinate().x, 0.01);
    }

    // ---- BBox columns -----------------------------------------------------------------------

    private static final TableStructure COVERED = t("id:bigint", "geom:varchar", "xmin:double", "ymin:double", "xmax:double", "ymax:double");

    /** On WKT/WKB tables, bbox columns are compared first, so that Iceberg statistics prune files. */
    @Test
    public void bboxColumnsPrefilter() {
        final SqlBuilder.Sql s = SqlBuilder.select(COVERED, TableMapping.of(COVERED, null, null, null),
                where(ff.bbox(ff.property("geom"), env(0, 1, 2, 3))));
        assertTrue(s.text(), s.text().endsWith(" WHERE (\"xmax\" >= ? AND \"xmin\" <= ? AND \"ymax\" >= ? AND \"ymin\" <= ?"
                + " AND ST_Intersects(try(ST_GeometryFromText(\"geom\")), ST_GeomFromBinary(?)))"));
        assertEquals(List.of(0.0, 2.0, 1.0, 3.0), s.params().subList(0, 4));
    }

    @Test
    public void bboxColumnsPrefilterIntersectsButNotDisjoint() {
        final var g = new GeometryFactory().createPoint(new Coordinate(1, 2));
        final TableMapping m = TableMapping.of(COVERED, null, null, null);
        assertTrue(SqlBuilder.select(COVERED, m, where(ff.intersects(ff.property("geom"), ff.literal(g)))).text().contains("WHERE (\"xmax\" >= ?"));
        assertTrue(SqlBuilder.select(COVERED, m, where(ff.disjoint(ff.property("geom"), ff.literal(g)))).text().contains("WHERE ST_Disjoint("));
    }
}
