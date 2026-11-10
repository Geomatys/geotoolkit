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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import org.apache.sis.referencing.internal.shared.AxisDirections;
import org.geotoolkit.ogcwxs.dto.map.Attribution;
import org.geotoolkit.ogcwxs.dto.map.AuthorityURL;
import org.geotoolkit.ogcwxs.dto.map.BoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.Capability;
import org.geotoolkit.ogcwxs.dto.map.ContactInformation;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.geotoolkit.ogcwxs.dto.map.Operation;
import org.geotoolkit.ogcwxs.dto.map.ResourceURL;
import org.geotoolkit.ogcwxs.dto.map.Service;
import org.geotoolkit.ogcwxs.dto.map.ServiceExceptionItem;
import org.geotoolkit.ogcwxs.dto.map.ServiceExceptionReport;
import org.geotoolkit.ogcwxs.dto.map.Style;
import org.opengis.metadata.Identifier;
import org.opengis.metadata.citation.Citation;
import org.opengis.metadata.identification.Keywords;
import org.opengis.referencing.cs.AxisDirection;
import org.opengis.util.FactoryException;
import org.opengis.util.InternationalString;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import static org.geotoolkit.ogcwxs.xml.map.WMSTags.*;

/**
 * Base of the per-version push writers of WMS capabilities documents. It holds the {@link XMLStreamWriter}
 * and the writing of the blocks shared by the versions. The differences are small hooks, mirroring
 * {@link AbstractWMSReader}: {@link #writeRoot}, {@link #writeServiceExtras}, {@link #startOperation},
 * {@link #writeLayerHead}, {@link #writeDimensions}, {@link #writeScale} and {@link #crsAttribute}.
 *
 * <p>Scalar properties that are {@code null} are omitted. List entries are always written, so an
 * empty keyword gives an empty {@code <Keyword/>}.</p>
 *
 * <blockquote><q>
 * All service metadata shall include a protocol version number and shall comply with the XML DTD or Schema
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=10">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 */
abstract class AbstractWMSWriter {

    /** Size of the diagonal of a standardized rendering pixel (0.28 mm), in metres. */
    static final double DIAGONAL_PIXEL = 0.00028 * Math.sqrt(2);

    private static final String XMLNS = "http://www.w3.org/2000/xmlns/";

    /** The stream, positioned where the next node is written. */
    protected final XMLStreamWriter writer;

    /** Prefix and namespace of the elements of this version; empty for no namespace. */
    private final String prefix;
    private final String namespace;

    /** Whether the document is written in a version other than the one it was read from. */
    private boolean converting;

    /** Per CRS code, whether its first axis is north or south. Cache for the document being written. */
    private final Map<String, Boolean> northFirst = new HashMap<>();

    AbstractWMSWriter(XMLStreamWriter writer, String prefix, String namespace) {
        this.writer = writer;
        this.prefix = prefix;
        this.namespace = namespace;
    }

    /** The version written, which is the version of the extensions that are kept. */
    abstract WMSVersion version();

    /** Starts the root element, with its namespace declarations and its attributes. */
    abstract void writeRoot(Capabilities c) throws XMLStreamException;

    /** Writes the version-specific children of {@code Service}, after {@code AccessConstraints}. */
    void writeServiceExtras(Service s) throws XMLStreamException {
    }

    /** Starts the element of an operation of {@code Request}. */
    void startOperation(String name) throws XMLStreamException {
        start(name);
    }

    /** Writes the CRS and the geographic bounding box of a layer, which come before the bounding boxes. */
    abstract void writeLayerHead(Layer l) throws XMLStreamException;

    /** Writes the dimensions of a layer, which come after the bounding boxes. */
    abstract void writeDimensions(Layer l) throws XMLStreamException;

    /** Writes the scale limits of a layer, which come after the styles. */
    abstract void writeScale(Layer l) throws XMLStreamException;

    /** Name of the CRS attribute of {@code BoundingBox}. */
    abstract String crsAttribute();

    /** Writes the whole document. */
    final void writeCapabilities(Capabilities c) throws XMLStreamException {
        final WMSVersion read = c.getVersion();
        converting = read != null && read != WMSVersion.auto && read != version();
        northFirst.clear();
        writer.writeStartDocument("UTF-8", "1.0");
        writeRoot(c);
        if (c.getService() != null) writeService(c.getService());
        if (c.getCapability() != null) writeCapability(c.getCapability());
        writer.writeEndElement();
        writer.writeEndDocument();
        writer.flush();
    }

