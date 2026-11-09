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
package org.geotoolkit.ogcwxs.dto.map;

import java.util.Objects;

/**
 * The {@code <EX_GeographicBoundingBox>} of a layer, in decimal degrees.
 *
 * <blockquote><q>
 * Every named Layer shall have exactly one &lt;EX_GeographicBoundingBox&gt; element that is either
 * stated explicitly or inherited from a parent Layer.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #westBoundLongitude(double)
 * @see #eastBoundLongitude(double)
 * @see #southBoundLatitude(double)
 * @see #northBoundLatitude(double)
 */
public final class GeographicBoundingBox {

    private double westBoundLongitude;
    private double eastBoundLongitude;
    private double southBoundLatitude;
    private double northBoundLatitude;

    public GeographicBoundingBox() {
    }

    /**
     * Gets {@link #westBoundLongitude(double) westBoundLongitude}.
     *
     * @return the value of {@code westBoundLongitude}
     * @see #westBoundLongitude(double)
     */
    public double getWestBoundLongitude() {
        return westBoundLongitude;
    }

    /**
     * Sets {@link #westBoundLongitude(double) westBoundLongitude}.
     *
     * @param westBoundLongitude the value to set
     * @see #westBoundLongitude(double)
     */
    public void setWestBoundLongitude(double westBoundLongitude) {
        this.westBoundLongitude = westBoundLongitude;
    }

    /**
     * The western bound.
     *
     * <blockquote><q>
     * EX_GeographicBoundingBox states, via the elements westBoundLongitude, eastBoundLongitude,
     * southBoundLatitude, and northBoundLatitude, the minimum bounding rectangle in decimal degrees of the
     * area covered by the Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param westBoundLongitude the value to set
     * @return this instance
     * @see #getWestBoundLongitude()
     * @see #setWestBoundLongitude(double)
     */
    public GeographicBoundingBox westBoundLongitude(double westBoundLongitude) {
        setWestBoundLongitude(westBoundLongitude);
        return this;
    }

    /**
     * Gets {@link #eastBoundLongitude(double) eastBoundLongitude}.
     *
     * @return the value of {@code eastBoundLongitude}
     * @see #eastBoundLongitude(double)
     */
    public double getEastBoundLongitude() {
        return eastBoundLongitude;
    }

    /**
     * Sets {@link #eastBoundLongitude(double) eastBoundLongitude}.
     *
     * @param eastBoundLongitude the value to set
     * @see #eastBoundLongitude(double)
     */
    public void setEastBoundLongitude(double eastBoundLongitude) {
        this.eastBoundLongitude = eastBoundLongitude;
    }

    /**
     * The eastern bound.
     *
     * <blockquote><q>
     * EX_GeographicBoundingBox states, via the elements westBoundLongitude, eastBoundLongitude,
     * southBoundLatitude, and northBoundLatitude, the minimum bounding rectangle in decimal degrees of the
     * area covered by the Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param eastBoundLongitude the value to set
     * @return this instance
     * @see #getEastBoundLongitude()
     * @see #setEastBoundLongitude(double)
     */
    public GeographicBoundingBox eastBoundLongitude(double eastBoundLongitude) {
        setEastBoundLongitude(eastBoundLongitude);
        return this;
    }

    /**
     * Gets {@link #southBoundLatitude(double) southBoundLatitude}.
     *
     * @return the value of {@code southBoundLatitude}
     * @see #southBoundLatitude(double)
     */
    public double getSouthBoundLatitude() {
        return southBoundLatitude;
    }

    /**
     * Sets {@link #southBoundLatitude(double) southBoundLatitude}.
     *
     * @param southBoundLatitude the value to set
     * @see #southBoundLatitude(double)
     */
    public void setSouthBoundLatitude(double southBoundLatitude) {
        this.southBoundLatitude = southBoundLatitude;
    }

    /**
     * The southern bound.
     *
     * <blockquote><q>
     * EX_GeographicBoundingBox states, via the elements westBoundLongitude, eastBoundLongitude,
     * southBoundLatitude, and northBoundLatitude, the minimum bounding rectangle in decimal degrees of the
     * area covered by the Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param southBoundLatitude the value to set
     * @return this instance
     * @see #getSouthBoundLatitude()
     * @see #setSouthBoundLatitude(double)
     */
    public GeographicBoundingBox southBoundLatitude(double southBoundLatitude) {
        setSouthBoundLatitude(southBoundLatitude);
        return this;
    }

    /**
     * Gets {@link #northBoundLatitude(double) northBoundLatitude}.
     *
     * @return the value of {@code northBoundLatitude}
     * @see #northBoundLatitude(double)
     */
    public double getNorthBoundLatitude() {
        return northBoundLatitude;
    }

    /**
     * Sets {@link #northBoundLatitude(double) northBoundLatitude}.
     *
     * @param northBoundLatitude the value to set
     * @see #northBoundLatitude(double)
     */
    public void setNorthBoundLatitude(double northBoundLatitude) {
        this.northBoundLatitude = northBoundLatitude;
    }

    /**
     * The northern bound.
     *
     * <blockquote><q>
     * EX_GeographicBoundingBox states, via the elements westBoundLongitude, eastBoundLongitude,
     * southBoundLatitude, and northBoundLatitude, the minimum bounding rectangle in decimal degrees of the
     * area covered by the Layer.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param northBoundLatitude the value to set
     * @return this instance
     * @see #getNorthBoundLatitude()
     * @see #setNorthBoundLatitude(double)
     */
    public GeographicBoundingBox northBoundLatitude(double northBoundLatitude) {
        setNorthBoundLatitude(northBoundLatitude);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final GeographicBoundingBox other = (GeographicBoundingBox) obj;
        return Objects.equals(westBoundLongitude, other.westBoundLongitude)
                && Objects.equals(eastBoundLongitude, other.eastBoundLongitude)
                && Objects.equals(southBoundLatitude, other.southBoundLatitude)
                && Objects.equals(northBoundLatitude, other.northBoundLatitude);
    }

    @Override
    public int hashCode() {
        return Objects.hash(westBoundLongitude, eastBoundLongitude, southBoundLatitude, northBoundLatitude);
    }

    @Override
    public String toString() {
        return "GeographicBoundingBox[westBoundLongitude=" + westBoundLongitude + ", eastBoundLongitude=" + eastBoundLongitude + ", southBoundLatitude=" + southBoundLatitude + ", northBoundLatitude=" + northBoundLatitude + "]";
    }
}
