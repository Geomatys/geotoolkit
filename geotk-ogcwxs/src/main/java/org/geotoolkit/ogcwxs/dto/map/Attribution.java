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
 * The {@code <Attribution>} of a layer.
 *
 * <blockquote><q>
 * The optional &lt;Attribution&gt; element provides a way to identify the source of the geographic
 * information used in a Layer or collection of Layers.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #title(String)
 * @see #onlineResource(String)
 * @see #logoURL(ResourceURL)
 */
public final class Attribution {

    private String title;
    private String onlineResource;
    private ResourceURL logoURL;

    public Attribution() {
    }

    /**
     * Gets {@link #title(String) title}.
     *
     * @return the value of {@code title}
     * @see #title(String)
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets {@link #title(String) title}.
     *
     * @param title the value to set
     * @see #title(String)
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Name of the data provider.
     *
     * <blockquote><q>
     * &lt;Title&gt; is a human-readable string naming the data provider;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param title the value to set
     * @return this instance
     * @see #getTitle()
     * @see #setTitle(String)
     */
    public Attribution title(String title) {
        setTitle(title);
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
     * URL of the data provider.
     *
     * <blockquote><q>
     * &lt;OnlineResource&gt; states the data provider’s URL;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param onlineResource the value to set
     * @return this instance
     * @see #getOnlineResource()
     * @see #setOnlineResource(String)
     */
    public Attribution onlineResource(String onlineResource) {
        setOnlineResource(onlineResource);
        return this;
    }

    /**
     * Gets {@link #logoURL(ResourceURL) logoURL}.
     *
     * @return the value of {@code logoURL}
     * @see #logoURL(ResourceURL)
     */
    public ResourceURL getLogoURL() {
        return logoURL;
    }

    /**
     * Sets {@link #logoURL(ResourceURL) logoURL}.
     *
     * @param logoURL the value to set
     * @see #logoURL(ResourceURL)
     */
    public void setLogoURL(ResourceURL logoURL) {
        this.logoURL = logoURL;
    }

    /**
     * Logo image of the data provider.
     *
     * <blockquote><q>
     * &lt;LogoURL&gt; is the URL of a logo image.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param logoURL the value to set
     * @return this instance
     * @see #getLogoURL()
     * @see #setLogoURL(ResourceURL)
     */
    public Attribution logoURL(ResourceURL logoURL) {
        setLogoURL(logoURL);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Attribution other = (Attribution) obj;
        return Objects.equals(title, other.title)
                && Objects.equals(onlineResource, other.onlineResource)
                && Objects.equals(logoURL, other.logoURL);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, onlineResource, logoURL);
    }

    @Override
    public String toString() {
        return "Attribution[title=" + title + ", onlineResource=" + onlineResource + ", logoURL=" + logoURL + "]";
    }
}
