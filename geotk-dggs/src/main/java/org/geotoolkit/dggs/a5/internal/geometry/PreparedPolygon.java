/**
 * Copyright (C) 2026 Geomatys and A5 contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.geotoolkit.dggs.a5.internal.geometry;

import java.util.Arrays;
import org.apache.sis.geometries.spherical.SphericalPolygon;
import org.apache.sis.maths.Vector;
import org.apache.sis.maths.Vector3D;

/**
 * Polygon prepared for repeated containment tests: rings, per-edge great-circle
 * normals, bounding cap, and a reference point for the crossing-number test.
 *
 * <p>The reference point sits just OUTSIDE the cap (angle capAngle + 0.2 from its
 * center) rather than at the antipode: probes come from inside the cap, so
 * the probe->ref arc plane stays well conditioned (|p × ref| >= sin 0.2). The
 * fast path is disabled for very large polygons (cap over ~79°), where that
 * construction can't keep the arc short — those fall back to the winding test.</p>
 *
 * <p>Port of upstream {@code geometry/prepared-polygon.ts}: spherical polygon (with holes)
 * prepared for repeated point-containment tests: bounding-cap prefilter, then a trig-free
 * crossing-number test with the winding-number test as a robust fallback.
 * The upstream {@code PreparedPolygon} interface is this record; the module functions
 * are its static methods. Instances are immutable (arrays must not be modified) and thread-safe.</p>
 *
 * @param ringVecsList rings of Cartesian [x, y, z] unit vectors, outer ring first, then holes (not closed)
 * @param ringNormals per ring, great-circle plane normal of every segment (see {@link SphericalPolygon#edgeNormals(Vector[])})
 * @param cap bounding cap of the polygon
 * @param ref Cartesian [x, y, z] reference point outside the polygon for the crossing-number test
 * @param useFast whether the crossing-number test against {@code ref} can be used
 * @param insideRefs Reference points known to be INSIDE the polygon, for polygons whose
 *        bounding cap reaches a hemisphere; empty otherwise (see {@code interiorRefs}).
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public record PreparedPolygon(Vector3D.Double[][] ringVecsList, Vector<?>[][] ringNormals, BoundingCap cap,
        Vector3D.Double ref, boolean useFast, Vector3D.Double[] insideRefs) {

    private static final Vector3D.Double Z_AXIS = new Vector3D.Double(0, 0, 1);
    private static final Vector3D.Double X_AXIS = new Vector3D.Double(1, 0, 0);

    /**
     * Point-in-polygon for a polygon with holes: inside the outer ring and
     * outside every hole ring. Winding-number test — robust but O(atan2) per
     * edge; used as the fallback for the crossing-number fast path below.
     */
    private static boolean pointInPolygonRings(Vector3D.Double point, Vector3D.Double[][] ringVecsList) {
        if (!SphericalPolygon.ringContains(ringVecsList[0], point)) return false;
        for (int r = 1; r < ringVecsList.length; r++) {
            if (SphericalPolygon.ringContains(ringVecsList[r], point)) return false;
        }
        return true;
    }

    /**
     * Bounding cap of the polygon: every polygon point is within the cap.
     * The winding-number PIP is blind at the polygon's ANTIPODE (the angle sum is
     * ±2π there too), so distant probes MUST be rejected by the cap first. The cap
     * angle is bounded by the farthest ring vertex plus half the longest edge (any
     * point of an edge arc is within half the edge length of an endpoint).
     *
     * @param center Cartesian [x, y, z] unit vector, center of the cap
     * @param angle Cap half-angle in radians; kept alongside minDot so no lossy acos(minDot) round-trip is needed
     * @param minDot cosine of the cap half-angle
     */
    public record BoundingCap(Vector3D.Double center, double angle, double minDot) {
    }

    private static BoundingCap boundingCap(Vector3D.Double[][] ringVecsList) {
        Vector3D.Double center = new Vector3D.Double();
        for (Vector3D.Double v : ringVecsList[0]) {
            center = center.add(v);
        }
        final double len = center.length();
        if (len < 1e-12) return new BoundingCap(Z_AXIS, Math.PI, -1);
        center = center.scale(1 / len);

        double maxAngle = 0;
        double maxEdge = 0;
        for (Vector3D.Double[] ringVecs : ringVecsList) {
            for (int i = 0; i < ringVecs.length; i++) {
                final Vector3D.Double v = ringVecs[i];
                final Vector3D.Double w = ringVecs[(i + 1) % ringVecs.length];
                maxAngle = Math.max(maxAngle, center.shortestAngle(v));
                maxEdge = Math.max(maxEdge, v.shortestAngle(w));
            }
        }
        final double capAngle = Math.min(Math.PI, maxAngle + maxEdge / 2);
        return new BoundingCap(center, capAngle, Math.cos(capAngle));
    }

    /**
     * @param ringVecsList rings of Cartesian [x, y, z] unit vectors, outer ring first, then holes (not closed)
     * @return prepared polygon
     */
    public static PreparedPolygon preparePolygon(Vector3D.Double[][] ringVecsList) {
        final BoundingCap cap = boundingCap(ringVecsList);
        final Vector<?>[][] ringNormals = new Vector<?>[ringVecsList.length][];
        for (int r = 0; r < ringVecsList.length; r++) {
            ringNormals[r] = SphericalPolygon.edgeNormals(ringVecsList[r]);
        }
        final double capAngle = cap.angle;
        final boolean useFast = cap.minDot > -1 && capAngle < 1.37;
        final Vector3D.Double c = cap.center;
        // unit vector perpendicular to the cap center
        final Vector3D.Double perp = c.cross(Math.abs(c.z) < 0.9 ? Z_AXIS : X_AXIS);
        final double perpLen = perp.length();
        final double dLen = (perpLen == 0 || Double.isNaN(perpLen)) ? 1 : perpLen; // JS `|| 1`
        final double theta = capAngle + 0.2;
        final double cosT = Math.cos(theta);
        final double sinT = Math.sin(theta) / dLen;
        final Vector3D.Double ref = c.combine(cosT,perp, sinT);
        final Vector3D.Double[] insideRefs = capAngle >= Math.PI / 2 ? interiorRefs(ringVecsList[0], ringNormals[0]) : new Vector3D.Double[0];
        return new PreparedPolygon(ringVecsList, ringNormals, cap, ref, useFast, insideRefs);
    }

    // How far the interior reference points sit from the ring edge, in radians.
    // Far above CROSSING_EPS so crossing tests against the edge stay well
    // conditioned, far below any cell size so they can't clip another edge.
    private static final double INTERIOR_REF_OFFSET = 1e-7;
    private static final int INTERIOR_REF_COUNT = 3;

    /**
     * Points just inside the midpoints of the outer ring's longest edges.
     *
     * The winding-number test answers "is the point in the region that does not
     * contain the point's own antipode", which is only containment when the
     * polygon lies within a hemisphere. For larger polygons a crossing test is
     * needed, and that needs a reference point whose containment is known. The
     * interior side of each edge follows the ring's winding ({@code SphericalPolygon.orientation}),
     * the same convention the boundary-cell filter uses. Several are kept in case
     * a probe falls near-degenerately against one.
     */
    private static Vector3D.Double[] interiorRefs(Vector3D.Double[] ring, Vector<?>[] normals) {
        final int side = SphericalPolygon.orientation(ring);
        final double[] lengths = new double[ring.length];
        final Integer[] edges = new Integer[ring.length];
        for (int i = 0; i < ring.length; i++) {
            edges[i] = i;
            lengths[i] = ring[i].shortestAngle(ring[(i + 1) % ring.length]);
        }
        // stable sort, descending length (same as JS `b.length - a.length` comparator)
        Arrays.sort(edges, (a, b) -> {
            final double d = lengths[b] - lengths[a];
            return d < 0 ? -1 : (d > 0 ? 1 : 0);
        });
        final Vector3D.Double[] refs = new Vector3D.Double[Math.min(INTERIOR_REF_COUNT, edges.length)];
        for (int k = 0; k < refs.length; k++) {
            final int i = edges[k];
            final Vector3D.Double mid = ring[i].add(ring[(i + 1) % ring.length]).normalize();
            // For a counter-clockwise ring, each edge's normal points to its interior side
            final Vector<?> inward = normals[i].normalize();
            refs[k] = mid.combine(1.0, inward, side * INTERIOR_REF_OFFSET).normalize();
        }
        return refs;
    }

    private static final double CROSSING_EPS = 1e-14;

    private static Boolean crossingParity(Vector3D.Double p, PreparedPolygon prep) {
        return crossingParity(p, prep, prep.ref);
    }

    /**
     * Crossing-number containment: count proper crossings of the arc probe->ref
     * with every ring edge (just sign tests — no trig); odd parity = inside
     * ({@code ref} is outside the polygon, and the even-odd rule handles holes for
     * free). Returns null (upstream undefined) on any near-degenerate sign (probe or a vertex on
     * an arc plane) — the caller falls back to the winding test, which also keeps
     * on-edge tie-breaking identical to the previous implementation.
     */
    private static Boolean crossingParity(Vector3D.Double p, PreparedPolygon prep, Vector3D.Double r) {
        // normal of the probe->ref arc plane
        final Vector3D.Double ab = p.cross(r);
        int crossings = 0;
        for (int ri = 0; ri < prep.ringVecsList.length; ri++) {
            final Vector3D.Double[] verts = prep.ringVecsList[ri];
            final Vector<?>[] norms = prep.ringNormals[ri];
            final int n = verts.length;
            final double sFirst = ab.dot(verts[0]);
            if (Math.abs(sFirst) < CROSSING_EPS) return null;
            double sPrev = sFirst;
            for (int i = 0; i < n; i++) {
                final double sNext;
                if (i + 1 == n) {
                    sNext = sFirst;
                } else {
                    sNext = ab.dot(verts[i + 1]);
                    if (Math.abs(sNext) < CROSSING_EPS) return null;
                }
                if (sPrev * sNext < 0) {
                    // edge endpoints straddle the probe arc's plane: test whether the
                    // probe arc straddles the edge's plane on the matching side
                    final Vector<?> cd = norms[i];
                    final double cbd = -cd.dot(r);
                    final double dac = cd.dot(p);
                    if (Math.abs(cbd) < CROSSING_EPS || Math.abs(dac) < CROSSING_EPS) return null;
                    final double acb = -sPrev;
                    if (acb * cbd > 0 && acb * dac > 0) crossings++;
                }
                sPrev = sNext;
            }
        }
        return (crossings & 1) == 1;
    }

    /**
     * Full containment test of a point: cap prefilter, then crossing test with winding fallback.
     *
     * @param p Cartesian [x, y, z] unit vector
     * @param prep prepared polygon
     * @return true if the point is inside the polygon
     */
    public static boolean pointInPreparedPolygon(Vector3D.Double p, PreparedPolygon prep) {
        final BoundingCap cap = prep.cap;
        if (p.dot(cap.center) < cap.minDot) return false;
        // Polygons reaching a hemisphere: crossing parity against a point known to
        // be inside (even parity = same side = inside)
        for (int i = 0; i < prep.insideRefs.length; i++) {
            final Boolean result = crossingParity(p, prep, prep.insideRefs[i]);
            if (result != null) return !result;
        }
        if (prep.useFast) {
            final Boolean result = crossingParity(p, prep);
            if (result != null) return result;
        }
        return pointInPolygonRings(p, prep.ringVecsList);
    }
}
