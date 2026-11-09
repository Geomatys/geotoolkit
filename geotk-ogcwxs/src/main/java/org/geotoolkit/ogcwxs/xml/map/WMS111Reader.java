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

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import org.geotoolkit.ogcwxs.dto.map.BoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.Capability;
import org.geotoolkit.ogcwxs.dto.map.Dimension;
import org.geotoolkit.ogcwxs.dto.map.GeographicBoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.geotoolkit.ogcwxs.dto.map.Service;
import org.geotoolkit.ogcwxs.dto.map.WMSServiceException;
import static org.geotoolkit.ogcwxs.xml.map.WMSTags.*;

/**
 * Reader of WMS 1.1.1 capabilities documents. Elements have no namespace. The document is converted to the
 * model, which has 1.3.0 semantics:
 * <ul>
 *   <li>{@code SRS} gives {@code Layer.crs} (a whitespace-separated list is split), {@code BoundingBox@SRS}
 *       gives {@code BoundingBox.crs}.</li>
 *   <li>{@code LatLonBoundingBox} gives the geographic bounding box.</li>
 *   <li>{@code ScaleHint} gives {@code scaleHintMin} and {@code scaleHintMax}, the scale denominators stay
 *       {@code null}.</li>
 *   <li>{@code Dimension} and {@code Extent} of one layer are merged by name. An {@code Extent} without
 *       {@code Dimension} on the same layer gives a dimension without units.</li>
 *   <li>{@code UserDefinedSymbolization} and {@code VendorSpecificCapabilities} are kept as raw DOM extended
 *       capabilities, and the extensions version is {@link WMSVersion#v111}. Other unknown elements are skipped.</li>
 * </ul>
 *
 * <blockquote><q>
 * Every Layer shall have at least one &lt;SRS&gt; element that is either stated explicitly or
 * inherited from a parent Layer (Section 7.1.4.6).
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=1081&amp;format=pdf#page=38">; OGC WMS 1.1.1</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 */
final class WMS111Reader extends AbstractWMSReader {

    WMS111Reader(XMLStreamReader reader) {
        super(reader, "");
    }

    @Override
    Capabilities readCapabilities() throws XMLStreamException, WMSServiceException {
        Capabilities c = new Capabilities();
        c.setVersion(WMSVersion.v111);
        c.setUpdateSequence(string(UPDATE_SEQUENCE));
        while (nextChild()) {
            if (is(SERVICE)) c.setService(readService());
            else if (is(CAPABILITY)) c.setCapability(readCapability());
            else skipElement();
        }
        return c;
    }

    private Service readService() throws XMLStreamException {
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
            else skipElement();
        }
        return s;
    }

    private Capability readCapability() throws XMLStreamException {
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
            } else if (is(USER_DEFINED_SYMBOLIZATION) || is(VENDOR_SPECIFIC_CAPABILITIES)) {
                c.getExtendedCapabilities().add(readAsDom());
                c.setExtensionsVersion(WMSVersion.v111);
            } else skipElement();
        }
        return c;
    }

    private Layer readLayer() throws XMLStreamException {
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
            else if (is(SRS)) {
                String v = text();
                if (v != null) for (String s : v.split("\\s+")) l.getCrs().add(s);
            } else if (is(LAT_LON_BOUNDING_BOX)) l.setGeographicBoundingBox(readLatLonBoundingBox());
            else if (is(BOUNDING_BOX)) l.getBoundingBoxes().add(readBoundingBox());
            else if (is(DIMENSION)) readDimension(l);
            else if (is(EXTENT)) readExtent(l);
            else if (is(ATTRIBUTION)) l.setAttribution(readAttribution());
            else if (is(AUTHORITY_URL)) l.getAuthorityURLs().add(readAuthorityURL());
            else if (is(IDENTIFIER)) l.getIdentifiers().add(readIdentifier());
            else if (is(METADATA_URL)) l.getMetadataURLs().add(readResourceURL());
            else if (is(DATA_URL)) l.getDataURLs().add(readResourceURL());
            else if (is(FEATURE_LIST_URL)) l.getFeatureListURLs().add(readResourceURL());
            else if (is(STYLE)) l.getStyles().add(readStyle());
            else if (is(SCALE_HINT)) {
                l.setScaleHintMin(dbl(MIN));
                l.setScaleHintMax(dbl(MAX));
                skipElement();
            } else if (is(LAYER)) l.getLayers().add(readLayer());
            else skipElement();
        }
        return l;
    }

    private GeographicBoundingBox readLatLonBoundingBox() throws XMLStreamException {
        GeographicBoundingBox g = new GeographicBoundingBox();
        g.setWestBoundLongitude(dblOrNaN(MINX));
        g.setSouthBoundLatitude(dblOrNaN(MINY));
        g.setEastBoundLongitude(dblOrNaN(MAXX));
        g.setNorthBoundLatitude(dblOrNaN(MAXY));
        skipElement();
        return g;
    }

    private BoundingBox readBoundingBox() throws XMLStreamException {
        BoundingBox b = new BoundingBox();
        b.setCrs(string(SRS));
        b.setMinx(dblOrNaN(MINX));
        b.setMiny(dblOrNaN(MINY));
        b.setMaxx(dblOrNaN(MAXX));
        b.setMaxy(dblOrNaN(MAXY));
        b.setResx(dbl(RESX));
        b.setResy(dbl(RESY));
        skipElement();
        return b;
    }

    /** Adds the {@code Dimension} to the layer, or completes the dimension created by an earlier {@code Extent}. */
    private void readDimension(Layer l) throws XMLStreamException {
        Dimension d = dimensionOf(l, string(ATTR_NAME));
        d.setUnits(string(UNITS));
        d.setUnitSymbol(string(UNIT_SYMBOL));
        skipElement();
    }

    /** Adds the {@code Extent} to the layer's dimension of the same name, created without units if absent. */
    private void readExtent(Layer l) throws XMLStreamException {
        Dimension d = dimensionOf(l, string(ATTR_NAME));
        d.setDefaultValue(string(DEFAULT));
        d.setMultipleValues(bool(MULTIPLE_VALUES));
        d.setNearestValue(bool(NEAREST_VALUE));
        d.setCurrent(bool(CURRENT));
        d.setValue(text());
    }

    private static Dimension dimensionOf(Layer l, String name) {
        if (name != null) {
            for (Dimension d : l.getDimensions()) {
                if (name.equals(d.getName())) return d;
            }
        }
        Dimension d = new Dimension();
        d.setName(name);
        l.getDimensions().add(d);
        return d;
    }
}
