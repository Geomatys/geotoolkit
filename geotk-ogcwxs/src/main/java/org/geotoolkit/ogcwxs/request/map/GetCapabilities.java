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
package org.geotoolkit.ogcwxs.request.map;

import org.geotoolkit.ogcwxs.request.RequestParameters;
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;

/**
 * To retrieve the service metadata document describing the WMS instance.
 *
 * @author Johann Sorel (Geomatys)
 */
public final class GetCapabilities extends RequestParameters {

    private WMSVersion version;
    private String updateSequence;

    /**
     * Returns the value described in {@link #version(WMSVersion)}.
     *
     * @return the version
     * @see #version(WMSVersion)
     */
    public WMSVersion getVersion() {
        return version;
    }

    /**
     * Sets the value described in {@link #version(WMSVersion)}.
     *
     * @param version the version to set
     * @see #version(WMSVersion)
     */
    public void setVersion(WMSVersion version) {
        this.version = version;
    }

    /**
     * The WMS version to request. Defaults to {@link WMSVersion#v130} if left {@code null}.
     * <blockquote><q>The optional VERSION parameter, and its use in version negotiation, is defined in 6.2.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=22">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param version the value to set
     * @return this, for chaining
     */
    public GetCapabilities version(WMSVersion version) {
        setVersion(version);
        return this;
    }

    /**
     * Returns the value described in {@link #updateSequence(String)}.
     *
     * @return the updateSequence
     * @see #updateSequence(String)
     */
    public String getUpdateSequence() {
        return updateSequence;
    }

    /**
     * Sets the value described in {@link #updateSequence(String)}.
     *
     * @param updateSequence the updateSequence to set
     * @see #updateSequence(String)
     */
    public void setUpdateSequence(String updateSequence) {
        this.updateSequence = updateSequence;
    }

    /**
     * Identifier the server can use to know if a cached capabilities document is still valid. (optional)
     * <blockquote><q>The optional UPDATESEQUENCE parameter is for maintaining cache consistency. Its value can be either an integer, or a string that represents a timestamp in ISO 8601:2004 format (see Annex D), or any other string.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=22">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>Equal to the server value: the server responds with an exception, code=CurrentUpdateSequence.</li>
     *   <li>Lower than the server value: the server responds with the most recent service metadata.</li>
     *   <li>Higher than the server value: the server responds with an exception, code=InvalidUpdateSequence.</li>
     * </ul>
     *
     * @param updateSequence the value to set
     * @return this, for chaining
     */
    public GetCapabilities updateSequence(String updateSequence) {
        setUpdateSequence(updateSequence);
        return this;
    }

}
