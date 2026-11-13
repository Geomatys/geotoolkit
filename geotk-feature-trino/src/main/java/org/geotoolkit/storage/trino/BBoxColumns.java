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
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.geotoolkit.storage.trino.TableStructure.quote;

/**
 * Columns holding the bounding box of the default geometry, as SQL expressions. Comparing them
 * before a spatial function lets the connector prune files and row groups with its min/max
 * statistics, which it cannot do on a WKT or WKB column.
 *
 * <p>Either four numeric columns ({@code xmin, ymin, xmax, ymax} and usual variants) or a struct
 * column with {@code xmin, ymin, xmax, ymax} fields (GeoParquet 1.1 bbox covering).</p>
 *
 * @author Quentin Bialota (Geomatys)
 */
record BBoxColumns(String xmin, String ymin, String xmax, String ymax) {

    /** Usual names of the four columns, in xmin, ymin, xmax, ymax order. */
    private static final List<List<String>> NAMES = List.of(
            List.of("xmin", "ymin", "xmax", "ymax"),
            List.of("minx", "miny", "maxx", "maxy"),
            List.of("bbox_xmin", "bbox_ymin", "bbox_xmax", "bbox_ymax"));

    /** Field names of a bbox struct. */
    private static final List<String> FIELDS = NAMES.get(0);

    /**
     * Finds the bbox columns of a table.
     *
     * @param override {@code xmin,ymin,xmax,ymax} columns, a struct column, {@code none}, or {@code null} to detect
     * @return the columns, or {@code null} if none
     * @throws IllegalArgumentException if the override does not match the table
     */
    static BBoxColumns detect(TableStructure structure, String override) {
        if (override != null && !override.isBlank()) {
            final String o = override.trim();
            if (o.equalsIgnoreCase("none")) return null;
            final String[] parts = o.split(",");
            if (parts.length == 4) {
                final List<String> columns = new ArrayList<>();
                for (String p : parts) columns.add(numeric(structure, p.trim()).orElseThrow(() ->
                        new IllegalArgumentException("BBox column '" + p.trim() + "' of table " + structure.table() + " must be a numeric column")));
                return of(columns);
            }
            return struct(structure, o).orElseThrow(() -> new IllegalArgumentException(
                    "BBox of table " + structure.table() + " must be 'xmin,ymin,xmax,ymax' or a struct column with these fields, got: " + o));
        }
        for (List<String> names : NAMES) {
            final List<String> columns = names.stream().map(n -> numeric(structure, n).orElse(null)).toList();
            if (!columns.contains(null)) return of(columns);
        }
        return struct(structure, "bbox").orElse(null);
    }

    private static BBoxColumns of(List<String> c) {
        return new BBoxColumns(c.get(0), c.get(1), c.get(2), c.get(3));
    }

    private static Optional<String> numeric(TableStructure structure, String name) {
        return structure.column(name).filter(c -> GeometrySource.Point.isNumeric(c.type())).map(c -> quote(c.name()));
    }

    /** A struct column with the four fields, for example {@code row(xmin double, ymin double, xmax double, ymax double)}. */
    private static Optional<BBoxColumns> struct(TableStructure structure, String name) {
        return structure.column(name).flatMap(c -> {
            final String type = c.type().trim().toLowerCase(Locale.ROOT);
            if (!type.startsWith("row(")) return Optional.empty();
            final List<String> fields = new ArrayList<>();
            for (String field : type.substring(4, type.length() - 1).split(",")) {
                fields.add(field.trim().replace("\"", "").split("\\s+")[0]);
            }
            if (!fields.containsAll(FIELDS)) return Optional.empty();
            return Optional.of(of(FIELDS.stream().map(f -> quote(c.name()) + '.' + quote(f)).toList()));
        });
    }
}
