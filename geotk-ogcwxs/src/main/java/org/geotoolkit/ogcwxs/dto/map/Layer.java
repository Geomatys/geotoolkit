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
import org.opengis.metadata.Identifier;
import org.opengis.metadata.extent.GeographicBoundingBox;
import org.opengis.metadata.identification.Keywords;

/**
 * A {@code <Layer>} element, with its nested layers.
 *
 * <blockquote><q>
 * Each available map is advertised by a &lt;Layer&gt; element in the service metadata.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=24">; OGC WMS 1.3.0</a></small></i></blockquote>
 * <br>
 * <ul>
 * <li>Properties are stored as written, inheritance from parent layers is not resolved.</li>
 * </ul>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #queryable(boolean)
 * @see #cascaded(Integer)
 * @see #opaque(boolean)
 * @see #noSubsets(boolean)
 * @see #fixedWidth(Integer)
 * @see #fixedHeight(Integer)
 * @see #name(String)
 * @see #title(String)
 * @see #abstract_(String)
 * @see #keywords(List)
 * @see #crs(List)
 * @see #geographicBoundingBox(GeographicBoundingBox)
 * @see #boundingBoxes(List)
 * @see #dimensions(List)
 * @see #attribution(Attribution)
 * @see #authorityURLs(List)
 * @see #identifiers(List)
 * @see #metadataURLs(List)
 * @see #dataURLs(List)
 * @see #featureListURLs(List)
 * @see #styles(List)
 * @see #minScaleDenominator(Double)
 * @see #maxScaleDenominator(Double)
 * @see #scaleHintMin(Double)
 * @see #scaleHintMax(Double)
 * @see #layers(List)
 */
public final class Layer {

    private boolean queryable;
    private Integer cascaded;
    private boolean opaque;
    private boolean noSubsets;
    private Integer fixedWidth;
    private Integer fixedHeight;
    private String name;
    private String title;
    private String abstractText;
    private List<Keywords> keywords = new ArrayList<>();
    private List<String> crs = new ArrayList<>();
    private GeographicBoundingBox geographicBoundingBox;
    private List<BoundingBox> boundingBoxes = new ArrayList<>();
    private List<Dimension> dimensions = new ArrayList<>();
    private Attribution attribution;
    private List<AuthorityURL> authorityURLs = new ArrayList<>();
    private List<Identifier> identifiers = new ArrayList<>();
    private List<ResourceURL> metadataURLs = new ArrayList<>();
    private List<ResourceURL> dataURLs = new ArrayList<>();
    private List<ResourceURL> featureListURLs = new ArrayList<>();
    private List<Style> styles = new ArrayList<>();
    private Double minScaleDenominator;
    private Double maxScaleDenominator;
    private Double scaleHintMin;
    private Double scaleHintMax;
    private List<Layer> layers = new ArrayList<>();

    public Layer() {
    }

    /**
     * Gets {@link #queryable(boolean) queryable}.
     *
     * @return the value of {@code queryable}
     * @see #queryable(boolean)
     */
    public boolean isQueryable() {
        return queryable;
    }

    /**
     * Sets {@link #queryable(boolean) queryable}.
     *
     * @param queryable the value to set
     * @see #queryable(boolean)
     */
    public void setQueryable(boolean queryable) {
        this.queryable = queryable;
    }

    /**
     * Whether GetFeatureInfo is supported on the layer.
     *
     * <blockquote><q>
     * The Boolean attribute queryable indicates whether the server supports the GetFeatureInfo operation
     * on that Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=30">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Values 0, false, 1, true; default is 0.</li>
     * </ul>
     *
     * @param queryable the value to set
     * @return this instance
     * @see #isQueryable()
     * @see #setQueryable(boolean)
     */
    public Layer queryable(boolean queryable) {
        setQueryable(queryable);
        return this;
    }

    /**
     * Gets {@link #cascaded(Integer) cascaded}.
     *
     * @return the value of {@code cascaded}
     * @see #cascaded(Integer)
     */
    public Integer getCascaded() {
        return cascaded;
    }

    /**
     * Sets {@link #cascaded(Integer) cascaded}.
     *
     * @param cascaded the value to set
     * @see #cascaded(Integer)
     */
    public void setCascaded(Integer cascaded) {
        this.cascaded = cascaded;
    }

