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

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;
import org.apache.sis.filter.DefaultFilterFactory;
import org.apache.sis.storage.FeatureQuery;
import org.apache.sis.storage.FeatureSet;
import org.apache.sis.storage.IllegalNameException;
import org.apache.sis.storage.Resource;
import org.junit.Test;
import org.opengis.feature.Feature;
import org.opengis.feature.PropertyNotFoundException;
import org.opengis.filter.Filter;
import org.opengis.filter.FilterFactory;
import org.opengis.filter.SortOrder;
import org.opengis.parameter.ParameterValueGroup;

import static org.geotoolkit.storage.trino.GeometryDetectionTest.t;
import static org.junit.Assert.*;

public class TrinoFeatureSetTest {

    private static final FilterFactory<Feature, Object, Object> ff = DefaultFilterFactory.forFeatures();

    private static TrinoStore store(String table, TableStructure... structures) throws Exception {
        final ParameterValueGroup p = TrinoProvider.PARAMETERS_DESCRIPTOR.createValue();
        p.parameter("url").setValue("jdbc:trino://localhost:1");
        p.parameter("user").setValue("u");
        p.parameter("catalog").setValue("c");
        p.parameter("schema").setValue("s");
        if (table != null) p.parameter("table").setValue(table);
        return new TrinoStore(new TrinoProvider(), p, List.of(structures));
    }

    /**
     * In a web application the driver is not visible to DriverManager (other class loader):
     * the store must not depend on its registration.
     */
    @Test
    public void connectsWithoutRegisteredDriver() throws Exception {
        final java.sql.Driver registered = java.sql.DriverManager.getDriver("jdbc:trino://localhost:1");
        java.sql.DriverManager.deregisterDriver(registered);
        try (java.sql.Connection c = store(null).connect()) {
            assertNotNull(c);
        } finally {
            java.sql.DriverManager.registerDriver(registered);
        }
    }

    @Test
    public void statsRange() {
        final List<Object[]> rows = List.of(
                new Object[] {"lon", null, null, 0.0, null, "-5.1", "9.5"},
                new Object[] {"lat", null, null, 0.0, null, null, null},
                new Object[] {null, null, null, null, 1000.0, null, null});
        assertArrayEquals(new String[] {"-5.1", "9.5"}, TrinoFeatureSet.statsRange(rows, "lon").get());
        assertTrue(TrinoFeatureSet.statsRange(rows, "lat").isEmpty());
        assertTrue(TrinoFeatureSet.statsRange(rows, "nope").isEmpty());
    }

    @Test
    public void parseInstant() {
        assertEquals(Instant.parse("2026-01-02T03:04:05Z"), TrinoFeatureSet.parseInstant("2026-01-02 03:04:05.000 UTC"));
        assertEquals(Instant.parse("2026-01-02T03:04:05.123Z"), TrinoFeatureSet.parseInstant("2026-01-02 03:04:05.123"));
        assertEquals(Instant.parse("2026-01-02T00:00:00Z"), TrinoFeatureSet.parseInstant("2026-01-02"));
    }

    @Test
    public void components() throws Exception {
        try (TrinoStore store = store(null, t("id:bigint"), new TableStructure("c", "s", "u", t("x:double").columns()))) {
            assertEquals(2, store.components().size());
            final Resource r = store.findResource("u");
            assertEquals("u", r.getIdentifier().get().toString());
        }
    }

    @Test(expected = IllegalNameException.class)
    public void missingTable() throws Exception {
        try (TrinoStore store = store("nope")) {
            store.findResource("nope");
        }
    }

    @Test
    public void subsetKeepsQuery() throws Exception {
        try (TrinoStore store = store(null, t("id:bigint", "name:varchar"))) {
            final FeatureSet set = (FeatureSet) store.findResource("t");
            final FeatureQuery q = new FeatureQuery();
            q.setSelection(ff.equal(ff.property("name"), ff.literal("x")));
            assertTrue(set.subset(q) instanceof TrinoFeatureSet);
            q.setProjection("name");
            final FeatureSet projected = set.subset(q);
            assertNotNull(projected.getType().getProperty("name"));
            assertThrows(PropertyNotFoundException.class, () -> projected.getType().getProperty("id"));
        }
    }

