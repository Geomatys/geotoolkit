/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2011, Geomatys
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
package org.geotoolkit.processing.math.absolute;

import org.apache.sis.process.ProcessDescriptor;
import org.apache.sis.process.ProcessException;
import org.apache.sis.process.ProcessFinder;
import org.geotoolkit.processing.AbstractProcessTest;
import org.geotoolkit.processing.GeotkProcessingRegistry;

import org.opengis.parameter.ParameterValueGroup;

import org.junit.Test;
import static org.junit.Assert.*;
import org.opengis.util.NoSuchIdentifierException;

/**
 * JUnit test of absolute process
 * @author Quentin Boileau
 * @module
 */
public class AbsoluteTest extends AbstractProcessTest {


    public AbsoluteTest() {
        super("math:absolute");
    }

    @Test
    public void testAbsolute() throws NoSuchIdentifierException, ProcessException {

        // Inputs first
        final double first = -2.6;

        // Process
        final ProcessDescriptor desc = ProcessFinder.getProcessDescriptor(GeotkProcessingRegistry.NAME, "math:absolute");

        final ParameterValueGroup in = desc.getInputDescriptor().createValue();
        in.parameter("first").setValue(first);
        final org.apache.sis.process.Process proc = desc.createProcess(in);

        //result
        final Double result = (Double) proc.call().parameter("result").getValue();

        assertEquals(new Double(2.6), result);
    }

}
