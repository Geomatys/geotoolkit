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
import org.apache.sis.geometry.GeneralEnvelope;
import org.apache.sis.referencing.CRS;
import org.apache.sis.referencing.crs.AbstractCRS;
import org.apache.sis.referencing.cs.AxesConvention;
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;
import org.opengis.geometry.Envelope;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.util.FactoryException;

/**
 * A {@code <BoundingBox>}, stored as written in the document.
 *
 * <blockquote><q>
 * WMS service metadata shall declare one or more bounding boxes (as defined in 6.7.4) for each Layer.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
 * <br>
 * <ul>
 * <li>No axis swap is applied, the order is the one of the document.</li>
 * </ul>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #crs(String)
 * @see #minx(double)
 * @see #miny(double)
 * @see #maxx(double)
 * @see #maxy(double)
 * @see #resx(Double)
 * @see #resy(Double)
 */
public final class BoundingBox {

    private String crs;
    private double minx;
    private double miny;
    private double maxx;
    private double maxy;
    private Double resx;
    private Double resy;

    public BoundingBox() {
    }

    /**
     * Gets {@link #crs(String) crs}.
     *
     * @return the value of {@code crs}
     * @see #crs(String)
     */
    public String getCrs() {
        return crs;
    }

    /**
     * Sets {@link #crs(String) crs}.
     *
     * @param crs the value to set
     * @see #crs(String)
     */
    public void setCrs(String crs) {
        this.crs = crs;
    }

    /**
     * The CRS of the box ({@code SRS} in WMS 1.1.1).
     *
     * <blockquote><q>
     * CRS indicates the Layer CRS that applies to this bounding box.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param crs the value to set
     * @return this instance
     * @see #getCrs()
     * @see #setCrs(String)
     */
    public BoundingBox crs(String crs) {
        setCrs(crs);
        return this;
    }

    /**
     * Gets {@link #minx(double) minx}.
     *
     * @return the value of {@code minx}
     * @see #minx(double)
     */
    public double getMinx() {
        return minx;
    }

    /**
     * Sets {@link #minx(double) minx}.
     *
     * @param minx the value to set
     * @see #minx(double)
     */
    public void setMinx(double minx) {
        this.minx = minx;
    }

    /**
     * Minimum of the first coordinate.
     *
     * <blockquote><q>
     * minx, miny, maxx, maxy indicate the limits of the bounding box using the axis units and order of the
     * specified CRS.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param minx the value to set
     * @return this instance
     * @see #getMinx()
     * @see #setMinx(double)
     */
    public BoundingBox minx(double minx) {
        setMinx(minx);
        return this;
    }

    /**
     * Gets {@link #miny(double) miny}.
     *
     * @return the value of {@code miny}
     * @see #miny(double)
     */
    public double getMiny() {
        return miny;
    }

    /**
     * Sets {@link #miny(double) miny}.
     *
     * @param miny the value to set
     * @see #miny(double)
     */
    public void setMiny(double miny) {
        this.miny = miny;
    }

    /**
     * Minimum of the second coordinate.
     *
     * <blockquote><q>
     * minx, miny, maxx, maxy indicate the limits of the bounding box using the axis units and order of the
     * specified CRS.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param miny the value to set
     * @return this instance
     * @see #getMiny()
     * @see #setMiny(double)
     */
    public BoundingBox miny(double miny) {
        setMiny(miny);
        return this;
    }

    /**
     * Gets {@link #maxx(double) maxx}.
     *
     * @return the value of {@code maxx}
     * @see #maxx(double)
     */
    public double getMaxx() {
        return maxx;
    }

    /**
     * Sets {@link #maxx(double) maxx}.
     *
     * @param maxx the value to set
     * @see #maxx(double)
     */
    public void setMaxx(double maxx) {
        this.maxx = maxx;
    }

    /**
     * Maximum of the first coordinate.
     *
     * <blockquote><q>
     * minx, miny, maxx, maxy indicate the limits of the bounding box using the axis units and order of the
     * specified CRS.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param maxx the value to set
     * @return this instance
     * @see #getMaxx()
     * @see #setMaxx(double)
     */
    public BoundingBox maxx(double maxx) {
        setMaxx(maxx);
        return this;
    }

    /**
     * Gets {@link #maxy(double) maxy}.
     *
     * @return the value of {@code maxy}
     * @see #maxy(double)
     */
    public double getMaxy() {
        return maxy;
    }

