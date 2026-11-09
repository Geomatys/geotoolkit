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
}
