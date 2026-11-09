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
package org.geotoolkit.ogcwxs.xml.map;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.ServiceExceptionReport;

/**
 * Writes WMS documents (capabilities and service exception reports) in a chosen version.
 * The work is delegated to a per-version writer. The version written is the one given to the constructor,
 * not {@link Capabilities#getVersion()}, so a document read in one version can be converted to the other.
 * Raw extensions of the capabilities are written only if they were read from the same version.
 *
 * <p>Bounding box values are written as stored, except when the model is written in a version other than
 * {@link Capabilities#getVersion()}: the boxes of CRSs whose first axis is north or south, such as
 * {@code EPSG:4326}, then get {@code minx}/{@code miny}, {@code maxx}/{@code maxy} and {@code resx}/{@code resy}
 * swapped, since 1.1.1 puts the longitude first and 1.3.0 follows the CRS axis order. Boxes whose CRS cannot be
 * resolved, or of a model without version, are written as stored.
 * Non-finite numbers (for example an overflowing scale denominator) are never written.</p>
 *
 * <blockquote><q>
 * All service metadata shall include a protocol version number and shall comply with the XML DTD or Schema
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=10">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * <p>Example:</p>
 * <pre>try (WMSWriter w = new WMSWriter(out, WMSVersion.v130)) {
 *    w.writeCapabilities(capabilities);
 * }</pre>
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class WMSWriter implements AutoCloseable {

    private final XMLStreamWriter writer;
    private final OutputStream output;
    private final AbstractWMSWriter delegate;

    /**
     * Opens a document in UTF-8.
     *
     * @param out the destination, closed by {@link #close()}
     * @param version the version to write, {@link WMSVersion#v111} or {@link WMSVersion#v130}
     * @throws IllegalArgumentException if the version is {@code null} or {@link WMSVersion#auto}
     * @throws XMLStreamException if the stream cannot be created
     */
    public WMSWriter(OutputStream out, WMSVersion version) throws XMLStreamException {
        this(XMLOutputFactory.newFactory().createXMLStreamWriter(out, "UTF-8"), out, version);
    }

    /**
     * Wraps a stream.
     *
     * @param writer the stream, closed by {@link #close()}
     * @param version the version to write, {@link WMSVersion#v111} or {@link WMSVersion#v130}
     * @throws IllegalArgumentException if the version is {@code null} or {@link WMSVersion#auto}
     */
    public WMSWriter(XMLStreamWriter writer, WMSVersion version) {
        this(writer, null, version);
    }

    private WMSWriter(XMLStreamWriter writer, OutputStream out, WMSVersion version) {
        if (version == null || version == WMSVersion.auto) {
            throw new IllegalArgumentException("A concrete WMS version is required: " + version);
        }
        this.writer = writer;
        this.output = out;
        this.delegate = version == WMSVersion.v130 ? new WMS130Writer(writer) : new WMS111Writer(writer);
    }

    /**
     * Writes a capabilities document.
     *
     * <blockquote><q>
     * The purpose of the mandatory GetCapabilities operation is to obtain service metadata, which is a machine-
     * readable (and human-readable) description of the server’s information content and acceptable request parameter
     * values.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=21">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param c the capabilities
     * @throws XMLStreamException if the stream cannot be written
     */
    public void writeCapabilities(Capabilities c) throws XMLStreamException {
        delegate.writeCapabilities(c);
    }

    /**
     * Writes a service exception report.
     *
     * <blockquote><q>
     * Upon receiving a request that is invalid according to this International Standard, the server shall issue a service
     * exception report.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=20">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * <p>In 1.3.0 the elements are in the {@code http://www.opengis.net/ogc} namespace, in 1.1.1 they have no
     * namespace. If the report has no version, the written version is used.</p>
     *
     * @param r the report
     * @throws XMLStreamException if the stream cannot be written
     */
    public void writeExceptionReport(ServiceExceptionReport r) throws XMLStreamException {
        delegate.writeExceptionReport(r);
    }

    /** Closes the stream, and the underlying output if it was given to the constructor. */
    @Override
    public void close() {
        RuntimeException failure = null;
        try {
            writer.close();
        } catch (XMLStreamException e) {
            failure = new IllegalStateException(e);
        }
        if (output != null) {
            try {
                output.close();
            } catch (IOException e) {
                UncheckedIOException u = new UncheckedIOException(e);
                if (failure == null) failure = u; else failure.addSuppressed(u);
            }
        }
        if (failure != null) throw failure;
    }
}
