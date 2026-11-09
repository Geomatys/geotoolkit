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
 * A {@code <Style>} of a layer.
 *
 * <blockquote><q>
 * Zero or more Styles may be advertised for a Layer or collection of layers using &lt;Style&gt;
 * elements, each of which shall have &lt;Name&gt; and &lt;Title&gt; elements.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #name(String)
 * @see #title(String)
 * @see #abstract_(String)
 * @see #legendURLs(List)
 * @see #styleSheetURL(ResourceURL)
 * @see #styleURL(ResourceURL)
 */
public final class Style {

    private String name;
    private String title;
    private String abstractText;
    private List<ResourceURL> legendURLs = new ArrayList<>();
    private ResourceURL styleSheetURL;
    private ResourceURL styleURL;

    public Style() {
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
     * The name used in the {@code STYLES} parameter.
     *
     * <blockquote><q>
     * The style's Name is used in the Map request STYLES parameter.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param name the value to set
     * @return this instance
     * @see #getName()
     * @see #setName(String)
     */
    public Style name(String name) {
        setName(name);
        return this;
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
     * A human-readable title.
     *
     * <blockquote><q>
     * The Title is a human-readable string.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param title the value to set
     * @return this instance
     * @see #getTitle()
     * @see #setTitle(String)
     */
    public Style title(String title) {
        setTitle(title);
        return this;
    }

    /**
     * Gets {@link #abstract_(String) abstractText}.
     *
     * @return the value of {@code abstractText}
     * @see #abstract_(String)
     */
    public String getAbstract() {
        return abstractText;
    }

    /**
     * Sets {@link #abstract_(String) abstractText}.
     *
     * @param abstractText the value to set
     * @see #abstract_(String)
     */
    public void setAbstract(String abstractText) {
        this.abstractText = abstractText;
    }

    /**
     * A narrative description of the style.
     *
     * <blockquote><q>
     * A &lt;Style&gt; may contain several other elements. &lt;Abstract&gt; provides a narrative
     * description while &lt;LegendURL&gt; contains the location of an image of a map legend appropriate to
     * the enclosing style.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param abstractText the value to set
     * @return this instance
     * @see #getAbstract()
     * @see #setAbstract(String)
     */
    public Style abstract_(String abstractText) {
        setAbstract(abstractText);
        return this;
    }

    /**
     * Gets the live list of {@link #legendURLs(List) legendURLs}, never {@code null}.
     *
     * @return the value of {@code legendURLs}
     * @see #legendURLs(List)
     */
    public List<ResourceURL> getLegendURLs() {
        return legendURLs;
    }

    /**
     * Replaces {@link #legendURLs(List) legendURLs}; {@code null} is stored as an empty list.
     *
     * @param legendURLs the value to set
     * @see #legendURLs(List)
     */
    public void setLegendURLs(List<ResourceURL> legendURLs) {
        this.legendURLs = legendURLs == null ? new ArrayList<>() : legendURLs;
    }

    /**
     * Legend images.
     *
     * <blockquote><q>
     * A &lt;Format&gt; element in LegendURL indicates the MIME type of the legend image, and the optional
     * attributes width and height state the size of the image in pixels.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param legendURLs the value to set
     * @return this instance
     * @see #getLegendURLs()
     * @see #setLegendURLs(List)
     */
    public Style legendURLs(List<ResourceURL> legendURLs) {
        setLegendURLs(legendURLs);
        return this;
    }

    /**
     * Gets {@link #styleSheetURL(ResourceURL) styleSheetURL}.
     *
     * @return the value of {@code styleSheetURL}
     * @see #styleSheetURL(ResourceURL)
     */
    public ResourceURL getStyleSheetURL() {
        return styleSheetURL;
    }

    /**
     * Sets {@link #styleSheetURL(ResourceURL) styleSheetURL}.
     *
     * @param styleSheetURL the value to set
     * @see #styleSheetURL(ResourceURL)
     */
    public void setStyleSheetURL(ResourceURL styleSheetURL) {
        this.styleSheetURL = styleSheetURL;
    }

    /**
     * Symbology information of the style.
     *
     * <blockquote><q>
     * StyleSheeetURL provides symbology information for each Style of a Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=69">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param styleSheetURL the value to set
     * @return this instance
     * @see #getStyleSheetURL()
     * @see #setStyleSheetURL(ResourceURL)
     */
    public Style styleSheetURL(ResourceURL styleSheetURL) {
        setStyleSheetURL(styleSheetURL);
        return this;
    }

    /**
     * Gets {@link #styleURL(ResourceURL) styleURL}.
     *
     * @return the value of {@code styleURL}
     * @see #styleURL(ResourceURL)
     */
    public ResourceURL getStyleURL() {
        return styleURL;
    }

    /**
     * Sets {@link #styleURL(ResourceURL) styleURL}.
     *
     * @param styleURL the value to set
     * @see #styleURL(ResourceURL)
     */
    public void setStyleURL(ResourceURL styleURL) {
        this.styleURL = styleURL;
    }

    /**
     * More information about the style.
     *
     * <blockquote><q>
     * A Map Server may use StyleURL to offer more information about the data or symbology underlying a
     * particular Style.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=69">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param styleURL the value to set
     * @return this instance
     * @see #getStyleURL()
     * @see #setStyleURL(ResourceURL)
     */
    public Style styleURL(ResourceURL styleURL) {
        setStyleURL(styleURL);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Style other = (Style) obj;
        return Objects.equals(name, other.name)
                && Objects.equals(title, other.title)
                && Objects.equals(abstractText, other.abstractText)
                && Objects.equals(legendURLs, other.legendURLs)
                && Objects.equals(styleSheetURL, other.styleSheetURL)
                && Objects.equals(styleURL, other.styleURL);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, title, abstractText, legendURLs, styleSheetURL, styleURL);
    }

    @Override
    public String toString() {
        return "Style[name=" + name + ", title=" + title + ", abstractText=" + abstractText + ", legendURLs=" + legendURLs + ", styleSheetURL=" + styleSheetURL + ", styleURL=" + styleURL + "]";
    }
}
