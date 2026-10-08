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
package org.geotoolkit.dggs.a5.internal.core;

import org.apache.sis.maths.Matrix2D;
import org.apache.sis.maths.Vector2D;
import org.geotoolkit.dggs.a5.internal.geometry.PentagonShape;
import static org.geotoolkit.dggs.a5.internal.core.Constants.PI_OVER_10;
import static org.geotoolkit.dggs.a5.internal.core.Constants.PI_OVER_5;
import static org.geotoolkit.dggs.a5.internal.core.Constants.distanceToEdge;

/**
 * Definition of the pentagon and triangle used for tiling the plane, in Face coordinates.
 *
 * <p>Port of upstream {@code core/pentagon.ts}. All values are shared constants: callers
 * must not modify the {@link #BASIS} and {@link #BASIS_INVERSE} matrices.</p>
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public final class Pentagon {

    private Pentagon() {
    }

    // Pentagon vertex angles (degrees)
    public static final double A = 72;
    public static final double B = 127.94543761193603;
    public static final double C = 108;
    public static final double D = 82.29202980963508;
    public static final double E = 149.7625318412527;

    /** Pentagon vertices, Face [x, y]. */
    public static final Vector2D.Double a, b, c, d, e;

    /**
     * Definition of pentagon used for tiling the plane.
     * While this pentagon is not equilateral, it forms a tiling with 5 fold
     * rotational symmetry and thus can be used to tile a regular pentagon.
     */
    public static final PentagonShape PENTAGON;

    /** Triangle vertices (UVW), Face [x, y]. */
    public static final Vector2D.Double u, v, w;
    /** Angle of vertex v, in radians. */
    public static final double V;
    public static final PentagonShape TRIANGLE;

    /**
     * Basis vectors used to layout primitive unit: columns are v and w.
     */
    public static final Matrix2D BASIS;
    /**
     * Inverse of the fixed, provably-invertible lattice basis, computed once.
     */
    public static final Matrix2D BASIS_INVERSE;

    static {
        final Vector2D.Double origin = new Vector2D.Double(0, 0);
        // c & d calculated by circle intersections. Perhaps can obtain geometrically.
        final Vector2D.Double c0 = new Vector2D.Double(0.7885966681787006, 1.6149108024237764);

        // Distance to edge midpoint
        final double edgeMidpointD = 2 * c0.length() * Math.cos(PI_OVER_5);

        // Lattice growth direction is AC, want to rotate it so that it is parallel to x-axis
        final double BASIS_ROTATION = PI_OVER_5 - Math.atan2(c0.y, c0.x); // -27.97 degrees

        // Scale to match unit sphere
        final double scale = (2 * distanceToEdge) / edgeMidpointD;
        a = origin.scale(scale).rotate(origin, BASIS_ROTATION);
        b = new Vector2D.Double(0, 1).scale(scale).rotate(origin, BASIS_ROTATION);
        c = c0.scale(scale).rotate(origin, BASIS_ROTATION);
        d = new Vector2D.Double(1.6171013659387945, 1.054928690397459).scale(scale).rotate(origin, BASIS_ROTATION);
        e = new Vector2D.Double(Math.cos(PI_OVER_10), Math.sin(PI_OVER_10)).scale(scale).rotate(origin, BASIS_ROTATION);

        PENTAGON = new PentagonShape(new Vector2D.Double[]{a, b, c, d, e});

        final double bisectorAngle = Math.atan2(c.y, c.x) - PI_OVER_5;

        // Define triangle also, as UVW
        u = new Vector2D.Double(0, 0);
        final double L = distanceToEdge / Math.cos(PI_OVER_5);

        V = bisectorAngle + PI_OVER_5;
        v = new Vector2D.Double(L * Math.cos(V), L * Math.sin(V));

        final double W = bisectorAngle - PI_OVER_5;
        w = new Vector2D.Double(L * Math.cos(W), L * Math.sin(W));
        TRIANGLE = new PentagonShape(new Vector2D.Double[]{u, v, w});

        BASIS = new Matrix2D(v.x, w.x, v.y, w.y);
        // Inlined 2x2 inverse (rather than a general matrix invert) : with columns v and w,
        // the inverse is (1/det)·[w.y, -w.x ; -v.y, v.x] with det = v.x·w.y - w.x·v.y.
        // Op order matches gl-matrix's mat2.invert so BASIS_INVERSE is bit-identical.
        final double _basisDet = 1 / (v.x * w.y - w.x * v.y);
        BASIS_INVERSE = new Matrix2D(w.y * _basisDet, -w.x * _basisDet, -v.y * _basisDet, v.x * _basisDet);
    }
}