    @Test
    public void readErrorNamesTableAndGeometryColumns() {
        final TableMapping m = TableMapping.of(t("id:bigint", "geom_wkt:varchar"), null, null, null);
        final java.sql.ResultSet failing = (java.sql.ResultSet) java.lang.reflect.Proxy.newProxyInstance(
                java.sql.ResultSet.class.getClassLoader(), new Class<?>[] {java.sql.ResultSet.class},
                (p, method, a) -> { throw new java.sql.SQLException("Invalid WKT: POINT(1"); });
        final RuntimeException e = assertThrows(RuntimeException.class, () -> TrinoFeatureSet.rows(failing, m).count());
        final String message = e.getCause().getMessage();
        assertTrue(message, message.contains("\"c\".\"s\".\"t\"") && message.contains("geom_wkt") && message.contains("Invalid WKT"));
    }

    @Test
    public void postProcessAppliesResidualSortAndPaging() throws Exception {
        final TableMapping m = TableMapping.of(t("id:bigint", "name:varchar"), null, null, null);
        final List<Feature> all = Stream.of(1L, 2L, 3L, 4L, 5L).map(i -> {
            final Feature f = m.type().newInstance();
            f.setPropertyValue("id", i);
            f.setPropertyValue("name", i % 2 == 0 ? "even" : "odd");
            return f;
        }).toList();
        final FeatureQuery q = new FeatureQuery();
        final Filter<Feature> odd = ff.equal(ff.property("name"), ff.literal("odd"));
        q.setSelection(odd);
        q.setSortBy(ff.sort(ff.property("id"), SortOrder.DESCENDING));
        q.setOffset(1);
        q.setLimit(1);
        final SqlBuilder.Sql sql = new SqlBuilder.Sql("", List.of(), odd, false, false);
        final List<Object> ids = TrinoFeatureSet.postProcess(all.stream(), sql, q).map(f -> f.getPropertyValue("id")).toList();
        assertEquals(List.of(3L), ids);
    }

    // ---- Against fake JDBC objects ------------------------------------------------------------

    private static FeatureSet table(FakeJdbc jdbc) throws Exception {
        final TrinoStore store = new TrinoStore(new TrinoProvider(), TrinoStoreTest.params("u"),
                List.of(t("id:bigint", "name:varchar")), jdbc::connect);
        return (FeatureSet) store.findResource("t");
    }

    private static FeatureQuery query(Filter<Feature> selection, long offset, long limit) {
        final FeatureQuery q = new FeatureQuery();
        if (selection != null) q.setSelection(selection);
        if (offset > 0) q.setOffset(offset);
        if (limit > 0) q.setLimit(limit);
        return q;
    }

