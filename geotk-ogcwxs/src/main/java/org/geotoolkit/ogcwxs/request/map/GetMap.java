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

import java.awt.Color;
import java.util.List;
import java.util.Map;
import org.geotoolkit.ogcwxs.request.RequestParameters;
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;
import org.opengis.geometry.Envelope;

/**
 * To retrieve a rendered map image.
 *
 * @author Johann Sorel (Geomatys)
 */
public class GetMap extends RequestParameters {

    private WMSVersion version;
    private List<String> layers;
    private List<String> styles;
    private Envelope bbox;
    private Integer width;
    private Integer height;
    private String format = "image/png";
    private Boolean transparent;
    private Color bgColor;
    private String exceptions;
    private String sld;
    private String sldBody;
    private String sldVersion;
    private Double elevation;
    private String time;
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
     * <blockquote><q>The mandatory VERSION parameter is defined in 6.9.1. The value &ldquo;1.3.0&rdquo; shall be used for GetMap requests that comply with this International Standard.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=33">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param version the value to set
     * @return this, for chaining
     */
    public GetMap version(WMSVersion version) {
        setVersion(version);
        return this;
    }

    /**
     * Returns the value described in {@link #layers(List)}.
     *
     * @return the layers
     * @see #layers(List)
     */
    public List<String> getLayers() {
        return layers;
    }

    /**
     * Sets the value described in {@link #layers(List)}.
     *
     * @param layers the layers to set
     * @see #layers(List)
     */
    public void setLayers(List<String> layers) {
        this.layers = layers;
    }

    /**
     * Layer(s) to display on the map. (required)
     * <blockquote><q>The mandatory LAYERS parameter lists the map layer(s) to be returned by this GetMap request. The value of the LAYERS parameter is a comma-separated list of one or more valid layer names.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=33">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>Allowed layer names are the character data content of any &lt;Layer&gt;&lt;Name&gt; element in the service metadata.</li>
     *   <li>The leftmost layer is drawn bottommost, the next one over that, and so on.</li>
     * </ul>
     *
     * @param layers the value to set
     * @return this, for chaining
     */
    public GetMap layers(List<String> layers) {
        setLayers(layers);
        return this;
    }

    /**
     * Returns the value described in {@link #styles(List)}.
     *
     * @return the styles
     * @see #styles(List)
     */
    public List<String> getStyles() {
        return styles;
    }

    /**
     * Sets the value described in {@link #styles(List)}.
     *
     * @param styles the styles to set
     * @see #styles(List)
     */
    public void setStyles(List<String> styles) {
        this.styles = styles;
    }

    /**
     * Rendering style(s) to apply, one per requested layer. Leave {@code null} or empty to use the
     * default style of each layer. (optional)
     * <blockquote><q>The mandatory STYLES parameter lists the style in which each layer is to be rendered. The value of the STYLES parameter is a comma-separated list of one or more valid style names.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=34">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>There is a one-to-one correspondence between the values in LAYERS and the values in STYLES.</li>
     *   <li>A client may request the default style using a null value (as in STYLES=).</li>
     *   <li>If several layers are requested with a mixture of named and default styles, STYLES includes null values between commas.</li>
     * </ul>
     * <pre>
     * STYLES=style1,,style2,,
     * </pre>
     *
     * @param styles the value to set
     * @return this, for chaining
     */
    public GetMap styles(List<String> styles) {
        setStyles(styles);
        return this;
    }

    /**
     * Returns the value described in {@link #bbox(Envelope)}.
     *
     * @return the bbox
     * @see #bbox(Envelope)
     */
    public Envelope getBbox() {
        return bbox;
    }

    /**
     * Sets the value described in {@link #bbox(Envelope)}.
     *
     * @param bbox the bbox to set
     * @see #bbox(Envelope)
     */
    public void setBbox(Envelope bbox) {
        this.bbox = bbox;
    }

