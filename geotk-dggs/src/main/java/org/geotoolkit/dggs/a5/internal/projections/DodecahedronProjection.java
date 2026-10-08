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
package org.geotoolkit.dggs.a5.internal.projections;

import org.apache.sis.maths.Vector2D;
import org.apache.sis.maths.Vector3D;
import org.geotoolkit.dggs.a5.internal.core.Origin;
import static org.geotoolkit.dggs.a5.internal.core.Constants.PI_OVER_5;
import static org.geotoolkit.dggs.a5.internal.core.Constants.TWO_PI_OVER_5;
import static org.geotoolkit.dggs.a5.internal.core.Constants.distanceToEdge;
import static org.geotoolkit.dggs.a5.internal.core.Constants.interhedralAngle;
import static org.geotoolkit.dggs.a5.internal.core.CoordinateTransforms.toCartesian;
import static org.geotoolkit.dggs.a5.internal.core.CoordinateTransforms.toFace;
import static org.geotoolkit.dggs.a5.internal.core.CoordinateTransforms.toPolar;
import static org.geotoolkit.dggs.a5.internal.core.CoordinateTransforms.toSpherical;
import static org.geotoolkit.dggs.a5.internal.core.Origins.origins;
import static org.geotoolkit.dggs.a5.internal.core.Tiling.getQuintantVertices;

