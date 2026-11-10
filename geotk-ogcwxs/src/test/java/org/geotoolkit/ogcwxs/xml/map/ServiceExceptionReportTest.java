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
import static java.nio.charset.StandardCharsets.UTF_8;
import org.geotoolkit.ogcwxs.dto.map.ServiceExceptionItem;
import org.geotoolkit.ogcwxs.dto.map.ServiceExceptionReport;
import org.geotoolkit.ogcwxs.dto.map.WMSServiceException;
import static org.junit.Assert.*;
import org.junit.Test;

/**
 * Tests the reading and writing of service exception reports.
 *
 * @author Quentin Bialota (Geomatys)
 */
public class ServiceExceptionReportTest {

    public static final String SE130 = "<ServiceExceptionReport xmlns='http://www.opengis.net/ogc' version='1.3.0'>"
            + "<ServiceException code='CurrentUpdateSequence' locator='UPDATESEQUENCE'> same </ServiceException></ServiceExceptionReport>";

    private static final String SE111 = "<ServiceExceptionReport version='1.1.1'>"
            + "<ServiceException code='LayerNotDefined'>x</ServiceException></ServiceExceptionReport>";

    private static WMSReader reader(String xml) throws Exception {
        return new WMSReader(new ByteArrayInputStream(xml.getBytes(UTF_8)));
    }

    private static ServiceExceptionReport report(String version, String locator) {
        ServiceExceptionReport r = new ServiceExceptionReport().version(version);
        r.getExceptions().add(new ServiceExceptionItem().code("LayerNotDefined").locator(locator).message("x"));
        r.getExceptions().add(new ServiceExceptionItem().code("InvalidFormat").message("y"));
        return r;
    }

    private static byte[] write(ServiceExceptionReport r, WMSVersion v) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (WMSWriter w = new WMSWriter(out, v)) {
            w.writeExceptionReport(r);
        }
        return out.toByteArray();
    }

    @Test
    public void capabilitiesThrowsOnReport() throws Exception {
        WMSServiceException e = assertThrows(WMSServiceException.class, () -> reader(SE130).readCapabilities());
        assertEquals("CurrentUpdateSequence", e.getCode());
        assertEquals("same", e.getReport().getExceptions().get(0).getMessage());
    }

    @Test
    public void readsReports() throws Exception {
        ServiceExceptionReport r = reader(SE130).readExceptionReport();
        assertEquals("1.3.0", r.getVersion());
        assertEquals("UPDATESEQUENCE", r.getExceptions().get(0).getLocator());
        r = reader(SE111).readExceptionReport();
        assertEquals("1.1.1", r.getVersion());
        assertNull(r.getExceptions().get(0).getLocator());
    }

    @Test
    public void roundTrip111() throws Exception {
        ServiceExceptionReport r = report("1.1.1", "LAYERS");
        byte[] xml = write(r, WMSVersion.v111);
        assertFalse(new String(xml, UTF_8).contains("opengis.net/ogc"));
        assertEquals(r, new WMSReader(new ByteArrayInputStream(xml)).readExceptionReport());
    }

    @Test
    public void roundTrip130() throws Exception {
        ServiceExceptionReport r = report("1.3.0", "LAYERS");
        byte[] xml = write(r, WMSVersion.v130);
        assertTrue(new String(xml, UTF_8).contains("xmlns=\"http://www.opengis.net/ogc\""));
        assertEquals(r, new WMSReader(new ByteArrayInputStream(xml)).readExceptionReport());
    }

    @Test
    public void unknownVersionAcceptsAnyNamespace() throws Exception {
        ServiceExceptionReport r = reader(SE130.replace("1.3.0", "9.9")).readExceptionReport();
        assertEquals(1, r.getExceptions().size());
    }

    @Test
    public void exceptionNamespaceIsLenient() throws Exception {
        for (String xml : new String[] {
                "<ServiceExceptionReport version='1.3.0'><ServiceException code='C'>m</ServiceException></ServiceExceptionReport>",
                "<ServiceExceptionReport xmlns='http://www.opengis.net/ogc' version='1.1.1'><ServiceException code='C'>m</ServiceException></ServiceExceptionReport>"}) {
            WMSServiceException e = assertThrows(WMSServiceException.class, () -> reader(xml).readCapabilities());
            assertEquals("C", e.getCode());
            assertEquals("m", e.getReport().getExceptions().get(0).getMessage());
        }
    }
}