    /**
     * Bounding box of the requested map, carrying its coordinate reference system. Only its first two
     * dimensions are used, as {@code minx,miny,maxx,maxy}; elevation and time are set through
     * {@link #getElevation()} and {@link #getTime()}. The axis order must already match what is expected
     * by {@link #getVersion()} : longitude/easting first for versions prior to 1.3.0, or the
     * authority-defined axis order of the CRS for 1.3.0 (e.g. latitude before longitude for
     * {@code EPSG:4326}). (required)
     * <blockquote><q>These values specify the minimum X, minimum Y, maximum X, and maximum Y values of a region in the Layer CRS of the request. The units, ordering and direction of increment of the x and y axes are as defined by the Layer CRS (see 6.7.3)</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=35">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>An invalid BBOX (minimum X greater than or equal to maximum X, or minimum Y greater than or equal to maximum Y) makes the server throw a service exception.</li>
     * </ul>
     *
     * @param bbox the value to set
     * @return this, for chaining
     */
    public GetMap bbox(Envelope bbox) {
        setBbox(bbox);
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
     * Width in pixels of the returned map. (required)
     * <blockquote><q>The mandatory WIDTH and HEIGHT parameters specify the size in integer pixels of the map to be produced.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=35">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param width the value to set
     * @return this, for chaining
     */
    public GetMap width(Integer width) {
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
     * Height in pixels of the returned map. (required)
     * <blockquote><q>The mandatory WIDTH and HEIGHT parameters specify the size in integer pixels of the map to be produced.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=35">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param height the value to set
     * @return this, for chaining
     */
    public GetMap height(Integer height) {
        setHeight(height);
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
     * Output mime-type of the map. (optional, default to "image/png")
     * <blockquote><q>The mandatory FORMAT parameter states the desired format of the map. Supported values for a GetMap request on a WMS server are listed in one or more &lt;Request&gt;&lt;GetMap&gt;&lt;Format&gt; elements of its service metadata.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=35">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param format the value to set
     * @return this, for chaining
     */
    public GetMap format(String format) {
        setFormat(format);
        return this;
    }

    /**
     * Returns the value described in {@link #transparent(Boolean)}.
     *
     * @return the transparent
     * @see #transparent(Boolean)
     */
    public Boolean getTransparent() {
        return transparent;
    }

    /**
     * Sets the value described in {@link #transparent(Boolean)}.
     *
     * @param transparent the transparent to set
     * @see #transparent(Boolean)
     */
    public void setTransparent(Boolean transparent) {
        this.transparent = transparent;
    }

    /**
     * Whether the background of the map should be transparent. (optional)
     * <blockquote><q>The optional TRANSPARENT parameter specifies whether the map background is to be made transparent or not. TRANSPARENT can take on two values, "TRUE" or "FALSE". The default value is FALSE if this parameter is absent from the request.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=36">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param transparent the value to set
     * @return this, for chaining
     */
    public GetMap transparent(Boolean transparent) {
        setTransparent(transparent);
        return this;
    }

    /**
     * Returns the value described in {@link #bgColor(Color)}.
     *
     * @return the bgColor
     * @see #bgColor(Color)
     */
    public Color getBgColor() {
        return bgColor;
    }

    /**
     * Sets the value described in {@link #bgColor(Color)}.
     *
     * @param bgColor the bgColor to set
     * @see #bgColor(Color)
     */
    public void setBgColor(Color bgColor) {
        this.bgColor = bgColor;
    }

    /**
     * Background color of the map. (optional)
     * <blockquote><q>The optional BGCOLOR parameter is a string that specifies the colour to be used as the background (non-data) pixels of the map.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=36">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>The format is 0xRRGGBB, two hexadecimal characters for each of red, green and blue.</li>
     *   <li>The default value is 0xFFFFFF (white) if this parameter is absent from the request.</li>
     * </ul>
     *
     * @param bgColor the value to set
     * @return this, for chaining
     */
    public GetMap bgColor(Color bgColor) {
        setBgColor(bgColor);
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
     * <blockquote><q>The optional EXCEPTIONS parameter is defined in 6.9.4. The default value is &ldquo;XML&rdquo; if this parameter is absent from the request.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=37">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>XML (mandatory): errors are reported using service exception XML.</li>
     *   <li>INIMAGE (optional): the error message is drawn in an object of the requested FORMAT.</li>
     *   <li>BLANK (optional): an object of the requested FORMAT whose content is uniformly "off" is returned.</li>
     * </ul>
     *
     * @param exceptions the value to set
     * @return this, for chaining
     */
    public GetMap exceptions(String exceptions) {
        setExceptions(exceptions);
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
     * and {@link #getStyles()}. (optional)
     *
     * @param sld the value to set
     * @return this, for chaining
     */
    public GetMap sld(String sld) {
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
     * {@link #getStyles()}. (optional)
     *
     * @param sldBody the value to set
     * @return this, for chaining
     */
    public GetMap sldBody(String sldBody) {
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
    public GetMap sldVersion(String sldVersion) {
        setSldVersion(sldVersion);
        return this;
    }

    /**
     * Returns the value described in {@link #elevation(Double)}.
     *
     * @return the elevation
     * @see #elevation(Double)
     */
    public Double getElevation() {
        return elevation;
    }

    /**
     * Sets the value described in {@link #elevation(Double)}.
     *
     * @param elevation the elevation to set
     * @see #elevation(Double)
     */
    public void setElevation(Double elevation) {
        this.elevation = elevation;
    }

    /**
     * Elevation value to request on layers declaring a vertical dimension. (optional)
     * <blockquote><q>The use of Elevation values is specified in 6.7.5 and in Annex C.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=37">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param elevation the value to set
     * @return this, for chaining
     */
    public GetMap elevation(Double elevation) {
        setElevation(elevation);
        return this;
    }

    /**
     * Returns the value described in {@link #time(String)}.
     *
     * @return the time
     * @see #time(String)
     */
    public String getTime() {
        return time;
    }

    /**
     * Sets the value described in {@link #time(String)}.
     *
     * @param time the time to set
     * @see #time(String)
     */
    public void setTime(String time) {
        this.time = time;
    }

    /**
     * Time value or period to request on layers declaring a temporal dimension. (optional)
     * <blockquote><q>The use of Time values is specified in 6.7.6 and in Annexes C and D.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=37">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param time the value to set
     * @return this, for chaining
     */
    public GetMap time(String time) {
        setTime(time);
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
     * <blockquote><q>The use of sample dimension values is specified in 6.7.7 and in Annex C.</q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=37">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param dimensions the value to set
     * @return this, for chaining
     */
    public GetMap dimensions(Map<String, String> dimensions) {
        setDimensions(dimensions);
        return this;
    }

}
