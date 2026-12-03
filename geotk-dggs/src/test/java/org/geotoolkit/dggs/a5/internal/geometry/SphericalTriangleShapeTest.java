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

import com.fasterxml.jackson.databind.JsonNode;
import org.apache.sis.geometries.spherical.SphericalTriangle;
import org.apache.sis.maths.Vector;
import org.apache.sis.maths.Vector3D;
import org.geotoolkit.dggs.a5.internal.Fixtures;
import org.junit.jupiter.api.Test;
import static org.geotoolkit.dggs.a5.internal.Fixtures.assertCloseTo;
import static org.geotoolkit.dggs.a5.internal.Fixtures.assertCloseToArray;
import static org.geotoolkit.dggs.a5.internal.Fixtures.doubles;
import static org.geotoolkit.dggs.a5.internal.Fixtures.doubles2;
import static org.geotoolkit.dggs.a5.internal.Fixtures.toArrays;
import static org.geotoolkit.dggs.a5.internal.Fixtures.vec3;
import static org.geotoolkit.dggs.a5.internal.Fixtures.vec3Array;
import static org.geotoolkit.dggs.a5.internal.core.Constants.UNIT_SPHERE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Port of upstream {@code tests/geometry/spherical-triangle.test.ts}, applied to the SIS {@link SphericalTriangle}.
 * The constructor tests are not ported: the SIS constructor takes exactly three corners.
 * The area is unsigned in SIS, and {@code containsPoint} is {@code margin}.
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public class SphericalTriangleShapeTest {

    private static final JsonNode fixtures = Fixtures.load("geometry/fixtures/spherical-triangle.json");

    // ---- describe: getBoundary ----
    @Test
    void returns_boundary_points_with_different_segment_counts() {
        for (JsonNode fixture : fixtures) {
            final Vector3D.Double[] vertices = vec3Array(fixture.get("vertices"));
            final SphericalTriangle triangle = new SphericalTriangle(UNIT_SPHERE, vertices[0], vertices[1], vertices[2]);

            // Test boundaries with 1-3 segments
            for (int nSegments = 1; nSegments <= 3; nSegments++) {
                final double[][] boundary = toArrays(triangle.getBoundary(nSegments));
                final double[][] expectedBoundary = doubles2(fixture.get("boundary" + nSegments));
                assertEquals(expectedBoundary.length, boundary.length);
                for (int j = 0; j < boundary.length; j++) {
                    assertCloseToArray(expectedBoundary[j], boundary[j], 6);
                }
            }
        }
    }

    // ---- describe: slerp ----
    @Test
    void interpolates_between_vertices() {
        for (JsonNode fixture : fixtures) {
            final Vector3D.Double[] vertices = vec3Array(fixture.get("vertices"));
            final SphericalTriangle triangle = new SphericalTriangle(UNIT_SPHERE, vertices[0], vertices[1], vertices[2]);

            for (JsonNode test : fixture.get("slerpTests")) {
                final Vector<?> actual = SphericalPolygonShapeTest.slerp(vertices, test.get("t").asDouble());
                assertCloseToArray(doubles(test.get("result")), actual, 6);
                // Should be normalized
                assertTrue(Math.abs(actual.length() - 1) < 1e-10);
            }
        }
    }

    // ---- describe: containsPoint ----
    @Test
    void correctly_identifies_points_inside_and_outside_triangle() {
        for (JsonNode fixture : fixtures) {
            final Vector3D.Double[] vertices = vec3Array(fixture.get("vertices"));
            final SphericalTriangle triangle = new SphericalTriangle(UNIT_SPHERE, vertices[0], vertices[1], vertices[2]);

            for (JsonNode test : fixture.get("containsPointTests")) {
                final double actual = triangle.margin(vec3(test.get("point")));
                assertCloseTo(test.get("result").asDouble(), actual, 6);
            }
        }
    }

    // ---- describe: getArea ----
    @Test
    void returns_correct_area_for_all_triangles() {
        for (JsonNode fixture : fixtures) {
            final Vector3D.Double[] vertices = vec3Array(fixture.get("vertices"));
            final SphericalTriangle triangle = new SphericalTriangle(UNIT_SPHERE, vertices[0], vertices[1], vertices[2]);
            final double area = triangle.getArea();
            assertCloseTo(Math.abs(fixture.get("area").asDouble()), area, 6);
            // Area can be negative for some winding orders, so check absolute value
            assertTrue(Math.abs(area) > 0);
            assertTrue(Math.abs(area) <= 2 * Math.PI);
        }
    }
}
