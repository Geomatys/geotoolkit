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

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.geotoolkit.storage.trino.TableStructure.quote;

/**
 * Where a geometry of a table comes from: one geometry column, or a point built from two numeric
 * columns. Notation: {@code column} or {@code x,y}.
 *
 * @author Quentin Bialota (Geomatys)
 */
sealed interface GeometrySource {

    /**
     * Returns the SQL expression of the geometry, as a Trino {@code Geometry}.
     */
    String sql();

    /**
     * Returns the property name of the geometry: the column name, or {@code x_y} for a point.
     */
    String name();

    /**
     * Returns the columns this geometry is read from.
     */
    List<TableStructure.Column> columns();

    /**
     * Parses {@code column} or {@code x,y} and checks it against the table.
     *
     * @throws IllegalArgumentException if a column is missing or cannot hold the geometry
     */
    static GeometrySource parse(String notation, TableStructure structure) {
        final String[] parts = notation.split(",", -1);
        if (parts.length == 2) {
            return new Point(numeric(parts[0].trim(), structure), numeric(parts[1].trim(), structure));
        }
        if (parts.length != 1 || parts[0].isBlank()) {
            throw new IllegalArgumentException("Geometry must be 'x,y' or 'column', got: " + notation);
        }
        final TableStructure.Column column = existing(parts[0].trim(), structure);
        final Encoding encoding = Encoding.of(column.type()).orElseThrow(() -> new IllegalArgumentException(
                "Column '" + column.name() + "' of type " + column.type() + " cannot hold a geometry (WKT, WKB or Geometry expected)"));
        return new Column(column, encoding);
    }

    private static TableStructure.Column numeric(String name, TableStructure structure) {
        final TableStructure.Column column = existing(name, structure);
        if (!Point.isNumeric(column.type())) {
            throw new IllegalArgumentException("Point column '" + column.name() + "' must be numeric, got " + column.type());
        }
        return column;
    }

    private static TableStructure.Column existing(String name, TableStructure structure) {
        return structure.column(name).orElseThrow(() -> new IllegalArgumentException(
                "Unknown geometry column '" + name + "' in table " + structure.table()));
    }

    /**
     * How a geometry column is stored, read from its Trino type.
     */
    enum Encoding {
        /** Well-known text in a character column. A malformed value reads as null instead of failing the query. */
        WKT("try(ST_GeometryFromText(%s))", "varchar", "char", "character varying"),
        /** Well-known binary in a binary column. A malformed value reads as null instead of failing the query. */
        WKB("try(ST_GeomFromBinary(%s))", "varbinary", "binary varying"),
        /** Trino {@code Geometry} type, used as is. */
        NATIVE("%s", "geometry");

        private final String reader;
        private final List<String> typePrefixes;

        Encoding(String reader, String... typePrefixes) {
            this.reader = reader;
            this.typePrefixes = List.of(typePrefixes);
        }

        /**
         * Finds the encoding of a column from its Trino type, empty if it cannot hold a geometry.
         */
        static Optional<Encoding> of(String type) {
            if (type == null) return Optional.empty();
            final String lower = type.toLowerCase(Locale.ROOT);
            return Arrays.stream(values()).filter(e -> e.typePrefixes.stream().anyMatch(lower::startsWith)).findFirst();
        }
    }

    /**
     * One geometry column.
     */
    record Column(TableStructure.Column column, Encoding encoding) implements GeometrySource {
        @Override public String sql() {
            return encoding.reader.formatted(quote(column.name()));
        }
        @Override public String name() {
            return column.name();
        }
        @Override public List<TableStructure.Column> columns() {
            return List.of(column);
        }
    }

    /**
     * A point from two numeric columns, longitude then latitude.
     */
    record Point(TableStructure.Column x, TableStructure.Column y) implements GeometrySource {

        private static final List<String> NUMERIC_TYPES =
                List.of("double", "real", "float", "decimal", "numeric", "integer", "bigint", "smallint", "tinyint");

        static boolean isNumeric(String type) {
            final String lower = type == null ? "" : type.toLowerCase(Locale.ROOT);
            return NUMERIC_TYPES.stream().anyMatch(lower::startsWith);
        }

        @Override public String sql() {
            return "ST_Point(" + quote(x.name()) + ", " + quote(y.name()) + ")";
        }
        @Override public String name() {
            return x.name() + '_' + y.name();
        }
        @Override public List<TableStructure.Column> columns() {
            return List.of(x, y);
        }
    }
}
