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

import java.sql.Connection;
import java.sql.Driver;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.TreeMap;
import io.trino.jdbc.TrinoDriver;
import org.apache.sis.metadata.iso.DefaultMetadata;
import org.apache.sis.metadata.iso.citation.DefaultCitation;
import org.apache.sis.metadata.iso.identification.DefaultDataIdentification;
import org.apache.sis.storage.Aggregate;
import org.apache.sis.storage.DataStore;
import org.apache.sis.storage.DataStoreContentException;
import org.apache.sis.storage.DataStoreException;
import org.apache.sis.storage.StorageConnector;
import org.apache.sis.util.iso.Names;
import org.opengis.metadata.Metadata;
import org.opengis.parameter.ParameterValueGroup;
import org.opengis.util.GenericName;

/**
 * Read-only store over the tables of one Trino catalog and schema, one {@link TrinoFeatureSet}
 * per table. Tables are discovered on first access to {@link #components()}.
 *
 * @author Quentin Bialota (Geomatys)
 */
public final class TrinoStore extends DataStore implements Aggregate {

    private final ParameterValueGroup parameters;
    private final String url, user, password, catalog, schema, table;
    private final Map<String, String> geometry, time, id;
    private List<TableStructure> structures;
    private List<TrinoFeatureSet> components;

    /**
     * Opens a store, without contacting Trino yet.
     */
    public TrinoStore(TrinoProvider provider, ParameterValueGroup parameters) throws DataStoreException {
        this(provider, parameters, null);
    }

    /**
     * Opens a store on already discovered tables, for tests.
     */
    TrinoStore(TrinoProvider provider, ParameterValueGroup parameters, List<TableStructure> structures) throws DataStoreException {
        super(provider, new StorageConnector(parameters.parameter(TrinoProvider.URL.getName().getCode()).stringValue()));
        this.parameters = parameters.clone();
        url      = string(TrinoProvider.URL.getName().getCode());
        user     = string(TrinoProvider.USER.getName().getCode());
        password = string(TrinoProvider.PASSWORD.getName().getCode());
        catalog  = string(TrinoProvider.CATALOG.getName().getCode());
        schema   = string(TrinoProvider.SCHEMA.getName().getCode());
        table    = string(TrinoProvider.TABLE.getName().getCode());
        try {
            geometry = overrides(TrinoProvider.GEOMETRY.getName().getCode());
            time     = overrides(TrinoProvider.TIME.getName().getCode());
            id       = overrides(TrinoProvider.ID.getName().getCode());
        } catch (IllegalArgumentException e) {
            throw new DataStoreException(e.getMessage(), e);
        }
        this.structures = structures;
    }

    private String string(String name) {
        final Object value = parameters.parameter(name).getValue();
        return value == null || value.toString().isBlank() ? null : value.toString().trim();
    }

    private Map<String, String> overrides(String name) {
        final Map<String, String> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        map.putAll(TrinoProvider.parseOverrides(string(name)));
        return map;
    }

    /** Trino driver, used directly: DriverManager does not see drivers of a web application class loader. */
    private static final Driver DRIVER = new TrinoDriver();

    /**
     * Opens a new JDBC connection. No pool: Trino JDBC connections are stateless HTTP clients.
     */
    Connection connect() throws SQLException {
        final Properties props = new Properties();
        props.setProperty("user", user);
        if (password != null) props.setProperty("password", password);
        final Connection c = DRIVER.connect(url, props);
        if (c == null) throw new SQLException("Not a Trino JDBC URL: " + url);
        return c;
    }

    @Override
    public Optional<ParameterValueGroup> getOpenParameters() {
        return Optional.of(parameters.clone());
    }

    @Override
    public Optional<GenericName> getIdentifier() {
        return Optional.of(Names.createLocalName(null, null, catalog + '.' + schema));
    }

    @Override
    public Metadata getMetadata() {
        final DefaultMetadata metadata = new DefaultMetadata();
        metadata.getIdentificationInfo().add(new DefaultDataIdentification(new DefaultCitation(catalog + '.' + schema), null, null, null));
        return metadata;
    }

    @Override
    public synchronized List<TrinoFeatureSet> components() throws DataStoreException {
        if (components == null) {
            if (structures == null) structures = discover();
            final List<TrinoFeatureSet> sets = new ArrayList<>();
            for (TableStructure s : structures) {
                final TableMapping mapping;
                try {
                    mapping = TableMapping.of(s, geometry.get(s.table()), time.get(s.table()), id.get(s.table()));
                } catch (IllegalArgumentException e) {
                    throw new DataStoreContentException(e.getMessage(), e);
                }
                sets.add(new TrinoFeatureSet(this, mapping));
            }
            components = List.copyOf(sets);
        }
        return components;
    }

    /**
     * Lists the tables and their columns from {@code information_schema}.
     */
    private List<TableStructure> discover() throws DataStoreException {
        final String sql = "SELECT table_name, column_name, data_type FROM " + TableStructure.quote(catalog)
                + ".information_schema.columns WHERE table_schema = ?" + (table != null ? " AND table_name = ?" : "")
                + " ORDER BY table_name, ordinal_position";
        final Map<String, List<TableStructure.Column>> tables = new LinkedHashMap<>();
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, schema);
            if (table != null) ps.setString(2, table);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tables.computeIfAbsent(rs.getString(1), k -> new ArrayList<>())
                          .add(new TableStructure.Column(rs.getString(2), rs.getString(3)));
                }
            }
        } catch (SQLException e) {
            throw new DataStoreException("Cannot list the tables of " + catalog + '.' + schema + ": " + e.getMessage(), e);
        }
        final List<TableStructure> list = new ArrayList<>();
        tables.forEach((name, columns) -> list.add(new TableStructure(catalog, schema, name, columns)));
        return list;
    }

    @Override
    public void close() {
        // Nothing held open: connections live for one query.
    }
}
