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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A {@code <ServiceExceptionReport>}.
 *
 * <blockquote><q>
 * Individual error messages appear as &lt;ServiceException&gt; elements within the
 * &lt;ServiceExceptionReport&gt; element.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=70">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #version(String)
 * @see #exceptions(List)
 */
public final class ServiceExceptionReport {

    private String version;
    private List<ServiceExceptionItem> exceptions = new ArrayList<>();

    public ServiceExceptionReport() {
    }

    /**
     * Gets {@link #version(String) version}.
     *
     * @return the value of {@code version}
     * @see #version(String)
     */
    public String getVersion() {
        return version;
    }

    /**
     * Sets {@link #version(String) version}.
     *
     * @param version the value to set
     * @see #version(String)
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * The version of the report.
     *
     * <blockquote><q>
     * &lt;xsd:attribute name="version" type="xsd:string" fixed="1.3.0"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=71">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param version the value to set
     * @return this instance
     * @see #getVersion()
     * @see #setVersion(String)
     */
    public ServiceExceptionReport version(String version) {
        setVersion(version);
        return this;
    }

    /**
     * Gets the live list of {@link #exceptions(List) exceptions}, never {@code null}.
     *
     * @return the value of {@code exceptions}
     * @see #exceptions(List)
     */
    public List<ServiceExceptionItem> getExceptions() {
        return exceptions;
    }

    /**
     * Replaces {@link #exceptions(List) exceptions}; {@code null} is stored as an empty list.
     *
     * @param exceptions the value to set
     * @see #exceptions(List)
     */
    public void setExceptions(List<ServiceExceptionItem> exceptions) {
        this.exceptions = exceptions == null ? new ArrayList<>() : exceptions;
    }

    /**
     * Individual error messages.
     *
     * <blockquote><q>
     * Individual error messages appear as &lt;ServiceException&gt; elements within the
     * &lt;ServiceExceptionReport&gt; element.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=70">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param exceptions the value to set
     * @return this instance
     * @see #getExceptions()
     * @see #setExceptions(List)
     */
    public ServiceExceptionReport exceptions(List<ServiceExceptionItem> exceptions) {
        setExceptions(exceptions);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final ServiceExceptionReport other = (ServiceExceptionReport) obj;
        return Objects.equals(version, other.version)
                && Objects.equals(exceptions, other.exceptions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(version, exceptions);
    }

    @Override
    public String toString() {
        return "ServiceExceptionReport[version=" + version + ", exceptions=" + exceptions + "]";
    }
}
