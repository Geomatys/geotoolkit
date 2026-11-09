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
 * An {@code <Identifier>} of a layer.
 *
 * <blockquote><q>
 * A server may use zero or more &lt;Identifier&gt; elements to list ID numbers or labels defined by a
 * particular Authority.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #authority(String)
 * @see #value(String)
 */
public final class Identifier {

    private String authority;
    private String value;

    public Identifier() {
    }

    /**
     * Gets {@link #authority(String) authority}.
     *
     * @return the value of {@code authority}
     * @see #authority(String)
     */
    public String getAuthority() {
        return authority;
    }

    /**
     * Sets {@link #authority(String) authority}.
     *
     * @param authority the value to set
     * @see #authority(String)
     */
    public void setAuthority(String authority) {
        this.authority = authority;
    }

    /**
     * The name of the {@link AuthorityURL} defining the identifier.
     *
     * <blockquote><q>
     * The authority attribute of the Identifier element corresponds to the name attribute of a separate
     * &lt;AuthorityURL&gt; element.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param authority the value to set
     * @return this instance
     * @see #getAuthority()
     * @see #setAuthority(String)
     */
    public Identifier authority(String authority) {
        setAuthority(authority);
        return this;
    }

    /**
     * Gets {@link #value(String) value}.
     *
     * @return the value of {@code value}
     * @see #value(String)
     */
    public String getValue() {
        return value;
    }

    /**
     * Sets {@link #value(String) value}.
     *
     * @param value the value to set
     * @see #value(String)
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * The identifier text.
     *
     * <blockquote><q>
     * The text content of the Identifier element is the ID value.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param value the value to set
     * @return this instance
     * @see #getValue()
     * @see #setValue(String)
     */
    public Identifier value(String value) {
        setValue(value);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Identifier other = (Identifier) obj;
        return Objects.equals(authority, other.authority)
                && Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(authority, value);
    }

    @Override
    public String toString() {
        return "Identifier[authority=" + authority + ", value=" + value + "]";
    }
}
