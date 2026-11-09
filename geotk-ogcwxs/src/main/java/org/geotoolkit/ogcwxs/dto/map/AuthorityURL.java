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

import java.util.Objects;

/**
 * An {@code <AuthorityURL>} of a layer.
 *
 * <blockquote><q>
 * AuthorityURL is inherited by subsidiary layers.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #name(String)
 * @see #onlineResource(String)
 */
public final class AuthorityURL {

    private String name;
    private String onlineResource;

    public AuthorityURL() {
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
     * The authority name.
     *
     * <blockquote><q>
     * The authority attribute of the Identifier element corresponds to the name attribute of a separate
     * &lt;AuthorityURL&gt; element.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param name the value to set
     * @return this instance
     * @see #getName()
     * @see #setName(String)
     */
    public AuthorityURL name(String name) {
        setName(name);
        return this;
    }

    /**
     * Gets {@link #onlineResource(String) onlineResource}.
     *
     * @return the value of {@code onlineResource}
     * @see #onlineResource(String)
     */
    public String getOnlineResource() {
        return onlineResource;
    }

    /**
     * Sets {@link #onlineResource(String) onlineResource}.
     *
     * @param onlineResource the value to set
     * @see #onlineResource(String)
     */
    public void setOnlineResource(String onlineResource) {
        this.onlineResource = onlineResource;
    }

    /**
     * URL of a document defining the meaning of the identifiers.
     *
     * <blockquote><q>
     * AuthorityURL encloses an &lt;OnlineResource&gt; element which states the URL of a document defining
     * the meaning of the Identifier values.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param onlineResource the value to set
     * @return this instance
     * @see #getOnlineResource()
     * @see #setOnlineResource(String)
     */
    public AuthorityURL onlineResource(String onlineResource) {
        setOnlineResource(onlineResource);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final AuthorityURL other = (AuthorityURL) obj;
        return Objects.equals(name, other.name)
                && Objects.equals(onlineResource, other.onlineResource);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, onlineResource);
    }

    @Override
    public String toString() {
        return "AuthorityURL[name=" + name + ", onlineResource=" + onlineResource + "]";
    }
}
