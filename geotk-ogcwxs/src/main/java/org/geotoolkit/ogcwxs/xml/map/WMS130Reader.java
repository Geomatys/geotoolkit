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
import org.apache.sis.metadata.iso.extent.DefaultGeographicBoundingBox;
import org.geotoolkit.ogcwxs.dto.map.BoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.Capability;
import org.geotoolkit.ogcwxs.dto.map.Dimension;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.geotoolkit.ogcwxs.dto.map.Service;
import org.geotoolkit.ogcwxs.dto.map.WMSServiceException;
import static org.geotoolkit.ogcwxs.xml.map.WMSTags.*;

/**
 * Reader of WMS 1.3.0 capabilities documents (OGC 06-042). Elements are in the {@code http://www.opengis.net/wms}
 * namespace. Unknown elements are skipped, except the children of {@code Capability} other than {@code Request},
 * {@code Exception} and {@code Layer}, which are kept as raw DOM extended capabilities.
 *
 * <blockquote><q>
 * The purpose of the mandatory GetCapabilities operation is to obtain service metadata, which is a machine-
 * readable (and human-readable) description of the server’s information content and acceptable request parameter
 * values.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=21">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 */
final class WMS130Reader extends AbstractWMSReader {

    WMS130Reader(XMLStreamReader reader) {
        super(reader, WMS);
    }

    @Override
    Capabilities readCapabilities() throws XMLStreamException, WMSServiceException {
        Capabilities c = new Capabilities();
        c.setVersion(WMSVersion.v130);
        c.setUpdateSequence(string(UPDATE_SEQUENCE));
        while (nextChild()) {
            if (is(SERVICE)) c.setService(readService());
            else if (is(CAPABILITY)) c.setCapability(readCapability());
            else skipElement();
        }
        return c;
    }

    @Override
    boolean readServiceChild(Service s) throws XMLStreamException {
        if (is(LAYER_LIMIT)) s.setLayerLimit(integerText());
        else if (is(MAX_WIDTH)) s.setMaxWidth(integerText());
        else if (is(MAX_HEIGHT)) s.setMaxHeight(integerText());
        else return false;
        return true;
    }

    @Override
    boolean readCapabilityChild(Capability c) throws XMLStreamException {
        c.getExtendedCapabilities().add(readAsDom());
        c.setExtensionsVersion(WMSVersion.v130);
        return true;
    }

    @Override
    boolean readLayerChild(Layer l) throws XMLStreamException {
        if (is(CRS)) {
            String v = text();
            if (v != null) l.getCrs().add(v);
        } else if (is(EX_GEOGRAPHIC_BOUNDING_BOX)) l.setGeographicBoundingBox(readGeographicBoundingBox());
        else if (is(DIMENSION)) l.getDimensions().add(readDimension());
        else if (is(MIN_SCALE_DENOMINATOR)) l.setMinScaleDenominator(doubleOrNull());
        else if (is(MAX_SCALE_DENOMINATOR)) l.setMaxScaleDenominator(doubleOrNull());
        else return false;
        return true;
    }

    private Double doubleOrNull() throws XMLStreamException {
        double d = doubleText();
        return Double.isNaN(d) ? null : d;
    }

    private DefaultGeographicBoundingBox readGeographicBoundingBox() throws XMLStreamException {
        DefaultGeographicBoundingBox g = new DefaultGeographicBoundingBox();
        while (nextChild()) {
            if (is(WEST_BOUND_LONGITUDE)) g.setWestBoundLongitude(longitude(doubleText()));
            else if (is(EAST_BOUND_LONGITUDE)) g.setEastBoundLongitude(longitude(doubleText()));
            else if (is(SOUTH_BOUND_LATITUDE)) g.setSouthBoundLatitude(doubleText());
            else if (is(NORTH_BOUND_LATITUDE)) g.setNorthBoundLatitude(doubleText());
            else skipElement();
        }
        return g;
    }

    @Override
    BoundingBox readBoundingBox() throws XMLStreamException {
        BoundingBox b = new BoundingBox();
        b.setCrs(string(ATTR_CRS));
        b.setMinx(dblOrNaN(MINX));
        b.setMiny(dblOrNaN(MINY));
        b.setMaxx(dblOrNaN(MAXX));
        b.setMaxy(dblOrNaN(MAXY));
        b.setResx(dbl(RESX));
        b.setResy(dbl(RESY));
        skipElement();
        return b;
    }

    private Dimension readDimension() throws XMLStreamException {
        Dimension d = new Dimension();
        d.setName(string(ATTR_NAME));
        d.setUnits(stringOrEmpty(UNITS));   // required attribute: keep units=""
        d.setUnitSymbol(string(UNIT_SYMBOL));
        d.setDefaultValue(string(DEFAULT));
        d.setMultipleValues(bool(MULTIPLE_VALUES));
        d.setNearestValue(bool(NEAREST_VALUE));
        d.setCurrent(bool(CURRENT));
        d.setValue(text());
        return d;
    }
}
