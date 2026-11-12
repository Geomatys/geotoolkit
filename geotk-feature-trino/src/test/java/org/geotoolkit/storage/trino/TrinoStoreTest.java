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
}
