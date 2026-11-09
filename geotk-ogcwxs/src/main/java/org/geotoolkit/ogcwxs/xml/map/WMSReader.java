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
 *}</pre>
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class WMSReader implements AutoCloseable {

    private final XMLStreamReader reader;
    private final InputStream input;
    private final WMSVersion version;
    private final AbstractWMSReader delegate;

    /**
     * Opens a document and detects its version.
     *
     * @param in the document, closed by {@link #close()}
     * @throws XMLStreamException if the document is not well-formed or has no root element
     */
    public WMSReader(InputStream in) throws XMLStreamException {
        this(inputFactory().createXMLStreamReader(in), in);
    }

    /**
     * Wraps a stream and detects its version. The stream is positioned on its root element.
     *
     * @param reader the stream, closed by {@link #close()}
     * @throws IllegalArgumentException if the stream cannot be read up to its root element
     */
    public WMSReader(XMLStreamReader reader) {
        this(reader, null);
    }

    private WMSReader(XMLStreamReader reader, InputStream in) {
        this.reader = reader;
        this.input = in;
        try {
            while (reader.getEventType() != XMLStreamConstants.START_ELEMENT) {
                if (!reader.hasNext()) throw new XMLStreamException("No root element");
                reader.next();
            }
        } catch (XMLStreamException e) {
            throw new IllegalArgumentException(e);
        }
        final String root = reader.getLocalName();
        if (WMT_MS_CAPABILITIES.equals(root)) {
            version = WMSVersion.v111;
            delegate = null;                    // Reader of 1.1.1 documents not implemented yet.
        } else if (WMS_CAPABILITIES.equals(root)) {
            version = WMSVersion.v130;
            delegate = new WMS130Reader(reader);
        } else if (SERVICE_EXCEPTION_REPORT.equals(root)) {
            version = WMSVersion.fromCode(reader.getAttributeValue(null, VERSION));
            delegate = null;
        } else {
            throw new IllegalArgumentException("Not a WMS document: " + root);
        }
    }

    /**
     * Factory of secured stream readers: no DTD, no external entities, adjacent text coalesced.
     */
    static XMLInputFactory inputFactory() {
        XMLInputFactory f = XMLInputFactory.newFactory();
        f.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        f.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        f.setProperty(XMLInputFactory.IS_COALESCING, true);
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
        if (delegate == null) {
            if (WMSVersion.v111 == version) throw new UnsupportedOperationException("WMS 1.1.1 not supported yet");
            throw new WMSServiceException(readExceptionReport());
        }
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
     * @return the report
     * @throws XMLStreamException if the document is not well-formed
     */
    public ServiceExceptionReport readExceptionReport() throws XMLStreamException {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Closes the stream, and the underlying input if it was given to the constructor. */
    @Override
    public void close() {
        try {
            reader.close();
            if (input != null) input.close();
        } catch (XMLStreamException e) {
            throw new IllegalStateException(e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
