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

import java.util.List;
import java.util.Optional;

/**
 * Columns of a Trino table, as listed by {@code information_schema.columns}.
 *
 * @param catalog Trino catalog
 * @param schema  Trino schema
 * @param table   table name
 * @param columns columns in table order
 * @author Quentin Bialota (Geomatys)
 */
record TableStructure(String catalog, String schema, String table, List<Column> columns) {

    /**
     * One column.
     *
     * @param name column name
     * @param type Trino type, for example {@code varchar} or {@code timestamp(6) with time zone}
     */
    record Column(String name, String type) {
    }

    TableStructure {
        columns = List.copyOf(columns);
    }

    /**
     * Finds a column, ignoring case.
     */
    Optional<Column> column(String name) {
        return columns.stream().filter(c -> c.name().equalsIgnoreCase(name)).findFirst();
    }

    /**
     * Returns {@code "catalog"."schema"."table"}, each part quoted.
     */
    String qualifiedName() {
        return quote(catalog) + '.' + quote(schema) + '.' + quote(table);
    }

    /**
     * Quotes an SQL identifier, doubling embedded quotes.
     */
    static String quote(String identifier) {
        return '"' + identifier.replace("\"", "\"\"") + '"';
    }
}