    /**
     * Writes a whole service exception report. In 1.3.0 the elements are in the {@code ogc} namespace
     * (default namespace), in 1.1.1 they have none. A report without version gets the written version.
     */
    final void writeExceptionReport(ServiceExceptionReport r) throws XMLStreamException {
        final String ns = version() == WMSVersion.v130 ? OGC : "";
        writer.writeStartDocument("UTF-8", "1.0");
        reportStart(SERVICE_EXCEPTION_REPORT, ns);
        if (!ns.isEmpty()) writer.writeDefaultNamespace(ns);
        writer.writeAttribute(VERSION, r.getVersion() != null ? r.getVersion() : version().getCode());
        for (ServiceExceptionItem e : r.getExceptions()) {
            reportStart(SERVICE_EXCEPTION, ns);
            attr(CODE, e.getCode());
            attr(LOCATOR, e.getLocator());
            if (e.getMessage() != null) writer.writeCharacters(e.getMessage());
            end();
        }
        end();
        writer.writeEndDocument();
        writer.flush();
    }

    private void reportStart(String name, String ns) throws XMLStreamException {
        if (ns.isEmpty()) writer.writeStartElement(name);
        else writer.writeStartElement("", name, ns);
    }

    // ---- Low level helpers ----

    final void start(String name) throws XMLStreamException {
        if (namespace.isEmpty()) writer.writeStartElement(name);
        else writer.writeStartElement(prefix, name, namespace);
    }

    final void end() throws XMLStreamException {
        writer.writeEndElement();
    }

    /** Writes {@code <name>value</name>}, nothing if the value is {@code null}. */
    final void text(String name, Object value) throws XMLStreamException {
        if (value == null || value instanceof Double d && !Double.isFinite(d)) return;   // never write Infinity/NaN
        start(name);
        writer.writeCharacters(value.toString());
        end();
    }

    final void attr(String name, Object value) throws XMLStreamException {
        if (value != null && !(value instanceof Double d && !Double.isFinite(d))) writer.writeAttribute(name, value.toString());
    }

    final void flag(String name, Boolean value) throws XMLStreamException {
        if (value != null) writer.writeAttribute(name, value ? "1" : "0");
    }

    /** Writes the attributes of a bounding box in the form {@code minx, miny, maxx, maxy}. */
    final void box(double minx, double miny, double maxx, double maxy) throws XMLStreamException {
        writer.writeAttribute(MINX, Double.toString(minx));
        writer.writeAttribute(MINY, Double.toString(miny));
        writer.writeAttribute(MAXX, Double.toString(maxx));
        writer.writeAttribute(MAXY, Double.toString(maxy));
    }

    // ---- Blocks shared by both versions ----

    private void writeService(Service s) throws XMLStreamException {
        start(SERVICE);
        text(NAME, s.getName());
        text(TITLE, s.getTitle());
        text(ABSTRACT, s.getAbstract());
        writeKeywordList(s.getKeywords());
        if (s.getOnlineResource() != null) writeOnlineResource(s.getOnlineResource());
        if (s.getContactInformation() != null) writeContactInformation(s.getContactInformation());
        text(FEES, s.getFees());
        text(ACCESS_CONSTRAINTS, s.getAccessConstraints());
        writeServiceExtras(s);
        end();
    }

    private void writeCapability(Capability c) throws XMLStreamException {
        start(CAPABILITY);
        if (!c.getOperations().isEmpty()) {
            start(REQUEST);
            for (Operation op : c.getOperations()) writeOperation(op);
            end();
        }
        if (!c.getExceptionFormats().isEmpty()) {
            start(EXCEPTION);
            for (String f : c.getExceptionFormats()) text(FORMAT, f);
            end();
        }
        if (c.getExtensionsVersion() == version()) {
            for (Element e : c.getExtendedCapabilities()) writeDom(e);
        }
        if (c.getLayer() != null) writeLayer(c.getLayer());
        end();
    }

