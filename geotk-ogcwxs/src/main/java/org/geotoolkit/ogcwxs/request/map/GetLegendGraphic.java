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

import java.util.Map;
import org.geotoolkit.ogcwxs.request.RequestParameters;
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;

/**
 * To retrieve a legend graphic image for a layer.
 *
 * @author Johann Sorel (Geomatys)
 */
public final class GetLegendGraphic extends RequestParameters {

    private WMSVersion version;
    private String layer;
    private String style;
    private String format = "image/png";
    private Integer width;
    private Integer height;
    private String sld;
    private String sldBody;
    private String sldVersion;
    private String rule;
    private Double scale;
    private String exceptions;
    private Map<String, String> dimensions;

    /**
     * Returns the value described in {@link #version(WMSVersion)}.
     *
     * @return the version
     * @see #version(WMSVersion)
     */
    public WMSVersion getVersion() {
        return version;
    }

    /**
     * Sets the value described in {@link #version(WMSVersion)}.
     *
     * @param version the version to set
     * @see #version(WMSVersion)
     */
    public void setVersion(WMSVersion version) {
        this.version = version;
    }

    /**
     * The WMS version to request. Defaults to {@link WMSVersion#v130} if left {@code null}.
     *
     * @param version the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic version(WMSVersion version) {
        setVersion(version);
        return this;
    }

    /**
     * Returns the value described in {@link #layer(String)}.
     *
     * @return the layer
     * @see #layer(String)
     */
    public String getLayer() {
        return layer;
    }

    /**
     * Sets the value described in {@link #layer(String)}.
     *
     * @param layer the layer to set
     * @see #layer(String)
     */
    public void setLayer(String layer) {
        this.layer = layer;
    }

    /**
     * Layer for which a legend is requested. (required)
     *
     * @param layer the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic layer(String layer) {
        setLayer(layer);
        return this;
    }

    /**
     * Returns the value described in {@link #style(String)}.
     *
     * @return the style
     * @see #style(String)
     */
    public String getStyle() {
        return style;
    }

    /**
     * Sets the value described in {@link #style(String)}.
     *
     * @param style the style to set
     * @see #style(String)
     */
    public void setStyle(String style) {
        this.style = style;
    }

    /**
     * Style of the layer for which a legend is requested. Leave {@code null} to use the default style.
     * (optional)
     *
     * @param style the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic style(String style) {
        setStyle(style);
        return this;
    }

    /**
     * Returns the value described in {@link #format(String)}.
     *
     * @return the format
     * @see #format(String)
     */
    public String getFormat() {
        return format;
    }

    /**
     * Sets the value described in {@link #format(String)}.
     *
     * @param format the format to set
     * @see #format(String)
     */
    public void setFormat(String format) {
        this.format = format;
    }

    /**
     * Output mime-type of the legend graphic. (optional, default to "image/png")
     *
     * @param format the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic format(String format) {
        setFormat(format);
        return this;
    }

    /**
     * Returns the value described in {@link #width(Integer)}.
     *
     * @return the width
     * @see #width(Integer)
     */
    public Integer getWidth() {
        return width;
    }

    /**
     * Sets the value described in {@link #width(Integer)}.
     *
     * @param width the width to set
     * @see #width(Integer)
     */
    public void setWidth(Integer width) {
        this.width = width;
    }

    /**
     * Width in pixels of a legend symbol. (optional)
     *
     * @param width the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic width(Integer width) {
        setWidth(width);
        return this;
    }

    /**
     * Returns the value described in {@link #height(Integer)}.
     *
     * @return the height
     * @see #height(Integer)
     */
    public Integer getHeight() {
        return height;
    }

    /**
     * Sets the value described in {@link #height(Integer)}.
     *
     * @param height the height to set
     * @see #height(Integer)
     */
    public void setHeight(Integer height) {
        this.height = height;
    }

    /**
     * Height in pixels of a legend symbol. (optional)
     *
     * @param height the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic height(Integer height) {
        setHeight(height);
        return this;
    }

    /**
     * Returns the value described in {@link #sld(String)}.
     *
     * @return the sld
     * @see #sld(String)
     */
    public String getSld() {
        return sld;
    }

    /**
     * Sets the value described in {@link #sld(String)}.
     *
     * @param sld the sld to set
     * @see #sld(String)
     */
    public void setSld(String sld) {
        this.sld = sld;
    }

