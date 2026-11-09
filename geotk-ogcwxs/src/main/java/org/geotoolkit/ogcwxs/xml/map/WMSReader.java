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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.ServiceExceptionReport;
import org.geotoolkit.ogcwxs.dto.map.WMSServiceException;
import static org.geotoolkit.ogcwxs.xml.map.WMSTags.*;

/**
 * Reads WMS documents (capabilities and service exception reports) of any supported version.
 * The version is detected from the root element, then the work is delegated to a per-version reader.
 *
 * <blockquote><q>
 * All service metadata shall include a protocol version number and shall comply with the XML DTD or Schema
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=10">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * <p>Example:</p>
 * <pre>try (WMSReader r = new WMSReader(in)) {
 *    Capabilities c = r.readCapabilities();
 * }</pre>
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class WMSReader implements AutoCloseable {

    /** Result of the inspection of the root element. */
    private record Root(XMLStreamReader reader, WMSVersion version, AbstractWMSReader delegate, boolean report) {}

    private final XMLStreamReader reader;
    private final InputStream input;
    private final WMSVersion version;
    private final AbstractWMSReader delegate;
    private final boolean report;

    /**
     * Opens a document and detects its version.
     *
     * @param in the document, closed by {@link #close()}
     * @throws XMLStreamException if the document is not well-formed or is not a WMS document
     */
    public WMSReader(InputStream in) throws XMLStreamException {
        this(open(in), in);
    }

    /**
     * Wraps a stream and detects its version. The stream is positioned on its root element.
     *
     * @param reader the stream, closed by {@link #close()}
     * @throws IllegalArgumentException if the stream cannot be read up to its root element or is not a WMS document
     */
    public WMSReader(XMLStreamReader reader) {
        this(wrap(reader), null);
    }

    private WMSReader(Root root, InputStream in) {
        this.reader = root.reader();
        this.input = in;
        this.version = root.version();
        this.delegate = root.delegate();
        this.report = root.report();
    }

    private static Root open(InputStream in) throws XMLStreamException {
        XMLStreamReader r = null;
        try {
            r = inputFactory().createXMLStreamReader(in);
            return detect(r);
        } catch (XMLStreamException | RuntimeException e) {
            try {
                if (r != null) r.close();
            } catch (XMLStreamException s) {
                e.addSuppressed(s);
            }
            try {
                in.close();
            } catch (IOException s) {
                e.addSuppressed(s);
            }
            throw e;
        }
    }

    private static Root wrap(XMLStreamReader reader) {
        try {
            return detect(reader);
        } catch (XMLStreamException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static Root detect(XMLStreamReader reader) throws XMLStreamException {
        while (reader.getEventType() != XMLStreamConstants.START_ELEMENT) {
            if (!reader.hasNext()) throw new XMLStreamException("No root element", reader.getLocation());
            reader.next();
        }
        final String root = reader.getLocalName();
        final String ns = reader.getNamespaceURI() == null ? "" : reader.getNamespaceURI();
        if (WMT_MS_CAPABILITIES.equals(root) && ns.isEmpty()) {
            return new Root(reader, WMSVersion.v111, new WMS111Reader(reader), false);
        } else if (WMS_CAPABILITIES.equals(root) && WMS.equals(ns)) {
            return new Root(reader, WMSVersion.v130, new WMS130Reader(reader), false);
        } else if (SERVICE_EXCEPTION_REPORT.equals(root)) {
            // the delegate is only a carrier of the shared reading code, the namespace is chosen in readExceptionReport()
            return new Root(reader, WMSVersion.fromCode(reader.getAttributeValue(null, VERSION)), new WMS130Reader(reader), true);
        }
        throw new XMLStreamException("Not a WMS document: " + root, reader.getLocation());
    }

    /**
     * Factory of secured stream readers. The internal DTD subset is processed, because MapServer declares
     * the INSPIRE namespaces of WMS 1.1.1 documents only through {@code #FIXED} attributes in it.
     * The external DTD is never loaded (resolved to an empty stream), external entities are refused,
     * and entity expansion stays bounded by the parser limits. Adjacent text is coalesced.
     */
    static XMLInputFactory inputFactory() {
        XMLInputFactory f = XMLInputFactory.newFactory();
        f.setProperty(XMLInputFactory.SUPPORT_DTD, true);
        f.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        f.setProperty(XMLInputFactory.IS_COALESCING, true);
        f.setXMLResolver((publicId, systemId, baseURI, namespace) -> new ByteArrayInputStream(new byte[0]));
        return f;
    }

    /**
     * Gets the version of the document, detected from its root element.
     *
     * <blockquote><q>
     * The version number shall appear in at least two places: in the service metadata and in the parameter
     * list of client requests to a server.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=10">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @return the version, {@code null} for an exception report of an unknown version
     */
    public WMSVersion getVersion() {
        return version;
    }

    /**
     * Reads a capabilities document.
     *
     * <blockquote><q>
     * The purpose of the mandatory GetCapabilities operation is to obtain service metadata, which is a machine-
     * readable (and human-readable) description of the server’s information content and acceptable request parameter
     * values.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=21">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @return the capabilities
     * @throws XMLStreamException if the document is not well-formed
     * @throws WMSServiceException if the document is a service exception report
     */
    public Capabilities readCapabilities() throws XMLStreamException, WMSServiceException {
        if (report) throw new WMSServiceException(readExceptionReport());
        return delegate.readCapabilities();
    }

    /**
     * Reads a service exception report.
     *
     * <blockquote><q>
     * Upon receiving a request that is invalid according to this International Standard, the server shall issue a service
     * exception report.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=20">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * <p>The {@code ServiceException} elements are matched by local name, in any namespace.
     * The message is trimmed.</p>
     *
     * @return the report
     * @throws XMLStreamException if the document is not well-formed or is not a service exception report
     */
    public ServiceExceptionReport readExceptionReport() throws XMLStreamException {
        if (!report) throw new XMLStreamException("Not a service exception report", reader.getLocation());
        return delegate.readExceptionReport();
    }

    /** Closes the stream, and the underlying input if it was given to the constructor. */
    @Override
    public void close() {
        try {
            reader.close();
        } catch (XMLStreamException e) {
            throw new IllegalStateException(e);
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }
    }
}
