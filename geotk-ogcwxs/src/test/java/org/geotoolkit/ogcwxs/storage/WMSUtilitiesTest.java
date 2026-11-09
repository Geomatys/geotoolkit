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
package org.geotoolkit.ogcwxs.storage;

import org.apache.sis.referencing.internal.shared.AxisDirections;
import org.geotoolkit.ogcwxs.dto.map.BoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.GeographicBoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.geotoolkit.ogcwxs.xml.map.WMSReader;
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;
import org.junit.Test;
import static org.junit.Assert.*;
import org.opengis.geometry.Envelope;
import org.opengis.referencing.cs.AxisDirection;

/**
 * Tests {@link WMSUtilities#getGridGeometry2D(Layer, WMSVersion)}.
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class WMSUtilitiesTest {

    @Test
    public void epsg4326AxisOrder111() throws Exception {
        Layer l = new Layer().name("L");
        l.getBoundingBoxes().add(new BoundingBox().crs("EPSG:4326").minx(-180).miny(-77).maxx(180).maxy(77));
        Envelope env = WMSUtilities.getGridGeometry2D(l, WMSVersion.v111).getEnvelope();
        int lon = AxisDirections.indexOfColinear(env.getCoordinateReferenceSystem().getCoordinateSystem(), AxisDirection.EAST);
        assertEquals(-180, env.getMinimum(lon), 0);
        assertEquals(  77, env.getMaximum(1 - lon), 0);
    }

    @Test
    public void epsg4326AxisOrder130() throws Exception {
        Layer l = new Layer().name("L");
        l.getBoundingBoxes().add(new BoundingBox().crs("EPSG:4326").minx(-77).miny(-180).maxx(77).maxy(180));
        Envelope env = WMSUtilities.getGridGeometry2D(l, WMSVersion.v130).getEnvelope();
        int lon = AxisDirections.indexOfColinear(env.getCoordinateReferenceSystem().getCoordinateSystem(), AxisDirection.EAST);
        assertEquals(-180, env.getMinimum(lon), 0);
        assertEquals(  77, env.getMaximum(1 - lon), 0);
    }

    @Test
    public void geographicFallback() throws Exception {
        Layer l = new Layer().geographicBoundingBox(new GeographicBoundingBox()
            .westBoundLongitude(-10).eastBoundLongitude(10).southBoundLatitude(-5).northBoundLatitude(5));
        Envelope env = WMSUtilities.getGridGeometry2D(l, WMSVersion.v130).getEnvelope();
        assertEquals(-10, env.getMinimum(0), 0);
    }

    @Test
    public void fixture111Envelope() throws Exception {
        Capabilities c;
        try (WMSReader r = new WMSReader(getClass().getResourceAsStream("/org/geotoolkit/ogcwxs/xml/map/wms111.xml"))) {
            c = r.readCapabilities();
        }
        Envelope env = WMSUtilities.getGridGeometry2D(c.getLayerFromName("BlueMarble"), c.getVersion()).getEnvelope();
        int lon = AxisDirections.indexOfColinear(env.getCoordinateReferenceSystem().getCoordinateSystem(), AxisDirection.EAST);
        assertEquals(180.00000000000225, env.getMaximum(lon), 0);
    }
}
