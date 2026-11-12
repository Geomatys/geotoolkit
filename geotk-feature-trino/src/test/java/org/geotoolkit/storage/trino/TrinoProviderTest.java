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
import java.util.Map;
import org.apache.sis.storage.DataStoreException;
import org.apache.sis.storage.DataStores;
import org.geotoolkit.client.AbstractClientProvider;
import org.junit.Test;
import org.opengis.parameter.ParameterDescriptor;
import org.opengis.parameter.ParameterValueGroup;

import static org.junit.Assert.*;

public class TrinoProviderTest {

    @Test
    public void parseOverrides() {
        assertEquals(Map.of("a", "x,y", "b", "geom"), TrinoProvider.parseOverrides("a=x,y; b=geom"));
        assertTrue(TrinoProvider.parseOverrides(null).isEmpty());
        assertTrue(TrinoProvider.parseOverrides("  ").isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseOverridesRejectsMissingEquals() {
        TrinoProvider.parseOverrides("a");
    }

    @Test
    public void registered() {
        assertTrue(DataStores.providers().stream().anyMatch(p -> TrinoProvider.NAME.equals(p.getShortName())));
    }

    /** Examind lists only client providers under "Add Data > Cloud". */
    @Test
    public void isClientProvider() {
        assertTrue(AbstractClientProvider.class.isAssignableFrom(TrinoProvider.class));
    }

    @Test
    public void requiredParameters() {
        final ParameterValueGroup p = new TrinoProvider().getOpenParameters().createValue();
        for (String n : List.of("url", "user", "catalog", "schema")) {
            assertEquals(n, 1, ((ParameterDescriptor<?>) p.getDescriptor().descriptor(n)).getMinimumOccurs());
        }
        for (String n : List.of("password", "table", "geometry", "time", "id", "crs", "bbox")) {
            assertEquals(n, 0, ((ParameterDescriptor<?>) p.getDescriptor().descriptor(n)).getMinimumOccurs());
        }
    }

    // ---- Browsing ---------------------------------------------------------------------------

    @Test
    public void browseLevels() {
        assertEquals(List.of("catalog", "schema", "table"), new TrinoProvider().browseLevels());
        assertTrue(new TrinoProvider() instanceof org.geotoolkit.storage.BrowsableProvider);
    }

    @Test
    public void browseCatalogsSchemasTables() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.startsWith("SHOW CATALOGS") ? List.<Object[]>of(new Object[] {"system"}, new Object[] {"lake"})
                : sql.contains("schemata") ? List.<Object[]>of(new Object[] {"ais"})
                : List.<Object[]>of(new Object[] {"stops"}, new Object[] {"zones"}));
        final TrinoProvider provider = new TrinoProvider();
        final ParameterValueGroup p = TrinoStoreTest.params("u");
        assertEquals(List.of("lake", "system"), provider.browse(p, List.of(), jdbc::connect));
        assertEquals(List.of("ais"), provider.browse(p, List.of("lake"), jdbc::connect));
        assertEquals("SELECT schema_name FROM \"lake\".information_schema.schemata WHERE schema_name <> 'information_schema'",
                     jdbc.sql.get(1));
        assertEquals(List.of("stops", "zones"), provider.browse(p, List.of("lake", "ais"), jdbc::connect));
        assertEquals("SELECT table_name FROM \"lake\".information_schema.tables WHERE table_schema = ?", jdbc.sql.get(2));
        assertEquals("ais", jdbc.params.get(2).get(1));
        assertEquals(jdbc.opened * 3, jdbc.closed);
    }

    @Test
    public void browseBelowTablesIsAnError() {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.of());
        assertThrows(DataStoreException.class, () -> new TrinoProvider().browse(TrinoStoreTest.params("u"), List.of("a", "b", "c"), jdbc::connect));
    }

    @Test
    public void browseFailureIsReported() {
        final FakeJdbc jdbc = new FakeJdbc(sql -> null);
        final DataStoreException e = assertThrows(DataStoreException.class,
                () -> new TrinoProvider().browse(TrinoStoreTest.params("u"), List.of(), jdbc::connect));
        assertTrue(e.getMessage(), e.getMessage().contains("Query failed"));
    }
}
