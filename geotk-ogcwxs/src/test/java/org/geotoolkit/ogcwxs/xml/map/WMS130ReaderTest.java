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
package org.geotoolkit.ogcwxs.xml.map;

import java.io.ByteArrayInputStream;
import java.util.List;
import static java.nio.charset.StandardCharsets.UTF_8;
import org.geotoolkit.ogcwxs.dto.map.BoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.Dimension;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.geotoolkit.ogcwxs.dto.map.Operation;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests {@link WMSReader} on WMS 1.3.0 capabilities documents.
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class WMS130ReaderTest {

    private static Capabilities read(String xml) throws Exception {
        try (WMSReader r = new WMSReader(new ByteArrayInputStream(xml.getBytes(UTF_8)))) {
            return r.readCapabilities();
        }
    }

    @Test
    public void readsFixture() throws Exception {
        Capabilities c;
        try (WMSReader r = new WMSReader(getClass().getResourceAsStream("wms130.xml"))) {
            assertEquals(WMSVersion.v130, r.getVersion());
            c = r.readCapabilities();
        }
        assertEquals(WMSVersion.v130, c.getVersion());
        assertEquals("MOCK Server", c.getService().getTitle());
        assertEquals("http://www.geomatys.fr/", c.getService().getOnlineResource());
        assertEquals(Integer.valueOf(16), c.getService().getLayerLimit());
        assertEquals("99999", c.getService().getContactInformation().getPostCode());
        assertEquals(List.of("GetCapabilities", "GetMap", "GetFeatureInfo", "DescribeLayer", "GetLegendGraphic"),
                c.getCapability().getOperations().stream().map(Operation::getName).toList());
        assertEquals("http://mockserver.com/wms?SERVICE=WMS&", c.getCapability().getOperations().get(1).getGetHref());
        assertEquals(List.of("XML"), c.getCapability().getExceptionFormats());
        assertEquals(1, c.getCapability().getExtendedCapabilities().size());
        assertEquals(WMSVersion.v130, c.getCapability().getExtensionsVersion());
        Layer bm = c.getLayerFromName("BlueMarble");
        assertTrue(bm.isQueryable());
        assertEquals(7, bm.getCrs().size());
        assertEquals(-77.01047999972037, bm.getGeographicBoundingBox().getSouthBoundLatitude(), 0);
        BoundingBox bb = bm.getBoundingBoxes().get(0);
        assertEquals("EPSG:4326", bb.getCrs());
        assertEquals(-179.99999999999784, bb.getMinx(), 0);
        Dimension time = bm.getDimensions().get(0);
        assertEquals("time", time.getName());
        assertEquals("ISO8601", time.getUnits());
        assertEquals("2007-06-20T12:00:00Z", time.getDefaultValue());
        assertEquals("2007-06-06T12:00:00Z/2007-06-20T12:00:00Z/P1W", time.getValue());
    }

    @Test
    public void unknownElementsSkipped() throws Exception {
        Capabilities c = read("<WMS_Capabilities xmlns='http://www.opengis.net/wms' version='1.3.0'><Service><Foo><Bar/></Foo><Title>T</Title></Service>"
                + "<Capability><Request/><Exception/><Layer><Vendor x='1'/><Name>L</Name></Layer></Capability></WMS_Capabilities>");
        assertEquals("T", c.getService().getTitle());
        assertEquals("L", c.getCapability().getLayer().getName());
        assertTrue(c.getCapability().getExtendedCapabilities().isEmpty());
        assertNull(c.getCapability().getExtensionsVersion());
    }

    @Test
    public void defaultNamespace() throws Exception {
        Capabilities c = read("<WMS_Capabilities xmlns='http://www.opengis.net/wms' version='1.3.0'><Service><Title>T</Title></Service>"
                + "<Capability><Request/><Exception/><Layer queryable='true'><Name>L</Name>"
                + "<BoundingBox CRS='CRS:84' minx=' 1 ' miny='2' maxx='3' maxy='4'/></Layer></Capability></WMS_Capabilities>");
        Layer l = c.getCapability().getLayer();
        assertTrue(l.isQueryable());
        assertEquals(1.0, l.getBoundingBoxes().get(0).getMinx(), 0);
        assertNull(l.getBoundingBoxes().get(0).getResx());
    }
}