    /**
     * URL of a Styled Layer Descriptor document to apply. Mutually exclusive with {@link #getSldBody()}
     * and {@link #getStyle()}. (optional)
     *
     * @param sld the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic sld(String sld) {
        setSld(sld);
        return this;
    }

    /**
     * Returns the value described in {@link #sldBody(String)}.
     *
     * @return the sldBody
     * @see #sldBody(String)
     */
    public String getSldBody() {
        return sldBody;
    }

    /**
     * Sets the value described in {@link #sldBody(String)}.
     *
     * @param sldBody the sldBody to set
     * @see #sldBody(String)
     */
    public void setSldBody(String sldBody) {
        this.sldBody = sldBody;
    }

    /**
     * Inline Styled Layer Descriptor document to apply. Takes precedence over {@link #getSld()} and
     * {@link #getStyle()}. (optional)
     *
     * @param sldBody the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic sldBody(String sldBody) {
        setSldBody(sldBody);
        return this;
    }

    /**
     * Returns the value described in {@link #sldVersion(String)}.
     *
     * @return the sldVersion
     * @see #sldVersion(String)
     */
    public String getSldVersion() {
        return sldVersion;
    }

    /**
     * Sets the value described in {@link #sldVersion(String)}.
     *
     * @param sldVersion the sldVersion to set
     * @see #sldVersion(String)
     */
    public void setSldVersion(String sldVersion) {
        this.sldVersion = sldVersion;
    }

    /**
     * Version of the SLD document referenced by {@link #getSld()} or {@link #getSldBody()}. (optional)
     *
     * @param sldVersion the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic sldVersion(String sldVersion) {
        setSldVersion(sldVersion);
        return this;
    }

    /**
     * Returns the value described in {@link #rule(String)}.
     *
     * @return the rule
     * @see #rule(String)
     */
    public String getRule() {
        return rule;
    }

    /**
     * Sets the value described in {@link #rule(String)}.
     *
     * @param rule the rule to set
     * @see #rule(String)
     */
    public void setRule(String rule) {
        this.rule = rule;
    }

    /**
     * Name of a single rule of the style to draw in the legend. (optional)
     *
     * @param rule the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic rule(String rule) {
        setRule(rule);
        return this;
    }

    /**
     * Returns the value described in {@link #scale(Double)}.
     *
     * @return the scale
     * @see #scale(Double)
     */
    public Double getScale() {
        return scale;
    }

    /**
     * Sets the value described in {@link #scale(Double)}.
     *
     * @param scale the scale to set
     * @see #scale(Double)
     */
    public void setScale(Double scale) {
        this.scale = scale;
    }

    /**
     * Scale denominator for which the legend should be representative, used to select the matching
     * rule(s) of scale-dependent styles. (optional)
     *
     * @param scale the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic scale(Double scale) {
        setScale(scale);
        return this;
    }

    /**
     * Returns the value described in {@link #exceptions(String)}.
     *
     * @return the exceptions
     * @see #exceptions(String)
     */
    public String getExceptions() {
        return exceptions;
    }

    /**
     * Sets the value described in {@link #exceptions(String)}.
     *
     * @param exceptions the exceptions to set
     * @see #exceptions(String)
     */
    public void setExceptions(String exceptions) {
        this.exceptions = exceptions;
    }

    /**
     * Format in which to report exceptions. Its accepted values depend on the requested
     * {@link #getVersion()} : short tokens such as {@code "XML"}, {@code "INIMAGE"} or {@code "BLANK"} for
     * 1.3.0, versus mime-types such as {@code "application/vnd.ogc.se_xml"} for earlier versions.
     * (optional)
     *
     * @param exceptions the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic exceptions(String exceptions) {
        setExceptions(exceptions);
        return this;
    }

    /**
     * Returns the value described in {@link #dimensions(Map)}.
     *
     * @return the dimensions
     * @see #dimensions(Map)
     */
    public Map<String, String> getDimensions() {
        return dimensions;
    }

    /**
     * Sets the value described in {@link #dimensions(Map)}.
     *
     * @param dimensions the dimensions to set
     * @see #dimensions(Map)
     */
    public void setDimensions(Map<String, String> dimensions) {
        this.dimensions = dimensions;
    }

    /**
     * Additional vendor-specific dimensions to request, as {@code DIM_xxx} parameter name (without the
     * {@code DIM_} prefix) to value. (optional)
     *
     * @param dimensions the value to set
     * @return this, for chaining
     */
    public GetLegendGraphic dimensions(Map<String, String> dimensions) {
        setDimensions(dimensions);
        return this;
    }
}
