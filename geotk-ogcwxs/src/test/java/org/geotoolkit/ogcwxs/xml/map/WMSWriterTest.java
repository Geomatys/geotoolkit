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
import java.io.ByteArrayOutputStream;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.Capability;
import org.geotoolkit.ogcwxs.dto.map.Keyword;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.geotoolkit.ogcwxs.dto.map.Operation;
import org.geotoolkit.ogcwxs.dto.map.Service;
import org.junit.Test;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.*;

/**
 * Tests {@link WMSWriter} by writing documents and reading them back with {@link WMSReader}.
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class WMSWriterTest {

    private static Capabilities read(String resource) throws Exception {
        try (WMSReader r = new WMSReader(WMSWriterTest.class.getResourceAsStream(resource))) {
            return r.readCapabilities();
        }
    }

    private static String write(Capabilities c, WMSVersion v) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (WMSWriter w = new WMSWriter(out, v)) {
            w.writeCapabilities(c);
        }
        return out.toString(UTF_8);
    }

    private static Capabilities roundTrip(Capabilities c, WMSVersion v) throws Exception {
        try (WMSReader r = new WMSReader(new ByteArrayInputStream(write(c, v).getBytes(UTF_8)))) {
            return r.readCapabilities();
        }
    }

    @Test
    public void roundTrip130() throws Exception {
        Capabilities c = read("wms130.xml");
        assertEquals(c, roundTrip(c, WMSVersion.v130));
    }

    @Test
    public void roundTrip111() throws Exception {
        Capabilities c = read("wms111.xml");
        assertEquals(c, roundTrip(c, WMSVersion.v111));
    }

    @Test
    public void convert111To130() throws Exception {
        Capabilities c = roundTrip(read("wms111.xml"), WMSVersion.v130);
        assertEquals(WMSVersion.v130, c.getVersion());
        assertTrue(c.getCapability().getExtendedCapabilities().isEmpty());
        Layer bm = c.getLayerFromName("BlueMarble");
        assertEquals("EPSG:4326", bm.getCrs().get(0));
        assertEquals("2007-06-20T12:00:00Z", bm.getDimensions().get(0).getDefaultValue());
        assertEquals("ISO8601", bm.getDimensions().get(0).getUnits());
    }

    @Test
    public void scaleHintConversion() throws Exception {
        Layer l = new Layer().name("L").scaleHintMin(0.00028 * Math.sqrt(2) * 1000).scaleHintMax(0.00028 * Math.sqrt(2) * 5000);
        Capabilities c = new Capabilities().service(new Service().title("T")).capability(new Capability().layer(l));
        Layer back = roundTrip(c, WMSVersion.v130).getCapability().getLayer();
        assertEquals(1000, back.getMinScaleDenominator(), 1e-6);
        assertEquals(5000, back.getMaxScaleDenominator(), 1e-6);

        Layer inverse = roundTrip(roundTrip(c, WMSVersion.v130), WMSVersion.v111).getCapability().getLayer();
        assertEquals(l.getScaleHintMin(), inverse.getScaleHintMin(), 1e-9);
        assertEquals(l.getScaleHintMax(), inverse.getScaleHintMax(), 1e-9);
    }

    @Test
    public void scaleHintIsNeverOneSided() throws Exception {
        Layer l = new Layer().name("L").minScaleDenominator(1000.0);
        Capabilities c = new Capabilities().service(new Service().title("T")).capability(new Capability().layer(l));
        String xml = write(c, WMSVersion.v111);
        assertTrue(xml, xml.contains("<ScaleHint min=\"" + (1000.0 * 0.00028 * Math.sqrt(2)) + "\" max=\"" + Double.MAX_VALUE + "\"/>"));
        Layer back = roundTrip(c, WMSVersion.v111).getCapability().getLayer();
        assertEquals(1000.0 * 0.00028 * Math.sqrt(2), back.getScaleHintMin(), 1e-12);
        assertEquals(Double.MAX_VALUE, back.getScaleHintMax(), 0);
    }

    @Test
    public void overflowingScaleDenominatorIsOmitted() throws Exception {
        Layer l = new Layer().name("L").scaleHintMax(Double.MAX_VALUE);
        Capabilities c = new Capabilities().service(new Service().title("T")).capability(new Capability().layer(l));
        String xml = write(c, WMSVersion.v130);
        assertFalse(xml, xml.contains("MaxScaleDenominator"));
        assertNull(roundTrip(c, WMSVersion.v130).getCapability().getLayer().getMaxScaleDenominator());
    }

    @Test
    public void boundingBoxAxisOrderNotConverted() throws Exception {
        // Pins a documented limitation: values are written as stored, even when the version changes.
        Layer l = new Layer().name("L");
        l.getBoundingBoxes().add(new org.geotoolkit.ogcwxs.dto.map.BoundingBox().crs("EPSG:4326").minx(-90.0).miny(-180.0).maxx(90.0).maxy(180.0));
        Capabilities c = new Capabilities().service(new Service().title("T")).capability(new Capability().layer(l));
        assertEquals(-90.0, roundTrip(c, WMSVersion.v111).getCapability().getLayer().getBoundingBoxes().get(0).getMinx(), 0);
    }

    @Test
    public void explicitDenominatorWinsOverScaleHint() throws Exception {
        Layer l = new Layer().name("L").minScaleDenominator(42.0).scaleHintMin(1.0);
        Capabilities c = new Capabilities().service(new Service().title("T")).capability(new Capability().layer(l));
        assertEquals(42.0, roundTrip(c, WMSVersion.v130).getCapability().getLayer().getMinScaleDenominator(), 0);
    }

    @Test
    public void emptyKeywordAndNonCoreOperation() throws Exception {
        Capabilities c = new Capabilities()
                .service(new Service().title("T").keywords(java.util.List.of(new Keyword())))
                .capability(new Capability().operations(java.util.List.of(new Operation().name("DescribeLayer"))));
        String xml = write(c, WMSVersion.v130);
        assertTrue(xml, xml.contains("xmlns:sld="));
        assertTrue(xml, xml.contains("<sld:DescribeLayer/>"));
        assertFalse(xml, xml.contains("ContactInformation"));
        assertEquals(1, roundTrip(c, WMSVersion.v130).getService().getKeywords().size());
        assertFalse(write(c, WMSVersion.v111).contains("sld"));
    }

    @Test
    public void versionIsRequired() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new WMSWriter(new ByteArrayOutputStream(), WMSVersion.auto));
        assertThrows(IllegalArgumentException.class, () -> new WMSWriter(new ByteArrayOutputStream(), null));
    }

    /** GeoServer writes {@code <ScaleHint max="Infinity"/>} (seen on view.eumetsat.int): kept as read in 1.1.1. */
    @Test
    public void infiniteScaleHintKeptIn111() throws Exception {
        Layer l = new Layer().name("L").scaleHintMin(800000.0).scaleHintMax(Double.POSITIVE_INFINITY);
        Capabilities c = new Capabilities().service(new Service().title("T")).capability(new Capability().layer(l));
        assertTrue(write(c, WMSVersion.v111).contains("max=\"Infinity\""));
        assertEquals(Double.POSITIVE_INFINITY, roundTrip(c, WMSVersion.v111).getCapability().getLayer().getScaleHintMax(), 0);
    }

    /** {@code units} is required in both versions: an empty value is written back, not dropped. */
    @Test
    public void emptyUnitsWritten() throws Exception {
        Layer l = new Layer().name("L");
        l.getDimensions().add(new org.geotoolkit.ogcwxs.dto.map.Dimension().name("E").units("").value("a,b"));
        Capabilities c = new Capabilities().service(new Service().title("T")).capability(new Capability().layer(l));
        for (WMSVersion v : new WMSVersion[] {WMSVersion.v111, WMSVersion.v130}) {
            assertTrue(v.getCode(), write(c, v).contains("units=\"\""));
            assertEquals(v.getCode(), "", roundTrip(c, v).getCapability().getLayer().getDimensions().get(0).getUnits());
        }
    }
}
