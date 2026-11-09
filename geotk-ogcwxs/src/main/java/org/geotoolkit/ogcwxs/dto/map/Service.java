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
import org.opengis.metadata.identification.Keywords;

/**
 * The {@code <Service>} element, general metadata of the server.
 *
 * <blockquote><q>
 * The first part of the service metadata is a &lt;Service&gt; element providing general metadata for
 * the server as a whole.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #name(String)
 * @see #title(String)
 * @see #abstract_(String)
 * @see #keywords(List)
 * @see #onlineResource(String)
 * @see #contactInformation(ContactInformation)
 * @see #fees(String)
 * @see #accessConstraints(String)
 * @see #layerLimit(Integer)
 * @see #maxWidth(Integer)
 * @see #maxHeight(Integer)
 */
public final class Service {

    private String name;
    private String title;
    private String abstractText;
    private List<Keywords> keywords = new ArrayList<>();
    private String onlineResource;
    private ContactInformation contactInformation;
    private String fees;
    private String accessConstraints;
    private Integer layerLimit;
    private Integer maxWidth;
    private Integer maxHeight;

    public Service() {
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
     * The service name, {@code "WMS"}.
     *
     * <blockquote><q>
     * The Service Name shall be “WMS” in the case of a WMS.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param name the value to set
     * @return this instance
     * @see #getName()
     * @see #setName(String)
     */
    public Service name(String name) {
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
     * The Service Title is at the discretion of the provider, and should be brief yet descriptive enough
     * to identify this server in a menu with other servers.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param title the value to set
     * @return this instance
     * @see #getTitle()
     * @see #setTitle(String)
     */
    public Service title(String title) {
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
     * A narrative description of the service, {@code <Abstract>}.
     *
     * <blockquote><q>
     * The Abstract element allows a descriptive narrative providing more information about the enclosing
     * object.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param abstractText the value to set
     * @return this instance
     * @see #getAbstract()
     * @see #setAbstract(String)
     */
    public Service abstract_(String abstractText) {
        setAbstract(abstractText);
        return this;
    }

    /**
     * Gets the live list of {@link #keywords(List) keywords}, never {@code null}.
     *
     * @return the value of {@code keywords}
     * @see #keywords(List)
     */
    public List<Keywords> getKeywords() {
        return keywords;
    }

    /**
     * Replaces {@link #keywords(List) keywords}; {@code null} is stored as an empty list.
     *
     * @param keywords the value to set
     * @see #keywords(List)
     */
    public void setKeywords(List<Keywords> keywords) {
        this.keywords = keywords == null ? new ArrayList<>() : keywords;
    }

    /**
     * Keywords describing the server.
     *
     * <blockquote><q>
     * A list of keywords or keyword phrases describing the server as a whole should be included to help
     * catalogue searching.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>One {@link Keywords} per distinct {@code vocabulary}, in order of first appearance; the vocabulary is the
     *     title of the {@linkplain Keywords#getThesaurusName() thesaurus name}, {@code null} if absent.</li>
     * </ul>
     *
     * @param keywords the value to set
     * @return this instance
     * @see #getKeywords()
     * @see #setKeywords(List)
     */
    public Service keywords(List<Keywords> keywords) {
        setKeywords(keywords);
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
     * The {@code xlink:href} of the service {@code <OnlineResource>}.
     *
     * <blockquote><q>
     * The OnlineResource element within the Service element may be used to refer to the web site of the
     * service provider.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param onlineResource the value to set
     * @return this instance
     * @see #getOnlineResource()
     * @see #setOnlineResource(String)
     */
    public Service onlineResource(String onlineResource) {
        setOnlineResource(onlineResource);
        return this;
    }

    /**
     * Gets {@link #contactInformation(ContactInformation) contactInformation}.
     *
     * @return the value of {@code contactInformation}
     * @see #contactInformation(ContactInformation)
     */
    public ContactInformation getContactInformation() {
        return contactInformation;
    }

    /**
     * Sets {@link #contactInformation(ContactInformation) contactInformation}.
     *
     * @param contactInformation the value to set
     * @see #contactInformation(ContactInformation)
     */
    public void setContactInformation(ContactInformation contactInformation) {
        this.contactInformation = contactInformation;
    }

    /**
     * Who to contact about the service.
     *
     * <blockquote><q>
     * Contact Information should be included.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param contactInformation the value to set
     * @return this instance
     * @see #getContactInformation()
     * @see #setContactInformation(ContactInformation)
     */
    public Service contactInformation(ContactInformation contactInformation) {
        setContactInformation(contactInformation);
        return this;
    }

    /**
     * Gets {@link #fees(String) fees}.
     *
     * @return the value of {@code fees}
     * @see #fees(String)
     */
    public String getFees() {
        return fees;
    }

    /**
     * Sets {@link #fees(String) fees}.
     *
     * @param fees the value to set
     * @see #fees(String)
     */
    public void setFees(String fees) {
        this.fees = fees;
    }

    /**
     * Fees imposed by the service, {@code <Fees>}.
     *
     * <blockquote><q>
     * The optional elements &lt;Fees&gt; and &lt;AccessConstraints&gt; may be omitted if they do not apply
     * to the server.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Case-insensitive reserved word {@code none} if there is no fee.</li>
     * </ul>
     * <pre>
     * &lt;Fees&gt;none&lt;/Fees&gt;, &lt;AccessConstraints&gt;none&lt;/AccessConstraints&gt;
     * </pre>
     *
     * @param fees the value to set
     * @return this instance
     * @see #getFees()
     * @see #setFees(String)
     */
    public Service fees(String fees) {
        setFees(fees);
        return this;
    }

    /**
     * Gets {@link #accessConstraints(String) accessConstraints}.
     *
     * @return the value of {@code accessConstraints}
     * @see #accessConstraints(String)
     */
    public String getAccessConstraints() {
        return accessConstraints;
    }

    /**
     * Sets {@link #accessConstraints(String) accessConstraints}.
     *
     * @param accessConstraints the value to set
     * @see #accessConstraints(String)
     */
    public void setAccessConstraints(String accessConstraints) {
        this.accessConstraints = accessConstraints;
    }

    /**
     * Access constraints of the service.
     *
     * <blockquote><q>
     * The optional elements &lt;Fees&gt; and &lt;AccessConstraints&gt; may be omitted if they do not apply
     * to the server.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Case-insensitive reserved word {@code none} if there is no constraint.</li>
     * </ul>
     * <pre>
     * &lt;Fees&gt;none&lt;/Fees&gt;, &lt;AccessConstraints&gt;none&lt;/AccessConstraints&gt;
     * </pre>
     *
     * @param accessConstraints the value to set
     * @return this instance
     * @see #getAccessConstraints()
     * @see #setAccessConstraints(String)
     */
    public Service accessConstraints(String accessConstraints) {
        setAccessConstraints(accessConstraints);
        return this;
    }

    /**
     * Gets {@link #layerLimit(Integer) layerLimit}.
     *
     * @return the value of {@code layerLimit}
     * @see #layerLimit(Integer)
     */
    public Integer getLayerLimit() {
        return layerLimit;
    }

    /**
     * Sets {@link #layerLimit(Integer) layerLimit}.
     *
     * @param layerLimit the value to set
     * @see #layerLimit(Integer)
     */
    public void setLayerLimit(Integer layerLimit) {
        this.layerLimit = layerLimit;
    }

    /**
     * Maximum number of layers per GetMap request, {@code null} if unlimited.
     *
     * <blockquote><q>
     * The optional &lt;LayerLimit&gt; element in the service metadata is a positive integer indicating the
     * maximum number of layers a client is permitted to include in a single GetMap request.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param layerLimit the value to set
     * @return this instance
     * @see #getLayerLimit()
     * @see #setLayerLimit(Integer)
     */
    public Service layerLimit(Integer layerLimit) {
        setLayerLimit(layerLimit);
        return this;
    }

    /**
     * Gets {@link #maxWidth(Integer) maxWidth}.
     *
     * @return the value of {@code maxWidth}
     * @see #maxWidth(Integer)
     */
    public Integer getMaxWidth() {
        return maxWidth;
    }

    /**
     * Sets {@link #maxWidth(Integer) maxWidth}.
     *
     * @param maxWidth the value to set
     * @see #maxWidth(Integer)
     */
    public void setMaxWidth(Integer maxWidth) {
        this.maxWidth = maxWidth;
    }

    /**
     * Maximum GetMap width, {@code null} if unlimited.
     *
     * <blockquote><q>
     * The optional &lt;MaxWidth&gt; and &lt;MaxHeight&gt; elements in the service metadata are positive
     * integers indicating the maximum width and height values that a client is permitted to include in a
     * single GetMap request.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param maxWidth the value to set
     * @return this instance
     * @see #getMaxWidth()
     * @see #setMaxWidth(Integer)
     */
    public Service maxWidth(Integer maxWidth) {
        setMaxWidth(maxWidth);
        return this;
    }

    /**
     * Gets {@link #maxHeight(Integer) maxHeight}.
     *
     * @return the value of {@code maxHeight}
     * @see #maxHeight(Integer)
     */
    public Integer getMaxHeight() {
        return maxHeight;
    }

    /**
     * Sets {@link #maxHeight(Integer) maxHeight}.
     *
     * @param maxHeight the value to set
     * @see #maxHeight(Integer)
     */
    public void setMaxHeight(Integer maxHeight) {
        this.maxHeight = maxHeight;
    }

    /**
     * Maximum GetMap height, {@code null} if unlimited.
     *
     * <blockquote><q>
     * The optional &lt;MaxWidth&gt; and &lt;MaxHeight&gt; elements in the service metadata are positive
     * integers indicating the maximum width and height values that a client is permitted to include in a
     * single GetMap request.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param maxHeight the value to set
     * @return this instance
     * @see #getMaxHeight()
     * @see #setMaxHeight(Integer)
     */
    public Service maxHeight(Integer maxHeight) {
        setMaxHeight(maxHeight);
        return this;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Service other = (Service) obj;
        return Objects.equals(name, other.name)
                && Objects.equals(title, other.title)
                && Objects.equals(abstractText, other.abstractText)
                && Objects.equals(keywords, other.keywords)
                && Objects.equals(onlineResource, other.onlineResource)
                && Objects.equals(contactInformation, other.contactInformation)
                && Objects.equals(fees, other.fees)
                && Objects.equals(accessConstraints, other.accessConstraints)
                && Objects.equals(layerLimit, other.layerLimit)
                && Objects.equals(maxWidth, other.maxWidth)
                && Objects.equals(maxHeight, other.maxHeight);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, title, abstractText, keywords, onlineResource, contactInformation, fees, accessConstraints, layerLimit, maxWidth, maxHeight);
    }

    @Override
    public String toString() {
        return "Service[name=" + name + ", title=" + title + ", abstractText=" + abstractText + ", keywords=" + keywords + ", onlineResource=" + onlineResource + ", contactInformation=" + contactInformation + ", fees=" + fees + ", accessConstraints=" + accessConstraints + ", layerLimit=" + layerLimit + ", maxWidth=" + maxWidth + ", maxHeight=" + maxHeight + "]";
    }
}
