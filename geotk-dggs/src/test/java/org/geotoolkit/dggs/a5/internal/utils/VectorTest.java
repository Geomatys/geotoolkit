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
package org.geotoolkit.dggs.a5.internal.utils;

import org.apache.sis.geometries.spherical.GreatCircleArc;
import org.apache.sis.maths.Vector;
import org.apache.sis.maths.Vector3D;
import org.junit.jupiter.api.Test;
import static org.geotoolkit.dggs.a5.internal.Fixtures.assertCloseToArray;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Port of upstream {@code tests/utils/vector.test.ts}, applied to {@link GreatCircleArc#interpolate}.
 * Vectors are immutable, so upstream checks that the result is the {@code out} argument are not ported.
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public class VectorTest {

    // ---- describe: Slerp ----

    @Test
    void interpolates_between_two_vectors() {
        final Vector3D.Double A = new Vector3D.Double(1, 0, 0);
        final Vector3D.Double B = new Vector3D.Double(0, 1, 0);

        final Vector<?> result = GreatCircleArc.interpolate(A, B, 0.5);

        assertCloseToArray(new double[]{1 / Math.sqrt(2), 1 / Math.sqrt(2), 0}, result, 6);
    }

    @Test
    void returns_first_vector_at_t_0() {
        final Vector3D.Double A = new Vector3D.Double(1, 0, 0);
        final Vector3D.Double B = new Vector3D.Double(0, 1, 0);

        final Vector<?> result = GreatCircleArc.interpolate(A, B, 0);

        assertCloseToArray(new double[]{1, 0, 0}, result, 6);
    }

    @Test
    void returns_second_vector_at_t_1() {
        final Vector3D.Double A = new Vector3D.Double(1, 0, 0);
        final Vector3D.Double B = new Vector3D.Double(0, 1, 0);

        final Vector<?> result = GreatCircleArc.interpolate(A, B, 1);

        assertCloseToArray(new double[]{0, 1, 0}, result, 6);
    }

    @Test
    void handles_identical_vectors() {
        final Vector3D.Double A = new Vector3D.Double(1, 0, 0);
        final Vector3D.Double B = new Vector3D.Double(1, 0, 0);

        final Vector<?> result = GreatCircleArc.interpolate(A, B, 0.5);

        // For identical vectors, slerp should return the same vector
        assertCloseToArray(new double[]{1, 0, 0}, result, 6);
    }

    @Test
    void interpolates_at_different_t_values() {
        final Vector3D.Double A = new Vector3D.Double(1, 0, 0);
        final Vector3D.Double B = new Vector3D.Double(0, 1, 0);

        final Vector<?> result1 = GreatCircleArc.interpolate(A, B, 0.25);
        final Vector<?> result2 = GreatCircleArc.interpolate(A, B, 0.75);

        // At 0.25, should be closer to A (larger x component)
        assertTrue(result1.get(0) > result1.get(1));

        // At 0.75, should be closer to B (larger y component)
        assertTrue(result2.get(1) > result2.get(0));
    }
}
