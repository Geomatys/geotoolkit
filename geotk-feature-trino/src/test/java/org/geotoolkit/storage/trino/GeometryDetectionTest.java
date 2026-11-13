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

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.*;

public class GeometryDetectionTest {

    /** Builds a table from {@code name:type} pairs. */
    static TableStructure t(String... nameType) {
        final List<TableStructure.Column> columns = new ArrayList<>();
        for (String nt : nameType) {
            final int c = nt.indexOf(':');
            columns.add(new TableStructure.Column(nt.substring(0, c), nt.substring(c + 1)));
        }
        return new TableStructure("c", "s", "t", columns);
    }

    private static GeometryDetection.Resolved detect(TableStructure t) {
        return GeometryDetection.detect(t, null);
    }

    @Test
    public void nativeWins() {
        final var r = detect(t("geom:geometry", "wkt:varchar"));
        assertEquals("geom", r.primary().name());
        assertEquals("\"geom\"", r.primary().sql());
    }

    @Test
    public void namedWkt() {
        final var r = detect(t("id:bigint", "the_geom:varchar"));
        assertEquals("try(ST_GeometryFromText(\"the_geom\"))", r.primary().sql());
    }

    @Test
    public void namedWkb() {
        assertEquals("try(ST_GeomFromBinary(\"wkb\"))", detect(t("wkb:varbinary")).primary().sql());
    }

    @Test
    public void lonLatPair() {
        final var r = detect(t("lon:double", "lat:double"));
        assertEquals("ST_Point(\"lon\", \"lat\")", r.primary().sql());
        assertEquals("lon_lat", r.primary().name());
    }

    @Test
    public void suffix() {
        assertEquals("inferred_wkt", detect(t("inferred_wkt:varchar")).primary().name());
    }

    @Test
    public void ambiguousNoPrimaryButAllExposed() {
        final var r = detect(t("a_wkt:varchar", "b_wkt:varchar"));
        assertNull(r.primary());
        assertEquals(List.of("a_wkt", "b_wkt"), r.all().stream().map(GeometrySource::name).toList());
    }

    @Test
    public void othersAfterPrimary() {
        final var r = detect(t("geom:geometry", "extra_wkt:varchar", "lon:double", "lat:double"));
        assertEquals(List.of("geom", "extra_wkt"), r.all().stream().map(GeometrySource::name).toList());
    }

    @Test
    public void override() {
        final var r = GeometryDetection.detect(t("x:double", "y:double", "geom:geometry"), "x,y");
        assertEquals("ST_Point(\"x\", \"y\")", r.primary().sql());
        assertEquals(List.of("x_y", "geom"), r.all().stream().map(GeometrySource::name).toList());
    }

    @Test
    public void overrideWithOthers() {
        final var r = GeometryDetection.detect(t("a:varchar", "b:varchar"), "a|b");
        assertEquals(List.of("a", "b"), r.all().stream().map(GeometrySource::name).toList());
    }

    @Test(expected = IllegalArgumentException.class)
    public void overrideNonNumericPair() {
        GeometryDetection.detect(t("x:varchar", "y:double"), "x,y");
    }

    @Test(expected = IllegalArgumentException.class)
    public void overrideUnknownColumn() {
        GeometryDetection.detect(t("x:double"), "nope");
    }

    @Test
    public void noGeometry() {
        final var r = detect(t("id:bigint"));
        assertNull(r.primary());
        assertTrue(r.all().isEmpty());
    }

    @Test
    public void quoting() {
        assertEquals("\"a\"\"b\"", TableStructure.quote("a\"b"));
        assertEquals("\"c\".\"s\".\"t\"", t().qualifiedName());
    }

    @Test
    public void columnLookupIgnoresCase() {
        assertTrue(t("Geom:geometry").column("geom").isPresent());
    }
}
