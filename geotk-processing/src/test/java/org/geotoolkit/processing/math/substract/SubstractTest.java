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
package org.geotoolkit.processing.math.substract;

import org.apache.sis.process.ProcessException;
import org.geotoolkit.processing.AbstractProcessTest;
import org.opengis.util.NoSuchIdentifierException;
import org.apache.sis.process.ProcessDescriptor;
import org.apache.sis.process.ProcessFinder;
import org.geotoolkit.processing.GeotkProcessingRegistry;

import org.opengis.parameter.ParameterValueGroup;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit test of Substract process
 * @author Quentin Boileau
 * @module
 */
public class SubstractTest extends AbstractProcessTest {


    public SubstractTest() {
        super("math:substract");
    }

    @Test
    public void testSubstract() throws NoSuchIdentifierException, ProcessException{

        // Inputs first
        final double first = 22.3;
        final double second = 10.5;

        // Process
        final ProcessDescriptor desc = ProcessFinder.getProcessDescriptor(GeotkProcessingRegistry.NAME,"math:substract");

        final ParameterValueGroup in = desc.getInputDescriptor().createValue();
        in.parameter("first").setValue(first);
        in.parameter("second").setValue(second);
        final org.apache.sis.process.Process proc = desc.createProcess(in);

        //out
        final Double result = (Double) proc.call().parameter("result").getValue();

        //Test
        assertEquals(new Double(11.8), result);
    }

}
