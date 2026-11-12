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
import org.apache.sis.storage.DataStoreContentException;
import org.apache.sis.storage.DataStoreException;
import org.junit.Test;
import org.opengis.parameter.ParameterValueGroup;

import static org.junit.Assert.*;

public class TrinoStoreTest {

    static ParameterValueGroup params(String user) {
        final ParameterValueGroup p = TrinoProvider.PARAMETERS_DESCRIPTOR.createValue();
        p.parameter("url").setValue("jdbc:trino://localhost:1");
        p.parameter("user").setValue(user);
        p.parameter("catalog").setValue("c");
        p.parameter("schema").setValue("s");
        return p;
    }

    @Test
    public void blankUserIsRejected() {
        try {
            new TrinoStore(new TrinoProvider(), params("  "));
            fail("A blank user must be rejected");
        } catch (DataStoreException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("user"));
        }
    }

    @Test
    public void noTableIsAnError() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.of());
        final TrinoStore store = new TrinoStore(new TrinoProvider(), params("u"), null, jdbc::connect);
        try {
            store.components();
            fail("An empty schema must be reported");
        } catch (DataStoreException e) {
            assertTrue(e.getMessage(), e.getMessage().contains("No table") && e.getMessage().contains("c.s"));
        }
        assertEquals("connection and statement and result set closed", 3, jdbc.closed);
    }

    @Test
    public void discoversTables() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> List.of(
                new Object[] {"stops", "id", "bigint"}, new Object[] {"stops", "lon", "double"},
                new Object[] {"stops", "lat", "double"}, new Object[] {"zones", "geom", "varchar"}));
        final TrinoStore store = new TrinoStore(new TrinoProvider(), params("u"), null, jdbc::connect);
        assertEquals(2, store.components().size());
        assertEquals("s", jdbc.params.get(0).get(1));
    }

    @Test
    public void invalidOverrideIsAContentError() throws Exception {
        final ParameterValueGroup p = params("u");
        p.parameter("geometry").setValue("stops=nope");
        final TrinoStore store = new TrinoStore(new TrinoProvider(), p,
                List.of(new TableStructure("c", "s", "stops", List.of(new TableStructure.Column("id", "bigint")))), null);
        final DataStoreContentException e = assertThrows(DataStoreContentException.class, store::components);
        assertTrue(e.getMessage(), e.getMessage().contains("nope"));
    }

    private static org.opengis.referencing.crs.CoordinateReferenceSystem crs(TrinoStore store) throws Exception {
        return ((TrinoFeatureSet) store.components().get(0)).mapping().crs();
    }

    @Test
    public void crsFromParameter() throws Exception {
        final ParameterValueGroup p = params("u");
        p.parameter("crs").setValue("zones=EPSG:32631");
        final TrinoStore store = new TrinoStore(new TrinoProvider(), p,
                List.of(new TableStructure("c", "s", "zones", List.of(new TableStructure.Column("geom", "geometry")))), null);
        assertEquals("WGS 84 / UTM zone 31N", crs(store).getName().getCode());
    }

    @Test
    public void crsDetectedFromSridColumn() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.contains("information_schema") ? List.of(
                new Object[] {"zones", "geom", "varchar"}, new Object[] {"zones", "srid", "integer"})
                : sql.startsWith("SELECT \"srid\"") ? List.<Object[]>of(new Object[] {3857}) : null);
        assertEquals("WGS 84 / Pseudo-Mercator", crs(new TrinoStore(new TrinoProvider(), params("u"), null, jdbc::connect)).getName().getCode());
        assertTrue(jdbc.sql.toString(), jdbc.sql.contains("SELECT \"srid\" FROM \"c\".\"s\".\"zones\" WHERE \"srid\" IS NOT NULL LIMIT 1"));
    }

    @Test
    public void crsDetectedFromTableProperty() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.contains("information_schema") ? List.<Object[]>of(new Object[] {"zones", "geom", "varchar"})
                : sql.contains("$properties") ? List.<Object[]>of(new Object[] {"EPSG:32631"}) : null);
        assertEquals("WGS 84 / UTM zone 31N", crs(new TrinoStore(new TrinoProvider(), params("u"), null, jdbc::connect)).getName().getCode());
    }

    @Test
    public void crs84WithoutCrsMetadata() throws Exception {
        final FakeJdbc jdbc = new FakeJdbc(sql -> sql.contains("information_schema") ? List.<Object[]>of(new Object[] {"zones", "geom", "varchar"}) : null);
        assertSame(TableMapping.DEFAULT_CRS, crs(new TrinoStore(new TrinoProvider(), params("u"), null, jdbc::connect)));
    }

    @Test
    public void invalidCrsIsAContentError() throws Exception {
        final ParameterValueGroup p = params("u");
        p.parameter("crs").setValue("zones=EPSG:nope");
        final TrinoStore store = new TrinoStore(new TrinoProvider(), p,
                List.of(new TableStructure("c", "s", "zones", List.of(new TableStructure.Column("geom", "geometry")))), null);
        assertThrows(DataStoreContentException.class, store::components);
    }

    @Test
    public void bboxOverride() throws Exception {
        final ParameterValueGroup p = params("u");
        p.parameter("bbox").setValue("zones=none");
        p.parameter("crs").setValue("zones=CRS:84");
        final TrinoStore store = new TrinoStore(new TrinoProvider(), p, List.of(new TableStructure("c", "s", "zones", List.of(
                new TableStructure.Column("geom", "geometry"), new TableStructure.Column("xmin", "double"),
                new TableStructure.Column("ymin", "double"), new TableStructure.Column("xmax", "double"),
                new TableStructure.Column("ymax", "double")))), null);
        assertNull(((TrinoFeatureSet) store.components().get(0)).mapping().bbox());
    }
}
