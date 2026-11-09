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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.apache.sis.metadata.iso.DefaultIdentifier;
import org.apache.sis.metadata.iso.citation.DefaultCitation;
import org.apache.sis.metadata.iso.identification.DefaultKeywords;
import org.apache.sis.util.SimpleInternationalString;
import org.geotoolkit.ogcwxs.dto.map.Attribution;
import org.geotoolkit.ogcwxs.dto.map.AuthorityURL;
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
import org.geotoolkit.ogcwxs.dto.map.WMSServiceException;
import org.opengis.metadata.identification.Keywords;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import static org.geotoolkit.ogcwxs.xml.map.WMSTags.*;

/**
 * Base of the per-version pull readers of WMS capabilities documents.
 * It holds the {@link XMLStreamReader} and the helpers shared by the versions.
 *
 * <p>Convention for all {@code read*} methods: the stream is positioned on the start tag of the element
 * to read, and on return it is positioned on the matching end tag.</p>
 *
 * <blockquote><q>
 * All service metadata shall include a protocol version number and shall comply with the XML DTD or Schema
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=10">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 */
abstract class AbstractWMSReader {

    /** The stream, positioned on the element being read. */
    protected final XMLStreamReader reader;

    /** Namespace of the elements of this version, empty for no namespace. */
    private final String namespace;

    AbstractWMSReader(XMLStreamReader reader, String namespace) {
        this.reader = reader;
        this.namespace = namespace;
    }

    /** Reads the whole capabilities document. The stream is on the root element. */
    abstract Capabilities readCapabilities() throws XMLStreamException, WMSServiceException;

    /** Whether the current start tag is the element {@code name} of this version's namespace. */
    final boolean is(String name) {
        return name.equals(reader.getLocalName()) && namespace.equals(nsOf());
    }

    private String nsOf() {
        String ns = reader.getNamespaceURI();
        return ns == null ? "" : ns;
    }

    /**
     * Moves to the next child start tag of the current element.
     *
     * @return {@code true} if on a child start tag, {@code false} if on the end tag of the current element
     */
    final boolean nextChild() throws XMLStreamException {
        while (true) {
            switch (reader.next()) {
                case XMLStreamConstants.START_ELEMENT: return true;
                case XMLStreamConstants.END_ELEMENT: return false;
                case XMLStreamConstants.END_DOCUMENT: throw new XMLStreamException("Unexpected end of document", reader.getLocation());
                default: break;
            }
        }
    }

    /** Skips the current element with its content, leaving the stream on its end tag. */
    final void skipElement() throws XMLStreamException {
        int depth = 1;
        while (depth > 0) {
            switch (reader.next()) {
                case XMLStreamConstants.START_ELEMENT: depth++; break;
                case XMLStreamConstants.END_ELEMENT: depth--; break;
                case XMLStreamConstants.END_DOCUMENT: throw new XMLStreamException("Unexpected end of document", reader.getLocation());
                default: break;
            }
        }
    }

    /** Reads the text of the current element, trimmed, child elements included without their markup. Returns {@code null} if empty. */
    final String text() throws XMLStreamException {
        StringBuilder sb = new StringBuilder();
        int depth = 1;
        while (depth > 0) {
            switch (reader.next()) {
                case XMLStreamConstants.START_ELEMENT: depth++; break;
                case XMLStreamConstants.END_ELEMENT: depth--; break;
                case XMLStreamConstants.CHARACTERS:
                case XMLStreamConstants.CDATA:
                case XMLStreamConstants.SPACE:
                case XMLStreamConstants.ENTITY_REFERENCE: sb.append(reader.getText()); break;
                case XMLStreamConstants.END_DOCUMENT: throw new XMLStreamException("Unexpected end of document", reader.getLocation());
                default: break;
            }
        }
        String t = sb.toString().trim();
        return t.isEmpty() ? null : t;
    }

    private String attr(String name) {
        String v = reader.getAttributeValue(null, name);
        if (v == null) return null;
        v = v.trim();
        return v.isEmpty() ? null : v;
    }

    /** Value of an attribute of the current element, trimmed; {@code null} if absent or empty. */
    final String string(String attr) {
        return attr(attr);
    }

