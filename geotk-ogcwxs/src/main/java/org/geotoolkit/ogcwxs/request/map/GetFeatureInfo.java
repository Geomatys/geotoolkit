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

import java.util.List;

/**
 * To retrieve information about features shown on a map produced by an equivalent {@link GetMap}
 * request, at a given pixel location.
 *
 * @author Johann Sorel (Geomatys)
 */
public final class GetFeatureInfo extends GetMap {

    private List<String> queryLayers;
    private Integer x;
    private Integer y;
    private String infoFormat;
    private Integer featureCount;

    /**
     * Returns the value described in {@link #queryLayers(List)}.
     *
     * @return the queryLayers
     * @see #queryLayers(List)
     */
    public List<String> getQueryLayers() {
        return queryLayers;
    }

    /**
     * Sets the value described in {@link #queryLayers(List)}.
     *
     * @param queryLayers the queryLayers to set
     * @see #queryLayers(List)
     */
    public void setQueryLayers(List<String> queryLayers) {
        this.queryLayers = queryLayers;
    }

    /**
     * Layer(s) to query, amongst the ones requested by {@link #getLayers()}. (required)
     * <blockquote><q>The mandatory QUERY_LAYERS parameter states the map layer(s) from which feature information is desired to be retrieved. Its value is a comma-separated list of one or more map layers.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=39">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>It shall contain at least one layer name, but may contain fewer layers than the original GetMap request.</li>
     * </ul>
     *
     * @param queryLayers the value to set
     * @return this, for chaining
     */
    public GetFeatureInfo queryLayers(List<String> queryLayers) {
        setQueryLayers(queryLayers);
        return this;
    }

    /**
     * Returns the value described in {@link #x(Integer)}.
     *
     * @return the x
     * @see #x(Integer)
     */
    public Integer getX() {
        return x;
    }

    /**
     * Sets the value described in {@link #x(Integer)}.
     *
     * @param x the x to set
     * @see #x(Integer)
     */
    public void setX(Integer x) {
        this.x = x;
    }

    /**
     * Pixel column, on the map image, to query. (required)
     * <blockquote><q>The mandatory I and J request parameters are integers that indicate a point of interest on the map that was produced by the embedded GetMap request (the &ldquo;map request part&rdquo; described in 7.4.3.3).</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=40">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>The value shall be between 0 and the maximum value of the i axis.</li>
     *   <li>The point I=0, J=0 indicates the pixel at the upper left corner of the map; I increases to the right.</li>
     *   <li>Sent as {@code I} for WMS 1.3.0 and as {@code X} for WMS 1.1.1.</li>
     * </ul>
     *
     * @param x the value to set
     * @return this, for chaining
     */
    public GetFeatureInfo x(Integer x) {
        setX(x);
        return this;
    }

    /**
     * Returns the value described in {@link #y(Integer)}.
     *
     * @return the y
     * @see #y(Integer)
     */
    public Integer getY() {
        return y;
    }

    /**
     * Sets the value described in {@link #y(Integer)}.
     *
     * @param y the y to set
     * @see #y(Integer)
     */
    public void setY(Integer y) {
        this.y = y;
    }

    /**
     * Pixel row, on the map image, to query. (required)
     * <blockquote><q>The mandatory I and J request parameters are integers that indicate a point of interest on the map that was produced by the embedded GetMap request (the &ldquo;map request part&rdquo; described in 7.4.3.3).</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=40">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>The value shall be between 0 and the maximum value of the j axis.</li>
     *   <li>The point I=0, J=0 indicates the pixel at the upper left corner of the map; J increases downward.</li>
     *   <li>Sent as {@code J} for WMS 1.3.0 and as {@code Y} for WMS 1.1.1.</li>
     * </ul>
     *
     * @param y the value to set
     * @return this, for chaining
     */
    public GetFeatureInfo y(Integer y) {
        setY(y);
        return this;
    }

    /**
     * Returns the value described in {@link #infoFormat(String)}.
     *
     * @return the infoFormat
     * @see #infoFormat(String)
     */
    public String getInfoFormat() {
        return infoFormat;
    }

    /**
     * Sets the value described in {@link #infoFormat(String)}.
     *
     * @param infoFormat the infoFormat to set
     * @see #infoFormat(String)
     */
    public void setInfoFormat(String infoFormat) {
        this.infoFormat = infoFormat;
    }

    /**
     * Mime-type expected for the returned feature information. (required)
     * <blockquote><q>The mandatory INFO_FORMAT parameter indicates what format to use when returning the feature information.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=40">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <pre>
     * INFO_FORMAT=text/xml
     * </pre>
     *
     * @param infoFormat the value to set
     * @return this, for chaining
     */
    public GetFeatureInfo infoFormat(String infoFormat) {
        setInfoFormat(infoFormat);
        return this;
    }

    /**
     * Returns the value described in {@link #featureCount(Integer)}.
     *
     * @return the featureCount
     * @see #featureCount(Integer)
     */
    public Integer getFeatureCount() {
        return featureCount;
    }

    /**
     * Sets the value described in {@link #featureCount(Integer)}.
     *
     * @param featureCount the featureCount to set
     * @see #featureCount(Integer)
     */
    public void setFeatureCount(Integer featureCount) {
        this.featureCount = featureCount;
    }

    /**
     * Maximum number of features to return, across all query layers. (optional)
     * <blockquote><q>The optional FEATURE_COUNT parameter states the maximum number of features per layer for which feature information shall be returned. Its value is a positive integer. The default value is 1 if this parameter is omitted or is other than a positive integer.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=40">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param featureCount the value to set
     * @return this, for chaining
     */
    public GetFeatureInfo featureCount(Integer featureCount) {
        setFeatureCount(featureCount);
        return this;
    }

}
