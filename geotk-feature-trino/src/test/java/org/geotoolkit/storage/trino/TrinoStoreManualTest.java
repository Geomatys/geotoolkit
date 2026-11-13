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
import java.util.stream.Stream;
import org.apache.sis.filter.DefaultFilterFactory;
import org.apache.sis.geometry.GeneralEnvelope;
import org.apache.sis.storage.FeatureQuery;
import org.apache.sis.storage.FeatureSet;
import org.junit.Ignore;
import org.junit.Test;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.opengis.feature.Feature;
import org.opengis.parameter.ParameterValueGroup;

import static org.junit.Assert.*;

/**
 * Runs against a real Trino. Remove {@code @Ignore} locally and pass
 * {@code -Dtrino.url=... -Dtrino.user=... [-Dtrino.password=...] -Dtrino.catalog=... -Dtrino.schema=... -Dtrino.table=...}.
 */
public class TrinoStoreManualTest {

    private static TrinoStore open() throws Exception {
        final ParameterValueGroup p = TrinoProvider.PARAMETERS_DESCRIPTOR.createValue();
        for (String name : List.of("url", "user", "password", "catalog", "schema", "table")) {
            final String value = System.getProperty("trino." + name);
            if (value != null) p.parameter(name).setValue(value);
        }
        return (TrinoStore) new TrinoProvider().open(p);
    }

    @Ignore
    @Test
    public void listsTables() throws Exception {
        try (TrinoStore store = open()) {
            for (TrinoFeatureSet set : store.components()) {
                System.out.println(set.getIdentifier().orElseThrow() + " → " + set.getType());
            }
        }
    }

    @Ignore
    @Test
    public void readsBboxSubset() throws Exception {
        try (TrinoStore store = open()) {
            final FeatureSet set = store.components().get(0);
            final GeneralEnvelope env = new GeneralEnvelope(set.getEnvelope().orElseThrow());
            final GeneralEnvelope area = new GeneralEnvelope(TableMapping.DEFAULT_CRS);
            area.setRange(0, env.getMinimum(0), env.getMedian(0));
            area.setRange(1, env.getMinimum(1), env.getMedian(1));
            final FeatureQuery q = new FeatureQuery();
            q.setSelection(area);
            q.setLimit(10);
            final Geometry box = new GeometryFactory().toGeometry(new org.locationtech.jts.geom.Envelope(
                    area.getMinimum(0), area.getMaximum(0), area.getMinimum(1), area.getMaximum(1)));
            try (Stream<Feature> features = set.subset(q).features(false)) {
                final List<Feature> list = features.toList();
                assertTrue(list.size() <= 10);
                for (Feature f : list) {
                    System.out.println(f);
                    assertTrue(box.intersects((Geometry) f.getPropertyValue("sis:geometry")));
                }
            }
        }
    }

    @Ignore
    @Test
    public void envelope() throws Exception {
        try (TrinoStore store = open()) {
            final FeatureSet set = store.components().get(0);
            long t0 = System.nanoTime();
            System.out.println(set.getEnvelope() + " in " + (System.nanoTime() - t0) / 1_000_000 + " ms");
            t0 = System.nanoTime();
            System.out.println(set.getEnvelope() + " in " + (System.nanoTime() - t0) / 1_000_000 + " ms (cached)");
        }
    }
}
