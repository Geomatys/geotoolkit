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

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.sis.parameter.ParameterBuilder;
import org.apache.sis.storage.DataStore;
import org.apache.sis.storage.DataStoreException;
import io.trino.jdbc.NonRegisteringTrinoDriver;
import org.geotoolkit.client.AbstractClientProvider;
import org.geotoolkit.storage.BrowsableProvider;
import org.apache.sis.storage.FeatureSet;
import org.apache.sis.storage.ProbeResult;
import org.apache.sis.storage.StorageConnector;
import org.apache.sis.storage.base.Capability;
import org.apache.sis.storage.base.StoreMetadata;
import org.opengis.parameter.ParameterDescriptor;
import org.opengis.parameter.ParameterDescriptorGroup;
import org.opengis.parameter.ParameterValueGroup;

/**
 * Opens a read-only {@link TrinoStore} on a Trino catalog and schema.
 * Each table of the schema becomes a {@link FeatureSet}.
 * Client provider so that Examind lists it among remote ("Cloud") sources.
 *
 * @author Quentin Bialota (Geomatys)
 */
@StoreMetadata(
        formatName = TrinoProvider.NAME,
        capabilities = Capability.READ,
        resourceTypes = FeatureSet.class)
public final class TrinoProvider extends AbstractClientProvider implements BrowsableProvider {

    /** Name of this provider. */
    public static final String NAME = "trino";

    /** Trino JDBC URL, for example {@code jdbc:trino://host:8080}. */
    public static final ParameterDescriptor<String> URL = string("url", true,
            "Trino JDBC URL, for example jdbc:trino://host:8080. Extra JDBC properties go in the query string.");
    /** Trino account. */
    public static final ParameterDescriptor<String> USER = string("user", true, "Trino account.");
    /** Password of the Trino account. */
    public static final ParameterDescriptor<String> PASSWORD = string("password", false,
            "Password of the account (Trino requires TLS for it).");
    /** Trino catalog. */
    public static final ParameterDescriptor<String> CATALOG = string("catalog", true, "Trino catalog.");
    /** Trino schema. */
    public static final ParameterDescriptor<String> SCHEMA = string("schema", true, "Trino schema.");
    /** Single table to expose. */
    public static final ParameterDescriptor<String> TABLE = string("table", false,
            "Expose only this table. Absent: every table of the schema.");
    /** Geometry overrides. */
    public static final ParameterDescriptor<String> GEOMETRY = string("geometry", false,
            "Geometry of tables when detection is not enough: table=x,y or table=column, ';'-separated.");
    /** Primary time column overrides. */
    public static final ParameterDescriptor<String> TIME = string("time", false,
            "Primary time column of tables: table=column, ';'-separated.");
    /** Identifier column overrides. */
    public static final ParameterDescriptor<String> ID = string("id", false,
            "Identifier column of tables: table=column, ';'-separated.");

    /** CRS overrides. */
    public static final ParameterDescriptor<String> CRS = string("crs", false,
            "CRS of the geometries of tables: table=EPSG:2154, ';'-separated. Absent: from a 'srid' column or a "
            + "'crs'/'srid' table property when there is one, otherwise CRS84 (longitude, latitude).");

    /** BBox column overrides. */
    public static final ParameterDescriptor<String> BBOX = string("bbox", false,
            "Columns holding the bounding box of the default geometry of tables, used to speed up spatial filters: "
            + "table=xmin,ymin,xmax,ymax, table=structColumn or table=none, ';'-separated. Absent: detected.");

    /** All open parameters. */
    public static final ParameterDescriptorGroup PARAMETERS_DESCRIPTOR = new ParameterBuilder()
            .addName(NAME)
            .createGroup(URL, USER, PASSWORD, CATALOG, SCHEMA, TABLE, GEOMETRY, TIME, ID, CRS, BBOX);

    private static ParameterDescriptor<String> string(String name, boolean required, String remarks) {
        return new ParameterBuilder().addName(name).setRemarks(remarks).setRequired(required).create(String.class, null);
    }

