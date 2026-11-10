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
 * Root of a WMS capabilities document, for either version 1.1.1 or 1.3.0 (see {@link WMSVersion}).
 *
 * <blockquote><q>
 * The XML document shall contain a root element named WMS_Capabilities in the
 * “http://www.opengis.net/wms” namespace.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=22">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #version(WMSVersion)
 * @see #updateSequence(String)
 * @see #service(Service)
 * @see #capability(Capability)
 */
public final class Capabilities {

    private WMSVersion version;
    private String updateSequence;
    private Service service;
    private Capability capability;

    public Capabilities() {
    }

    /**
     * Gets {@link #version(WMSVersion) version}.
     *
     * @return the value of {@code version}
     * @see #version(WMSVersion)
     */
    public WMSVersion getVersion() {
        return version;
    }

    /**
     * Sets {@link #version(WMSVersion) version}.
     *
     * @param version the value to set
     * @see #version(WMSVersion)
     */
    public void setVersion(WMSVersion version) {
        this.version = version;
    }

    /**
     * The version of the document, {@code null} if unspecified.
     *
     * <blockquote><q>
     * The version number shall appear in at least two places: in the service metadata and in the parameter
     * list of client requests to a server.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=10">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param version the value to set
     * @return this instance
     * @see #getVersion()
     * @see #setVersion(WMSVersion)
     */
    public Capabilities version(WMSVersion version) {
        setVersion(version);
        return this;
    }

    /**
     * Gets {@link #updateSequence(String) updateSequence}.
     *
     * @return the value of {@code updateSequence}
     * @see #updateSequence(String)
     */
    public String getUpdateSequence() {
        return updateSequence;
    }

    /**
     * Sets {@link #updateSequence(String) updateSequence}.
     *
     * @param updateSequence the value to set
     * @see #updateSequence(String)
     */
    public void setUpdateSequence(String updateSequence) {
        this.updateSequence = updateSequence;
    }

    /**
     * Sequence number used for cache consistency.
     *
     * <blockquote><q>
     * The server may include an UpdateSequence value in its service metadata. If present, this value
     * should be increased when changes are made to the Capabilities (e.g. when new maps are added to the
     * service).
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=22">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Integer, ISO 8601 timestamp or any other string, kept as text.</li>
     * </ul>
     *
     * @param updateSequence the value to set
     * @return this instance
     * @see #getUpdateSequence()
     * @see #setUpdateSequence(String)
     */
    public Capabilities updateSequence(String updateSequence) {
        setUpdateSequence(updateSequence);
        return this;
    }

    /**
     * Gets {@link #service(Service) service}.
     *
     * @return the value of {@code service}
     * @see #service(Service)
     */
    public Service getService() {
        return service;
    }

    /**
     * Sets {@link #service(Service) service}.
     *
     * @param service the value to set
     * @see #service(Service)
     */
    public void setService(Service service) {
        this.service = service;
    }

    /**
     * General metadata of the server as a whole.
     *
     * <blockquote><q>
     * The first part of the service metadata is a &lt;Service&gt; element providing general metadata for
     * the server as a whole.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param service the value to set
     * @return this instance
     * @see #getService()
     * @see #setService(Service)
     */
    public Capabilities service(Service service) {
        setService(service);
        return this;
    }

    /**
     * Gets {@link #capability(Capability) capability}.
     *
     * @return the value of {@code capability}
     * @see #capability(Capability)
     */
    public Capability getCapability() {
        return capability;
    }

    /**
     * Sets {@link #capability(Capability) capability}.
     *
     * @param capability the value to set
     * @see #capability(Capability)
     */
    public void setCapability(Capability capability) {
        this.capability = capability;
    }

    /**
     * Operations, exception formats and layers offered by the server.
     *
     * <blockquote><q>
     * The &lt;Capability&gt; element of the service metadata names the actual operations that are
     * supported by the server, the output formats offered for those operations, and the URL prefix for
     * each operation.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param capability the value to set
     * @return this instance
     * @see #getCapability()
     * @see #setCapability(Capability)
     */
    public Capabilities capability(Capability capability) {
        setCapability(capability);
        return this;
    }

    /**
     * Flattens the layer tree depth-first, the root layer included.
     *
     * @return all layers, empty if there is no root layer
     */
    public List<Layer> getLayers() {
        final List<Layer> all = new ArrayList<>();
        if (capability != null && capability.getLayer() != null) {
            collect(capability.getLayer(), all);
        }
        return all;
    }

    private static void collect(Layer layer, List<Layer> into) {
        into.add(layer);
        for (Layer child : layer.getLayers()) {
            collect(child, into);
        }
    }

    /**
     * Finds a layer by name.
     *
     * @param name the layer name
     * @return the first layer with that name, or {@code null} if absent
     */
    public Layer getLayerFromName(String name) {
        if (name == null) return null;
        for (Layer layer : getLayers()) {
            if (name.equals(layer.getName())) return layer;
        }
        return null;
    }

    /**
     * Finds the path from the root layer to the named layer.
     *
     * @param name the layer name
     * @return the layers from the root to the named layer, both included, or an empty list if absent
     */
    public List<Layer> getLayerStackFromName(String name) {
        final List<Layer> stack = new ArrayList<>();
        if (name != null && capability != null && capability.getLayer() != null && find(capability.getLayer(), name, stack)) {
            return stack;
        }
        return new ArrayList<>();
    }

    private static boolean find(Layer layer, String name, List<Layer> stack) {
        stack.add(layer);
        if (name.equals(layer.getName())) return true;
        for (Layer child : layer.getLayers()) {
            if (find(child, name, stack)) return true;
        }
        stack.remove(stack.size() - 1);
        return false;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Capabilities other = (Capabilities) obj;
        return Objects.equals(version, other.version)
                && Objects.equals(updateSequence, other.updateSequence)
                && Objects.equals(service, other.service)
                && Objects.equals(capability, other.capability);
    }

    @Override
    public int hashCode() {
        return Objects.hash(version, updateSequence, service, capability);
    }

    @Override
    public String toString() {
        return "Capabilities[version=" + version + ", updateSequence=" + updateSequence + ", service=" + service + ", capability=" + capability + "]";
    }
}
