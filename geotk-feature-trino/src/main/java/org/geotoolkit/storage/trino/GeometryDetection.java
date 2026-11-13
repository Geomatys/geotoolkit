/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2026, Geomatys
 *
 *    This library is free software; you can redistribute it and/or
 *    modify it under the terms of the GNU Lesser General Public
 *    License as published by the Free Software Foundation;
 *    version 2.1 of the License.
 *
 *    This library is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *    Lesser General Public License for more details.
 */
package org.geotoolkit.storage.trino;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Rules that find the geometries of a table when no override names them, in priority order
 * (ported from Quiver). For the primary geometry, a rule with exactly one candidate wins; a rule
 * with several candidates stops the detection: no guess between two geometries, but every
 * candidate is still exposed as a non-default geometry.
 *
 * @author Quentin Bialota (Geomatys)
 */
enum GeometryDetection {

    /** A column of Trino type {@code Geometry}. */
    NATIVE_TYPE(List.of()) {
        @Override List<GeometrySource> candidates(TableStructure structure) {
            final List<GeometrySource> found = new ArrayList<>();
            for (TableStructure.Column c : structure.columns()) {
                if (GeometrySource.Encoding.of(c.type()).orElse(null) == GeometrySource.Encoding.NATIVE) {
                    found.add(new GeometrySource.Column(c, GeometrySource.Encoding.NATIVE));
                }
            }
            return found;
        }
    },

    /** A WKT or WKB column with a usual geometry name. */
    NAMED_COLUMN(List.of("geom", "geometry", "the_geom", "wkt", "wkb", "geom_wkt", "geom_wkb")) {
        @Override List<GeometrySource> candidates(TableStructure structure) {
            return textOrBinary(structure, name -> names().contains(name));
        }
    },

    /** A pair of numeric coordinate columns, written {@code x,y}. */
    COORDINATE_PAIR(List.of("lon,lat", "longitude,latitude", "lng,lat")) {
        @Override List<GeometrySource> candidates(TableStructure structure) {
            final List<GeometrySource> found = new ArrayList<>();
            for (String pair : names()) {
                final String[] xy = pair.split(",");
                final TableStructure.Column x = structure.column(xy[0]).orElse(null);
                final TableStructure.Column y = structure.column(xy[1]).orElse(null);
                if (x != null && y != null && GeometrySource.Point.isNumeric(x.type()) && GeometrySource.Point.isNumeric(y.type())) {
                    found.add(new GeometrySource.Point(x, y));
                }
            }
            return found;
        }
    },

    /** A WKT or WKB column whose name ends with a geometry suffix, such as {@code inferred_wkt}. */
    SUFFIX(List.of("_wkt", "_wkb", "_geom")) {
        @Override List<GeometrySource> candidates(TableStructure structure) {
            return textOrBinary(structure, name -> names().stream().anyMatch(name::endsWith));
        }
    };

    /**
     * The geometries of a table.
     *
     * @param primary default geometry, or {@code null} if none or ambiguous
     * @param all     every geometry, primary first
     */
    record Resolved(GeometrySource primary, List<GeometrySource> all) {
    }

    private final List<String> names;

    GeometryDetection(List<String> names) {
        this.names = names;
    }

    /** Lower-case names, {@code x,y} pairs, or name suffixes this rule looks for. */
    List<String> names() {
        return names;
    }

    /** Lists the geometries of a table that match this rule. */
    abstract List<GeometrySource> candidates(TableStructure structure);

    private static List<GeometrySource> textOrBinary(TableStructure structure, java.util.function.Predicate<String> nameMatches) {
        final List<GeometrySource> found = new ArrayList<>();
        for (TableStructure.Column c : structure.columns()) {
            final GeometrySource.Encoding e = GeometrySource.Encoding.of(c.type()).orElse(null);
            if (e != null && e != GeometrySource.Encoding.NATIVE && nameMatches.test(c.name().toLowerCase(Locale.ROOT))) {
                found.add(new GeometrySource.Column(c, e));
            }
        }
        return found;
    }

    /**
     * Resolves the geometries of a table.
     *
     * @param structure columns of the table
     * @param override  {@code primary|other|...} where each part is {@code column} or {@code x,y}
     *                  (only the primary may be a point), or {@code null} to detect
     * @throws IllegalArgumentException if the override does not match the table
     */
    static Resolved detect(TableStructure structure, String override) {
        final Map<String, GeometrySource> all = new LinkedHashMap<>();
        GeometrySource primary = null;
        if (override != null && !override.isBlank()) {
            final String[] parts = override.split("\\|");
            primary = GeometrySource.parse(parts[0].trim(), structure);
            all.put(primary.name(), primary);
            for (int i = 1; i < parts.length; i++) {
                final GeometrySource other = GeometrySource.parse(parts[i].trim(), structure);
                if (!(other instanceof GeometrySource.Column)) {
                    throw new IllegalArgumentException("Only the primary geometry may be a point 'x,y', got: " + parts[i].trim());
                }
                all.putIfAbsent(other.name(), other);
            }
            // Native geometries not named by the override are still geometries.
            NATIVE_TYPE.candidates(structure).forEach(c -> all.putIfAbsent(c.name(), c));
        } else {
            for (GeometryDetection rule : values()) {
                final List<GeometrySource> candidates = rule.candidates(structure);
                if (!candidates.isEmpty()) {
                    if (candidates.size() == 1) {
                        primary = candidates.get(0);
                    }
                    candidates.forEach(c -> all.putIfAbsent(c.name(), c));
                    break;
                }
            }
            if (all.isEmpty()) return new Resolved(null, List.of());
            SUFFIX.candidates(structure).forEach(c -> all.putIfAbsent(c.name(), c));
        }
        return new Resolved(primary, List.copyOf(all.values()));
    }
}
