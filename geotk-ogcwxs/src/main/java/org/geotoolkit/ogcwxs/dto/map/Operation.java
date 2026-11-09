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
 * An operation of the {@code <Request>} element, such as {@code GetMap}.
 *
 * <blockquote><q>
 * The &lt;Capability&gt; element of the service metadata names the actual operations that are
 * supported by the server, the output formats offered for those operations, and the URL prefix for
 * each operation.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #name(String)
 * @see #formats(List)
 * @see #getHref(String)
 * @see #postHref(String)
 */
public final class Operation {

    private String name;
    private List<String> formats = new ArrayList<>();
    // ponytail: first DCPType only, add a list if a server ever declares several
    private String getHref;
    private String postHref;

    public Operation() {
    }

    /**
     * Gets {@link #name(String) name}.
     *
     * @return the value of {@code name}
     * @see #name(String)
     */
    public String getName() {
        return name;
    }

    /**
     * Sets {@link #name(String) name}.
     *
     * @param name the value to set
     * @see #name(String)
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * The local name of the operation element, e.g. {@code GetMap}.
     *
     * <blockquote><q>
     * The &lt;Capability&gt; element of the service metadata names the actual operations that are
     * supported by the server, the output formats offered for those operations, and the URL prefix for
     * each operation.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param name the value to set
     * @return this instance
     * @see #getName()
     * @see #setName(String)
     */
    public Operation name(String name) {
        setName(name);
        return this;
    }

    /**
     * Gets the live list of {@link #formats(List) formats}, never {@code null}.
     *
     * @return the value of {@code formats}
     * @see #formats(List)
     */
    public List<String> getFormats() {
        return formats;
    }

    /**
     * Replaces {@link #formats(List) formats}; {@code null} is stored as an empty list.
     *
     * @param formats the value to set
     * @see #formats(List)
     */
    public void setFormats(List<String> formats) {
        this.formats = formats == null ? new ArrayList<>() : formats;
    }

    /**
     * Output formats offered, {@code <Format>} elements.
     *
     * <blockquote><q>
     * The &lt;Capability&gt; element of the service metadata names the actual operations that are
     * supported by the server, the output formats offered for those operations, and the URL prefix for
     * each operation.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param formats the value to set
     * @return this instance
     * @see #getFormats()
     * @see #setFormats(List)
     */
    public Operation formats(List<String> formats) {
        setFormats(formats);
        return this;
    }

    /**
     * Gets {@link #getHref(String) getHref}.
     *
     * @return the value of {@code getHref}
     * @see #getHref(String)
     */
    public String getGetHref() {
        return getHref;
    }

    /**
     * Sets {@link #getHref(String) getHref}.
     *
     * @param getHref the value to set
     * @see #getHref(String)
     */
    public void setGetHref(String getHref) {
        this.getHref = getHref;
    }

    /**
     * The HTTP GET URL prefix of the operation.
     *
     * <blockquote><q>
     * Online Resource of each operation supported by a server is an HTTP Uniform Resource Locator (URL).
     * The URL may be different for each operation, or the same, at the discretion of the service provider.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=11">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param getHref the value to set
     * @return this instance
     * @see #getGetHref()
     * @see #setGetHref(String)
     */
    public Operation getHref(String getHref) {
        setGetHref(getHref);
        return this;
    }

    /**
     * Gets {@link #postHref(String) postHref}.
     *
     * @return the value of {@code postHref}
     * @see #postHref(String)
     */
    public String getPostHref() {
        return postHref;
    }

    /**
     * Sets {@link #postHref(String) postHref}.
     *
     * @param postHref the value to set
     * @see #postHref(String)
     */
    public void setPostHref(String postHref) {
        this.postHref = postHref;
    }

    /**
     * The HTTP POST URL prefix of the operation, {@code null} if none.
     *
     * <blockquote><q>
     * Online Resource of each operation supported by a server is an HTTP Uniform Resource Locator (URL).
     * The URL may be different for each operation, or the same, at the discretion of the service provider.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=11">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param postHref the value to set
     * @return this instance
     * @see #getPostHref()
     * @see #setPostHref(String)
     */
    public Operation postHref(String postHref) {
        setPostHref(postHref);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Operation other = (Operation) obj;
        return Objects.equals(name, other.name)
                && Objects.equals(formats, other.formats)
                && Objects.equals(getHref, other.getHref)
                && Objects.equals(postHref, other.postHref);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, formats, getHref, postHref);
    }

    @Override
    public String toString() {
        return "Operation[name=" + name + ", formats=" + formats + ", getHref=" + getHref + ", postHref=" + postHref + "]";
    }
}