    private void writeLayer(Layer l) throws XMLStreamException {
        start(LAYER);
        if (l.isQueryable()) attr(QUERYABLE, "1");
        attr(CASCADED, l.getCascaded());
        if (l.isOpaque()) attr(OPAQUE, "1");
        if (l.isNoSubsets()) attr(NO_SUBSETS, "1");
        attr(FIXED_WIDTH, l.getFixedWidth());
        attr(FIXED_HEIGHT, l.getFixedHeight());
        text(NAME, l.getName());
        text(TITLE, l.getTitle());
        text(ABSTRACT, l.getAbstract());
        writeKeywordList(l.getKeywords());
        writeLayerHead(l);
        for (BoundingBox b : l.getBoundingBoxes()) {
            start(BOUNDING_BOX);
            attr(crsAttribute(), b.getCrs());
            if (swapAxes(b.getCrs())) {
                box(b.getMiny(), b.getMinx(), b.getMaxy(), b.getMaxx());
                attr(RESX, b.getResy());
                attr(RESY, b.getResx());
            } else {
                box(b.getMinx(), b.getMiny(), b.getMaxx(), b.getMaxy());
                attr(RESX, b.getResx());
                attr(RESY, b.getResy());
            }
            end();
        }
        writeDimensions(l);
        if (l.getAttribution() != null) writeAttribution(l.getAttribution());
        for (AuthorityURL a : l.getAuthorityURLs()) {
            start(AUTHORITY_URL);
            attr(ATTR_NAME, a.getName());
            if (a.getOnlineResource() != null) writeOnlineResource(a.getOnlineResource());
            end();
        }
        for (Identifier i : l.getIdentifiers()) {
            start(IDENTIFIER);
            attr(AUTHORITY, i.getCodeSpace());
            if (i.getCode() != null) writer.writeCharacters(i.getCode());
            end();
        }
        for (ResourceURL r : l.getMetadataURLs()) writeResourceURL(METADATA_URL, r);
        for (ResourceURL r : l.getDataURLs()) writeResourceURL(DATA_URL, r);
        for (ResourceURL r : l.getFeatureListURLs()) writeResourceURL(FEATURE_LIST_URL, r);
        for (Style s : l.getStyles()) writeStyle(s);
        writeScale(l);
        for (Layer child : l.getLayers()) writeLayer(child);
        end();
    }

    /**
     * Whether the numbers of a bounding box must be swapped: the version changes and the first axis of the CRS
     * is north or south (latitude first in 1.3.0, longitude first in 1.1.1). An unresolved CRS is not swapped.
     */
    private boolean swapAxes(String code) {
        return converting && code != null && northFirst.computeIfAbsent(code, AbstractWMSWriter::isNorthFirst);
    }

    private static boolean isNorthFirst(String code) {
        try {
            AxisDirection d = org.apache.sis.referencing.CRS.forCode(code).getCoordinateSystem().getAxis(0).getDirection();
            return AxisDirections.isColinear(d, AxisDirection.NORTH);
        } catch (FactoryException e) {
            return false;
        }
    }

    /** Flattens the groups, one {@code <Keyword>} per keyword. The vocabulary is written in 1.3.0 only (not in the 1.1.1 DTD). */
    private void writeKeywordList(List<Keywords> groups) throws XMLStreamException {
        if (groups.isEmpty()) return;
        start(KEYWORD_LIST);
        for (Keywords g : groups) {
            final Citation thesaurus = g.getThesaurusName();
            final InternationalString vocabulary = version() == WMSVersion.v130 && thesaurus != null ? thesaurus.getTitle() : null;
            for (InternationalString k : g.getKeywords()) {
                start(KEYWORD);
                attr(VOCABULARY, vocabulary);
                if (k != null) writer.writeCharacters(k.toString());
                end();
            }
        }
        end();
    }

    private void writeContactInformation(ContactInformation c) throws XMLStreamException {
        start(CONTACT_INFORMATION);
        if (c.getContactPerson() != null || c.getContactOrganization() != null) {
            start(CONTACT_PERSON_PRIMARY);
            text(CONTACT_PERSON, c.getContactPerson());
            text(CONTACT_ORGANIZATION, c.getContactOrganization());
            end();
        }
        text(CONTACT_POSITION, c.getContactPosition());
        if (c.getAddressType() != null || c.getAddress() != null || c.getCity() != null
                || c.getStateOrProvince() != null || c.getPostCode() != null || c.getCountry() != null)
        {
            start(CONTACT_ADDRESS);
            text(ADDRESS_TYPE, c.getAddressType());
            text(ADDRESS, c.getAddress());
            text(CITY, c.getCity());
            text(STATE_OR_PROVINCE, c.getStateOrProvince());
            text(POST_CODE, c.getPostCode());
            text(COUNTRY, c.getCountry());
            end();
        }
        text(CONTACT_VOICE_TELEPHONE, c.getVoiceTelephone());
        text(CONTACT_FACSIMILE_TELEPHONE, c.getFacsimileTelephone());
        text(CONTACT_ELECTRONIC_MAIL_ADDRESS, c.getElectronicMailAddress());
        end();
    }

