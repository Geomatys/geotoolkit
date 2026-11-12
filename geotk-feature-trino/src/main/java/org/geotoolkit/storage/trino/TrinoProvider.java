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

import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.sis.parameter.ParameterBuilder;
import org.apache.sis.storage.DataStore;
import org.apache.sis.storage.DataStoreException;
import org.geotoolkit.client.AbstractClientProvider;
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
public final class TrinoProvider extends AbstractClientProvider {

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