    /**
     * How many times the layer was retransmitted by cascading servers, {@code null} if absent.
     *
     * <blockquote><q>
     * A Layer is said to have been “cascaded” if it was obtained from an originating server and then
     * included in the service metadata of a different server.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=30">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>0 or a positive integer.</li>
     * </ul>
     *
     * @param cascaded the value to set
     * @return this instance
     * @see #getCascaded()
     * @see #setCascaded(Integer)
     */
    public Layer cascaded(Integer cascaded) {
        setCascaded(cascaded);
        return this;
    }

    /**
     * Gets {@link #opaque(boolean) opaque}.
     *
     * @return the value of {@code opaque}
     * @see #opaque(boolean)
     */
    public boolean isOpaque() {
        return opaque;
    }

    /**
     * Sets {@link #opaque(boolean) opaque}.
     *
     * @param opaque the value to set
     * @see #opaque(boolean)
     */
    public void setOpaque(boolean opaque) {
        this.opaque = opaque;
    }

    /**
     * Whether the map data are mostly or completely opaque.
     *
     * <blockquote><q>
     * A true value for opaque indicates that the Layer represents an area-filling coverage.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=31">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Values 0, false, 1, true; default is 0.</li>
     * </ul>
     *
     * @param opaque the value to set
     * @return this instance
     * @see #isOpaque()
     * @see #setOpaque(boolean)
     */
    public Layer opaque(boolean opaque) {
        setOpaque(opaque);
        return this;
    }

    /**
     * Gets {@link #noSubsets(boolean) noSubsets}.
     *
     * @return the value of {@code noSubsets}
     * @see #noSubsets(boolean)
     */
    public boolean isNoSubsets() {
        return noSubsets;
    }

    /**
     * Sets {@link #noSubsets(boolean) noSubsets}.
     *
     * @param noSubsets the value to set
     * @see #noSubsets(boolean)
     */
    public void setNoSubsets(boolean noSubsets) {
        this.noSubsets = noSubsets;
    }

    /**
     * Whether only the entire bounding box can be mapped.
     *
     * <blockquote><q>
     * When set to a true value, noSubsets indicates that the server is not able to make a map of a
     * geographic area other than the layer's bounding box.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=31">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Values 0, false, 1, true; default is 0.</li>
     * </ul>
     *
     * @param noSubsets the value to set
     * @return this instance
     * @see #isNoSubsets()
     * @see #setNoSubsets(boolean)
     */
    public Layer noSubsets(boolean noSubsets) {
        setNoSubsets(noSubsets);
        return this;
    }

    /**
     * Gets {@link #fixedWidth(Integer) fixedWidth}.
     *
     * @return the value of {@code fixedWidth}
     * @see #fixedWidth(Integer)
     */
    public Integer getFixedWidth() {
        return fixedWidth;
    }

    /**
     * Sets {@link #fixedWidth(Integer) fixedWidth}.
     *
     * @param fixedWidth the value to set
     * @see #fixedWidth(Integer)
     */
    public void setFixedWidth(Integer fixedWidth) {
        this.fixedWidth = fixedWidth;
    }

    /**
     * Fixed map width in pixels, {@code null} or 0 if arbitrary.
     *
     * <blockquote><q>
     * When present and nonzero, fixedWidth and fixedHeight indicate that the server is not able to produce
     * a map of the layer at a width and height different from the fixed sizes indicated.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=31">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param fixedWidth the value to set
     * @return this instance
     * @see #getFixedWidth()
     * @see #setFixedWidth(Integer)
     */
    public Layer fixedWidth(Integer fixedWidth) {
        setFixedWidth(fixedWidth);
        return this;
    }

    /**
     * Gets {@link #fixedHeight(Integer) fixedHeight}.
     *
     * @return the value of {@code fixedHeight}
     * @see #fixedHeight(Integer)
     */
    public Integer getFixedHeight() {
        return fixedHeight;
    }

    /**
     * Sets {@link #fixedHeight(Integer) fixedHeight}.
     *
     * @param fixedHeight the value to set
     * @see #fixedHeight(Integer)
     */
    public void setFixedHeight(Integer fixedHeight) {
        this.fixedHeight = fixedHeight;
    }

