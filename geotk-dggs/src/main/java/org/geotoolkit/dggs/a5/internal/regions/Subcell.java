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
package org.geotoolkit.dggs.a5.internal.regions;

import org.apache.sis.maths.Affine2D;
import org.apache.sis.maths.Vector2D;
import org.apache.sis.maths.Vector3D;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.geotoolkit.dggs.a5.internal.core.A5Cell;
import org.geotoolkit.dggs.a5.internal.coverings.SlotRuns;
import org.geotoolkit.dggs.a5.internal.traversal.CurveDescent.CurveDescentClassifier;
import org.geotoolkit.dggs.a5.internal.utils.IntList;
import static org.geotoolkit.dggs.a5.internal.core.Cell.cellCenterToCell;
import static org.geotoolkit.dggs.a5.internal.core.Cell.getPentagon;
import static org.geotoolkit.dggs.a5.internal.core.FaceAdjacency.FACE_ADJACENCY;
import static org.geotoolkit.dggs.a5.internal.core.FaceAdjacency.seamTransform;
import static org.geotoolkit.dggs.a5.internal.core.Serialization.FIRST_CURVE_RESOLUTION;
import static org.geotoolkit.dggs.a5.internal.core.Serialization.MAX_RESOLUTION;
import static org.geotoolkit.dggs.a5.internal.core.Serialization.RES30_QUINTANTS;
import static org.geotoolkit.dggs.a5.internal.core.Serialization.WORLD_CELL;
import static org.geotoolkit.dggs.a5.internal.core.Serialization.deserialize;
import static org.geotoolkit.dggs.a5.internal.core.Serialization.getResolution;
import static org.geotoolkit.dggs.a5.internal.core.Serialization.slotToCell;
import static org.geotoolkit.dggs.a5.internal.core.Tiling.getFaceVertices;
import static org.geotoolkit.dggs.a5.internal.coverings.SlotRuns.slotRunsToCovering;
import static org.geotoolkit.dggs.a5.internal.coverings.SlotRuns.toCovering;
import static org.geotoolkit.dggs.a5.internal.traversal.CurveDescent.INSIDE;
import static org.geotoolkit.dggs.a5.internal.traversal.CurveDescent.OUTSIDE;
import static org.geotoolkit.dggs.a5.internal.traversal.CurveDescent.SPLIT;
import static org.geotoolkit.dggs.a5.internal.traversal.CurveDescent.descendInCurveOrder;

/**
 * The spatial counterpart of the cell hierarchy. The index hierarchy nests
 * cells by ID, but a cell's children do not tile it exactly: some stick out,
 * and children of its neighbors poke in. Here a finer cell belongs to the
 * coarser cell holding its center, so every resolution partitions every coarser
 * one exactly.
 *
 * <p>Port of upstream {@code regions/subcell.ts}. The lazily filled module table
 * {@code FACE_EDGES} is computed eagerly in a static initialiser (never modified):
 * thread-safe. Cell ids are unsigned 64 bits {@code long}.</p>
 *
 * @author Felix Palmer - original source code in TypeScript
 * @author Johann Sorel (Geomatys) - code ported to Java
 */
public final class Subcell {

    // How far the center of any descendant of a cell can lie from the cell's own
    // center, in units of the cell's lattice spacing (face units · 2^curveLevel). A
    // child's center is within 0.342 of its parent's (the max over every flavor and
    // child), and the offsets halve each level down, so all descendants lie within
    // 2 · 0.342 (observed: 0.648).
    private static final double DESCENDANT_REACH = 0.7;

    // Face-unit distance from the parent's edges below which a center is decided by
    // `cellToSupercell` itself, so ties and float noise resolve exactly as it
    // does (fine cells at resolution 30 are ~2e-9 across).
    private static final double EDGE_EPS = 1e-12;

    // The edge lines of the face pentagon (upstream filled on first use, here eagerly)
    private static final Vector3D.Double[] FACE_EDGES = edgeLines(getFaceVertices().getVertices());

    private Subcell() {
    }

    /**
     * The cell at a coarser {@code resolution} that contains the center of {@code cell}: the
     * spatial counterpart of {@code cellToParent}. Unlike the parent, the supercell always
     * contains (the center of) the cell, so aggregating by supercell attributes
     * each fine cell to the coarse cell it lies in.
     *
     * @param cell The cell
     * @param resolution Target resolution, at most the cell's own
     * @return The cell at {@code resolution} containing the center of {@code cell}
     * @throws IllegalArgumentException if {@code resolution} is finer than the cell's
     */
    public static long cellToSupercell(long cell, int resolution) {
        final int cellResolution = getResolution(cell);
        if (resolution > cellResolution) {
            throw new IllegalArgumentException(
                    "Target resolution (" + resolution + ") must be equal to or less than current resolution (" + cellResolution + ")");
        }
        if (resolution == cellResolution) return cell;
        return cellCenterToCell(cell, resolution);
    }