    @Override
    public String getShortName() {
        return NAME;
    }

    @Override
    public ParameterDescriptorGroup getOpenParameters() {
        return PARAMETERS_DESCRIPTOR;
    }

    /**
     * Trino is opened from parameters only, never probed from a storage.
     */
    @Override
    public ProbeResult probeContent(StorageConnector connector) {
        return ProbeResult.UNSUPPORTED_STORAGE;
    }

    @Override
    public DataStore open(StorageConnector connector) throws DataStoreException {
        throw new DataStoreException("Trino store is opened from parameters, not from a storage.");
    }

    @Override
    public DataStore open(ParameterValueGroup parameters) throws DataStoreException {
        return new TrinoStore(this, parameters);
    }

    /**
     * Levels of the tree of a Trino server: catalogs, schemas, tables.
     */
    @Override
    public List<String> browseLevels() {
        return List.of(CATALOG.getName().getCode(), SCHEMA.getName().getCode(), TABLE.getName().getCode());
    }

    /**
     * Lists the catalogs of the server, the schemas of a catalog or the tables of a schema, with the
     * {@code url}, {@code user} and {@code password} parameters.
     */
    @Override
    public List<String> browse(ParameterValueGroup parameters, List<String> path) throws DataStoreException {
        final String url  = TrinoStore.string(parameters, URL.getName().getCode());
        final String user = TrinoStore.string(parameters, USER.getName().getCode());
        if (url == null || user == null) throw new DataStoreException("Parameters 'url' and 'user' are required.");
        final String password = TrinoStore.string(parameters, PASSWORD.getName().getCode());
        final NonRegisteringTrinoDriver driver = new NonRegisteringTrinoDriver() {};
        try {
            return browse(parameters, path, () -> TrinoStore.open(driver, url, user, password));
        } finally {
            try {
                driver.close();
            } catch (IOException e) {
                // Only HTTP client threads left, they stop by themselves.
            }
        }
    }

    /**
     * Lists the nodes under a path, with connections from the given connector (fake ones in tests).
     */
    List<String> browse(ParameterValueGroup parameters, List<String> path, TrinoStore.Connector connector) throws DataStoreException {
        final String sql = switch (path.size()) {
            case 0 -> "SHOW CATALOGS";
            case 1 -> "SELECT schema_name FROM " + TableStructure.quote(path.get(0))
                      + ".information_schema.schemata WHERE schema_name <> 'information_schema'";
            case 2 -> "SELECT table_name FROM " + TableStructure.quote(path.get(0)) + ".information_schema.tables WHERE table_schema = ?";
            default -> throw new DataStoreException("A Trino table has no children: " + String.join("/", path));
        };
        final List<String> names = new ArrayList<>();
        try (Connection c = connector.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (path.size() == 2) ps.setString(1, path.get(1));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) names.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new DataStoreException("Cannot list " + (path.isEmpty() ? "the catalogs" : String.join(".", path)) + ": " + e.getMessage(), e);
        }
        names.sort(null);
        return names;
    }

    /**
     * Parses a per-table override: {@code table=value} entries separated by {@code ;}.
     *
     * @param notation for example {@code a=lon,lat; b=geom}, may be {@code null}
     * @return table name to value, trimmed, empty if {@code notation} is null or blank
     * @throws IllegalArgumentException if an entry has no {@code =}
     */
    static Map<String, String> parseOverrides(String notation) {
        final Map<String, String> map = new LinkedHashMap<>();
        if (notation == null || notation.isBlank()) return map;
        for (String entry : notation.split(";")) {
            if (entry.isBlank()) continue;
            final int eq = entry.indexOf('=');
            if (eq < 0) throw new IllegalArgumentException("Expected table=value, got: " + entry.trim());
            map.put(entry.substring(0, eq).trim(), entry.substring(eq + 1).trim());
        }
        return map;
    }
}
