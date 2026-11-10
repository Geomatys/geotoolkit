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
package org.geotoolkit.ogcwxs.client.map;

import java.io.ByteArrayInputStream;
import java.net.URI;
import static java.nio.charset.StandardCharsets.UTF_8;
import org.geotoolkit.client.service.ServiceConfiguration;
import org.geotoolkit.client.service.UncheckedServiceException;
import org.geotoolkit.ogcwxs.dto.map.WMSServiceException;
import org.geotoolkit.ogcwxs.request.map.GetCapabilities;
import org.geotoolkit.ogcwxs.xml.map.ServiceExceptionReportTest;
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link WMSApi} capabilities handling, without network access.
 */
public class WMSApiTest {

    @Test
    public void parsesCapabilities() {
        assertEquals("MOCK Server", WMSApi.parseCapabilities(
                getClass().getResourceAsStream("/org/geotoolkit/ogcwxs/xml/map/wms130.xml")).getService().getTitle());
    }

    @Test
    public void exceptionReportSurfacesAsCause() {
        final UncheckedServiceException e = assertThrows(UncheckedServiceException.class,
                () -> WMSApi.parseCapabilities(new ByteArrayInputStream(ServiceExceptionReportTest.SE130.getBytes(UTF_8))));
        assertEquals("CurrentUpdateSequence", ((WMSServiceException) e.getCause()).getCode());
    }

    @Test
    public void noWmtVer() {
        final WMSApi api = new WMSApi(ServiceConfiguration.builder().updateBaseUri("http://h/wms").build());
        final URI uri = api.getCapabilities(new GetCapabilities().version(WMSVersion.v111)).builder().build().uri();
        assertTrue(uri.getQuery().contains("VERSION=1.1.1"), uri.toString());
        assertFalse(uri.getQuery().contains("WMTVER"), uri.toString());
    }
}
