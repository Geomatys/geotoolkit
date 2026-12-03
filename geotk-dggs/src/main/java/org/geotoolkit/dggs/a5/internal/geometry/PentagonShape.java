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

import org.apache.sis.maths.Affine2D;
import org.apache.sis.maths.Matrix2D;
import org.apache.sis.maths.Vector2D;

/**
 * Planar polygon (usually a pentagon) in Face coordinates.
 *
 * <p>Port of upstream {@code geometry/pentagon.ts}. The upstream {@code Pentagon} type
 * (a tuple of five Face points) is represented by an array of Face [x, y] vectors;
 * after {@link #splitEdges(int)} it may contain more than five vertices.</p>
 *
 * <p>Instances are mutable (transformations replace the vertices in place, as upstream)
 * and not thread-safe; {@link #clone()} before transforming a shared instance.</p>
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public class PentagonShape {

    // How close (as a fraction of its length) to either end of the p3→p4 segment
    // a crossing counts as touching only that endpoint
    private static final double VERTEX_MARGIN = 1e-9;

    /**
     * 2D segment-vs-segment intersection test.
     * Returns true iff the closed segment p1→p2 crosses p3→p4 away from p3 and p4.
     */
    private static boolean segments2dIntersect(Vector2D.Double p1, Vector2D.Double p2, Vector2D.Double p3, Vector2D.Double p4) {
        final double d1x = p2.x - p1.x,
                d1y = p2.y - p1.y;
        final double d2x = p4.x - p3.x,
                d2y = p4.y - p3.y;
        final double denom = d1x * d2y - d1y * d2x;
        // Parallel (or degenerate) when the sine of the angle between them is ~0.
        // Relative to the segment lengths: an absolute threshold swallows every
        // crossing once cells are small (res 20+, where |d1|·|d2| < 1e-12).
        if (denom * denom <= 1e-24 * (d1x * d1x + d1y * d1y) * (d2x * d2x + d2y * d2y)) return false;

        final double dx = p3.x - p1.x,
                dy = p3.y - p1.y;
        final double t = (dx * d2y - dy * d2x) / denom;
        final double u = (dx * d1y - dy * d1x) / denom;
        // A crossing within float noise of p3 or p4 (a pentagon vertex, as
        // `intersectsSegment` passes them) only grazes the corner: no shared area,
        // and which side of the vertex it falls on is a last-bit decision that
        // differs between languages. A segment that truly enters through a corner
        // also crosses another edge or ends inside, so it is still found.
        return t >= 0 && t <= 1 && u > VERTEX_MARGIN && u < 1 - VERTEX_MARGIN;
    }

    /**
     * Result of {@link #clipSegment(Vector2D.Double, Vector2D.Double)}.
     *
     * @param start parameter along the segment line where it enters the pentagon
     * @param end parameter along the segment line where it leaves the pentagon
     * @param exitEdgeT where along the exit edge the segment leaves (0..1 from the edge's first vertex)
     */
    public record SegmentClip(double start, double end, double exitEdgeT) {
    }

    private final Vector2D.Double[] vertices;

    /**
     * Creates a shape from the given vertices. The array is used directly (not copied)
     * and is reversed in place if its winding is not counter-clockwise.
     *
     * @param vertices Face coordinates [x, y] of the vertices
     */
    public PentagonShape(Vector2D.Double[] vertices) {
        this.vertices = vertices;
        if (!this.isWindingCorrect()) {
            reverse(this.vertices);
        }
    }

    /**
     * Equivalent of JavaScript {@code Array.prototype.reverse()}: reverses the array in place.
     */
    private static void reverse(Vector2D.Double[] array) {
        for (int i = 0, j = array.length - 1; i < j; i++, j--) {
            final Vector2D.Double tmp = array[i];
            array[i] = array[j];
            array[j] = tmp;
        }
    }

    public double getArea() {
        double signedArea = 0;
        final int N = this.vertices.length;
        for (int i = 0; i < N; i++) {
            final int j = (i + 1) % N;
            signedArea += (this.vertices[j].x - this.vertices[i].x) * (this.vertices[j].y + this.vertices[i].y);
        }
        return signedArea;
    }

    private boolean isWindingCorrect() {
        return this.getArea() >= 0;
    }

    /**
     * @return the vertices, not copied: replacing them modifies this shape
     */
    public Vector2D.Double[] getVertices() {
        return this.vertices;
    }

    public PentagonShape scale(double scale) {
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = vertices[i].scale(scale);
        }
        return this;
    }

    /**
     * Rotates the pentagon 180 degrees (equivalent to negating x &amp; y)
     * @return The rotated pentagon
     */
    public PentagonShape rotate180() {
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = vertices[i].negate();
        }
        return this;
    }

    /**
     * Reflects the pentagon over the x-axis (equivalent to negating y)
     * and reverses the winding order to maintain consistent orientation
     * @return The reflected pentagon
     */
    public PentagonShape reflectY() {
        // First reflect all vertices
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = new Vector2D.Double(vertices[i].x, -vertices[i].y);
        }

        // Then reverse the winding order to maintain consistent orientation
        reverse(this.vertices);

        return this;
    }

    /**
     * @param translation Face [x, y]
     */
    public PentagonShape translate(Vector2D.Double translation) {
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = vertices[i].add(translation);
        }
        return this;
    }

    /**
     * @param transform 2x2 matrix
     */
    public PentagonShape transform(Matrix2D transform) {
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = transform.transform(vertices[i]);
        }
        return this;
    }

    /**
     * @param transform 2D affine transform
     */
    public PentagonShape transform2d(Affine2D transform) {
        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = transform.transform(vertices[i]);
        }
        return this;
    }

    @Override
    public PentagonShape clone() {
        return new PentagonShape(this.vertices.clone());
    }

    /**
     * @return Face [x, y] average of the vertices
     */
    public Vector2D.Double getCenter() {
        final int n = this.vertices.length;
        double sum0 = 0, sum1 = 0;
        for (final Vector2D.Double v : this.vertices) {
            sum0 = sum0 + v.x / n;
            sum1 = sum1 + v.y / n;
        }
        return new Vector2D.Double(sum0, sum1);
    }

    /**
     * Tests if a point is inside the pentagon by checking if it's on the correct side of all edges.
     * Assumes consistent winding order (counter-clockwise).
     * @param point The point to test
     * @return 1 if point is inside, otherwise a negative value proportional to the distance from the point to the edge
     */
    public double containsPoint(Vector2D.Double point) {
        // TODO later we can likely remove this, but for now it's useful for debugging
        if (!this.isWindingCorrect()) {
            throw new IllegalStateException("Pentagon is not counter-clockwise");
        }

        final int N = this.vertices.length;
        double dMax = 1;
        for (int i = 0; i < N; i++) {
            final Vector2D.Double v1 = this.vertices[i];
            final Vector2D.Double v2 = this.vertices[(i + 1) % N];

            // Calculate the cross product to determine which side of the line the point is on
            // (v1 - v2) × (point - v1)
            final double dx = v1.x - v2.x;
            final double dy = v1.y - v2.y;
            final double px = point.x - v1.x;
            final double py = point.y - v1.y;

            // Cross product: dx * py - dy * px
            // If positive, point is on the wrong side
            // If negative, point is on the correct side
            final double crossProduct = dx * py - dy * px;
            if (crossProduct < 0) {
                // Only normalize by distance of point to edge as we can assume the edges of the
                // pentagon are all the same length
                final double pLength = Math.sqrt(px * px + py * py);
                dMax = Math.min(dMax, crossProduct / pLength);
            }
        }

        return dMax;
    }

    /**
     * The part of the segment a→b inside this (convex) pentagon, as parameters
     * {@code start} ≤ {@code end} along the segment's line, with where along the edge it
     * leaves through ({@code exitEdgeT}, 0..1 from the edge's first vertex); null when
     * the line misses the pentagon. Uses the same edge sides as {@code containsPoint}.
     *
     * @param a Face segment start
     * @param b Face segment end
     * @return clipped segment parameters, or null
     */
    public SegmentClip clipSegment(Vector2D.Double a, Vector2D.Double b) {
        final int N = this.vertices.length;
        final double sx = b.x - a.x;
        final double sy = b.y - a.y;
        double start = Double.NEGATIVE_INFINITY;
        double end = Double.POSITIVE_INFINITY;
        int exitEdge = -1;
        for (int i = 0; i < N; i++) {
            final Vector2D.Double v1 = this.vertices[i];
            final Vector2D.Double v2 = this.vertices[(i + 1) % N];
            // Inside the edge where (v1 - v2) × (p - v1) >= 0, along p = a + t·(b - a)
            final double ex = v1.x - v2.x;
            final double ey = v1.y - v2.y;
            final double f = ex * (a.y - v1.y) - ey * (a.x - v1.x);
            final double g = ex * sy - ey * sx;
            if (g == 0) {
                if (f < 0) return null;
            } else if (g > 0) {
                start = Math.max(start, -f / g);
            } else {
                final double t = -f / g;
                if (t < end) {
                    end = t;
                    exitEdge = i;
                }
            }
        }
        if (start > end || exitEdge < 0) return null;
        // Where the exit point falls along the exit edge, from its first vertex
        final Vector2D.Double v1 = this.vertices[exitEdge];
        final Vector2D.Double v2 = this.vertices[(exitEdge + 1) % N];
        final double px = a.x + end * sx - v1.x;
        final double py = a.y + end * sy - v1.y;
        final double ex = v2.x - v1.x;
        final double ey = v2.y - v1.y;
        return new SegmentClip(start, end, (px * ex + py * ey) / (ex * ex + ey * ey));
    }

    /**
     * Tests whether a 2D segment intersects this pentagon.
     * True if either endpoint is inside, or any pentagon edge crosses the segment.
     * Operates entirely in Face coordinates — pentagon edges are exact straight lines
     * here, so the test has no projection-induced approximation.
     *
     * @param a Face segment start
     * @param b Face segment end
     */
    public boolean intersectsSegment(Vector2D.Double a, Vector2D.Double b) {
        if (this.containsPoint(a) > 0 || this.containsPoint(b) > 0) return true;

        final int N = this.vertices.length;
        for (int i = 0; i < N; i++) {
            final Vector2D.Double v1 = this.vertices[i];
            final Vector2D.Double v2 = this.vertices[(i + 1) % N];
            if (segments2dIntersect(a, b, v1, v2)) return true;
        }
        return false;
    }

    /**
     * Splits each edge of the pentagon into the specified number of segments
     * @param segments Number of segments to split each edge into
     * @return A new PentagonShape with more vertices, or the original PentagonShape if segments &lt;= 1
     */
    public PentagonShape splitEdges(int segments) {
        if (segments <= 1) {
            return this;
        }

        final int N = this.vertices.length;
        final Vector2D.Double[] newVertices = new Vector2D.Double[N * segments];
        int k = 0;

        for (int i = 0; i < N; i++) {
            final Vector2D.Double v1 = this.vertices[i];
            final Vector2D.Double v2 = this.vertices[(i + 1) % N];

            // Add the current vertex
            newVertices[k++] = v1;

            // Add interpolated points along the edge (excluding the endpoints)
            for (int j = 1; j < segments; j++) {
                newVertices[k++] = v1.lerp(v2, j / (double) segments);
            }
        }

        return new PentagonShape(newVertices);
    }
}
