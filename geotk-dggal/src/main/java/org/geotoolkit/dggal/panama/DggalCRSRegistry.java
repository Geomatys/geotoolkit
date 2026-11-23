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
package org.geotoolkit.dggal.panama;

/**
 * Registry of a DGGAL {@code CRS} identifier, and encoding of those identifiers.
 * A DGGAL {@code CRS} is a 64 bits value: registry in bits 0 to 29, code in bits 30 to 61, "h" flag in bit 62.
 * <p>
 * This replaces the native {@code DGGAL_CRS} function, which returns a 32 bits {@code CRSRegistry}
 * and therefore truncates the identifier.
 *
 * @author Johann Sorel (Geomatys)
 */
public enum DggalCRSRegistry {
    /**
     * EPSG geodetic registry.
     */
    EPSG(0),
    /**
     * OGC registry, for example CRS84.
     */
    OGC(1);

    /**
     * The {@code CRS} value requesting the default CRS of the DGGRS.
     */
    public static final long DEFAULT_CRS = 0;

    /**
     * Position of the code in a {@code CRS} value.
     */
    private static final int CODE_SHIFT = 30;

    /**
     * Position of the "h" flag in a {@code CRS} value.
     */
    private static final int H_SHIFT = 62;

    /**
     * Value of this registry in the native {@code CRSRegistry} enumeration.
     */
    private final int value;

    private DggalCRSRegistry(final int value) {
        this.value = value;
    }

    /**
     * Returns the DGGAL {@code CRS} value of the given code in this registry.
     *
     * @param code numerical identifier of the CRS in this registry
     * @param h true for the "h" variant of the CRS, for example CRS84h
     * @return the native {@code CRS} value
     */
    public long crs(final int code, final boolean h) {
        return value | ((code & 0xFFFFFFFFL) << CODE_SHIFT) | (h ? 1L << H_SHIFT : 0);
    }
}
