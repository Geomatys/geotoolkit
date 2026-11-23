/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2025, Geomatys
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
package org.geotoolkit.dggal;

import com.google.common.geometry.S2LatLng;
import com.google.common.geometry.S2Loop;
import com.google.common.geometry.S2Point;
import com.google.common.geometry.S2Polygon;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import javax.measure.Quantity;
import javax.measure.quantity.Area;
import org.apache.sis.geometry.DirectPosition2D;
import org.apache.sis.geometry.wrapper.s2.S2;
import org.apache.sis.maths.SampleSystem;
import org.apache.sis.measure.Quantities;
import org.apache.sis.measure.Units;
import org.apache.sis.referencing.CommonCRS;
import org.apache.sis.referencing.dggs.RefinementLevel;
import org.apache.sis.referencing.dggs.Zone;
import org.apache.sis.referencing.dggs.internal.shared.AbstractZone;
import org.opengis.geometry.DirectPosition;
import org.opengis.metadata.extent.BoundingPolygon;

/**
 *
 * @author Johann Sorel (Geomatys)
 */
final class DGGALZone extends AbstractZone<DGGALDggrs> {

    private static final SampleSystem CRS84 = SampleSystem.of(CommonCRS.WGS84.normalizedGeographic());

    private final long hash;

    public DGGALZone(DGGALDggrs dggrs, long hash) {
        super(dggrs);
        this.hash = hash;
    }

    @Override
    public Object getIdentifier() {
        return hash;
    }

    @Override
    public long getLongIdentifier() {
        return hash;
    }

    @Override
    public CharSequence getTextIdentifier() {
        try {
            return dggrs.dggal.getZoneTextID(hash);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
    }

    @Override
    public String getShapeType() {
        return "?";
    }

    @Override
    public Optional<Quantity<Area>> getArea() {
        try {
            return Optional.of(Quantities.create(dggrs.dggal.getZoneArea(hash), Units.SQUARE_METRE));
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
    }

    @Override
    public RefinementLevel getLocationType() {
        final int level;
        try {
            level = dggrs.dggal.getZoneLevel(hash);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
        return new RefinementLevel(dggrs, level);
    }

    @Override
    public boolean isNeighbor(Object zone) {
        try {
            return dggrs.dggal.areZonesNeighbors(hash, dggrs.dggs.dggh.toLongIdentifier(zone)) != 0;
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
    }

    @Override
    public boolean isSibling(Object zone) {
        try {
            return dggrs.dggal.areZonesSiblings(hash, dggrs.dggs.dggh.toLongIdentifier(zone)) != 0;
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
    }

    @Override
    public boolean isAncestorOf(Object zone, int maxRelativeDepth) {
        try {
            return dggrs.dggal.isZoneAncestorOf(hash, dggrs.dggs.dggh.toLongIdentifier(zone), maxRelativeDepth) != 0;
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
    }

    @Override
    public boolean isDescendantOf(Object zone, int maxRelativeDepth) {
        try {
            return dggrs.dggal.isZoneDescendantOf(hash, dggrs.dggs.dggh.toLongIdentifier(zone), maxRelativeDepth) != 0;
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
    }

    @Override
    public boolean overlaps(Object zone) {
        try {
            return dggrs.dggal.doZonesOverlap(hash, dggrs.dggs.dggh.toLongIdentifier(zone)) != 0;
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
    }

    @Override
    public Zone getFirstParent() {
        long candidate;
        try {
            candidate = dggrs.dggal.getZoneCentroidParent(hash);
            if (candidate == -1) return null;
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
        return new DGGALZone(dggrs, candidate);
    }

    @Override
    public Zone getFirstParent(int refinementLevel) {
        long candidate;
        try {
            double[] centroid = dggrs.dggal.getZoneWGS84Centroid(hash);
            candidate = dggrs.dggal.getZoneFromWGS84Centroid(refinementLevel, centroid);
            if (candidate == -1) {
                //TODO : this is a bug in DGGAL, we should raise the following error, but it causes a lot of errors later on, wait until the stack tolerance improves
                //final String msg = "Could not find parent for zone " + getTextIdentifier() + " at level " + refinementLevel + " position " + Arrays.toString(centroid);
                //throw new DGGALBindingException(new IllegalStateException(msg));
                return null;
            }
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
        return new DGGALZone(dggrs, candidate);
    }

    @Override
    public Collection<? extends Zone> getParents() {
        long[] candidates;
        try {
            candidates = dggrs.dggal.getZoneParents(hash);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }

        final List<Zone> zones = new ArrayList<>(candidates.length);
        for (long cdt : candidates) {
            zones.add(new DGGALZone(dggrs, cdt));
        }
        return zones;
    }

    @Override
    public Collection<? extends Zone> getChildren() {
        long[] candidates;
        try {
            candidates = dggrs.dggal.getZoneChildren(hash);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }

        final List<Zone> zones = new ArrayList<>(candidates.length);
        for (long cdt : candidates) {
            zones.add(new DGGALZone(dggrs, cdt));
        }
        return zones;
    }

    @Override
    public Collection<? extends Zone> getNeighbors() {
        long[] candidates;
        try {
            candidates = dggrs.dggal.getZoneNeighbors(hash);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }

        final List<Zone> zones = new ArrayList<>(candidates.length);
        for (long cdt : candidates) {
            zones.add(new DGGALZone(dggrs, cdt));
        }
        return zones;
    }

    @Override
    public BoundingPolygon getGeographicExtent() {
        double[] boundary;
        try {
            boundary = dggrs.dggal.getZoneWGS84Vertices(hash);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }

        if (boundary == null) return null;
        final List<S2Point> contour = new ArrayList<>(boundary.length/2);
        for (int i = 0, n = boundary.length; i < n ; i+=2) {
            contour.add(S2LatLng.fromRadians(boundary[i], boundary[i+1]).toPoint());
        }
        final S2Loop loop = new S2Loop(contour);
        if (!loop.isNormalized()) {
            //reverse the direction
            loop.invert();
        }
        return S2.toGeographicExtent(new S2Polygon(loop));
    }

    @Override
    public DirectPosition getPosition() {
        double[] centroid;
        try {
            centroid = dggrs.dggal.getZoneWGS84Centroid(hash);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
        return new DirectPosition2D(CRS84.getCoordinateReferenceSystem(),
                Math.toDegrees(centroid[1]),
                Math.toDegrees(centroid[0]));
    }

    /**
     * Returns the DGGAL sub-zones, which may partially overlap this zone in hexagonal grids.
     */
    @Override
    public Stream<Zone> getChildrenAtRelativeDepth(int depth) {
        if (depth == 0) return Stream.of(this);
        final long[] candidates;
        try {
            candidates = dggrs.dggal.getSubZones(hash, depth);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
        return LongStream.of(candidates).mapToObj((long value) -> new DGGALZone(dggrs, value));
    }

    @Override
    public long countChildrenAtRelativeDepth(int depth) {
        try {
            return dggrs.dggal.countSubZones(hash, depth);
        } catch (Throwable ex) {
            throw new DGGALBindingException(ex);
        }
    }


}