    /** Value of an attribute of the current element, trimmed; {@code null} only if absent (an empty value is kept). */
    final String stringOrEmpty(String attr) {
        String v = reader.getAttributeValue(null, attr);
        return v == null ? null : v.trim();
    }

    /** Boolean attribute of the current element ({@code 1} or {@code true}); {@code null} if absent. */
    final Boolean bool(String attr) {
        String v = attr(attr);
        return v == null ? null : ("1".equals(v) || "true".equalsIgnoreCase(v));
    }

    /** Double attribute of the current element; {@code null} if absent. */
    final Double dbl(String attr) throws XMLStreamException {
        return parseDouble(attr(attr));
    }

    /** Integer attribute of the current element; {@code null} if absent. */
    final Integer integer(String attr) throws XMLStreamException {
        return parseInteger(attr(attr));
    }

    private Double parseDouble(String v) throws XMLStreamException {
        if (v == null) return null;
        try {
            return Double.valueOf(v);
        } catch (NumberFormatException e) {
            throw new XMLStreamException("Not a number: " + v, reader.getLocation(), e);
        }
    }

    private Integer parseInteger(String v) throws XMLStreamException {
        if (v == null) return null;
        try {
            return Integer.valueOf(v);
        } catch (NumberFormatException e) {
            throw new XMLStreamException("Not an integer: " + v, reader.getLocation(), e);
        }
    }

    /** Double value of the text of the current element, {@code NaN} if empty. */
    final double doubleText() throws XMLStreamException {
        Double d = parseDouble(text());
        return d == null ? Double.NaN : d;
    }

    /** Integer value of the text of the current element, {@code null} if empty. */
    final Integer integerText() throws XMLStreamException {
        return parseInteger(text());
    }

    /** Double value of an attribute, {@code NaN} if absent. */
    final double dblOrNaN(String attr) throws XMLStreamException {
        Double d = dbl(attr);
        return d == null ? Double.NaN : d;
    }

    /**
     * Reads {@code xlink:href} of the current {@code OnlineResource} element and moves to its end tag.
     *
     * @return the link, or {@code null} if absent
     */
    final String href() throws XMLStreamException {
        String v = reader.getAttributeValue(XLINK, HREF);
        skipElement();
        return v;
    }

