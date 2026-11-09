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

/**
 * The supported versions of the WMS protocol.
 *
 * <blockquote><q>
 * The version number shall appear in at least two places: in the service metadata and in the parameter
 * list of client requests to a server.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=10">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 */
public enum WMSVersion {

    /** WMS 1.1.1 (OGC 01-068r3). */
    v111("1.1.1"),
    /** WMS 1.3.0 (OGC 06-042). */
    v130("1.3.0"),
    /** Let the client negotiate the version with the server. */
    auto(null);

    private final String code;

    private WMSVersion(String code) {
        this.code = code;
    }

    /**
     * Gets the version number as written in the documents and requests.
     *
     * @return the code, {@code null} for {@link #auto}
     */
    public String getCode() {
        return code;
    }

    /**
     * Finds the version of a code.
     *
     * @param code a version number such as {@code "1.3.0"}
     * @return the version, or {@code null} if unknown
     */
    public static WMSVersion fromCode(String code) {
        for (WMSVersion v : values()) {
            if (v.code != null && v.code.equals(code)) return v;
        }
        return null;
    }
}
