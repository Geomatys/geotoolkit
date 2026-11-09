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
import static org.geotoolkit.ogcwxs.xml.map.WMSTags.*;

/**
 * Writer of WMS 1.1.1 capabilities documents. Elements have no namespace. The model, which has 1.3.0 semantics,
 * is converted: {@code crs} gives {@code SRS}, the geographic bounding box gives {@code LatLonBoundingBox}, and
 * the scale limits give {@code ScaleHint}, derived from the scale denominators if the hint is not set.
 * Each dimension with units gives a {@code Dimension}, and each one with a value gives an {@code Extent}.
 *
 * <blockquote><q>
 * Every Layer shall have at least one &lt;SRS&gt; element that is either stated explicitly or
 * inherited from a parent Layer (Section 7.1.4.6).
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=1081&amp;format=pdf#page=38">; OGC WMS 1.1.1</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 */
final class WMS111Writer extends AbstractWMSWriter {

    WMS111Writer(XMLStreamWriter writer) {
        super(writer, "", "");
    }

    @Override
    WMSVersion version() {
        return WMSVersion.v111;
    }

    @Override
    void writeRoot(Capabilities c) throws XMLStreamException {
        writer.writeStartElement(WMT_MS_CAPABILITIES);
        writer.writeNamespace("xlink", XLINK);
        writer.writeAttribute(VERSION, WMSVersion.v111.getCode());
        attr(UPDATE_SEQUENCE, c.getUpdateSequence());
    }

    @Override
    void writeLayerHead(Layer l) throws XMLStreamException {
        for (String crs : l.getCrs()) text(SRS, crs);
        GeographicBoundingBox g = l.getGeographicBoundingBox();
        if (g != null) {
            start(LAT_LON_BOUNDING_BOX);
            box(g.getWestBoundLongitude(), g.getSouthBoundLatitude(), g.getEastBoundLongitude(), g.getNorthBoundLatitude());
            end();
        }
    }

    @Override
    void writeDimensions(Layer l) throws XMLStreamException {
        for (Dimension d : l.getDimensions()) {
            if (d.getUnits() == null) continue;
            start(DIMENSION);
            attr(ATTR_NAME, d.getName());
            attr(UNITS, d.getUnits());
            attr(UNIT_SYMBOL, d.getUnitSymbol());
            end();
        }
        for (Dimension d : l.getDimensions()) {
            if (d.getValue() == null) continue;
            start(EXTENT);
            attr(ATTR_NAME, d.getName());
            attr(DEFAULT, d.getDefaultValue());
            flag(MULTIPLE_VALUES, d.getMultipleValues());
            flag(NEAREST_VALUE, d.getNearestValue());
            flag(CURRENT, d.getCurrent());
            writer.writeCharacters(d.getValue());
            end();
        }
    }

    @Override
    void writeScale(Layer l) throws XMLStreamException {
        final Double min = l.getScaleHintMin() != null ? l.getScaleHintMin()
                : l.getMinScaleDenominator() == null ? null : l.getMinScaleDenominator() * DIAGONAL_PIXEL;
        final Double max = l.getScaleHintMax() != null ? l.getScaleHintMax()
                : l.getMaxScaleDenominator() == null ? null : l.getMaxScaleDenominator() * DIAGONAL_PIXEL;
        if (min == null && max == null) return;
        start(SCALE_HINT);
        // both attributes are required by the DTD; written as read (CDATA), so GeoServer's "Infinity" survives
        writer.writeAttribute(MIN, String.valueOf(min != null ? min : 0.0));
        writer.writeAttribute(MAX, String.valueOf(max != null ? max : Double.MAX_VALUE));
        end();
    }

    @Override
    String crsAttribute() {
        return SRS;
    }
}
