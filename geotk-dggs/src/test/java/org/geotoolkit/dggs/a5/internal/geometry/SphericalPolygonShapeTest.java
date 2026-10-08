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
import org.apache.sis.geometries.spherical.GreatCircleArc;
import org.apache.sis.geometries.spherical.SphericalConvexPolygon;
import org.apache.sis.maths.Vector;
import org.apache.sis.maths.Vector3D;
import org.geotoolkit.dggs.a5.internal.Fixtures;
import org.junit.jupiter.api.Test;
import static org.geotoolkit.dggs.a5.internal.Fixtures.assertCloseTo;
import static org.geotoolkit.dggs.a5.internal.Fixtures.assertCloseToArray;
import static org.geotoolkit.dggs.a5.internal.Fixtures.closedRing;
import static org.geotoolkit.dggs.a5.internal.Fixtures.doubles;
import static org.geotoolkit.dggs.a5.internal.Fixtures.doubles2;
import static org.geotoolkit.dggs.a5.internal.Fixtures.toArrays;
import static org.geotoolkit.dggs.a5.internal.Fixtures.v3s;
import static org.geotoolkit.dggs.a5.internal.Fixtures.vec3;
import static org.geotoolkit.dggs.a5.internal.Fixtures.vec3Array;
import static org.geotoolkit.dggs.a5.internal.core.Constants.UNIT_SPHERE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Port of upstream {@code tests/geometry/spherical-polygon.test.ts}, applied to the SIS {@link SphericalConvexPolygon}.
 * The area is unsigned in SIS, and {@code containsPoint} is {@code margin}.
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public class SphericalPolygonShapeTest {

    private static final JsonNode fixtures = Fixtures.load("geometry/fixtures/spherical-polygon.json");

    // ---- describe: getBoundary ----
    @Test
    void returns_boundary_points_with_different_segment_counts() {
        for (JsonNode fixture : fixtures) {
            final Vector3D.Double[] vertices = vec3Array(fixture.get("vertices"));
            final SphericalConvexPolygon polygon = polygon(vertices);

            // Test boundaries with 1-3 segments
            for (int nSegments = 1; nSegments <= 3; nSegments++) {
                final double[][] boundary = toArrays(polygon.getBoundary(nSegments));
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
            final SphericalConvexPolygon polygon = polygon(vertices);

            for (JsonNode test : fixture.get("slerpTests")) {
                final Vector<?> actual = slerp(vertices, test.get("t").asDouble());
                assertCloseToArray(doubles(test.get("result")), actual, 6);
                // Should be normalized
                assertTrue(Math.abs(actual.length() - 1) < 1e-10);
            }
        }
    }

    // ---- describe: containsPoint ----
    @Test
    void correctly_identifies_points_inside_and_outside_polygon() {
        for (JsonNode fixture : fixtures) {
            final Vector3D.Double[] vertices = vec3Array(fixture.get("vertices"));
            final SphericalConvexPolygon polygon = polygon(vertices);

            for (JsonNode test : fixture.get("containsPointTests")) {
                final double actual = polygon.margin(vec3(test.get("point")));
                assertCloseTo(test.get("result").asDouble(), actual, 6);
            }
        }
    }

    // ---- describe: getArea ----
    @Test
    void returns_correct_area_for_all_polygons() {
        for (JsonNode fixture : fixtures) {
            final Vector3D.Double[] vertices = vec3Array(fixture.get("vertices"));
            final SphericalConvexPolygon polygon = polygon(vertices);
            final double area = polygon.getArea();
            assertCloseTo(Math.abs(fixture.get("area").asDouble()), area, 6);
            // Area can be negative for some winding orders, so check absolute value
            assertTrue(Math.abs(area) > 0);
            assertTrue(Math.abs(area) <= 2 * Math.PI);
        }
    }

    @Test
    void returns_0_for_degenerate_polygons() {
        assertEquals(0.0, polygon(v3s(new double[0][])).getArea());
        assertEquals(0.0, polygon(v3s(new double[][] {{1, 0, 0}})).getArea());
        assertEquals(0.0, polygon(v3s(new double[][] {{1, 0, 0}, {0, 1, 0}})).getArea());
    }

    /**
     * The SIS polygon of the given vertices on the unit sphere.
     */
    private static SphericalConvexPolygon polygon(Vector3D.Double[] vertices) {
        return new SphericalConvexPolygon(UNIT_SPHERE, closedRing(vertices));
    }

    /**
     * Upstream {@code slerp(t)} along the boundary: t is in vertex index units.
     */
    static Vector<?> slerp(Vector<?>[] vertices, double t) {
        final int n = vertices.length;
        final int i = (int) Math.floor(t % n);
        return GreatCircleArc.interpolate(vertices[i], vertices[(i + 1) % n], t % 1);
    }
}