    /**
     * Fixed map height in pixels, {@code null} or 0 if arbitrary.
     *
     * <blockquote><q>
     * When present and nonzero, fixedWidth and fixedHeight indicate that the server is not able to produce
     * a map of the layer at a width and height different from the fixed sizes indicated.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=31">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param fixedHeight the value to set
     * @return this instance
     * @see #getFixedHeight()
     * @see #setFixedHeight(Integer)
     */
    public Layer fixedHeight(Integer fixedHeight) {
        setFixedHeight(fixedHeight);
        return this;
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
     * The name used in the {@code LAYERS} parameter of GetMap.
     *
     * <blockquote><q>
     * If, and only if, a layer has a &lt;Name&gt;, then it is a map layer that can be requested by using
     * that Name in the LAYERS parameter of a GetMap request.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=25">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Not inherited by child layers.</li>
     * </ul>
     *
     * @param name the value to set
     * @return this instance
     * @see #getName()
     * @see #setName(String)
     */
    public Layer name(String name) {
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
     * A &lt;Title&gt; is mandatory for all layers; it is a human-readable string for presentation in a
     * menu.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=25">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Not inherited by child layers.</li>
     * </ul>
     *
     * @param title the value to set
     * @return this instance
     * @see #getTitle()
     * @see #setTitle(String)
     */
    public Layer title(String title) {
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
     * A narrative description of the layer.
     *
     * <blockquote><q>
     * The optional &lt;Abstract&gt; and &lt;KeywordList&gt; elements are optional, but a server should
     * provide them. Abstract is a narrative description of the map layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=25">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Not inherited by child layers.</li>
     * </ul>
     *
     * @param abstractText the value to set
     * @return this instance
     * @see #getAbstract()
     * @see #setAbstract(String)
     */
    public Layer abstract_(String abstractText) {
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
     * Keywords describing the layer.
     *
     * <blockquote><q>
     * KeywordList contains zero or more &lt;Keyword&gt; elements to aid in catalogue searches.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=25">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Not inherited by child layers.</li>
     * <li>One {@link Keywords} per distinct {@code vocabulary}, in order of first appearance; the vocabulary is the
     *     title of the {@linkplain Keywords#getThesaurusName() thesaurus name}, {@code null} if absent.</li>
     * </ul>
     *
     * @param keywords the value to set
     * @return this instance
     * @see #getKeywords()
     * @see #setKeywords(List)
     */
    public Layer keywords(List<Keywords> keywords) {
        setKeywords(keywords);
        return this;
    }

    /**
     * Gets the live list of {@link #crs(List) crs}, never {@code null}.
     *
     * @return the value of {@code crs}
     * @see #crs(List)
     */
    public List<String> getCrs() {
        return crs;
    }

    /**
     * Replaces {@link #crs(List) crs}; {@code null} is stored as an empty list.
     *
     * @param crs the value to set
     * @see #crs(List)
     */
    public void setCrs(List<String> crs) {
        this.crs = crs == null ? new ArrayList<>() : crs;
    }

    /**
     * Coordinate reference systems available, as written in the document.
     *
     * <blockquote><q>
     * In order to indicate which Layer CRSs are available, every named Layer shall have at least one
     * &lt;CRS&gt; element that is either stated explicitly or inherited from a parent Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Only the CRS declared on this element, inherited values are not merged.</li>
     * <li>Called {@code SRS} in WMS 1.1.1.</li>
     * </ul>
     * <pre>
     * &lt;CRS&gt;CRS:84&lt;/CRS&gt; &lt;CRS&gt;EPSG:26718&lt;/CRS&gt;.
     * </pre>
     *
     * @param crs the value to set
     * @return this instance
     * @see #getCrs()
     * @see #setCrs(List)
     */
    public Layer crs(List<String> crs) {
        setCrs(crs);
        return this;
    }

    /**
     * Gets {@link #geographicBoundingBox(GeographicBoundingBox) geographicBoundingBox}.
     *
     * @return the value of {@code geographicBoundingBox}
     * @see #geographicBoundingBox(GeographicBoundingBox)
     */
    public GeographicBoundingBox getGeographicBoundingBox() {
        return geographicBoundingBox;
    }

    /**
     * Sets {@link #geographicBoundingBox(GeographicBoundingBox) geographicBoundingBox}.
     *
     * @param geographicBoundingBox the value to set
     * @see #geographicBoundingBox(GeographicBoundingBox)
     */
    public void setGeographicBoundingBox(GeographicBoundingBox geographicBoundingBox) {
        this.geographicBoundingBox = geographicBoundingBox;
    }

    /**
     * The bounding rectangle in decimal degrees.
     *
     * <blockquote><q>
     * Every named Layer shall have exactly one &lt;EX_GeographicBoundingBox&gt; element that is either
     * stated explicitly or inherited from a parent Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Called {@code LatLonBoundingBox} in WMS 1.1.1.</li>
     * <li>Read as a SIS {@code DefaultGeographicBoundingBox}, a missing bound is {@code NaN}.</li>
     * </ul>
     *
     * @param geographicBoundingBox the value to set
     * @return this instance
     * @see #getGeographicBoundingBox()
     * @see #setGeographicBoundingBox(GeographicBoundingBox)
     */
    public Layer geographicBoundingBox(GeographicBoundingBox geographicBoundingBox) {
        setGeographicBoundingBox(geographicBoundingBox);
        return this;
    }

    /**
     * Gets the live list of {@link #boundingBoxes(List) boundingBoxes}, never {@code null}.
     *
     * @return the value of {@code boundingBoxes}
     * @see #boundingBoxes(List)
     */
    public List<BoundingBox> getBoundingBoxes() {
        return boundingBoxes;
    }

    /**
     * Replaces {@link #boundingBoxes(List) boundingBoxes}; {@code null} is stored as an empty list.
     *
     * @param boundingBoxes the value to set
     * @see #boundingBoxes(List)
     */
    public void setBoundingBoxes(List<BoundingBox> boundingBoxes) {
        this.boundingBoxes = boundingBoxes == null ? new ArrayList<>() : boundingBoxes;
    }

    /**
     * Bounding boxes, stored as written, without axis swap.
     *
     * <blockquote><q>
     * WMS service metadata shall declare one or more bounding boxes (as defined in 6.7.4) for each Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>A single Layer element shall not contain more than one BoundingBox for the same CRS.</li>
     * </ul>
     *
     * @param boundingBoxes the value to set
     * @return this instance
     * @see #getBoundingBoxes()
     * @see #setBoundingBoxes(List)
     */
    public Layer boundingBoxes(List<BoundingBox> boundingBoxes) {
        setBoundingBoxes(boundingBoxes);
        return this;
    }

    /**
     * Gets the live list of {@link #dimensions(List) dimensions}, never {@code null}.
     *
     * @return the value of {@code dimensions}
     * @see #dimensions(List)
     */
    public List<Dimension> getDimensions() {
        return dimensions;
    }

    /**
     * Replaces {@link #dimensions(List) dimensions}; {@code null} is stored as an empty list.
     *
     * @param dimensions the value to set
     * @see #dimensions(List)
     */
    public void setDimensions(List<Dimension> dimensions) {
        this.dimensions = dimensions == null ? new ArrayList<>() : dimensions;
    }

    /**
     * Sample dimensions of the layer.
     *
     * <blockquote><q>
     * Optional &lt;Dimension&gt; elements enclose metadata for multi-dimensional data.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=28">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>In WMS 1.1.1 the {@code <Dimension>} declaration and its {@code <Extent>} are merged.</li>
     * </ul>
     *
     * @param dimensions the value to set
     * @return this instance
     * @see #getDimensions()
     * @see #setDimensions(List)
     */
    public Layer dimensions(List<Dimension> dimensions) {
        setDimensions(dimensions);
        return this;
    }

    /**
     * Gets {@link #attribution(Attribution) attribution}.
     *
     * @return the value of {@code attribution}
     * @see #attribution(Attribution)
     */
    public Attribution getAttribution() {
        return attribution;
    }

    /**
     * Sets {@link #attribution(Attribution) attribution}.
     *
     * @param attribution the value to set
     * @see #attribution(Attribution)
     */
    public void setAttribution(Attribution attribution) {
        this.attribution = attribution;
    }

    /**
     * The source of the geographic information.
     *
     * <blockquote><q>
     * The optional &lt;Attribution&gt; element provides a way to identify the source of the geographic
     * information used in a Layer or collection of Layers.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param attribution the value to set
     * @return this instance
     * @see #getAttribution()
     * @see #setAttribution(Attribution)
     */
    public Layer attribution(Attribution attribution) {
        setAttribution(attribution);
        return this;
    }

    /**
     * Gets the live list of {@link #authorityURLs(List) authorityURLs}, never {@code null}.
     *
     * @return the value of {@code authorityURLs}
     * @see #authorityURLs(List)
     */
    public List<AuthorityURL> getAuthorityURLs() {
        return authorityURLs;
    }

    /**
     * Replaces {@link #authorityURLs(List) authorityURLs}; {@code null} is stored as an empty list.
     *
     * @param authorityURLs the value to set
     * @see #authorityURLs(List)
     */
    public void setAuthorityURLs(List<AuthorityURL> authorityURLs) {
        this.authorityURLs = authorityURLs == null ? new ArrayList<>() : authorityURLs;
    }

    /**
     * Authorities defining identifier values.
     *
     * <blockquote><q>
     * AuthorityURL encloses an &lt;OnlineResource&gt; element which states the URL of a document defining
     * the meaning of the Identifier values.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param authorityURLs the value to set
     * @return this instance
     * @see #getAuthorityURLs()
     * @see #setAuthorityURLs(List)
     */
    public Layer authorityURLs(List<AuthorityURL> authorityURLs) {
        setAuthorityURLs(authorityURLs);
        return this;
    }

    /**
     * Gets the live list of {@link #identifiers(List) identifiers}, never {@code null}.
     *
     * @return the value of {@code identifiers}
     * @see #identifiers(List)
     */
    public List<Identifier> getIdentifiers() {
        return identifiers;
    }

    /**
     * Replaces {@link #identifiers(List) identifiers}; {@code null} is stored as an empty list.
     *
     * @param identifiers the value to set
     * @see #identifiers(List)
     */
    public void setIdentifiers(List<Identifier> identifiers) {
        this.identifiers = identifiers == null ? new ArrayList<>() : identifiers;
    }

    /**
     * Identifiers defined by an authority.
     *
     * <blockquote><q>
     * A server may use zero or more &lt;Identifier&gt; elements to list ID numbers or labels defined by a
     * particular Authority.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Not inherited by child layers.</li>
     * <li>The {@code authority} attribute is the {@linkplain Identifier#getCodeSpace() code space},
     *     the text is the {@linkplain Identifier#getCode() code}.</li>
     * </ul>
     * <pre>
     * &lt;AuthorityURL name="gcmd"&gt;&lt;OnlineResource xlink:href="some_url" ... /&gt;&lt;/AuthorityURL&gt;
     * &lt;Identifier authority="gcmd"&gt;id_value&lt;/Identifier&gt;
     * </pre>
     *
     * @param identifiers the value to set
     * @return this instance
     * @see #getIdentifiers()
     * @see #setIdentifiers(List)
     */
    public Layer identifiers(List<Identifier> identifiers) {
        setIdentifiers(identifiers);
        return this;
    }

    /**
     * Gets the live list of {@link #metadataURLs(List) metadataURLs}, never {@code null}.
     *
     * @return the value of {@code metadataURLs}
     * @see #metadataURLs(List)
     */
    public List<ResourceURL> getMetadataURLs() {
        return metadataURLs;
    }

    /**
     * Replaces {@link #metadataURLs(List) metadataURLs}; {@code null} is stored as an empty list.
     *
     * @param metadataURLs the value to set
     * @see #metadataURLs(List)
     */
    public void setMetadataURLs(List<ResourceURL> metadataURLs) {
        this.metadataURLs = metadataURLs == null ? new ArrayList<>() : metadataURLs;
    }

    /**
     * Detailed metadata about the layer.
     *
     * <blockquote><q>
     * A server should use one or more &lt;MetadataURL&gt; elements to offer detailed, standardized
     * metadata about the data corresponding to a particular layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Not inherited by child layers.</li>
     * </ul>
     *
     * @param metadataURLs the value to set
     * @return this instance
     * @see #getMetadataURLs()
     * @see #setMetadataURLs(List)
     */
    public Layer metadataURLs(List<ResourceURL> metadataURLs) {
        setMetadataURLs(metadataURLs);
        return this;
    }

    /**
     * Gets the live list of {@link #dataURLs(List) dataURLs}, never {@code null}.
     *
     * @return the value of {@code dataURLs}
     * @see #dataURLs(List)
     */
    public List<ResourceURL> getDataURLs() {
        return dataURLs;
    }

    /**
     * Replaces {@link #dataURLs(List) dataURLs}; {@code null} is stored as an empty list.
     *
     * @param dataURLs the value to set
     * @see #dataURLs(List)
     */
    public void setDataURLs(List<ResourceURL> dataURLs) {
        this.dataURLs = dataURLs == null ? new ArrayList<>() : dataURLs;
    }

    /**
     * Links to the underlying data.
     *
     * <blockquote><q>
     * A server may use DataURL to offer a link to the underlying data represented by a particular layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Not inherited by child layers.</li>
     * </ul>
     *
     * @param dataURLs the value to set
     * @return this instance
     * @see #getDataURLs()
     * @see #setDataURLs(List)
     */
    public Layer dataURLs(List<ResourceURL> dataURLs) {
        setDataURLs(dataURLs);
        return this;
    }

    /**
     * Gets the live list of {@link #featureListURLs(List) featureListURLs}, never {@code null}.
     *
     * @return the value of {@code featureListURLs}
     * @see #featureListURLs(List)
     */
    public List<ResourceURL> getFeatureListURLs() {
        return featureListURLs;
    }

    /**
     * Replaces {@link #featureListURLs(List) featureListURLs}; {@code null} is stored as an empty list.
     *
     * @param featureListURLs the value to set
     * @see #featureListURLs(List)
     */
    public void setFeatureListURLs(List<ResourceURL> featureListURLs) {
        this.featureListURLs = featureListURLs == null ? new ArrayList<>() : featureListURLs;
    }

    /**
     * Links to lists of the features represented.
     *
     * <blockquote><q>
     * A server may use a &lt;FeatureListURL&gt; element to point to a list of the features represented in
     * a Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=29">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Not inherited by child layers.</li>
     * </ul>
     *
     * @param featureListURLs the value to set
     * @return this instance
     * @see #getFeatureListURLs()
     * @see #setFeatureListURLs(List)
     */
    public Layer featureListURLs(List<ResourceURL> featureListURLs) {
        setFeatureListURLs(featureListURLs);
        return this;
    }

    /**
     * Gets the live list of {@link #styles(List) styles}, never {@code null}.
     *
     * @return the value of {@code styles}
     * @see #styles(List)
     */
    public List<Style> getStyles() {
        return styles;
    }

    /**
     * Replaces {@link #styles(List) styles}; {@code null} is stored as an empty list.
     *
     * @param styles the value to set
     * @see #styles(List)
     */
    public void setStyles(List<Style> styles) {
        this.styles = styles == null ? new ArrayList<>() : styles;
    }

    /**
     * Styles available for the layer.
     *
     * <blockquote><q>
     * Zero or more Styles may be advertised for a Layer or collection of layers using &lt;Style&gt;
     * elements, each of which shall have &lt;Name&gt; and &lt;Title&gt; elements.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param styles the value to set
     * @return this instance
     * @see #getStyles()
     * @see #setStyles(List)
     */
    public Layer styles(List<Style> styles) {
        setStyles(styles);
        return this;
    }

    /**
     * Gets {@link #minScaleDenominator(Double) minScaleDenominator}.
     *
     * @return the value of {@code minScaleDenominator}
     * @see #minScaleDenominator(Double)
     */
    public Double getMinScaleDenominator() {
        return minScaleDenominator;
    }

    /**
     * Sets {@link #minScaleDenominator(Double) minScaleDenominator}.
     *
     * @param minScaleDenominator the value to set
     * @see #minScaleDenominator(Double)
     */
    public void setMinScaleDenominator(Double minScaleDenominator) {
        this.minScaleDenominator = minScaleDenominator;
    }

    /**
     * Minimum scale denominator, inclusive.
     *
     * <blockquote><q>
     * The &lt;MinScaleDenominator&gt; and &lt;MaxScaleDenominator&gt; elements define the range of scales
     * for which it is appropriate to generate a map of a Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=27">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Inclusive, absence means zero.</li>
     * </ul>
     * <pre>
     * &lt;MinScaleDenominator&gt;1e3&lt;/MinScaleDenominator&gt;
     * </pre>
     *
     * @param minScaleDenominator the value to set
     * @return this instance
     * @see #getMinScaleDenominator()
     * @see #setMinScaleDenominator(Double)
     */
    public Layer minScaleDenominator(Double minScaleDenominator) {
        setMinScaleDenominator(minScaleDenominator);
        return this;
    }

    /**
     * Gets {@link #maxScaleDenominator(Double) maxScaleDenominator}.
     *
     * @return the value of {@code maxScaleDenominator}
     * @see #maxScaleDenominator(Double)
     */
    public Double getMaxScaleDenominator() {
        return maxScaleDenominator;
    }

    /**
     * Sets {@link #maxScaleDenominator(Double) maxScaleDenominator}.
     *
     * @param maxScaleDenominator the value to set
     * @see #maxScaleDenominator(Double)
     */
    public void setMaxScaleDenominator(Double maxScaleDenominator) {
        this.maxScaleDenominator = maxScaleDenominator;
    }

    /**
     * Maximum scale denominator, exclusive.
     *
     * <blockquote><q>
     * The &lt;MinScaleDenominator&gt; and &lt;MaxScaleDenominator&gt; elements define the range of scales
     * for which it is appropriate to generate a map of a Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=27">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Exclusive, absence means infinity.</li>
     * </ul>
     * <pre>
     * &lt;MaxScaleDenominator&gt;1e6&lt;/MaxScaleDenominator&gt;
     * </pre>
     *
     * @param maxScaleDenominator the value to set
     * @return this instance
     * @see #getMaxScaleDenominator()
     * @see #setMaxScaleDenominator(Double)
     */
    public Layer maxScaleDenominator(Double maxScaleDenominator) {
        setMaxScaleDenominator(maxScaleDenominator);
        return this;
    }

    /**
     * Gets {@link #scaleHintMin(Double) scaleHintMin}.
     *
     * @return the value of {@code scaleHintMin}
     * @see #scaleHintMin(Double)
     */
    public Double getScaleHintMin() {
        return scaleHintMin;
    }

    /**
     * Sets {@link #scaleHintMin(Double) scaleHintMin}.
     *
     * @param scaleHintMin the value to set
     * @see #scaleHintMin(Double)
     */
    public void setScaleHintMin(Double scaleHintMin) {
        this.scaleHintMin = scaleHintMin;
    }

    /**
     * WMS 1.1.1 {@code ScaleHint} minimum, in metres of the pixel diagonal.
     *
     * <blockquote><q>
     * Layers may include a &lt;ScaleHint&gt; element that suggests minimum and maximum scales for which it
     * is appropriate to display this layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=1081&amp;format=pdf#page=39">; OGC WMS 1.1.1</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>WMS 1.1.1 only.</li>
     * </ul>
     * <pre>
     * &lt;ScaleHint min="4000" max="35000"&gt;&lt;/ScaleHint&gt;
     * </pre>
     *
     * @param scaleHintMin the value to set
     * @return this instance
     * @see #getScaleHintMin()
     * @see #setScaleHintMin(Double)
     */
    public Layer scaleHintMin(Double scaleHintMin) {
        setScaleHintMin(scaleHintMin);
        return this;
    }

    /**
     * Gets {@link #scaleHintMax(Double) scaleHintMax}.
     *
     * @return the value of {@code scaleHintMax}
     * @see #scaleHintMax(Double)
     */
    public Double getScaleHintMax() {
        return scaleHintMax;
    }

    /**
     * Sets {@link #scaleHintMax(Double) scaleHintMax}.
     *
     * @param scaleHintMax the value to set
     * @see #scaleHintMax(Double)
     */
    public void setScaleHintMax(Double scaleHintMax) {
        this.scaleHintMax = scaleHintMax;
    }

    /**
     * WMS 1.1.1 {@code ScaleHint} maximum, in metres of the pixel diagonal.
     *
     * <blockquote><q>
     * Layers may include a &lt;ScaleHint&gt; element that suggests minimum and maximum scales for which it
     * is appropriate to display this layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=1081&amp;format=pdf#page=39">; OGC WMS 1.1.1</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>WMS 1.1.1 only.</li>
     * </ul>
     * <pre>
     * &lt;ScaleHint min="4000" max="35000"&gt;&lt;/ScaleHint&gt;
     * </pre>
     *
     * @param scaleHintMax the value to set
     * @return this instance
     * @see #getScaleHintMax()
     * @see #setScaleHintMax(Double)
     */
    public Layer scaleHintMax(Double scaleHintMax) {
        setScaleHintMax(scaleHintMax);
        return this;
    }

    /**
     * Gets the live list of {@link #layers(List) layers}, never {@code null}.
     *
     * @return the value of {@code layers}
     * @see #layers(List)
     */
    public List<Layer> getLayers() {
        return layers;
    }

    /**
     * Replaces {@link #layers(List) layers}; {@code null} is stored as an empty list.
     *
     * @param layers the value to set
     * @see #layers(List)
     */
    public void setLayers(List<Layer> layers) {
        this.layers = layers == null ? new ArrayList<>() : layers;
    }

    /**
     * Nested layers.
     *
     * <blockquote><q>
     * a single parent Layer may enclose any number of additional layers, which may be hierarchically
     * nested as desired.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=24">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param layers the value to set
     * @return this instance
     * @see #getLayers()
     * @see #setLayers(List)
     */
    public Layer layers(List<Layer> layers) {
        setLayers(layers);
        return this;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Layer other = (Layer) obj;
        return Objects.equals(queryable, other.queryable)
                && Objects.equals(cascaded, other.cascaded)
                && Objects.equals(opaque, other.opaque)
                && Objects.equals(noSubsets, other.noSubsets)
                && Objects.equals(fixedWidth, other.fixedWidth)
                && Objects.equals(fixedHeight, other.fixedHeight)
                && Objects.equals(name, other.name)
                && Objects.equals(title, other.title)
                && Objects.equals(abstractText, other.abstractText)
                && Objects.equals(keywords, other.keywords)
                && Objects.equals(crs, other.crs)
                && Objects.equals(geographicBoundingBox, other.geographicBoundingBox)
                && Objects.equals(boundingBoxes, other.boundingBoxes)
                && Objects.equals(dimensions, other.dimensions)
                && Objects.equals(attribution, other.attribution)
                && Objects.equals(authorityURLs, other.authorityURLs)
                && Objects.equals(identifiers, other.identifiers)
                && Objects.equals(metadataURLs, other.metadataURLs)
                && Objects.equals(dataURLs, other.dataURLs)
                && Objects.equals(featureListURLs, other.featureListURLs)
                && Objects.equals(styles, other.styles)
                && Objects.equals(minScaleDenominator, other.minScaleDenominator)
                && Objects.equals(maxScaleDenominator, other.maxScaleDenominator)
                && Objects.equals(scaleHintMin, other.scaleHintMin)
                && Objects.equals(scaleHintMax, other.scaleHintMax)
                && Objects.equals(layers, other.layers);
    }

    @Override
    public int hashCode() {
        return Objects.hash(queryable, cascaded, opaque, noSubsets, fixedWidth, fixedHeight, name, title, abstractText, keywords, crs, geographicBoundingBox, boundingBoxes, dimensions, attribution, authorityURLs, identifiers, metadataURLs, dataURLs, featureListURLs, styles, minScaleDenominator, maxScaleDenominator, scaleHintMin, scaleHintMax, layers);
    }

    @Override
    public String toString() {
        return "Layer[queryable=" + queryable + ", cascaded=" + cascaded + ", opaque=" + opaque + ", noSubsets=" + noSubsets + ", fixedWidth=" + fixedWidth + ", fixedHeight=" + fixedHeight + ", name=" + name + ", title=" + title + ", abstractText=" + abstractText + ", keywords=" + keywords + ", crs=" + crs + ", geographicBoundingBox=" + geographicBoundingBox + ", boundingBoxes=" + boundingBoxes + ", dimensions=" + dimensions + ", attribution=" + attribution + ", authorityURLs=" + authorityURLs + ", identifiers=" + identifiers + ", metadataURLs=" + metadataURLs + ", dataURLs=" + dataURLs + ", featureListURLs=" + featureListURLs + ", styles=" + styles + ", minScaleDenominator=" + minScaleDenominator + ", maxScaleDenominator=" + maxScaleDenominator + ", scaleHintMin=" + scaleHintMin + ", scaleHintMax=" + scaleHintMax + ", layers=" + layers + "]";
    }
}
