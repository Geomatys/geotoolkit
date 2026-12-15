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

/**
 * Geotk extensions to the Apache SIS process API ({@link org.apache.sis.process}).
 * {@link org.geotoolkit.process.ProcessingRegistry} is a SIS process registry with an identification.
 * <p>
 * The following example creates a process for a task named {@code "MyProcess"} (the available
 * process names are implementation-dependent), sets a few parameters and launches the process
 * with progress reports sent to the {@linkplain java.io.Console console}:
 *
 * {@preformat java
 *     ExecutorService     executor = Executors.newFixedThreadPool(nThreads);
 *     ProcessingRegistry  registry = ...; // Implementation-dependent
 *     ProcessDescriptor   desc     = registry.getProcessDescriptor("MyProcess");
 *     ParameterValueGroup param    = desc.getInputDescriptor().createValue();
 *     param.parameter("someParam1").setValue(myValue1);
 *     param.parameter("someParam2").setValue(myValue2);
 *     // etc. for all other parameter values...
 *
 *     Process process = desc.create(param);
 *     process.addListener(new ProgressPrinter());
 *     Future<ParameterValueGroup> task = executor.submit(process);
 *     doSomeOtherTasksWhileTheProcessRunInBackground();
 *     ParameterValueGroup output = task.get();
 * }
 *
 * @author Johann Sorel (Geomatys)
 * @author Martin Desruisseaux (Geomatys)
 * @version 3.20
 *
 * @see org.opengis.metadata.lineage.Processing
 * @see java.util.concurrent.ExecutorService
 *
 * @since 3.19
 * @module
 */
package org.geotoolkit.process;