    @Test
    public void featuresBindParametersAndCloseWithTheStream() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.of(new Object[] {1L, "a"}, new Object[] {2L, "b"}));
        final FeatureSet set = table(jdbc).subset(query(ff.greater(ff.property("id"), ff.literal("0")), 0, 0));
        try (Stream<Feature> features = set.features(false)) {
            assertEquals(List.of("a", "b"), features.map(f -> f.getPropertyValue("name")).toList());
        }
        assertEquals("SELECT \"id\", \"name\" FROM \"c\".\"s\".\"t\" WHERE \"id\" > ?", jdbc.sql.get(0));
        assertEquals(0L, jdbc.params.get(0).get(1));
        assertEquals("result set, statement and connection closed", 3, jdbc.closed);
    }

    @Test
    public void failedQueryClosesStatementAndConnection() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> null);
        assertThrows(org.apache.sis.storage.DataStoreException.class, () -> table(jdbc).features(false));
        assertEquals(2, jdbc.closed);
    }

    /** WFS and OGC API Features count the matches: Trino counts, rows are not transferred. */
    @Test
    public void countRunsInTrino() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.startsWith("SELECT count(*)") ? List.<Object[]>of(new Object[] {42L}) : null);
        final TrinoFeatureSet set = (TrinoFeatureSet) table(jdbc).subset(query(ff.equal(ff.property("name"), ff.literal("x")), 10, 5));
        assertEquals(5, set.getFeatureCount().getAsLong());
        assertEquals("SELECT count(*) FROM \"c\".\"s\".\"t\" WHERE \"name\" = ?", jdbc.sql.get(0));
        assertEquals(2, ((TrinoFeatureSet) table(jdbc).subset(query(null, 40, 0))).getFeatureCount().getAsLong());
        assertEquals(42, ((TrinoFeatureSet) table(jdbc)).getFeatureCount().getAsLong());
        assertEquals(3 * 3, jdbc.closed);
    }

    @Test
    public void countUnknownWhenFilterStaysInJava() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.<Object[]>of(new Object[] {42L}));
        final TrinoFeatureSet set = (TrinoFeatureSet) table(jdbc).subset(query(ff.equal(ff.property("name"), ff.property("id")), 0, 0));
        assertTrue(set.getFeatureCount().isEmpty());
        assertTrue(jdbc.sql.isEmpty());
    }

    /** OGC API Features filters, then pages in a second subset: both go to Trino in one statement. */
    @Test
    public void subsetOfSubsetIsOneQuery() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.of());
        final FeatureSet filtered = table(jdbc).subset(query(ff.equal(ff.property("name"), ff.literal("x")), 0, 0));
        final FeatureSet page = filtered.subset(query(ff.greater(ff.property("id"), ff.literal(3L)), 100, 10));
        assertTrue(page instanceof TrinoFeatureSet);
        try (Stream<Feature> features = page.features(false)) {
            assertEquals(0, features.count());
        }
        assertEquals("SELECT \"id\", \"name\" FROM \"c\".\"s\".\"t\" WHERE \"name\" = ? AND \"id\" > ? ORDER BY \"id\" OFFSET 100 LIMIT 10",
                     jdbc.sql.get(0));
    }

    /** A filter on a page is not a page of the filtered rows: stays in Java. */
    @Test
    public void subsetOfPagedSubsetIsNotMerged() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.of());
        final FeatureSet page = table(jdbc).subset(query(null, 0, 10));
        assertFalse(page.subset(query(ff.equal(ff.property("name"), ff.literal("x")), 0, 0)) instanceof TrinoFeatureSet);
    }

    // ---- Envelope ---------------------------------------------------------------------------

    /** A table "t" in CRS84 (given, not detected: no query before the tested one). */
    private static TrinoFeatureSet table(FakeJdbc jdbc, String... columns) throws Exception {
        final ParameterValueGroup p = TrinoStoreTest.params("u");
        p.parameter("crs").setValue("t=CRS:84");
        final TrinoStore store = new TrinoStore(new TrinoProvider(), p, List.of(t(columns)), jdbc::connect);
        return (TrinoFeatureSet) store.findResource("t");
    }

    private static List<Object[]> stats(Object[]... rows) {
        return List.of(rows);
    }

    @Test
    public void pointEnvelopeFromStatistics() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.startsWith("SHOW STATS") ? stats(
                new Object[] {"lon", null, null, 0.0, null, "-5.5", "9.5"},
                new Object[] {"lat", null, null, 0.0, null, "41.0", "51.0"}) : null);
        final org.opengis.geometry.Envelope e = table(jdbc, "lon:double", "lat:double").getEnvelope().get();
        assertArrayEquals(new double[] {-5.5, 41.0, 9.5, 51.0},
                new double[] {e.getMinimum(0), e.getMinimum(1), e.getMaximum(0), e.getMaximum(1)}, 0);
        assertEquals(1, jdbc.sql.size());
    }

    /** Without statistics, a point envelope is a min/max of the coordinate columns, not of built points. */
    @Test
    public void pointEnvelopeFromColumnAggregates() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.startsWith("SHOW STATS") ? stats()
                : List.<Object[]>of(new Object[] {-5.5, 41.0, 9.5, 51.0}));
        final org.opengis.geometry.Envelope e = table(jdbc, "lon:double", "lat:double").getEnvelope().get();
        assertEquals(9.5, e.getMaximum(0), 0);
        assertEquals("SELECT min(\"lon\"), min(\"lat\"), max(\"lon\"), max(\"lat\") FROM \"c\".\"s\".\"t\"", jdbc.sql.get(1));
    }

    /** Statistics never cover WKT/WKB/native geometries: no SHOW STATS without time column. */
    @Test
    public void geometryEnvelopeSkipsStatistics() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.<Object[]>of(new Object[] {0.0, 1.0, 2.0, 3.0}));
        assertTrue(table(jdbc, "id:bigint", "geom:geometry").getEnvelope().isPresent());
        assertEquals(1, jdbc.sql.size());
        assertTrue(jdbc.sql.get(0), jdbc.sql.get(0).startsWith("SELECT min(ST_XMin(\"geom\"))"));
    }

    @Test
    public void unreadableStatisticFallsBackToAggregates() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.startsWith("SHOW STATS") ? stats(
                new Object[] {"lon", null, null, 0.0, null, "n/a", "9.5"},
                new Object[] {"lat", null, null, 0.0, null, "41.0", "51.0"})
                : List.<Object[]>of(new Object[] {-5.5, 41.0, 9.5, 51.0}));
        assertEquals(-5.5, table(jdbc, "lon:double", "lat:double").getEnvelope().get().getMinimum(0), 0);
    }

    @Test
    public void temporalEnvelope() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.startsWith("SHOW STATS") ? stats(
                new Object[] {"obs", null, null, 0.0, null, "2026-01-01 00:00:00.000 UTC", "2026-02-01 00:00:00.000 UTC"}) : null);
        final org.opengis.geometry.Envelope e = table(jdbc, "id:bigint", "obs:timestamp(3) with time zone").getEnvelope().get();
        assertEquals(Instant.parse("2026-02-01T00:00:00Z").toEpochMilli(), e.getMaximum(0), 0);
    }

    /** Computed once: a failure is not retried on every call (GetCapabilities, metadata...). */
    @Test
    public void envelopeComputedOnceEvenOnFailure() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> null);
        final TrinoFeatureSet set = table(jdbc, "id:bigint", "geom:geometry");
        assertTrue(set.getEnvelope().isEmpty());
        final int queries = jdbc.sql.size();
        assertTrue(set.getEnvelope().isEmpty());
        assertEquals(queries, jdbc.sql.size());
        assertEquals(jdbc.opened, jdbc.closed / 2);
    }

    // ---- Projection -------------------------------------------------------------------------

    /** WFS propertyName and renderers ask for a few properties: only their columns are read. */
    @Test
    public void projectionReadsOnlyNeededColumns() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.<Object[]>of(new Object[] {1L, "a"}));
        final FeatureSet set = table(jdbc, "id:bigint", "name:varchar", "geom:geometry", "obs:timestamp(3)");
        final FeatureQuery q = new FeatureQuery();
        q.setProjection("name");
        final FeatureSet projected = set.subset(q);
        try (Stream<Feature> features = projected.features(false)) {
            assertEquals(List.of("a"), features.map(f -> f.getPropertyValue("name")).toList());
        }
        assertEquals("SELECT \"id\", \"name\" FROM \"c\".\"s\".\"t\"", jdbc.sql.get(0));
    }

    @Test
    public void projectionKeepsColumnsOfTheFilter() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.of());
        final FeatureSet set = table(jdbc, "id:bigint", "name:varchar", "geom:geometry", "obs:timestamp(3)");
        final FeatureQuery q = new FeatureQuery();
        q.setSelection(ff.equal(ff.property("name"), ff.property("obs")));        // Evaluated in Java.
        q.setProjection("id");
        try (Stream<Feature> features = set.subset(q).features(false)) {
            assertEquals(0, features.count());
        }
        assertEquals("SELECT \"id\", \"name\", \"obs\" FROM \"c\".\"s\".\"t\"", jdbc.sql.get(0));
    }
}
