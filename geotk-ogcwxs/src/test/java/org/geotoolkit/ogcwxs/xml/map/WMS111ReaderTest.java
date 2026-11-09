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
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.Dimension;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests {@link WMSReader} on WMS 1.1.1 capabilities documents.
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class WMS111ReaderTest {

    private static Capabilities read(String xml) throws Exception {
        try (WMSReader r = new WMSReader(new ByteArrayInputStream(xml.getBytes(UTF_8)))) {
            return r.readCapabilities();
        }
    }

    @Test
    public void readsFixture() throws Exception {
        Capabilities c;
        try (WMSReader r = new WMSReader(getClass().getResourceAsStream("wms111.xml"))) {
            c = r.readCapabilities();
        }
        assertEquals(WMSVersion.v111, c.getVersion());
        assertEquals(List.of("application/vnd.ogc.se_xml", "application/vnd.ogc.se_inimage"), c.getCapability().getExceptionFormats());
        assertEquals(1, c.getCapability().getExtendedCapabilities().size());
        assertEquals(WMSVersion.v111, c.getCapability().getExtensionsVersion());
        Layer bm = c.getLayerFromName("BlueMarble");
        assertEquals("EPSG:4326", bm.getCrs().get(0));
        assertEquals(-77.01047999972037, bm.getGeographicBoundingBox().getSouthBoundLatitude(), 0);
        assertEquals(180, bm.getGeographicBoundingBox().getEastBoundLongitude(), 0);   // 180.00000000000225 clamped, not normalized to -180
        assertEquals("EPSG:4326", bm.getBoundingBoxes().get(0).getCrs());
        assertEquals(3, bm.getDimensions().size());
        Dimension elev = bm.getDimensions().get(1);
        assertEquals("EPSG:5030", elev.getUnits());
        assertEquals("5.0", elev.getDefaultValue());
        assertTrue(elev.getValue().startsWith("5.0,10.0"));
    }

    @Test
    public void extentWithoutDimensionOnSameLayer() throws Exception {
        // parent declares Dimension, child only Extent
        Capabilities c = read("<WMT_MS_Capabilities version='1.1.1'><Service><Title>T</Title></Service><Capability><Request/><Exception/>"
                + "<Layer><Dimension name='time' units='ISO8601'/><Layer><Name>c</Name><Extent name='time'>2000</Extent></Layer></Layer>"
                + "</Capability></WMT_MS_Capabilities>");
        assertEquals("ISO8601", c.getCapability().getLayer().getDimensions().get(0).getUnits());
        assertNull(c.getCapability().getLayer().getDimensions().get(0).getValue());
        Dimension d = c.getLayerFromName("c").getDimensions().get(0);
        assertNull(d.getUnits());
        assertEquals("2000", d.getValue());
    }

    @Test
    public void scaleHintAndSrsList() throws Exception {
        Capabilities c = read("<WMT_MS_Capabilities version='1.1.1'><Service><Title>T</Title></Service><Capability><Request/><Exception/>"
                + "<Layer><SRS>EPSG:4326 CRS:84</SRS><SRS></SRS><ScaleHint min='4000' max='35000'/></Layer>"
                + "</Capability></WMT_MS_Capabilities>");
        Layer l = c.getCapability().getLayer();
        assertEquals(List.of("EPSG:4326", "CRS:84"), l.getCrs());
        assertEquals(4000, l.getScaleHintMin(), 0);
        assertEquals(35000, l.getScaleHintMax(), 0);
        assertNull(l.getMinScaleDenominator());
        assertNull(c.getCapability().getExtensionsVersion());
    }

    @Test
    public void extentFlagsAndResolution() throws Exception {
        Capabilities c = read("<WMT_MS_Capabilities version='1.1.1'><Service><Title>T</Title></Service><Capability><Request/><Exception/>"
                + "<Layer><BoundingBox SRS='EPSG:4326' minx='0' miny='1' maxx='2' maxy='3' resx='0.5' resy='0.25'/>"
                + "<Extent name='e' multipleValues='1' nearestValue='true' current='0'>1</Extent></Layer></Capability></WMT_MS_Capabilities>");
        Layer l = c.getCapability().getLayer();
        Dimension d = l.getDimensions().get(0);
        assertEquals(Boolean.TRUE, d.getMultipleValues());
        assertEquals(Boolean.TRUE, d.getNearestValue());
        assertEquals(Boolean.FALSE, d.getCurrent());
        assertEquals(0.5, l.getBoundingBoxes().get(0).getResx(), 0);
        assertEquals(0.25, l.getBoundingBoxes().get(0).getResy(), 0);
    }

    @Test
    public void doctypeIgnoredWithoutNetwork() throws Exception {
        Capabilities c = read("<?xml version='1.0'?><!DOCTYPE WMT_MS_Capabilities SYSTEM 'http://unreachable.invalid/WMS_MS_Capabilities.dtd'>"
                + "<WMT_MS_Capabilities version='1.1.1'><Service><Title>T</Title></Service><Capability><Request/><Exception/><Layer/></Capability></WMT_MS_Capabilities>");
        assertEquals("T", c.getService().getTitle());
    }

    /**
     * MapServer declares the INSPIRE namespaces only through {@code #FIXED} attributes of the internal DTD subset
     * (seen on geoservices.brgm.fr): they must be applied, without loading the external DTD.
     */
    @Test
    public void namespaceFromInternalDtdSubset() throws Exception {
        Capabilities c = read("<?xml version='1.0'?><!DOCTYPE WMT_MS_Capabilities SYSTEM 'http://unreachable.invalid/capabilities_1_1_1.dtd' ["
                + "<!ATTLIST inspire_vs:ExtendedCapabilities xmlns:inspire_vs CDATA #FIXED 'http://inspire.ec.europa.eu/schemas/inspire_vs/1.0'>]>"
                + "<WMT_MS_Capabilities version='1.1.1'><Service><Title>T</Title></Service><Capability><Request/><Exception/>"
                + "<VendorSpecificCapabilities><inspire_vs:ExtendedCapabilities/></VendorSpecificCapabilities><Layer/></Capability></WMT_MS_Capabilities>");
        org.w3c.dom.Element vendor = c.getCapability().getExtendedCapabilities().get(0);
        org.w3c.dom.Element inspire = (org.w3c.dom.Element) vendor.getElementsByTagNameNS("*", "ExtendedCapabilities").item(0);
        assertEquals("http://inspire.ec.europa.eu/schemas/inspire_vs/1.0", inspire.getNamespaceURI());
    }

    /** Processing the internal DTD subset must not open external entities nor expand entity bombs. */
    @Test
    public void entitiesAreRestricted() {
        assertThrows(Exception.class, () -> read("<?xml version='1.0'?><!DOCTYPE WMT_MS_Capabilities [<!ENTITY x SYSTEM 'file:///etc/hostname'>]>"
                + "<WMT_MS_Capabilities version='1.1.1'><Service><Title>&x;</Title></Service></WMT_MS_Capabilities>"));
        StringBuilder dtd = new StringBuilder("<!ENTITY a0 'aaaaaaaaaa'>");
        for (int i = 1; i <= 7; i++) {
            dtd.append("<!ENTITY a").append(i).append(" '").append(("&a" + (i - 1) + ";").repeat(10)).append("'>");
        }
        assertThrows(Exception.class, () -> read("<?xml version='1.0'?><!DOCTYPE WMT_MS_Capabilities [" + dtd + "]>"
                + "<WMT_MS_Capabilities version='1.1.1'><Service><Title>&a7;</Title></Service></WMT_MS_Capabilities>"));
    }

    /** {@code units=""} (seen on maps.dwd.de) is kept, so the 1.1.1 {@code Dimension} declaration is not lost. */
    @Test
    public void emptyUnitsKept() throws Exception {
        Capabilities c = read("<WMT_MS_Capabilities version='1.1.1'><Service><Title>T</Title></Service><Capability><Request/><Exception/>"
                + "<Layer><Name>L</Name><Dimension name='ENSEMBLE_PRODUCT' units=''/><Extent name='ENSEMBLE_PRODUCT'>p10,p50</Extent></Layer>"
                + "</Capability></WMT_MS_Capabilities>");
        assertEquals("", c.getLayerFromName("L").getDimensions().get(0).getUnits());
    }
}
