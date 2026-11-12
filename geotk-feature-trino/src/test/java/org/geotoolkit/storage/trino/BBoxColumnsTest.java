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

import org.junit.Test;

import static org.geotoolkit.storage.trino.GeometryDetectionTest.t;
import static org.junit.Assert.*;

public class BBoxColumnsTest {

    private static String detect(TableStructure s, String override) {
        final BBoxColumns b = BBoxColumns.detect(s, override);
        return b == null ? null : String.join(" ", b.xmin(), b.ymin(), b.xmax(), b.ymax());
    }

    @Test
    public void fourColumns() {
        assertEquals("\"xmin\" \"ymin\" \"xmax\" \"ymax\"",
                detect(t("geom:varchar", "xmin:double", "ymin:double", "xmax:double", "ymax:double"), null));
        assertEquals("\"MinX\" \"MinY\" \"MaxX\" \"MaxY\"",
                detect(t("geom:varchar", "MinX:real", "MinY:real", "MaxX:real", "MaxY:real"), null));
    }

    /** GeoParquet 1.1 bbox covering, a struct column. */
    @Test
    public void structColumn() {
        assertEquals("\"bbox\".\"xmin\" \"bbox\".\"ymin\" \"bbox\".\"xmax\" \"bbox\".\"ymax\"",
                detect(t("geom:varbinary", "bbox:row(xmin double, ymin double, xmax double, ymax double)"), null));
    }

    @Test
    public void incompleteOrNotNumericIsNotABBox() {
        assertNull(detect(t("geom:varchar", "xmin:double", "ymin:double", "xmax:double"), null));
        assertNull(detect(t("geom:varchar", "xmin:varchar", "ymin:double", "xmax:double", "ymax:double"), null));
        assertNull(detect(t("geom:varchar", "bbox:row(x double, y double)"), null));
    }

    @Test
    public void override() {
        assertEquals("\"a\" \"b\" \"c\" \"d\"", detect(t("a:double", "b:double", "c:double", "d:double", "xmin:double",
                "ymin:double", "xmax:double", "ymax:double"), "a, b, c, d"));
        assertEquals("\"cover\".\"xmin\" \"cover\".\"ymin\" \"cover\".\"xmax\" \"cover\".\"ymax\"",
                detect(t("cover:row(xmin double, ymin double, xmax double, ymax double)"), "cover"));
        assertNull(detect(t("xmin:double", "ymin:double", "xmax:double", "ymax:double"), "none"));
        assertThrows(IllegalArgumentException.class, () -> BBoxColumns.detect(t("a:double"), "a,b,c,d"));
        assertThrows(IllegalArgumentException.class, () -> BBoxColumns.detect(t("a:double"), "a"));
    }
}
