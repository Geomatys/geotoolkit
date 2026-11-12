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

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * JDBC objects backed by in-memory rows, built with JDK proxies, standing for Trino in tests.
 * Records the SQL, the bound parameters and which objects were closed.
 */
final class FakeJdbc {

    /** Rows returned for a SQL text; {@code null} makes the query fail. */
    private final Function<String, List<Object[]>> answers;
    final List<String> sql = new ArrayList<>();
    final List<Map<Integer, Object>> params = new ArrayList<>();
    int opened, closed;

    FakeJdbc(Function<String, List<Object[]>> answers) {
        this.answers = answers;
    }

    /** Opens a fake connection; usable as a {@link TrinoStore.Connector}. */
    Connection connect() {
        opened++;
        return proxy(Connection.class, (name, args) -> switch (name) {
            case "prepareStatement" -> statement((String) args[0]);
            case "createStatement" -> statement(null);
            case "close" -> { closed++; yield null; }
            default -> null;
        });
    }

    private Statement statement(String prepared) {
        final Map<Integer, Object> bound = new HashMap<>();
        if (prepared != null) params.add(bound);
        final Class<? extends Statement> type = prepared != null ? PreparedStatement.class : Statement.class;
        return proxy(type, (name, args) -> switch (name) {
            case "setObject", "setBytes", "setString" -> { bound.put((Integer) args[0], args[1]); yield null; }
            case "executeQuery" -> results(prepared != null ? prepared : (String) args[0]);
            case "close" -> { closed++; yield null; }
            default -> null;
        });
    }

    private ResultSet results(String text) throws SQLException {
        sql.add(text);
        final List<Object[]> rows = answers.apply(text);
        if (rows == null) throw new SQLException("Query failed: " + text);
        final int[] row = {-1};
        final ResultSetMetaData meta = proxy(ResultSetMetaData.class, (name, args) ->
                name.equals("getColumnCount") ? (rows.isEmpty() ? 0 : rows.get(0).length) : null);
        return proxy(ResultSet.class, (name, args) -> switch (name) {
            case "next" -> ++row[0] < rows.size();
            case "getMetaData" -> meta;
            case "getObject", "getString", "getBytes", "getDouble", "getLong", "getTimestamp", "getDate" -> {
                final Object v = rows.get(row[0])[(Integer) args[0] - 1];
                if (name.equals("getString")) yield v == null ? null : v.toString();
                if (name.equals("getDouble")) yield v == null ? 0d : ((Number) v).doubleValue();
                if (name.equals("getLong")) yield v == null ? 0L : ((Number) v).longValue();
                yield v;
            }
            case "close" -> { closed++; yield null; }
            default -> null;
        });
    }

    @FunctionalInterface
    private interface Handler {
        Object invoke(String method, Object[] args) throws SQLException;
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, Handler handler) {
        return (T) Proxy.newProxyInstance(FakeJdbc.class.getClassLoader(), new Class<?>[] {type},
                (p, m, args) -> switch (m.getName()) {
                    case "unwrap", "isWrapperFor" -> throw new UnsupportedOperationException();
                    case "hashCode" -> System.identityHashCode(p);
                    case "equals" -> p == args[0];
                    case "toString" -> type.getSimpleName();
                    default -> {
                        final Object r = handler.invoke(m.getName(), args);
                        if (r == null && m.getReturnType() == boolean.class) yield false;
                        if (r == null && m.getReturnType() == int.class) yield 0;
                        yield r;
                    }
                });
    }
}
