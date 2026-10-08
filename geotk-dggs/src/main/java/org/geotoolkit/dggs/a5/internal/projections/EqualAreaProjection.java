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

import org.apache.sis.maths.Affine2D;
import org.apache.sis.maths.Vector2D;
import org.apache.sis.maths.Vector3D;
import static org.apache.sis.geometries.spherical.SphericalTriangle.signedExcess;
import static org.geotoolkit.dggs.a5.internal.core.CoordinateTransforms.barycentricToFace;
import static org.geotoolkit.dggs.a5.internal.core.CoordinateTransforms.faceToBarycentric;

/**
 * Equal area projection originally described by:
 * Snyder92 (AN EQUAL-AREA MAP PROJECTION FOR POLYHEDRAL GLOBES)
 * Closed form equations due to Brenton R. S. Recht
 *
 * <p>The projection maps a point V within a spherical triangle ABC onto a planar
 * point F (within a planar triangle), in an equal-area-preserving manner.</p>
 *
 * <p>The first point of the triangle (A) is known as the radiating vertex and the
 * choice of this vertex subtly modifies how the projection behaves. All three
 * choices will yield an equal area projection, but the cusps will vary.</p>
 *
 * <p>The transformation is done via an intermediate point P, which is obtained by
 * intersecting the two great circles formed by A&amp;V and B&amp;C (hence why A is special)</p>
 *
 * <p>The equal-area transformation is then done by computing the ratio of areas between
 * triangles ABP &amp; ABC</p>
 *
 * <p>The inverse follows the reverse procedure of obtaining P from the face triangle
 * by inverting the equal-area transformation, before slerping between A&amp;P to obtain V</p>
 *
 * <p>Port of upstream {@code projections/equal-area.ts}. Instances are immutable and thread-safe.</p>
 *
 * <p>Spherical triangles are three Cartesian [x, y, z] unit vectors, face triangles three
 * Face [x, y] points.</p>
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public class EqualAreaProjection {

    /**
     * Constants of a spherical triangle, see {@link #computeConstants(Vector3D.Double[])}.
     *
     * @param AdotB A · B — the canonical ("even") B-C orientation
     * @param AdotC A · C — the mirror ("odd") orientation, with B and C swapped
     * @param alphaTransform Affine transform for alpha direction vector to p (do not modify)
     * @param areaABC spherical triangle area
     * @param volumeABC A · (B × C) — signed triple product (volume of parallelpiped formed)
     */
    public record TriangleConstants(
            double AdotB,
            double AdotC,
            Affine2D alphaTransform,
            double areaABC,
            double volumeABC) {
    }

    // By assuming that the geometry of the spherical triangle used is constant (up to
    // rotations on a sphere), a number of constants can be precomputed and reused
    private final TriangleConstants constants;

    /**
     * @param canonicalTriangle Spherical triangle, three Cartesian [x, y, z] unit vectors
     */
    public EqualAreaProjection(Vector3D.Double[] canonicalTriangle) {
        this.constants = EqualAreaProjection.computeConstants(canonicalTriangle);
    }

    /**
     * @param sphericalTriangle Spherical triangle, three Cartesian [x, y, z] unit vectors
     * @return the triangle constants
     */
    public static TriangleConstants computeConstants(Vector3D.Double[] sphericalTriangle) {
        final Vector3D.Double A = sphericalTriangle[0], B = sphericalTriangle[1], C = sphericalTriangle[2];
        final Vector3D.Double BxC = B.cross(C);
        final double AdotB = A.dot(B);
        final double AdotC = A.dot(C);
        final double BdotC = B.dot(C);

        final double V = A.dot(BxC);
        final double P = AdotC + BdotC;
        final double Q = AdotB + 1;
        final double R = AdotB * BdotC - AdotC;
        final double F = P * P - Q * Q;
        final double G = 2 * Q * R;
        // gl-matrix mat2d [a, b, c, d, tx, ty] = [V² - F, -G, -2VP, 2VQ, V² + F, G]
        final Affine2D alphaTransform = new Affine2D(V * V - F, -2 * V * P, V * V + F, -G, 2 * V * Q, G);

        return new TriangleConstants(AdotB, AdotC, alphaTransform, signedExcess(A, B, C), V);
    }

    /**
     * Forward projection: converts a spherical point to face coordinates
     * @param V The spherical point to project, Cartesian [x, y, z]
     * @param sphericalTriangle The spherical triangle vertices
     * @param faceTriangle The face triangle vertices
     * @return The face coordinates [x, y]
     */
    public Vector2D.Double forward(Vector3D.Double V, Vector3D.Double[] sphericalTriangle, Vector2D.Double[] faceTriangle) {
        final Vector3D.Double A = sphericalTriangle[0], B = sphericalTriangle[1], C = sphericalTriangle[2];
        final double areaABC = constants.areaABC(), volumeABC = constants.volumeABC();

        // Compute point P, where great circles through A&V and B&C intersect
        final double volumeVBC = V.dot(B.cross(C));
        Vector3D.Double P = V.combine(volumeABC, A, -volumeVBC); // Point along BC chord
        final double D = P.length();
        final double ooD = D > 0 ? 1 / D : 1;
        P = P.scale(ooD);

        // Obtain rho & alpha by ratio of areas
        final double areaABp = Math.max(0, signedExcess(A, B, P));
        final double alpha = areaABp / areaABC;
        final double rho = (D / volumeABC) * Math.sqrt((1 + A.dot(P)) / (1 + A.dot(V)));

        // Construct barycentric triangle and map to face
        final Vector3D.Double b = new Vector3D.Double(1 - rho, rho * (1 - alpha), rho * alpha);
        return barycentricToFace(b, faceTriangle);
    }

    /**
     * Inverse projection: converts face coordinates back to spherical coordinates
     * @param facePoint The face coordinates [x, y]
     * @param faceTriangle The face triangle vertices
     * @param sphericalTriangle The spherical triangle vertices
     * @return The Cartesian [x, y, z] coordinates. When the point is on a triangle vertex,
     *         the vertex of {@code sphericalTriangle} itself is returned (as upstream).
     */
    public Vector3D.Double inverse(Vector2D.Double facePoint, Vector2D.Double[] faceTriangle, Vector3D.Double[] sphericalTriangle) {
        // Map from face to barycentric
        final Vector3D.Double A = sphericalTriangle[0], B = sphericalTriangle[1], C = sphericalTriangle[2];
        final Vector3D.Double b = faceToBarycentric(facePoint, faceTriangle);

        final double threshold = 1 - 1e-14;
        if (b.x > threshold) return A;
        if (b.y > threshold) return B;
        if (b.z > threshold) return C;

        // Normalize odd (mirror-image) triangles to the canonical even orientation
        // by swapping B↔C and the matching weight b1↔b2, so alphaTransform is correct
        final double AdotB = constants.AdotB(), AdotC = constants.AdotC(), areaABC = constants.areaABC();
        final Affine2D alphaTransform = constants.alphaTransform();
        final double faceAdotB = A.dot(B);
        final boolean odd = Math.abs(faceAdotB - AdotB) > Math.abs(faceAdotB - AdotC);
        final Vector3D.Double _B = odd ? C : B;
        final Vector3D.Double _C = odd ? B : C;
        final double b2 = odd ? b.y : b.z;

        // Obtain rho & alpha
        final double rho = 1 - b.x;
        final double alpha = (b2 / rho) * areaABC;

        // Inverse to obtain point P (see forward)
        final Vector2D.Double csAlpha = new Vector2D.Double(Math.cos(alpha), Math.sin(alpha)); // input to alphaTransform
        final Vector2D.Double weightBC = alphaTransform.transform(csAlpha);
        final Vector3D.Double P = _B.combine(weightBC.x, _C, weightBC.y).normalize();

        // Compute weights for A & P
        final double s = A.dot(P);
        final double t = 1 + rho * rho * (s - 1);
        final double weightP = rho * Math.sqrt((1 + t) / (1 + s));
        final double weightA = t - s * weightP;

        return A.combine(weightA, P, weightP);
    }
}
