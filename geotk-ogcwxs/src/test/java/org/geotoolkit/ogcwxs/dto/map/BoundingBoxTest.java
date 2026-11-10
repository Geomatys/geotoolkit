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
package org.geotoolkit.ogcwxs.dto.map;

import org.geotoolkit.ogcwxs.xml.map.WMSVersion;
import org.junit.Test;
import org.opengis.geometry.Envelope;
import org.opengis.referencing.cs.AxisDirection;
import static org.junit.Assert.*;

/**
 * Tests {@link BoundingBox#toEnvelope(WMSVersion)}.
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class BoundingBoxTest {

    private static AxisDirection firstAxis(Envelope e) {
        return e.getCoordinateReferenceSystem().getCoordinateSystem().getAxis(0).getDirection();
    }

    /** In 1.1.1, x is the longitude even for EPSG:4326. */
    @Test
    public void epsg4326LongitudeFirstIn111() {
        Envelope e = new BoundingBox().crs("EPSG:4326").minx(-180).miny(-77).maxx(180).maxy(77).toEnvelope(WMSVersion.v111);
        assertEquals(AxisDirection.EAST, firstAxis(e));
        assertEquals(-180, e.getMinimum(0), 0);
        assertEquals(  77, e.getMaximum(1), 0);
    }

    /** In 1.3.0, the authority axis order is used: latitude first for EPSG:4326. */
    @Test
    public void epsg4326LatitudeFirstIn130() {
        Envelope e = new BoundingBox().crs("EPSG:4326").minx(-77).miny(-180).maxx(77).maxy(180).toEnvelope(WMSVersion.v130);
        assertEquals(AxisDirection.NORTH, firstAxis(e));
        assertEquals( -77, e.getMinimum(0), 0);
        assertEquals(-180, e.getMinimum(1), 0);
    }

    /** No exception when the CRS is missing or cannot be resolved (code absent from any EPSG database). */
    @Test
    public void unresolvedIsNull() {
        assertNull(new BoundingBox().crs("EPSG:999999").toEnvelope(WMSVersion.v130));
        assertNull(new BoundingBox().toEnvelope(WMSVersion.v111));
    }
}
