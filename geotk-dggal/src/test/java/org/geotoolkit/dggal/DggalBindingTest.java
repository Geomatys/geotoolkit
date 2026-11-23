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
package org.geotoolkit.dggal;

import java.util.List;
import org.geotoolkit.dggal.panama.DGGAL;
import org.geotoolkit.dggal.panama.DggalCRSRegistry;
import org.geotoolkit.dggal.panama.DggalDggrs;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Tests the native DGGAL bindings which are not used by the DGGRS API.
 *
 * @author Johann Sorel (Geomatys)
 */
public class DggalBindingTest {

    /**
     * Tolerance on coordinates in degrees.
     */
    private static final double EPS = 1e-12;

    /**
     * The CRS84 identifier.
     */
    private static final long CRS84 = DggalCRSRegistry.OGC.crs(84, false);

    /**
     * Tests the list of DGGRS available in the library.
     */
    @Test
    public void testListDggrs() throws Throwable {
        final List<String> names = List.of(DGGAL.global().listDggrs());
        assertTrue(names.containsAll(List.of("GNOSISGlobalGrid", "ISEA3H", "IVEA7H_Z7", "HEALPix", "rHEALPix")), names.toString());
    }

    /**
     * Tests the encoding of CRS identifiers: registry, code shifted by 30 bits, "h" flag at bit 62.
     */
    @Test
    public void testCRS() {
        assertEquals(1L | (84L << 30), CRS84);
        assertEquals((4326L << 30) | (1L << 62), DggalCRSRegistry.EPSG.crs(4326, true));
    }

    /**
     * Tests that the CRS84 vertices are the WGS84 vertices in degrees, in longitude-latitude order.
     */
    @Test
    public void testZoneCRSVertices() throws Throwable {
        final DggalDggrs dggal = DGGALDggrs.ISEA3H_INSTANCE.dggal;
        final long zone = dggal.getZoneFromTextID("B1-5-A");
        final double[] wgs84 = dggal.getZoneWGS84Vertices(zone);
        final double[] expected = new double[wgs84.length];
        for (int i = 0; i < wgs84.length; i += 2) {
            expected[i]     = Math.toDegrees(wgs84[i + 1]);
            expected[i + 1] = Math.toDegrees(wgs84[i]);
        }
        assertArrayEquals(expected, dggal.getZoneCRSVertices(zone, CRS84), EPS);
    }

    /**
     * Tests that the CRS84 extent is the WGS84 extent, as top-left and bottom-right corners.
     */
    @Test
    public void testZoneCRSExtent() throws Throwable {
        final DggalDggrs dggal = DGGALDggrs.ISEA3H_INSTANCE.dggal;
        final long zone = dggal.getZoneFromTextID("B1-5-A");
        final double[] wgs84 = dggal.getZoneWGS84Extent(zone);
        final double[] expected = {
            Math.toDegrees(wgs84[1]), Math.toDegrees(wgs84[2]),
            Math.toDegrees(wgs84[3]), Math.toDegrees(wgs84[0])
        };
        assertArrayEquals(expected, dggal.getZoneCRSExtent(zone, CRS84), EPS);
    }

    /**
     * Tests that the centroid child of a zone is recognized as such.
     */
    @Test
    public void testIsZoneCentroidChild() throws Throwable {
        final DggalDggrs dggal = DGGALDggrs.ISEA3H_INSTANCE.dggal;
        final long child = dggal.getZoneCentroidChild(dggal.getZoneFromTextID("B1-5-A"));
        assertEquals(1, dggal.isZoneCentroidChild(child));
    }
}
