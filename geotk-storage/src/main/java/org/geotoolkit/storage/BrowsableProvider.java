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
package org.geotoolkit.storage;

import java.util.List;
import org.apache.sis.storage.DataStoreException;
import org.opengis.parameter.ParameterValueGroup;

/**
 * A data store provider whose parameters point into a hierarchy that can be listed before a store
 * is opened, for example the catalogs, schemas and tables of a database server. A user interface
 * can show that hierarchy as a tree instead of asking for names.
 *
 * <p>Level {@code i} of the tree gives the value of the open parameter {@code browseLevels().get(i)}.
 * Selecting a node sets the parameters of its level and of the levels above it.</p>
 *
 * @author Quentin Bialota (Geomatys)
 */
public interface BrowsableProvider {

    /**
     * Returns the names of the open parameters set by the levels of the tree, from the root.
     *
     * @return parameter names, for example {@code catalog, schema, table}
     */
    List<String> browseLevels();

    /**
     * Lists the nodes under a path.
     *
     * @param parameters connection parameters; the parameters of the levels may be missing
     * @param path       names of the selected nodes from the root, empty for the first level
     * @return names of the nodes at level {@code path.size()}, sorted
     * @throws DataStoreException if the server cannot be reached or the path is invalid
     */
    List<String> browse(ParameterValueGroup parameters, List<String> path) throws DataStoreException;
}
