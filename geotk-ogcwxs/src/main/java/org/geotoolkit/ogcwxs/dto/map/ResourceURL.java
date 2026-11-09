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
 * A URL with its format, shared by {@code LogoURL}, {@code LegendURL}, {@code MetadataURL}, {@code DataURL}, {@code FeatureListURL}, {@code StyleSheetURL} and {@code StyleURL}.
 *
 * <blockquote><q>
 * A &lt;Format&gt; element in LogoURL indicates the MIME type of the logo image, and the attributes
 * width and height state the size of the image in pixels.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #type(String)
 * @see #format(String)
 * @see #onlineResource(String)
 * @see #width(Integer)
 * @see #height(Integer)
 */
public final class ResourceURL {

    private String type;
    private String format;
    private String onlineResource;
    private Integer width;
    private Integer height;

    public ResourceURL() {
    }

    /**
     * Gets {@link #type(String) type}.
     *
     * @return the value of {@code type}
     * @see #type(String)
     */
    public String getType() {
        return type;
    }

    /**
     * Sets {@link #type(String) type}.
     *
     * @param type the value to set
     * @see #type(String)
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * The standard the resource complies with, {@code MetadataURL} only.
     *
     * <blockquote><q>
     * The “type” attribute indicates the standard to which the metadata complies.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param type the value to set
     * @return this instance
     * @see #getType()
     * @see #setType(String)
     */
    public ResourceURL type(String type) {
        setType(type);
        return this;
    }

    /**
     * Gets {@link #format(String) format}.
     *
     * @return the value of {@code format}
     * @see #format(String)
     */
    public String getFormat() {
        return format;
    }

    /**
     * Sets {@link #format(String) format}.
     *
     * @param format the value to set
     * @see #format(String)
     */
    public void setFormat(String format) {
        this.format = format;
    }

    /**
     * The MIME type of the resource.
     *
     * <blockquote><q>
     * The enclosed &lt;Format&gt; element indicates the file format MIME type of the metadata record.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param format the value to set
     * @return this instance
     * @see #getFormat()
     * @see #setFormat(String)
     */
    public ResourceURL format(String format) {
        setFormat(format);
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
     * The {@code xlink:href} of the resource.
     *
     * <blockquote><q>
     * A server should use one or more &lt;MetadataURL&gt; elements to offer detailed, standardized
     * metadata about the data corresponding to a particular layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param onlineResource the value to set
     * @return this instance
     * @see #getOnlineResource()
     * @see #setOnlineResource(String)
     */
    public ResourceURL onlineResource(String onlineResource) {
        setOnlineResource(onlineResource);
        return this;
    }

    /**
     * Gets {@link #width(Integer) width}.
     *
     * @return the value of {@code width}
     * @see #width(Integer)
     */
    public Integer getWidth() {
        return width;
    }

    /**
     * Sets {@link #width(Integer) width}.
     *
     * @param width the value to set
     * @see #width(Integer)
     */
    public void setWidth(Integer width) {
        this.width = width;
    }

    /**
     * Width in pixels, {@code null} if unknown.
     *
     * <blockquote><q>
     * A &lt;Format&gt; element in LegendURL indicates the MIME type of the legend image, and the optional
     * attributes width and height state the size of the image in pixels.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param width the value to set
     * @return this instance
     * @see #getWidth()
     * @see #setWidth(Integer)
     */
    public ResourceURL width(Integer width) {
        setWidth(width);
        return this;
    }

    /**
     * Gets {@link #height(Integer) height}.
     *
     * @return the value of {@code height}
     * @see #height(Integer)
     */
    public Integer getHeight() {
        return height;
    }

    /**
     * Sets {@link #height(Integer) height}.
     *
     * @param height the value to set
     * @see #height(Integer)
     */
    public void setHeight(Integer height) {
        this.height = height;
    }

    /**
     * Height in pixels, {@code null} if unknown.
     *
     * <blockquote><q>
     * A &lt;Format&gt; element in LegendURL indicates the MIME type of the legend image, and the optional
     * attributes width and height state the size of the image in pixels.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param height the value to set
     * @return this instance
     * @see #getHeight()
     * @see #setHeight(Integer)
     */
    public ResourceURL height(Integer height) {
        setHeight(height);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final ResourceURL other = (ResourceURL) obj;
        return Objects.equals(type, other.type)
                && Objects.equals(format, other.format)
                && Objects.equals(onlineResource, other.onlineResource)
                && Objects.equals(width, other.width)
                && Objects.equals(height, other.height);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, format, onlineResource, width, height);
    }

    @Override
    public String toString() {
        return "ResourceURL[type=" + type + ", format=" + format + ", onlineResource=" + onlineResource + ", width=" + width + ", height=" + height + "]";
    }
}