    /**
     * Sets {@link #maxy(double) maxy}.
     *
     * @param maxy the value to set
     * @see #maxy(double)
     */
    public void setMaxy(double maxy) {
        this.maxy = maxy;
    }

    /**
     * Maximum of the second coordinate.
     *
     * <blockquote><q>
     * minx, miny, maxx, maxy indicate the limits of the bounding box using the axis units and order of the
     * specified CRS.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param maxy the value to set
     * @return this instance
     * @see #getMaxy()
     * @see #setMaxy(double)
     */
    public BoundingBox maxy(double maxy) {
        setMaxy(maxy);
        return this;
    }

    /**
     * Gets {@link #resx(Double) resx}.
     *
     * @return the value of {@code resx}
     * @see #resx(Double)
     */
    public Double getResx() {
        return resx;
    }

    /**
     * Sets {@link #resx(Double) resx}.
     *
     * @param resx the value to set
     * @see #resx(Double)
     */
    public void setResx(Double resx) {
        this.resx = resx;
    }

    /**
     * Spatial resolution along the first axis, {@code null} if absent.
     *
     * <blockquote><q>
     * resx and resy (optional) indicate the spatial resolution of the data comprising the layer in those
     * same units.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param resx the value to set
     * @return this instance
     * @see #getResx()
     * @see #setResx(Double)
     */
    public BoundingBox resx(Double resx) {
        setResx(resx);
        return this;
    }

    /**
     * Gets {@link #resy(Double) resy}.
     *
     * @return the value of {@code resy}
     * @see #resy(Double)
     */
    public Double getResy() {
        return resy;
    }

    /**
     * Sets {@link #resy(Double) resy}.
     *
     * @param resy the value to set
     * @see #resy(Double)
     */
    public void setResy(Double resy) {
        this.resy = resy;
    }

    /**
     * Spatial resolution along the second axis, {@code null} if absent.
     *
     * <blockquote><q>
     * resx and resy (optional) indicate the spatial resolution of the data comprising the layer in those
     * same units.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param resy the value to set
     * @return this instance
     * @see #getResy()
     * @see #setResy(Double)
     */
    public BoundingBox resy(Double resy) {
        setResy(resy);
        return this;
    }

    /**
     * Converts this box to an envelope, placing the numbers on the CRS axes according to the version of the
     * document the box comes from. In WMS 1.1.1, x is always the longitude:
     *
     * <blockquote><q>
     * When the SRS is a Platte Carrée projection of longitude and latitude coordinates, X refers to the
     * longitudinal axis and Y to the latitudinal axis.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=1081&amp;format=pdf#page=29">; OGC WMS 1.1.1</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>1.1.1: the CRS is made {@linkplain AxesConvention#RIGHT_HANDED right-handed} (longitude first for EPSG:4326).</li>
     * <li>1.3.0 or unknown version: the CRS is used as defined by its authority.</li>
     * <li>{@code null} if the CRS is {@code null} or cannot be resolved, no exception is thrown.</li>
     * </ul>
     * <pre>
     * Envelope e = box.toEnvelope(capabilities.getVersion());
     * </pre>
     *
     * @param version version of the capabilities document the box comes from, may be {@code null}
     * @return the envelope, or {@code null} if the CRS is unknown
     */
    public Envelope toEnvelope(WMSVersion version) {
        if (crs == null) return null;
        CoordinateReferenceSystem c;
        try {
            c = CRS.forCode(crs);
        } catch (FactoryException e) {
            return null;
        }
        if (version == WMSVersion.v111) {
            c = AbstractCRS.castOrCopy(c).forConvention(AxesConvention.RIGHT_HANDED);
        }
        final GeneralEnvelope env = new GeneralEnvelope(c);
        env.setRange(0, minx, maxx);
        env.setRange(1, miny, maxy);
        return env;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final BoundingBox other = (BoundingBox) obj;
        return Objects.equals(crs, other.crs)
                && Objects.equals(minx, other.minx)
                && Objects.equals(miny, other.miny)
                && Objects.equals(maxx, other.maxx)
                && Objects.equals(maxy, other.maxy)
                && Objects.equals(resx, other.resx)
                && Objects.equals(resy, other.resy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(crs, minx, miny, maxx, maxy, resx, resy);
    }

    @Override
    public String toString() {
        return "BoundingBox[crs=" + crs + ", minx=" + minx + ", miny=" + miny + ", maxx=" + maxx + ", maxy=" + maxy + ", resx=" + resx + ", resy=" + resy + "]";
    }
}
