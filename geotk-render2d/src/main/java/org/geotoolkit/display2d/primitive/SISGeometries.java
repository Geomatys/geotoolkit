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
package org.geotoolkit.display2d.primitive;

import org.apache.sis.geometries.Geometries;
import org.apache.sis.geometries.Geometry;
import org.apache.sis.geometries.adapter.JTSAdapter;
import org.apache.sis.geometry.wrapper.GeometryWrapper;
import org.apache.sis.setup.GeometryLibrary;
import org.opengis.referencing.crs.CoordinateReferenceSystem;

/**
 * Conversion of the geometry values found in features to Apache SIS geometries,
 * the only geometry model used by the 2D rendering engine.
 *
 * @author Johann Sorel (Geomatys)
 * @module
 */
public final class SISGeometries {

    /**
     * Libraries whose geometries can be converted to Apache SIS geometries.
     */
    private static final GeometryLibrary[] CONVERTIBLE = {GeometryLibrary.SIS, GeometryLibrary.JTS};

    private SISGeometries() {
    }

    /**
     * Returns the given geometry as an Apache SIS geometry.
     * <ul>
     *   <li>An Apache SIS geometry is returned as is.</li>
     *   <li>A JTS geometry is decorated by a view, its coordinates are not copied.</li>
     *   <li>A {@link GeometryWrapper} is unwrapped, then converted as above.</li>
     * </ul>
     * If the geometry is not empty and has no CRS, or an undefined one, the given fallback CRS is assigned
     * to the returned geometry. The CRS of a JTS geometry is not modified, only the one of its view.
     *
     * @param value the geometry to convert, may be null.
     * @param fallbackCrs CRS to assign if the geometry does not define one, may be null.
     * @return Apache SIS geometry, or null if the value is null.
     * @throws IllegalArgumentException if the value is not a geometry of a supported library.
     */
    public static Geometry toSIS(Object value, CoordinateReferenceSystem fallbackCrs) {
        if (value == null) {
            return null;
        }
        if (value instanceof GeometryWrapper wrapper) {
            value = unwrap(wrapper);
        }
        final Geometry geometry;
        if (value instanceof Geometry sis) {
            geometry = sis;
        } else if (value instanceof org.locationtech.jts.geom.Geometry jts) {
            geometry = JTSAdapter.fromJTS(jts, false);
        } else {
            throw new IllegalArgumentException("Unsupported geometry type: " + value.getClass().getName());
        }
        if (fallbackCrs != null && !geometry.isEmpty()) {
            final CoordinateReferenceSystem crs = geometry.getCoordinateReferenceSystem();
            if (crs == null || Geometries.isUndefined(crs)) {
                geometry.setCoordinateReferenceSystem(fallbackCrs);
            }
        }
        return geometry;
    }

    /**
     * Returns the geometry implementation of the given wrapper, if it is of a library convertible to Apache SIS.
     * The wrapper does not tell its library, so each convertible library is tried.
     */
    private static Object unwrap(GeometryWrapper wrapper) {
        for (GeometryLibrary library : CONVERTIBLE) {
            try {
                return org.apache.sis.geometry.wrapper.Geometries.factory(library).getGeometry(wrapper);
            } catch (ClassCastException | IllegalArgumentException e) {
                // Not a geometry of this library, or library not available.
            }
        }
        throw new IllegalArgumentException("Unsupported geometry library: " + wrapper);
    }
}
