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
package org.geotoolkit.display2d.primitive;

import org.apache.sis.geometries.Geometries;
import org.apache.sis.geometries.Geometry;
import org.apache.sis.geometries.GeometryFactory;
import org.apache.sis.geometries.curve.LineString;
import org.apache.sis.geometries.surface.Polygon;
import org.apache.sis.referencing.CommonCRS;
import org.geotoolkit.geometry.jts.JTS;
import static org.junit.Assert.*;
import org.junit.Test;
import org.locationtech.jts.geom.Coordinate;
import org.opengis.referencing.crs.CoordinateReferenceSystem;

/**
 * Tests {@link SISGeometries}.
 *
 * @author Johann Sorel (Geomatys)
 */
public class SISGeometriesTest {

    private static final CoordinateReferenceSystem CRS84 = CommonCRS.WGS84.normalizedGeographic();
    private static final CoordinateReferenceSystem MERCATOR = CommonCRS.WGS84.universal(0, 0);

    private static final org.locationtech.jts.geom.GeometryFactory GF = JTS.getFactory();

    @Test
    public void testNull() {
        assertNull(SISGeometries.toSIS(null, CRS84));
    }

    /**
     * A SIS geometry is returned as is, with the fallback CRS only if it has none.
     */
    @Test
    public void testSIS() {
        final Geometry undefined = GeometryFactory.DEFAULT.createPoint(Geometries.getUndefinedCRS(2), 1, 2);
        assertSame(undefined, SISGeometries.toSIS(undefined, CRS84));
        assertEquals(CRS84, undefined.getCoordinateReferenceSystem());

        final Geometry defined = GeometryFactory.DEFAULT.createPoint(MERCATOR, 1, 2);
        assertSame(defined, SISGeometries.toSIS(defined, CRS84));
        assertEquals(MERCATOR, defined.getCoordinateReferenceSystem());
    }

    /**
     * A JTS geometry is viewed as a SIS geometry, the JTS geometry is not modified.
     */
    @Test
    public void testJTS() {
        final org.locationtech.jts.geom.LineString jts = GF.createLineString(new Coordinate[] {
                new Coordinate(1, 2), new Coordinate(3, 4)});

        Geometry sis = SISGeometries.toSIS(jts, CRS84);
        assertTrue(sis instanceof LineString);
        assertEquals(CRS84, sis.getCoordinateReferenceSystem());
        assertEquals(3, sis.getDataPoints().getPosition(1).get(0), 0.0);
        assertNull("The JTS geometry shall not be modified.", jts.getUserData());

        // The JTS CRS has precedence over the fallback.
        JTS.setCRS(jts, MERCATOR);
        sis = SISGeometries.toSIS(jts, CRS84);
        assertEquals(MERCATOR, sis.getCoordinateReferenceSystem());

        final org.locationtech.jts.geom.Polygon polygon = GF.createPolygon(new Coordinate[] {
                new Coordinate(0, 0), new Coordinate(1, 0), new Coordinate(1, 1), new Coordinate(0, 0)});
        sis = SISGeometries.toSIS(polygon, CRS84);
        assertTrue(sis instanceof Polygon);
        assertEquals(CRS84, sis.getCoordinateReferenceSystem());
    }

    /**
     * A wrapped geometry is unwrapped then converted.
     */
    @Test
    public void testWrapper() {
        final org.locationtech.jts.geom.Point jts = GF.createPoint(new Coordinate(5, 6));
        final Object wrapper = org.apache.sis.geometry.wrapper.Geometries.wrap(jts).get();
        final Geometry sis = SISGeometries.toSIS(wrapper, CRS84);
        assertTrue(sis instanceof org.apache.sis.geometries.Point);
        assertEquals(6, sis.getDataPoints().getPosition(0).get(1), 0.0);
    }

    /**
     * An empty geometry is returned without CRS change.
     */
    @Test
    public void testEmpty() {
        final Geometry sis = SISGeometries.toSIS(GF.createLineString(), CRS84);
        assertTrue(sis.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnsupported() {
        SISGeometries.toSIS("not a geometry", CRS84);
    }
}