/**
 * Dodecahedron projection: between spherical coordinates and the face coordinates of one origin.
 *
 * <p>Port of upstream {@code projections/dodecahedron.ts}.</p>
 *
 * <p><b>Thread safety:</b> upstream instances are shared singletons (in cell, cap, line,
 * triple-cells modules) filling their face and spherical triangle caches lazily on demand.
 * Here both caches are filled eagerly in the constructor (30 face triangles, 240 spherical
 * triangles, the same values the lazy fill produces) and never modified afterwards: instances
 * are immutable and safe to share between threads. The module-level {@code crs} is a
 * static final instance.</p>
 *
 * <p>The TS types {@code FaceTriangleIndex} (0-9) and {@code OriginId} (0-11) are {@code int}.</p>
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public class DodecahedronProjection {

    private static final CRS crs = new CRS();

    /**
     * Face triangles (FaceTriangle: three Face [x, y]), indexed by face triangle index
     * (+10 when reflected, +20 when reflected and squashed). Shared, never modified.
     */
    private final Vector2D.Double[][] faceTriangles = new Vector2D.Double[30][];
    /**
     * Spherical triangles (three Cartesian [x, y, z]), indexed by {@code 10 * originId + faceTriangleIndex}
     * (+120 when reflected). Shared, never modified.
     */
    private final Vector3D.Double[][] sphericalTriangles = new Vector3D.Double[240][];
    private final EqualAreaProjection equalArea;
    private final GnomonicProjection gnomonic;

    public DodecahedronProjection() {
        this.equalArea = new EqualAreaProjection(crs.getCanonicalTriangle());
        this.gnomonic = new GnomonicProjection();
        // Thread safety: eager fill of the upstream lazy caches. Face triangles first,
        // the spherical triangles are built from the (reflected squashed) face triangles.
        for (int faceTriangleIndex = 0; faceTriangleIndex < 10; faceTriangleIndex++) {
            this.faceTriangles[faceTriangleIndex] = this.getFaceTriangleInternal(faceTriangleIndex);
            this.faceTriangles[faceTriangleIndex + 10] = this.getReflectedFaceTriangle(faceTriangleIndex, false);
            this.faceTriangles[faceTriangleIndex + 20] = this.getReflectedFaceTriangle(faceTriangleIndex, true);
        }
        for (int originId = 0; originId < 12; originId++) {
            for (int faceTriangleIndex = 0; faceTriangleIndex < 10; faceTriangleIndex++) {
                final int index = 10 * originId + faceTriangleIndex; // 0-119
                this.sphericalTriangles[index] = this.getSphericalTriangleInternal(faceTriangleIndex, originId, false);
                this.sphericalTriangles[index + 120] = this.getSphericalTriangleInternal(faceTriangleIndex, originId, true);
            }
        }
    }

    /**
     * Projects spherical coordinates to face coordinates using dodecahedron projection
     * @param spherical Spherical coordinates [theta, phi]
     * @param originId Origin ID
     * @return Face coordinates [x, y]
     */
    public Vector2D.Double forward(Vector2D.Double spherical, int originId) {
        return this.forwardCartesian(toCartesian(spherical), originId);
    }

    /**
     * Same as {@code forward} but takes a Cartesian unit vector — skips the
     * {@code toCartesian} round-trip when the caller already has the Cartesian
     * form.
     * @param unprojected Cartesian [x, y, z] unit vector
     * @param originId Origin ID
     * @return Face coordinates [x, y]
     */
    public Vector2D.Double forwardCartesian(Vector3D.Double unprojected, int originId) {
        final Origin origin = origins.get(originId);

        // Transform back origin space
        final Vector3D.Double out = origin.inverseQuat().rotate(unprojected);

        // Unproject gnomonically to polar coordinates in origin space
        final Vector2D.Double projectedSpherical = toSpherical(out);
        Vector2D.Double polar = this.gnomonic.forward(projectedSpherical);

        // Rotate around face axis to remove origin rotation
        polar = new Vector2D.Double(polar.x, polar.y - origin.angle());
        final int faceTriangleIndex = this.getFaceTriangleIndex(polar);

        final boolean reflect = this.shouldReflect(polar);
        final Vector2D.Double[] faceTriangle = this.getFaceTriangle(faceTriangleIndex, reflect, false);
        final Vector3D.Double[] sphericalTriangle = this.getSphericalTriangle(faceTriangleIndex, originId, reflect);
        return this.equalArea.forward(unprojected, sphericalTriangle, faceTriangle);
    }

    /**
     * Unprojects face coordinates to spherical coordinates using dodecahedron projection
     * @param face Face coordinates [x, y]
     * @param originId Origin ID
     * @return Spherical coordinates [theta, phi]
     */
    public Vector2D.Double inverse(Vector2D.Double face, int originId) {
        final Vector2D.Double polar = toPolar(face);
        final int faceTriangleIndex = this.getFaceTriangleIndex(polar);

        final boolean reflect = this.shouldReflect(polar);
        final Vector2D.Double[] faceTriangle = this.getFaceTriangle(faceTriangleIndex, reflect, false);
        final Vector3D.Double[] sphericalTriangle = this.getSphericalTriangle(faceTriangleIndex, originId, reflect);
        final Vector3D.Double unprojected = this.equalArea.inverse(face, faceTriangle, sphericalTriangle);
        return toSpherical(unprojected);
    }

    /**
     * Detects when point is beyond the edge of the dodecahedron face
     * In the standard case (reflect = false), the face and spherical triangle can be
     * used directly.
     * In the reflected case (reflect = true), the point is beyond the edge of the dodecahedron face,
     * and so the face triangle is squashed to unproject correctly onto the neighboring dodecahedron face.
     * @param polar Polar coordinates
     * @return True if point is beyond the edge of the dodecahedron face
     */
    private boolean shouldReflect(Vector2D.Double polar) {
        final double rho = polar.x, gamma = polar.y;
        final double D = toFace(new Vector2D.Double(rho, this.normalizeGamma(gamma))).x;
        return D > distanceToEdge;
    }

    /**
     * Given a polar coordinate, returns the index of the face triangle it belongs to
     * @param polar Polar coordinates
     * @return Face triangle index, value from 0 to 9
     */
    private int getFaceTriangleIndex(Vector2D.Double polar) {
        final double gamma = polar.y;
        return (int) ((Math.floor(gamma / PI_OVER_5) + 10) % 10);
    }

    /**
     * Gets the face triangle for a given polar coordinate
     * @param faceTriangleIndex Face triangle index, value from 0 to 9
     * @param reflected default false
     * @param squashed default false
     * @return FaceTriangle: 3 vertices in counter-clockwise order (shared, do not modify the array)
     */
    private Vector2D.Double[] getFaceTriangle(int faceTriangleIndex, boolean reflected, boolean squashed) {
        int index = faceTriangleIndex;
        if (reflected) {
            index += squashed ? 20 : 10;
        }
        // Precomputed in the constructor (upstream: lazily cached)
        return this.faceTriangles[index];
    }

    private Vector2D.Double[] getFaceTriangleInternal(int faceTriangleIndex) {
        final int quintant = ((faceTriangleIndex + 1) / 2) % 5;

        final Vector2D.Double[] quintantVertices = getQuintantVertices(quintant).getVertices();
        final Vector2D.Double vCenter = quintantVertices[0], vCorner1 = quintantVertices[1], vCorner2 = quintantVertices[2];
        //const vVertex = [distanceToEdge, distanceToEdge] as Face;
        final Vector2D.Double vEdgeMidpoint = vCorner1.lerp(vCorner2, 0.5);

        // Sign of gamma determines which triangle we want to use, and thus vertex order
        final boolean even = faceTriangleIndex % 2 == 0;

        // Note: center & midpoint compared to DGGAL implementation are swapped
        // as we are using a dodecahedron, rather than a icosahedron.
        return even ? new Vector2D.Double[]{vCenter, vEdgeMidpoint, vCorner1} : new Vector2D.Double[]{vCenter, vCorner2, vEdgeMidpoint};
    }

    private Vector2D.Double[] getReflectedFaceTriangle(int faceTriangleIndex, boolean squashed) {
        // First obtain ordinary unreflected triangle
        final Vector2D.Double[] triangle = this.getFaceTriangleInternal(faceTriangleIndex);
        final Vector2D.Double B = triangle[1], C = triangle[2];

        // Reflect dodecahedron center (A) across edge (BC)
        final boolean even = faceTriangleIndex % 2 == 0;
        final Vector2D.Double midpoint = even ? B : C;

        // Squashing is important. A squashed triangle when unprojected will yield the correct spherical triangle.
        final Vector2D.Double A = triangle[0].combine(-1.0, midpoint, squashed ? 1 + 1 / Math.cos(interhedralAngle) : 2);

        // Swap midpoint and corner to maintain correct vertex order
        return new Vector2D.Double[]{A, C, B};
    }

    /**
     * Gets the spherical triangle for a given face triangle index and origin.
     * Package-private for tests (upstream tests call the private method).
     * @param faceTriangleIndex Face triangle index
     * @param originId Origin ID
     * @param reflected default false
     * @return Spherical triangle, three Cartesian [x, y, z] (shared, do not modify the array)
     */
    Vector3D.Double[] getSphericalTriangle(int faceTriangleIndex, int originId, boolean reflected) {
        int index = 10 * originId + faceTriangleIndex; // 0-119
        if (reflected) {
            index += 120;
        }
        // Precomputed in the constructor (upstream: lazily cached)
        return this.sphericalTriangles[index];
    }

    private Vector3D.Double[] getSphericalTriangleInternal(int faceTriangleIndex, int originId, boolean reflected) {
        final Origin origin = origins.get(originId);
        final Vector2D.Double[] faceTriangle = this.getFaceTriangle(faceTriangleIndex, reflected, true);

        final Vector3D.Double[] sphericalTriangle = new Vector3D.Double[faceTriangle.length];
        for (int i = 0; i < faceTriangle.length; i++) {
            final Vector2D.Double polar = toPolar(faceTriangle[i]);
            final Vector2D.Double rotatedPolar = new Vector2D.Double(polar.x, polar.y + origin.angle());
            final Vector3D.Double rotated = origin.quat().rotate(toCartesian(this.gnomonic.inverse(rotatedPolar)));
            sphericalTriangle[i] = crs.getVertex(rotated);
        }
        return sphericalTriangle;
    }

    /**
     * Normalizes gamma to the range [-PI_OVER_5, PI_OVER_5]
     * @param gamma The gamma value to normalize, in radians
     * @return Normalized gamma value, in radians
     */
    public double normalizeGamma(double gamma) {
        final double segment = gamma / TWO_PI_OVER_5;
        final double sCenter = Math.round(segment);
        final double sOffset = segment - sCenter;

        // Azimuthal angle from triangle bisector
        final double beta = sOffset * TWO_PI_OVER_5;
        return beta;
    }
}
