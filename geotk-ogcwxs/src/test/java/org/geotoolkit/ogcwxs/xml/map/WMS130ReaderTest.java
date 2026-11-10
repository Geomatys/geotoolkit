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
import org.opengis.metadata.Identifier;
import org.opengis.metadata.identification.Keywords;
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

    private static final String NS = "http://www.opengis.net/wms";

    @Test
    public void versionOfOtherRoots() throws Exception {
        try (WMSReader r = new WMSReader(new ByteArrayInputStream("<WMT_MS_Capabilities version='1.1.1'/>".getBytes(UTF_8)))) {
            assertEquals(WMSVersion.v111, r.getVersion());
        }
        try (WMSReader r = new WMSReader(new ByteArrayInputStream("<ServiceExceptionReport version='1.1.1'/>".getBytes(UTF_8)))) {
            assertEquals(WMSVersion.v111, r.getVersion());
            assertThrows(org.geotoolkit.ogcwxs.dto.map.WMSServiceException.class, r::readCapabilities);   // report branch, not capabilities
        }
    }

    @Test
    public void notWmsDocument() {
        assertThrows(javax.xml.stream.XMLStreamException.class,
                () -> new WMSReader(new ByteArrayInputStream("<html><body/></html>".getBytes(UTF_8))));
        assertThrows(javax.xml.stream.XMLStreamException.class,
                () -> new WMSReader(new ByteArrayInputStream("not xml at all".getBytes(UTF_8))));
    }

    @Test
    public void rootNamespaceIsChecked() {
        assertThrows(javax.xml.stream.XMLStreamException.class, () -> read("<WMS_Capabilities version='1.3.0'/>"));
        assertThrows(javax.xml.stream.XMLStreamException.class, () -> read("<WMT_MS_Capabilities xmlns='" + NS + "' version='1.1.1'/>"));
    }

    @Test
    public void textSkipsChildMarkup() throws Exception {
        Capabilities c = read("<WMS_Capabilities xmlns='" + NS + "' version='1.3.0'><Service><Abstract>a <b>bold</b> c</Abstract></Service></WMS_Capabilities>");
        String a = c.getService().getAbstract();
        assertTrue(a, a.contains("a") && a.contains("c"));
    }

    @Test
    public void inputClosedWhenNotWms() {
        boolean[] closed = new boolean[1];
        java.io.InputStream in = new ByteArrayInputStream("<html/>".getBytes(UTF_8)) {
            @Override public void close() throws java.io.IOException {
                closed[0] = true;
                super.close();
            }
        };
        assertThrows(javax.xml.stream.XMLStreamException.class, () -> new WMSReader(in));
        assertTrue(closed[0]);
    }

    @Test
    public void badNumber() {
        assertThrows(javax.xml.stream.XMLStreamException.class, () -> read("<WMS_Capabilities xmlns='" + NS + "' version='1.3.0'>"
                + "<Capability><Layer><BoundingBox CRS='CRS:84' minx='abc' miny='2' maxx='3' maxy='4'/></Layer></Capability></WMS_Capabilities>"));
    }

    @Test
    public void extensionIsStandaloneDom() throws Exception {
        Capabilities c = read("<wms:WMS_Capabilities xmlns:wms='" + NS + "' xmlns:sld='http://www.opengis.net/sld' version='1.3.0'>"
                + "<wms:Capability><wms:Request/><wms:Exception/>"
                + "<sld:UserDefinedSymbolization SupportSLD='1'><sld:Inner/></sld:UserDefinedSymbolization></wms:Capability></wms:WMS_Capabilities>");
        org.w3c.dom.Element e = c.getCapability().getExtendedCapabilities().get(0);
        assertEquals("http://www.opengis.net/sld", e.getNamespaceURI());
        assertEquals("UserDefinedSymbolization", e.getLocalName());
        assertEquals("1", e.getAttribute("SupportSLD"));
        assertNotNull(e.getOwnerDocument());
        assertEquals("http://www.opengis.net/sld", e.lookupNamespaceURI("sld"));
        org.w3c.dom.Element inner = (org.w3c.dom.Element) e.getFirstChild();
        assertEquals("http://www.opengis.net/sld", inner.getNamespaceURI());
        // Self-contained: the prefix is declared on the captured element, none is inherited from the document root.
        assertEquals("http://www.opengis.net/sld", e.getAttributeNS("http://www.w3.org/2000/xmlns/", "sld"));
    }

    @Test
    public void descendantPrefixDeclaredAboveRoot() throws Exception {
        Capabilities c = read("<WMS_Capabilities xmlns='" + NS + "' xmlns:x='urn:x' version='1.3.0'>"
                + "<Capability><Request/><Exception/><Ext><x:Child x:a='1'/></Ext></Capability></WMS_Capabilities>");
        org.w3c.dom.Element ext = c.getCapability().getExtendedCapabilities().get(0);
        org.w3c.dom.Element child = (org.w3c.dom.Element) ext.getFirstChild();
        assertEquals("urn:x", child.getNamespaceURI());
        assertEquals("urn:x", child.getAttributeNS("http://www.w3.org/2000/xmlns/", "x"));
        assertEquals("1", child.getAttributeNS("urn:x", "a"));
    }

    /** Keywords are grouped by vocabulary, groups in order of first appearance, keywords in document order. */
    @Test
    public void keywordsGroupedByVocabulary() throws Exception {
        Capabilities c = read("<WMS_Capabilities xmlns='" + NS + "' version='1.3.0'><Service><Title>T</Title><KeywordList>"
                + "<Keyword vocabulary='A'>a1</Keyword><Keyword>n1</Keyword><Keyword vocabulary='B'>b1</Keyword>"
                + "<Keyword vocabulary='A'>a2</Keyword><Keyword/></KeywordList></Service></WMS_Capabilities>");
        List<Keywords> groups = c.getService().getKeywords();
        assertEquals(3, groups.size());
        assertEquals("A", groups.get(0).getThesaurusName().getTitle().toString());
        assertEquals(List.of("a1", "a2"), strings(groups.get(0)));
        assertNull(groups.get(1).getThesaurusName());
        assertEquals(List.of("n1", ""), strings(groups.get(1)));
        assertEquals("B", groups.get(2).getThesaurusName().getTitle().toString());
        assertEquals(List.of("b1"), strings(groups.get(2)));
    }

    static List<String> strings(Keywords k) {
        return k.getKeywords().stream().map(Object::toString).toList();
    }

    @Test
    public void identifierCodeSpaceAndCode() throws Exception {
        Capabilities c = read("<WMS_Capabilities xmlns='" + NS + "' version='1.3.0'><Capability><Request/><Exception/>"
                + "<Layer><Name>L</Name><Identifier authority='gcmd'>id_value</Identifier></Layer></Capability></WMS_Capabilities>");
        Identifier id = c.getCapability().getLayer().getIdentifiers().get(0);
        assertEquals("gcmd", id.getCodeSpace());
        assertEquals("id_value", id.getCode());
    }
}
