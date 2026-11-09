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
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;

/**
 * The {@code <Capability>} element: operations, exception formats, extensions and layers.
 *
 * <blockquote><q>
 * The &lt;Capability&gt; element of the service metadata names the actual operations that are
 * supported by the server, the output formats offered for those operations, and the URL prefix for
 * each operation.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #operations(List)
 * @see #exceptionFormats(List)
 * @see #extendedCapabilities(List)
 * @see #extensionsVersion(WMSVersion)
 * @see #layer(Layer)
 */
public final class Capability {

    private List<Operation> operations = new ArrayList<>();
    private List<String> exceptionFormats = new ArrayList<>();
    private List<org.w3c.dom.Element> extendedCapabilities = new ArrayList<>();
    private WMSVersion extensionsVersion;
    private Layer layer;

    public Capability() {
    }

    /**
     * Gets the live list of {@link #operations(List) operations}, never {@code null}.
     *
     * @return the value of {@code operations}
     * @see #operations(List)
     */
    public List<Operation> getOperations() {
        return operations;
    }

    /**
     * Replaces {@link #operations(List) operations}; {@code null} is stored as an empty list.
     *
     * @param operations the value to set
     * @see #operations(List)
     */
    public void setOperations(List<Operation> operations) {
        this.operations = operations == null ? new ArrayList<>() : operations;
    }

    /**
     * Operations offered, in document order.
     *
     * <blockquote><q>
     * The &lt;Capability&gt; element of the service metadata names the actual operations that are
     * supported by the server, the output formats offered for those operations, and the URL prefix for
     * each operation.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param operations the value to set
     * @return this instance
     * @see #getOperations()
     * @see #setOperations(List)
     */
    public Capability operations(List<Operation> operations) {
        setOperations(operations);
        return this;
    }

    /**
     * Gets the live list of {@link #exceptionFormats(List) exceptionFormats}, never {@code null}.
     *
     * @return the value of {@code exceptionFormats}
     * @see #exceptionFormats(List)
     */
    public List<String> getExceptionFormats() {
        return exceptionFormats;
    }

    /**
     * Replaces {@link #exceptionFormats(List) exceptionFormats}; {@code null} is stored as an empty list.
     *
     * @param exceptionFormats the value to set
     * @see #exceptionFormats(List)
     */
    public void setExceptionFormats(List<String> exceptionFormats) {
        this.exceptionFormats = exceptionFormats == null ? new ArrayList<>() : exceptionFormats;
    }

    /**
     * Exception formats supported, e.g. {@code XML}.
     *
     * <blockquote><q>
     * Errors are reported using service exception XML, as specified in E.2. This is the default exception
     * format if none is specified in the request.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=37">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param exceptionFormats the value to set
     * @return this instance
     * @see #getExceptionFormats()
     * @see #setExceptionFormats(List)
     */
    public Capability exceptionFormats(List<String> exceptionFormats) {
        setExceptionFormats(exceptionFormats);
        return this;
    }

    /**
     * Gets the live list of {@link #extendedCapabilities(List) extendedCapabilities}, never {@code null}.
     *
     * @return the value of {@code extendedCapabilities}
     * @see #extendedCapabilities(List)
     */
    public List<org.w3c.dom.Element> getExtendedCapabilities() {
        return extendedCapabilities;
    }

    /**
     * Replaces {@link #extendedCapabilities(List) extendedCapabilities}; {@code null} is stored as an empty list.
     *
     * @param extendedCapabilities the value to set
     * @see #extendedCapabilities(List)
     */
    public void setExtendedCapabilities(List<org.w3c.dom.Element> extendedCapabilities) {
        this.extendedCapabilities = extendedCapabilities == null ? new ArrayList<>() : extendedCapabilities;
    }

    /**
     * Raw {@code _ExtendedCapabilities} instances.
     *
     * <blockquote><q>
     * Extended capabilities provide additional metadata about the service, and may or may not enable
     * optional new parameters to be included in operation requests.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=20">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Kept as DOM elements. Written back only when the target version equals {@link #extensionsVersion(WMSVersion)}.</li>
     * </ul>
     *
     * @param extendedCapabilities the value to set
     * @return this instance
     * @see #getExtendedCapabilities()
     * @see #setExtendedCapabilities(List)
     */
    public Capability extendedCapabilities(List<org.w3c.dom.Element> extendedCapabilities) {
        setExtendedCapabilities(extendedCapabilities);
        return this;
    }

    /**
     * Gets {@link #extensionsVersion(WMSVersion) extensionsVersion}.
     *
     * @return the value of {@code extensionsVersion}
     * @see #extensionsVersion(WMSVersion)
     */
    public WMSVersion getExtensionsVersion() {
        return extensionsVersion;
    }

    /**
     * Sets {@link #extensionsVersion(WMSVersion) extensionsVersion}.
     *
     * @param extensionsVersion the value to set
     * @see #extensionsVersion(WMSVersion)
     */
    public void setExtensionsVersion(WMSVersion extensionsVersion) {
        this.extensionsVersion = extensionsVersion;
    }

    /**
     * The version of the document the extended capabilities were read from. Not defined by the specification.
     *
     * @param extensionsVersion the value to set
     * @return this instance
     * @see #getExtensionsVersion()
     * @see #setExtensionsVersion(WMSVersion)
     */
    public Capability extensionsVersion(WMSVersion extensionsVersion) {
        setExtensionsVersion(extensionsVersion);
        return this;
    }

    /**
     * Gets {@link #layer(Layer) layer}.
     *
     * @return the value of {@code layer}
     * @see #layer(Layer)
     */
    public Layer getLayer() {
        return layer;
    }

    /**
     * Sets {@link #layer(Layer) layer}.
     *
     * @param layer the value to set
     * @see #layer(Layer)
     */
    public void setLayer(Layer layer) {
        this.layer = layer;
    }

    /**
     * The root layer.
     *
     * <blockquote><q>
     * Each available map is advertised by a &lt;Layer&gt; element in the service metadata.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=24">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>The root of the layer tree, children are in {@link Layer#getLayers()}.</li>
     * </ul>
     *
     * @param layer the value to set
     * @return this instance
     * @see #getLayer()
     * @see #setLayer(Layer)
     */
    public Capability layer(Layer layer) {
        setLayer(layer);
        return this;
    }


    private static boolean sameNodes(List<org.w3c.dom.Element> a, List<org.w3c.dom.Element> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (!a.get(i).isEqualNode(b.get(i))) return false;
        }
        return true;
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Capability other = (Capability) obj;
        return Objects.equals(operations, other.operations)
                && Objects.equals(exceptionFormats, other.exceptionFormats)
                && sameNodes(extendedCapabilities, other.extendedCapabilities)
                && Objects.equals(extensionsVersion, other.extensionsVersion)
                && Objects.equals(layer, other.layer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(operations, exceptionFormats, extendedCapabilities.size(), extensionsVersion, layer);
    }

    @Override
    public String toString() {
        return "Capability[operations=" + operations + ", exceptionFormats=" + exceptionFormats + ", extendedCapabilities=" + extendedCapabilities + ", extensionsVersion=" + extensionsVersion + ", layer=" + layer + "]";
    }
}
