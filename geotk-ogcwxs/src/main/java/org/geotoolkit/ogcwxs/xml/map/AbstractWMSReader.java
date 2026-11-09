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

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.geotoolkit.ogcwxs.dto.map.Attribution;
import org.geotoolkit.ogcwxs.dto.map.AuthorityURL;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.ContactInformation;
import org.geotoolkit.ogcwxs.dto.map.Identifier;
import org.geotoolkit.ogcwxs.dto.map.Keyword;
import org.geotoolkit.ogcwxs.dto.map.Operation;
import org.geotoolkit.ogcwxs.dto.map.ResourceURL;
import org.geotoolkit.ogcwxs.dto.map.Style;
import org.geotoolkit.ogcwxs.dto.map.WMSServiceException;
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

    /** Reads the text of the current element, trimmed. Returns {@code null} if empty. */
    final String text() throws XMLStreamException {
        String t = reader.getElementText().trim();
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

    /** Boolean attribute of the current element ({@code 1} or {@code true}); {@code null} if absent. */
    final Boolean bool(String attr) {
        String v = attr(attr);
        return v == null ? null : ("1".equals(v) || "true".equalsIgnoreCase(v));
    }

    /** Double attribute of the current element; {@code null} if absent. */
    final Double dbl(String attr) {
        String v = attr(attr);
        return v == null ? null : Double.valueOf(v);
    }

    /** Integer attribute of the current element; {@code null} if absent. */
    final Integer integer(String attr) {
        String v = attr(attr);
        return v == null ? null : Integer.valueOf(v);
    }

    /** Double value of the text of the current element, {@code NaN} if empty. */
    final double doubleText() throws XMLStreamException {
        String t = text();
        return t == null ? Double.NaN : Double.parseDouble(t);
    }

    /** Integer value of the text of the current element, {@code null} if empty. */
    final Integer integerText() throws XMLStreamException {
        String t = text();
        return t == null ? null : Integer.valueOf(t);
    }

    /** Double value of an attribute, {@code NaN} if absent. */
    final double dblOrNaN(String attr) {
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
        Element root = startDom(doc, true);
        doc.appendChild(root);
        Element current = root;
        int depth = 1;
        while (depth > 0) {
            switch (reader.next()) {
                case XMLStreamConstants.START_ELEMENT: {
                    Element e = startDom(doc, false);
                    current.appendChild(e);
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

    private Element startDom(Document doc, boolean root) {
        String uri = reader.getNamespaceURI();
        String prefix = reader.getPrefix();
        boolean hasPrefix = prefix != null && !prefix.isEmpty();
        String qname = hasPrefix ? prefix + ':' + reader.getLocalName() : reader.getLocalName();
        Element e = doc.createElementNS(uri == null || uri.isEmpty() ? null : uri, qname);
        final String xmlns = "http://www.w3.org/2000/xmlns/";
        for (int i = 0, n = reader.getNamespaceCount(); i < n; i++) {
            String p = reader.getNamespacePrefix(i);
            e.setAttributeNS(xmlns, p == null || p.isEmpty() ? "xmlns" : "xmlns:" + p, reader.getNamespaceURI(i));
        }
        if (root && uri != null && !uri.isEmpty()) {
            // Declared on an ancestor: make the standalone element self-contained.
            String name = hasPrefix ? "xmlns:" + prefix : "xmlns";
            if (!e.hasAttributeNS(xmlns, hasPrefix ? prefix : "xmlns")) e.setAttributeNS(xmlns, name, uri);
        }
        for (int i = 0, n = reader.getAttributeCount(); i < n; i++) {
            String ap = reader.getAttributePrefix(i);
            String au = reader.getAttributeNamespace(i);
            boolean ns = ap != null && !ap.isEmpty();
            e.setAttributeNS(au == null || au.isEmpty() ? null : au,
                    ns ? ap + ':' + reader.getAttributeLocalName(i) : reader.getAttributeLocalName(i),
                    reader.getAttributeValue(i));
            if (root && ns && !e.hasAttributeNS(xmlns, ap)) e.setAttributeNS(xmlns, "xmlns:" + ap, au);
        }
        return e;
    }

    // ---- Readers shared by both versions ----

    /** Reads a {@code Keyword} element. */
    final Keyword readKeyword() throws XMLStreamException {
        Keyword k = new Keyword();
        k.setVocabulary(string(VOCABULARY));
        k.setValue(text());
        return k;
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

    /** Reads an {@code Identifier} element. */
    final Identifier readIdentifier() throws XMLStreamException {
        Identifier i = new Identifier();
        i.setAuthority(string(AUTHORITY));
        i.setValue(text());
        return i;
    }

    /** Reads a {@code KeywordList} element into the given list. */
    final void readKeywordList(java.util.List<Keyword> into) throws XMLStreamException {
        while (nextChild()) {
            if (is(KEYWORD)) into.add(readKeyword());
            else skipElement();
        }
    }
}
