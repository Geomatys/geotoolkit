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

import java.util.List;
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the helpers of the single-version WMS model.
 *
 * @author Quentin Bialota (Geomatys)
 */
public class CapabilitiesTest {

    @Test
    public void layerLookup() {
        Layer child = new Layer().name("BlueMarble");
        Layer root = new Layer().title("root");
        root.getLayers().add(child);
        Capabilities caps = new Capabilities().capability(new Capability().layer(root));
        assertSame(child, caps.getLayerFromName("BlueMarble"));
        assertEquals(List.of(root, child), caps.getLayerStackFromName("BlueMarble"));
        assertEquals(List.of(root, child), caps.getLayers());
        assertNull(caps.getLayerFromName("missing"));
        assertTrue(caps.getLayerStackFromName("missing").isEmpty());
    }

    @Test
    public void nullAndEmpty() {
        Layer child = new Layer().name("BlueMarble");
        Layer root = new Layer().title("unnamed root");
        root.getLayers().add(child);
        Capabilities caps = new Capabilities().capability(new Capability().layer(root));
        assertNull(caps.getLayerFromName(null));
        assertTrue(caps.getLayerStackFromName(null).isEmpty());
        Capabilities none = new Capabilities();
        assertTrue(none.getLayers().isEmpty());
        assertNull(none.getLayerFromName("x"));
        assertTrue(none.getLayerStackFromName("x").isEmpty());
    }

    @Test
    public void serviceExceptionCode() {
        ServiceExceptionReport r = new ServiceExceptionReport();
        r.getExceptions().add(new ServiceExceptionItem().code("CurrentUpdateSequence").message("same"));
        WMSServiceException e = new WMSServiceException(r);
        assertEquals("CurrentUpdateSequence", e.getCode());
        assertEquals("CurrentUpdateSequence: same", e.getMessage());
    }

    @Test
    public void listsNeverNull() {
        assertNotNull(new Layer().getCrs());
        assertNotNull(new Capability().getExtendedCapabilities());
    }

    @Test
    public void versionCodes() {
        assertEquals(WMSVersion.v111, WMSVersion.fromCode("1.1.1"));
        assertEquals(WMSVersion.v130, WMSVersion.fromCode("1.3.0"));
        assertNull(WMSVersion.fromCode("1.0.0"));
    }
}
