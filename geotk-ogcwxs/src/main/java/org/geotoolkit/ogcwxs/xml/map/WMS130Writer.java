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
import javax.xml.stream.XMLStreamWriter;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.Dimension;
import org.geotoolkit.ogcwxs.dto.map.GeographicBoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.geotoolkit.ogcwxs.dto.map.Operation;
import org.geotoolkit.ogcwxs.dto.map.Service;
import static org.geotoolkit.ogcwxs.xml.map.WMSTags.*;

/**
 * Writer of WMS 1.3.0 capabilities documents (OGC 06-042). Elements are in the {@code http://www.opengis.net/wms}
 * namespace, bound to the {@code wms} prefix on the root. Operations other than {@code GetCapabilities},
 * {@code GetMap} and {@code GetFeatureInfo} are in the {@code sld} namespace. If the scale denominators of a layer
 * are not set, they are derived from its scale hint.
 *
 * <blockquote><q>
 * The purpose of the mandatory GetCapabilities operation is to obtain service metadata, which is a machine-
 * readable (and human-readable) description of the server’s information content and acceptable request parameter
 * values.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=21">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 */
final class WMS130Writer extends AbstractWMSWriter {

    WMS130Writer(XMLStreamWriter writer) {
        super(writer, "wms", WMS);
    }

    @Override
    WMSVersion version() {
        return WMSVersion.v130;
    }

    private static boolean isCore(String operation) {
        return operation.equals("GetCapabilities") || operation.equals("GetMap") || operation.equals("GetFeatureInfo");
    }

    @Override
    void writeRoot(Capabilities c) throws XMLStreamException {
        writer.writeStartElement("wms", WMS_CAPABILITIES, WMS);
        writer.writeNamespace("wms", WMS);
        writer.writeNamespace("xlink", XLINK);
        if (c.getCapability() != null) {
            for (Operation op : c.getCapability().getOperations()) {
                if (!isCore(op.getName())) {
                    writer.writeNamespace("sld", SLD);
                    break;
                }
            }
        }
        writer.writeAttribute(VERSION, WMSVersion.v130.getCode());
        attr(UPDATE_SEQUENCE, c.getUpdateSequence());
    }

    @Override
    void writeServiceExtras(Service s) throws XMLStreamException {
        text(LAYER_LIMIT, s.getLayerLimit());
        text(MAX_WIDTH, s.getMaxWidth());
        text(MAX_HEIGHT, s.getMaxHeight());
    }

    @Override
    void startOperation(String name) throws XMLStreamException {
        if (isCore(name)) super.startOperation(name);
        else writer.writeStartElement("sld", name, SLD);
    }

    @Override
    void writeLayerHead(Layer l) throws XMLStreamException {
        for (String crs : l.getCrs()) text(CRS, crs);
        GeographicBoundingBox g = l.getGeographicBoundingBox();
        if (g != null) {
            start(EX_GEOGRAPHIC_BOUNDING_BOX);
            text(WEST_BOUND_LONGITUDE, g.getWestBoundLongitude());
            text(EAST_BOUND_LONGITUDE, g.getEastBoundLongitude());
            text(SOUTH_BOUND_LATITUDE, g.getSouthBoundLatitude());
            text(NORTH_BOUND_LATITUDE, g.getNorthBoundLatitude());
            end();
        }
    }

    @Override
    void writeDimensions(Layer l) throws XMLStreamException {
        for (Dimension d : l.getDimensions()) {
            start(DIMENSION);
            attr(ATTR_NAME, d.getName());
            attr(UNITS, d.getUnits());
            attr(UNIT_SYMBOL, d.getUnitSymbol());
            attr(DEFAULT, d.getDefaultValue());
            flag(MULTIPLE_VALUES, d.getMultipleValues());
            flag(NEAREST_VALUE, d.getNearestValue());
            flag(CURRENT, d.getCurrent());
            if (d.getValue() != null) writer.writeCharacters(d.getValue());
            end();
        }
    }

    @Override
    void writeScale(Layer l) throws XMLStreamException {
        text(MIN_SCALE_DENOMINATOR, l.getMinScaleDenominator() != null ? l.getMinScaleDenominator()
                : l.getScaleHintMin() == null ? null : l.getScaleHintMin() / DIAGONAL_PIXEL);
        text(MAX_SCALE_DENOMINATOR, l.getMaxScaleDenominator() != null ? l.getMaxScaleDenominator()
                : l.getScaleHintMax() == null ? null : l.getScaleHintMax() / DIAGONAL_PIXEL);
    }

    @Override
    String crsAttribute() {
        return ATTR_CRS;
    }
}