    /**
     * The cells at a finer {@code resolution} whose centers lie in {@code cell}: the spatial
     * counterpart of {@code cellToChildren}, and the inverse of {@code cellToSupercell} — a cell
     * is a subcell of exactly the supercell it maps to, so the subcells of all the
     * cells at one resolution partition every finer one. The result is compacted,
     * with a compaction marker recording the resolution — use {@code uncompact} to
     * expand it.
     *
     * <p>Resolution 30 covers only part of the world (see {@code lonLatToCell}); for a
     * cell reaching past it, the subcells are given at resolution 29.</p>
     *
     * @param cell The cell
     * @param resolution Target resolution, at least the cell's own
     * @return Compacted cells sorted in curve order, then the compaction marker
     * @throws IllegalArgumentException if {@code resolution} is coarser than the cell's or above the maximum
     */
    public static long[] cellToSubcells(final long cell, int resolution) {
        final int cellResolution = getResolution(cell);
        if (resolution < cellResolution) {
            throw new IllegalArgumentException(
                    "Target resolution (" + resolution + ") must be equal to or greater than current resolution (" + cellResolution + ")");
        }
        if (resolution > MAX_RESOLUTION) {
            throw new IllegalArgumentException("Target resolution (" + resolution + ") exceeds maximum resolution (" + MAX_RESOLUTION + ")");
        }
        if (resolution == cellResolution || cell == WORLD_CELL) return toCovering(new long[]{cell}, resolution);

        // Cells along a dodecahedron edge interlock with the neighboring face's, so a
        // cell's subcells can come from the faces next to its own: search each face
        // the cell's pentagon reaches into, in that face's frame (see seamTransform).
        final A5Cell a5cell = deserialize(cell);
        final int originId = a5cell.origin().id();
        final Vector2D.Double[] own = getPentagon(a5cell).getVertices();
        final List<Integer> frameOrigins = new ArrayList<>();
        frameOrigins.add(originId);
        final List<Vector2D.Double[]> frameVertices = new ArrayList<>();
        frameVertices.add(own);
        for (int q = 0; q < 5; q++) {
            final int adjacentId = FACE_ADJACENCY[originId][q][0];
            final Affine2D map = seamTransform(originId, q);
            final Vector2D.Double[] mapped = new Vector2D.Double[5];
            boolean reaches = false;
            for (int i = 0; i < 5; i++) {
                mapped[i] = map.transform(own[i]);
                if (signedMargin(FACE_EDGES, mapped[i].x, mapped[i].y) > -EDGE_EPS) reaches = true;
            }
            if (reaches) {
                frameOrigins.add(adjacentId);
                frameVertices.add(mapped);
            }
        }

        // Res-30 IDs only reach the first RES30_QUINTANTS quintants (in ID order)
        if (resolution == MAX_RESOLUTION) {
            for (int id : frameOrigins) {
                if (5 * id + 5 > RES30_QUINTANTS) {
                    resolution--;
                    break;
                }
            }
        }

        // Descend each face from its resolution-1 cells, classifying a cell by the
        // signed distance of its center from the pentagon's edges, in that face's frame
        final Vector3D.Double[][] linesByOrigin = new Vector3D.Double[12][];
        Arrays.fill(linesByOrigin, FACE_EDGES);
        final IntList starts = new IntList();
        for (int f = 0; f < frameOrigins.size(); f++) {
            linesByOrigin[frameOrigins.get(f)] = edgeLines(frameVertices.get(f));
            // The resolution-1 cells: triple (0, 0, 0) of each quintant
            for (int q = 0; q < 5; q++) starts.push(frameOrigins.get(f), q, 0, 0, 0);
        }
        // By resolution: how far a cell's center must lie inside (or outside) for all
        // its descendants' to; none at the target, where each cell decides for itself
        final int target = resolution;
        final double[] reaches = new double[target + 1];
        for (int res = 1; res < target; res++) reaches[res] = DESCENDANT_REACH / Math.pow(2, res - FIRST_CURVE_RESOLUTION + 1);
        final CurveDescentClassifier classify = (id, res, center, slot) -> {
            final double margin = signedMargin(linesByOrigin[id], center.x, center.y);
            final double reach = reaches[res] + EDGE_EPS;
            if (margin > reach) return INSIDE;
            if (margin < -reach) return OUTSIDE;
            if (res < target) return SPLIT;
            // Within float noise of an edge: decide exactly as cellToSupercell does
            return cellToSupercell(slotToCell(slot, res), cellResolution) == cell ? INSIDE : OUTSIDE;
        };
        final SlotRuns runs = new SlotRuns();
        descendInCurveOrder(starts, 0, target, classify, runs);
        return slotRunsToCovering(runs, target);
    }

    /**
     * A convex pentagon as its edge lines (nx, ny, offset): inward unit
     * normal and offset, so a point's margin ({@code signedMargin}) is its signed
     * distance to the nearest edge line, positive inside.
     */
    private static Vector3D.Double[] edgeLines(Vector2D.Double[] vertices) {
        double cx = 0;
        double cy = 0;
        for (int i = 0; i < 5; i++) {
            cx += vertices[i].x / 5;
            cy += vertices[i].y / 5;
        }
        final Vector3D.Double[] lines = new Vector3D.Double[5];
        for (int i = 0; i < 5; i++) {
            final Vector2D.Double v1 = vertices[i];
            final Vector2D.Double v2 = vertices[i == 4 ? 0 : i + 1];
            final double length = v2.distance(v1);
            double nx = (v1.y - v2.y) / length;
            double ny = (v2.x - v1.x) / length;
            if (nx * (cx - v1.x) + ny * (cy - v1.y) < 0) {
                nx = -nx;
                ny = -ny;
            }
            lines[i] = new Vector3D.Double(nx, ny, nx * v1.x + ny * v1.y);
        }
        return lines;
    }

    private static double signedMargin(Vector3D.Double[] lines, double x, double y) {
        double margin = Double.POSITIVE_INFINITY;
        for (final Vector3D.Double line : lines) {
            final double d = line.x * x + line.y * y - line.z;
            if (d < margin) margin = d;
        }
        return margin;
    }
}
