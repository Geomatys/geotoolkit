/*
 *    Geotoolkit.org - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2010-2012, Open Source Geospatial Foundation (OSGeo)
 *    (C) 2010-2012, Geomatys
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
package org.geotoolkit.process;

import java.util.ArrayList;
import java.util.List;
import org.apache.sis.process.ProcessDescriptor;
import org.apache.sis.process.ProcessFinder;
import org.apache.sis.process.ProcessRegistry;
import org.opengis.metadata.Identifier;
import org.opengis.metadata.citation.Citation;
import org.opengis.metadata.identification.Identification;
import org.opengis.util.NoSuchIdentifierException;


/**
 * A collection of {@link ProcessDescriptor}s identified by name, with an identification.
 * Registries are declared as {@link ProcessRegistry} services.
 *
 * @author Johann Sorel (Geomatys)
 */
public interface ProcessingRegistry extends ProcessRegistry {
    /**
     * General information about this registry. For every descriptors managed by this registry,
     * the {@linkplain Identifier#getAuthority() identifier authority} shall be equals to this
     * {@linkplain Identification#getCitation() identification citation}.
     *
     * @return The identification of this registry.
     */
    Identification getIdentification();

    /**
     * Convenience method returning a view over the names of all process descriptors.
     * The returned names are valid only within this registry.
     *
     * @return The names of all process descriptors.
     */
    List<String> getNames();

    /**
     * Returns the process descriptor for the given name.
     *
     * @param  name The name of the desired process descriptor.
     * @return The process descriptor (never null).
     * @throws NoSuchIdentifierException if no descriptor exist for the given name.
     */
    @Override
    ProcessDescriptor getProcessDescriptor(String name) throws NoSuchIdentifierException;

    /**
     * Returns the process descriptor for the given authority and name.
     * The authority, if non-blank, must match one of the identification citation identifiers.
     *
     * @param  authority The registry authority, or {@code null} for any.
     * @param  name The name of the desired process descriptor.
     * @return The process descriptor (never null).
     * @throws NoSuchIdentifierException if no descriptor exist for the given authority and name.
     */
    @Override
    default ProcessDescriptor getProcessDescriptor(final String authority, final String name) throws NoSuchIdentifierException {
        if (authority == null || authority.isBlank() || matches(this, authority)) {
            return getProcessDescriptor(name);
        }
        throw new NoSuchIdentifierException("No process for the given identifier.", authority + ':' + name);
    }

    /**
     * Returns all declared registries which are instances of {@code ProcessingRegistry}.
     *
     * @return All Geotk processing registries.
     */
    static List<ProcessingRegistry> getRegistries() {
        final List<ProcessingRegistry> registries = new ArrayList<>();
        for (final ProcessRegistry registry : ProcessFinder.getAllRegistries()) {
            if (registry instanceof ProcessingRegistry) {
                registries.add((ProcessingRegistry) registry);
            }
        }
        return registries;
    }

    /**
     * Returns the declared registry for the given authority code.
     *
     * @param  authority The authority code of the desired registry.
     * @return The registry, or {@code null} if none.
     */
    static ProcessingRegistry getRegistry(final String authority) {
        return getRegistry(getRegistries(), authority);
    }

    /**
     * Returns the registry for the given authority code among the given registries.
     *
     * @param  registries The registries to search.
     * @param  authority The authority code of the desired registry.
     * @return The registry, or {@code null} if none.
     */
    static ProcessingRegistry getRegistry(final Iterable<? extends ProcessingRegistry> registries, final String authority) {
        for (final ProcessingRegistry registry : registries) {
            if (matches(registry, authority)) {
                return registry;
            }
        }
        return null;
    }

    /**
     * Returns the process descriptor for the given authority and name among the given registries.
     *
     * @param  registries The registries to search.
     * @param  authority The registry authority, or {@code null} for any.
     * @param  name The name of the desired process descriptor.
     * @return The process descriptor (never null).
     * @throws NoSuchIdentifierException if no registry has a descriptor for the given authority and name.
     */
    static ProcessDescriptor findProcessDescriptor(final Iterable<? extends ProcessRegistry> registries,
            final String authority, final String name) throws NoSuchIdentifierException
    {
        for (final ProcessRegistry registry : registries) {
            try {
                return registry.getProcessDescriptor(authority, name);
            } catch (NoSuchIdentifierException ex) {
                // Try next registry.
            }
        }
        throw new NoSuchIdentifierException("No process for the given identifier.", authority + ':' + name);
    }

    /**
     * Returns whether the identification citation of the given registry has an identifier
     * code equal, ignoring case, to the given authority.
     *
     * @param  registry The registry to test.
     * @param  authority The authority code.
     * @return Whether the registry matches the authority.
     */
    private static boolean matches(final ProcessingRegistry registry, final String authority) {
        final Identification identification = registry.getIdentification();
        if (identification != null) {
            final Citation citation = identification.getCitation();
            if (citation != null) {
                for (final Identifier id : citation.getIdentifiers()) {
                    if (authority.equalsIgnoreCase(id.getCode())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
