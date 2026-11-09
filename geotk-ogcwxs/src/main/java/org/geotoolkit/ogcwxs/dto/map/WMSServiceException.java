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

/**
 * Thrown when a WMS answers with a {@link ServiceExceptionReport}.
 *
 * <blockquote><q>
 * Upon receiving a request that is invalid according to this International Standard, the server shall
 * issue a service exception report.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=20">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 */
public class WMSServiceException extends Exception {

    private static final long serialVersionUID = 1L;

    private final transient ServiceExceptionReport report;

    /**
     * Creates an exception from a report.
     *
     * @param report the report sent by the server
     */
    public WMSServiceException(ServiceExceptionReport report) {
        super(message(report));
        this.report = report;
    }

    private static String message(ServiceExceptionReport report) {
        if (report == null || report.getExceptions().isEmpty()) return null;
        final ServiceExceptionItem first = report.getExceptions().get(0);
        return first.getCode() + ": " + first.getMessage();
    }

    /**
     * Gets the report sent by the server.
     *
     * @return the report
     */
    public ServiceExceptionReport getReport() {
        return report;
    }

    /**
     * Gets the code of the first exception of the report.
     *
     * @return the code, or {@code null} if the report has no exception
     */
    public String getCode() {
        if (report == null || report.getExceptions().isEmpty()) return null;
        return report.getExceptions().get(0).getCode();
    }
}
