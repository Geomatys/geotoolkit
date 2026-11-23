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

import java.lang.foreign.GroupLayout;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SegmentAllocator;
import java.lang.foreign.ValueLayout;

/**
 * Binding of the DGGAL {@code CRSExtent} structure: a CRS and its top-left and bottom-right corners.
 *
 * @author Johann Sorel (Geomatys)
 */
public final class DggalCRSExtent extends StructClass {

    private static final ValueLayout.OfLong LAYOUT_CRS;
    private static final GroupLayout LAYOUT_TL;
    private static final GroupLayout LAYOUT_BR;

    static final GroupLayout LAYOUT = MemoryLayout.structLayout(
       LAYOUT_CRS = DGGAL.C_LONG.withName("crs"),
       LAYOUT_TL = DggalPointd.LAYOUT.withName("tl"),
       LAYOUT_BR = DggalPointd.LAYOUT.withName("br")
    ).withName("CRSExtent");

    public DggalCRSExtent(MemorySegment address) {
        super(address);
    }

    public DggalCRSExtent(SegmentAllocator allocator) {
        super(allocator);
    }

    @Override
    protected MemoryLayout getLayout() {
        return LAYOUT;
    }

    public long getCrs() {
        return struct.get(LAYOUT_CRS, 0);
    }

    public DggalPointd getTl() {
        return new DggalPointd(struct.asSlice(LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("tl")), LAYOUT_TL.byteSize()));
    }

    public DggalPointd getBr() {
        return new DggalPointd(struct.asSlice(LAYOUT.byteOffset(MemoryLayout.PathElement.groupElement("br")), LAYOUT_BR.byteSize()));
    }
}