    private void writeOperation(Operation op) throws XMLStreamException {
        startOperation(op.getName());
        for (String f : op.getFormats()) text(FORMAT, f);
        if (op.getGetHref() != null || op.getPostHref() != null) {
            start(DCP_TYPE);
            start(HTTP);
            if (op.getGetHref() != null) {
                start(GET);
                writeOnlineResource(op.getGetHref());
                end();
            }
            if (op.getPostHref() != null) {
                start(POST);
                writeOnlineResource(op.getPostHref());
                end();
            }
            end();
            end();
        }
        end();
    }

    private void writeOnlineResource(String href) throws XMLStreamException {
        start(ONLINE_RESOURCE);
        writer.writeAttribute("xlink", XLINK, TYPE, "simple");
        writer.writeAttribute("xlink", XLINK, HREF, href);
        end();
    }

    private void writeResourceURL(String name, ResourceURL r) throws XMLStreamException {
        start(name);
        attr(TYPE, r.getType());
        attr(WIDTH, r.getWidth());
        attr(HEIGHT, r.getHeight());
        text(FORMAT, r.getFormat());
        if (r.getOnlineResource() != null) writeOnlineResource(r.getOnlineResource());
        end();
    }

    private void writeStyle(Style s) throws XMLStreamException {
        start(STYLE);
        text(NAME, s.getName());
        text(TITLE, s.getTitle());
        text(ABSTRACT, s.getAbstract());
        for (ResourceURL r : s.getLegendURLs()) writeResourceURL(LEGEND_URL, r);
        if (s.getStyleSheetURL() != null) writeResourceURL(STYLE_SHEET_URL, s.getStyleSheetURL());
        if (s.getStyleURL() != null) writeResourceURL(STYLE_URL, s.getStyleURL());
        end();
    }

    private void writeAttribution(Attribution a) throws XMLStreamException {
        start(ATTRIBUTION);
        text(TITLE, a.getTitle());
        if (a.getOnlineResource() != null) writeOnlineResource(a.getOnlineResource());
        if (a.getLogoURL() != null) writeResourceURL(LOGO_URL, a.getLogoURL());
        end();
    }

    // ---- Raw extensions ----

    /**
     * Writes a standalone DOM element and its subtree, with the namespace declarations it carries as attributes.
     */
    private void writeDom(Element e) throws XMLStreamException {
        final String uri = e.getNamespaceURI();
        final String local = e.getLocalName();
        if (uri == null) {
            writer.writeStartElement(local);
        } else {
            final String p = e.getPrefix();
            writer.writeStartElement(p == null ? XMLConstants.DEFAULT_NS_PREFIX : p, local, uri);
        }
        final NamedNodeMap attrs = e.getAttributes();
        for (int i = 0; i < attrs.getLength(); i++) {
            final Node a = attrs.item(i);
            final String auri = a.getNamespaceURI();
            if (XMLNS.equals(auri)) {
                if (XMLConstants.XMLNS_ATTRIBUTE.equals(a.getNodeName())) writer.writeDefaultNamespace(a.getNodeValue());
                else writer.writeNamespace(a.getLocalName(), a.getNodeValue());
            } else if (auri == null) {
                writer.writeAttribute(a.getLocalName(), a.getNodeValue());
            } else {
                writer.writeAttribute(a.getPrefix(), auri, a.getLocalName(), a.getNodeValue());
            }
        }
        for (Node n = e.getFirstChild(); n != null; n = n.getNextSibling()) {
            switch (n.getNodeType()) {
                case Node.ELEMENT_NODE: writeDom((Element) n); break;
                case Node.TEXT_NODE: writer.writeCharacters(n.getNodeValue()); break;
                case Node.CDATA_SECTION_NODE: writer.writeCData(n.getNodeValue()); break;
                case Node.COMMENT_NODE: writer.writeComment(n.getNodeValue()); break;
                default: break;
            }
        }
        writer.writeEndElement();
    }
}
