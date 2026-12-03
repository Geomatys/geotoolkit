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
import static org.geotoolkit.dggs.a5.internal.Fixtures.assertCloseToArray;
import static org.geotoolkit.dggs.a5.internal.core.Pentagon.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Port of upstream {@code tests/pentagon.test.ts}.
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public class PentagonTest {

    // ---- describe: PentagonAngles ----
    @Test
    void has_correct_angle_values() {
        assertEquals(72, A);
        assertEquals(127.94543761193603, B);
        assertEquals(108, C);
        assertEquals(82.29202980963508, D);
        assertEquals(149.7625318412527, E);
    }

    // ---- describe: PentagonVertices ----
    @Test
    void pentagon_vertices_has_correct_vertex_coordinates() {
        // Vertex a
        assertEquals(0, a.x);
        assertEquals(0, a.y);

        // Vertex b
        assertEquals(0.1993818474311588, b.x);
        assertEquals(0.3754138223914238, b.y);

        // Vertex c
        assertEquals(0.6180339887498949, c.x);
        assertEquals(0.4490279765795854, c.y);

        // Vertex d
        assertEquals(0.8174158361810537, d.x);
        assertEquals(0.0736141541881617, d.y);

        // Vertex e
        assertEquals(0.418652141318736, e.x);
        assertEquals(-0.07361415418816161, e.y);
    }

    // ---- describe: PentagonShape ----
    @Test
    void pentagon_shape_has_correct_vertices() {
        final double[][] expected = {
            {0, 0},
            {0.1993818474311588, 0.3754138223914238},
            {0.6180339887498949, 0.4490279765795854},
            {0.8174158361810537, 0.0736141541881617},
            {0.418652141318736, -0.07361415418816161}
        };

        final Vector2D.Double[] vertices = PENTAGON.getVertices();
        for (int i = 0; i < vertices.length; i++) {
            assertEquals(expected[i][0], vertices[i].x);
            assertEquals(expected[i][1], vertices[i].y);
        }
    }

    // ---- describe: TriangleVertices ----
    @Test
    void triangle_vertices_has_correct_vertex_coordinates() {
        // Vertex u
        assertEquals(0, u.x);
        assertEquals(0, u.y);

        // Vertex v
        assertEquals(0.6180339887498949, v.x);
        assertEquals(0.4490279765795854, v.y);

        // Vertex w
        assertEquals(0.6180339887498949, w.x);
        assertEquals(-0.4490279765795854, w.y);

        // Angle V
        assertEquals(0.6283185307179586, V);
    }

    // ---- describe: TriangleShape ----
    @Test
    void triangle_shape_has_correct_vertices() {
        final double[][] expected = {
            {0, 0},
            {0.6180339887498949, 0.4490279765795854},
            {0.6180339887498949, -0.4490279765795854}
        };

        final Vector2D.Double[] vertices = TRIANGLE.getVertices();
        for (int i = 0; i < vertices.length; i++) {
            assertEquals(expected[i][0], vertices[i].x);
            assertEquals(expected[i][1], vertices[i].y);
        }
    }

    // ---- describe: BasisMatrices ----
    @Test
    void has_correct_basis_and_inverse() {
        final double[] expectedBasis = {0.6180339887498949, 0.4490279765795854, 0.6180339887498949, -0.4490279765795854};

        final double[] expectedInverse = {0.8090169943749475, 0.8090169943749475, 1.1135163644116068, -1.1135163644116068};

        final double[] basis = columnMajor(BASIS);
        for (int i = 0; i < basis.length; i++) {
            assertEquals(expectedBasis[i], basis[i]);
        }

        final double[] inverse = columnMajor(BASIS_INVERSE);
        for (int i = 0; i < inverse.length; i++) {
            assertEquals(expectedInverse[i], inverse[i]);
        }

        // Verify BASIS * BASIS_INVERSE = Identity
        assertCloseToArray(new double[]{1, 0, 0, 1}, columnMajor(BASIS.copy().multiply(BASIS_INVERSE)), 10);
    }

    /**
     * The matrix values in the column-major order of upstream (gl-matrix).
     */
    private static double[] columnMajor(Matrix2D m) {
        return new double[]{m.get(0, 0), m.get(1, 0), m.get(0, 1), m.get(1, 1)};
    }
}