    /**
     * Captures the current element and its subtree as a DOM element owned by a new document,
     * and moves to its end tag. Namespace declarations are kept as attributes.
     */
    final Element readAsDom() throws XMLStreamException {
        final Document doc;
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            doc = f.newDocumentBuilder().newDocument();
        } catch (ParserConfigurationException e) {
            throw new XMLStreamException(e);
        }
        Element root = startDom(doc);
        doc.appendChild(root);
        declareUsed(root);
        Element current = root;
        int depth = 1;
        while (depth > 0) {
            switch (reader.next()) {
                case XMLStreamConstants.START_ELEMENT: {
                    Element e = startDom(doc);
                    current.appendChild(e);
                    declareUsed(e);
                    current = e;
                    depth++;
                    break;
                }
                case XMLStreamConstants.END_ELEMENT:
                    depth--;
                    if (depth > 0) current = (Element) current.getParentNode();
                    break;
                case XMLStreamConstants.CHARACTERS:
                case XMLStreamConstants.CDATA:
                case XMLStreamConstants.SPACE:
                    current.appendChild(doc.createTextNode(reader.getText()));
                    break;
                case XMLStreamConstants.END_DOCUMENT: throw new XMLStreamException("Unexpected end of document", reader.getLocation());
                default: break;
            }
        }
        return root;
    }

    private static final String XMLNS = "http://www.w3.org/2000/xmlns/";

    /** Creates the element at the stream position, with its own namespace declarations. Not attached yet. */
    private Element startDom(Document doc) {
        String uri = reader.getNamespaceURI();
        String prefix = reader.getPrefix();
        String qname = prefix != null && !prefix.isEmpty() ? prefix + ':' + reader.getLocalName() : reader.getLocalName();
        Element e = doc.createElementNS(uri == null || uri.isEmpty() ? null : uri, qname);
        for (int i = 0, n = reader.getNamespaceCount(); i < n; i++) {
            String p = reader.getNamespacePrefix(i);
            e.setAttributeNS(XMLNS, p == null || p.isEmpty() ? "xmlns" : "xmlns:" + p, reader.getNamespaceURI(i));
        }
        for (int i = 0, n = reader.getAttributeCount(); i < n; i++) {
            String ap = reader.getAttributePrefix(i);
            String au = reader.getAttributeNamespace(i);
            e.setAttributeNS(au == null || au.isEmpty() ? null : au,
                    ap != null && !ap.isEmpty() ? ap + ':' + reader.getAttributeLocalName(i) : reader.getAttributeLocalName(i),
                    reader.getAttributeValue(i));
        }
        return e;
    }

    /** Declares the namespaces used by an attached element if the DOM does not already have them in scope. */
    private void declareUsed(Element e) {
        declare(e, e.getPrefix(), e.getNamespaceURI());
        org.w3c.dom.NamedNodeMap attrs = e.getAttributes();
        for (int i = 0; i < attrs.getLength(); i++) {
            org.w3c.dom.Node a = attrs.item(i);
            if (a.getPrefix() != null && !XMLNS.equals(a.getNamespaceURI())) declare(e, a.getPrefix(), a.getNamespaceURI());
        }
    }

    private static void declare(Element e, String prefix, String uri) {
        final boolean def = prefix == null || prefix.isEmpty();
        final String local = def ? "xmlns" : prefix;
        final String want = uri == null ? "" : uri;
        String found = "";
        for (org.w3c.dom.Node n = e; n instanceof Element el; n = n.getParentNode()) {
            if (el.hasAttributeNS(XMLNS, local)) {
                found = el.getAttributeNS(XMLNS, local);
                break;
            }
        }
        if (!want.equals(found)) e.setAttributeNS(XMLNS, def ? "xmlns" : "xmlns:" + prefix, want);
    }

    // ---- Readers shared by both versions ----

    /**
     * Reads a {@code ServiceExceptionReport}. The stream is on the root element.
     * The {@code ServiceException} children are matched by local name, in any namespace.
     */
    final ServiceExceptionReport readExceptionReport() throws XMLStreamException {
        ServiceExceptionReport r = new ServiceExceptionReport();
        r.setVersion(string(VERSION));
        while (nextChild()) {
            if (SERVICE_EXCEPTION.equals(reader.getLocalName())) {
                ServiceExceptionItem e = new ServiceExceptionItem();
                e.setCode(string(CODE));
                e.setLocator(string(LOCATOR));
                e.setMessage(text());
                r.getExceptions().add(e);
            } else skipElement();
        }
        return r;
    }

    /** Reads a {@code Service} element. Version-specific children go through {@link #readServiceChild}. */
    final Service readService() throws XMLStreamException {
        Service s = new Service();
        while (nextChild()) {
            if (is(NAME)) s.setName(text());
            else if (is(TITLE)) s.setTitle(text());
            else if (is(ABSTRACT)) s.setAbstract(text());
            else if (is(KEYWORD_LIST)) readKeywordList(s.getKeywords());
            else if (is(ONLINE_RESOURCE)) s.setOnlineResource(href());
            else if (is(CONTACT_INFORMATION)) s.setContactInformation(readContactInformation());
            else if (is(FEES)) s.setFees(text());
            else if (is(ACCESS_CONSTRAINTS)) s.setAccessConstraints(text());
            else if (!readServiceChild(s)) skipElement();
        }
        return s;
    }

    /** Reads a version-specific child of {@code Service} and moves to its end tag; returns {@code false} (stream untouched) if unknown. */
    boolean readServiceChild(Service s) throws XMLStreamException {
        return false;
    }

    /** Reads a {@code Capability} element. Version-specific children go through {@link #readCapabilityChild}. */
    final Capability readCapability() throws XMLStreamException {
        Capability c = new Capability();
        while (nextChild()) {
            if (is(REQUEST)) {
                while (nextChild()) c.getOperations().add(readOperation());
            } else if (is(EXCEPTION)) {
                while (nextChild()) {
                    if (is(FORMAT)) {
                        String f = text();
                        if (f != null) c.getExceptionFormats().add(f);
                    } else skipElement();
                }
            } else if (is(LAYER)) {
                c.setLayer(readLayer());
            } else if (!readCapabilityChild(c)) skipElement();
        }
        return c;
    }

    /** Reads an extension child of {@code Capability} and moves to its end tag; returns {@code false} (stream untouched) to skip it. */
    abstract boolean readCapabilityChild(Capability c) throws XMLStreamException;

    /** Reads a {@code Layer} element. Version-specific children go through {@link #readLayerChild}. */
    final Layer readLayer() throws XMLStreamException {
        Layer l = new Layer();
        Boolean b;
        if ((b = bool(QUERYABLE)) != null) l.setQueryable(b);
        if ((b = bool(OPAQUE)) != null) l.setOpaque(b);
        if ((b = bool(NO_SUBSETS)) != null) l.setNoSubsets(b);
        l.setCascaded(integer(CASCADED));
        l.setFixedWidth(integer(FIXED_WIDTH));
        l.setFixedHeight(integer(FIXED_HEIGHT));
        while (nextChild()) {
            if (is(NAME)) l.setName(text());
            else if (is(TITLE)) l.setTitle(text());
            else if (is(ABSTRACT)) l.setAbstract(text());
            else if (is(KEYWORD_LIST)) readKeywordList(l.getKeywords());
            else if (is(BOUNDING_BOX)) l.getBoundingBoxes().add(readBoundingBox());
            else if (is(ATTRIBUTION)) l.setAttribution(readAttribution());
            else if (is(AUTHORITY_URL)) l.getAuthorityURLs().add(readAuthorityURL());
            else if (is(IDENTIFIER)) l.getIdentifiers().add(readIdentifier());
            else if (is(METADATA_URL)) l.getMetadataURLs().add(readResourceURL());
            else if (is(DATA_URL)) l.getDataURLs().add(readResourceURL());
            else if (is(FEATURE_LIST_URL)) l.getFeatureListURLs().add(readResourceURL());
            else if (is(STYLE)) l.getStyles().add(readStyle());
            else if (is(LAYER)) l.getLayers().add(readLayer());
            else if (!readLayerChild(l)) skipElement();
        }
        return l;
    }

    /** Reads a version-specific child of {@code Layer} (CRS, geographic box, dimensions, scale) and moves to its end tag; returns {@code false} (stream untouched) if unknown. */
    abstract boolean readLayerChild(Layer l) throws XMLStreamException;

    /** Reads a {@code BoundingBox}; the CRS attribute name depends on the version. */
    abstract org.geotoolkit.ogcwxs.dto.map.BoundingBox readBoundingBox() throws XMLStreamException;

    /** Longitude clamped to [-180 … 180]°, so that SIS does not normalize a rounding overflow such as 180.0000001 to -179.9999999. */
    static double longitude(double value) {
        return Math.max(-180, Math.min(180, value));   // NaN stays NaN
    }

    /** Reads a {@code ContactInformation} element. */
    final ContactInformation readContactInformation() throws XMLStreamException {
        ContactInformation c = new ContactInformation();
        while (nextChild()) {
            if (is(CONTACT_PERSON_PRIMARY)) {
                while (nextChild()) {
                    if (is(CONTACT_PERSON)) c.setContactPerson(text());
                    else if (is(CONTACT_ORGANIZATION)) c.setContactOrganization(text());
                    else skipElement();
                }
            } else if (is(CONTACT_POSITION)) c.setContactPosition(text());
            else if (is(CONTACT_ADDRESS)) {
                while (nextChild()) {
                    if (is(ADDRESS_TYPE)) c.setAddressType(text());
                    else if (is(ADDRESS)) c.setAddress(text());
                    else if (is(CITY)) c.setCity(text());
                    else if (is(STATE_OR_PROVINCE)) c.setStateOrProvince(text());
                    else if (is(POST_CODE)) c.setPostCode(text());
                    else if (is(COUNTRY)) c.setCountry(text());
                    else skipElement();
                }
            } else if (is(CONTACT_VOICE_TELEPHONE)) c.setVoiceTelephone(text());
            else if (is(CONTACT_FACSIMILE_TELEPHONE)) c.setFacsimileTelephone(text());
            else if (is(CONTACT_ELECTRONIC_MAIL_ADDRESS)) c.setElectronicMailAddress(text());
            else skipElement();
        }
        return c;
    }

    /**
     * Reads an operation element of {@code Request}, whatever its name or namespace.
     * The name of the element is the name of the operation.
     */
    final Operation readOperation() throws XMLStreamException {
        Operation op = new Operation();
        op.setName(reader.getLocalName());
        while (nextChild()) {
            if (is(FORMAT)) {
                String f = text();
                if (f != null) op.getFormats().add(f);
            } else if (is(DCP_TYPE)) {
                while (nextChild()) {
                    if (is(HTTP)) {
                        while (nextChild()) {
                            boolean get = is(GET), post = is(POST);
                            if (get || post) {
                                String href = null;
                                while (nextChild()) {
                                    if (is(ONLINE_RESOURCE)) href = href();
                                    else skipElement();
                                }
                                if (get) op.setGetHref(href); else op.setPostHref(href);
                            } else skipElement();
                        }
                    } else skipElement();
                }
            } else skipElement();
        }
        return op;
    }

    /**
     * Reads an element made of a {@code Format} and an {@code OnlineResource}, such as {@code MetadataURL},
     * {@code DataURL}, {@code LegendURL} or {@code LogoURL}.
     */
    final ResourceURL readResourceURL() throws XMLStreamException {
        ResourceURL r = new ResourceURL();
        r.setType(string(TYPE));
        r.setWidth(integer(WIDTH));
        r.setHeight(integer(HEIGHT));
        while (nextChild()) {
            if (is(FORMAT)) r.setFormat(text());
            else if (is(ONLINE_RESOURCE)) r.setOnlineResource(href());
            else skipElement();
        }
        return r;
    }

    /** Reads a {@code Style} element. */
    final Style readStyle() throws XMLStreamException {
        Style s = new Style();
        while (nextChild()) {
            if (is(NAME)) s.setName(text());
            else if (is(TITLE)) s.setTitle(text());
            else if (is(ABSTRACT)) s.setAbstract(text());
            else if (is(LEGEND_URL)) s.getLegendURLs().add(readResourceURL());
            else if (is(STYLE_SHEET_URL)) s.setStyleSheetURL(readResourceURL());
            else if (is(STYLE_URL)) s.setStyleURL(readResourceURL());
            else skipElement();
        }
        return s;
    }

    /** Reads an {@code Attribution} element. */
    final Attribution readAttribution() throws XMLStreamException {
        Attribution a = new Attribution();
        while (nextChild()) {
            if (is(TITLE)) a.setTitle(text());
            else if (is(ONLINE_RESOURCE)) a.setOnlineResource(href());
            else if (is(LOGO_URL)) a.setLogoURL(readResourceURL());
            else skipElement();
        }
        return a;
    }

    /** Reads an {@code AuthorityURL} element. */
    final AuthorityURL readAuthorityURL() throws XMLStreamException {
        AuthorityURL a = new AuthorityURL();
        a.setName(string(ATTR_NAME));
        while (nextChild()) {
            if (is(ONLINE_RESOURCE)) a.setOnlineResource(href());
            else skipElement();
        }
        return a;
    }

    /** Reads an {@code Identifier} element: {@code authority} gives the code space, the text gives the code. */
    final DefaultIdentifier readIdentifier() throws XMLStreamException {
        String authority = string(AUTHORITY);
        return new DefaultIdentifier(authority, text(), null);
    }

    /**
     * Reads a {@code KeywordList} element into the given list: one {@link DefaultKeywords} per distinct vocabulary,
     * in order of first appearance, with the vocabulary as thesaurus title. An empty keyword is kept as {@code ""}.
     */
    final void readKeywordList(List<Keywords> into) throws XMLStreamException {
        final Map<String, DefaultKeywords> groups = new LinkedHashMap<>();
        while (nextChild()) {
            if (is(KEYWORD)) {
                final String vocabulary = string(VOCABULARY);
                final String value = text();
                groups.computeIfAbsent(vocabulary, v -> {
                    DefaultKeywords k = new DefaultKeywords();
                    if (v != null) k.setThesaurusName(new DefaultCitation(v));
                    return k;
                }).getKeywords().add(new SimpleInternationalString(value == null ? "" : value));
            } else skipElement();
        }
        into.addAll(groups.values());
    }
}
