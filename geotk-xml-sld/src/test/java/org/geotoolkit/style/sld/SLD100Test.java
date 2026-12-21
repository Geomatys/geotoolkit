/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2008 - 2009, Geomatys
 *
 *    This library is free software; you can redistribute it and/or
 *    modify it under the terms of the GNU Lesser General Public
 *    License as published by the Free Software Foundation; either
 *    version 2.1 of the License, or (at your option) any later version.
 *
 *    This library is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *    Lesser General Public License for more details.
 */
package org.geotoolkit.style.sld;

import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;
import org.apache.sis.xml.bind.MarshallerPool;
import org.geotoolkit.sld.DefaultSLDFactory;
import org.geotoolkit.sld.MutableSLDFactory;
import org.geotoolkit.sld.MutableStyledLayerDescriptor;
import org.geotoolkit.sld.xml.GTtoSLD100Transformer;
import org.geotoolkit.sld.xml.JAXBSLDUtilities;
import org.geotoolkit.sld.xml.SLD100toGTTransformer;
import org.geotoolkit.sld.xml.v100.StyledLayerDescriptor;
import org.geotoolkit.style.MutableStyleFactory;
import static org.junit.Assert.*;
import org.junit.Test;
import org.geotoolkit.filter.FilterUtilities;
import org.geotoolkit.style.DefaultStyleFactory;
import org.geotoolkit.sld.Extent;
import org.geotoolkit.sld.FeatureTypeConstraint;
import org.geotoolkit.sld.LayerFeatureConstraints;
import org.geotoolkit.sld.NamedLayer;
import org.geotoolkit.sld.NamedStyle;
import org.geotoolkit.sld.RemoteOWS;
import org.geotoolkit.sld.UserLayer;
import org.opengis.filter.FilterFactory;

/**
 * Test class for sld jaxb marshelling and unmarshelling.
 *
 * @author Johann Sorel (Geomatys)
 * @module
 */
public class SLD100Test {

    private static final FilterFactory FILTER_FACTORY;
    private static final MutableStyleFactory STYLE_FACTORY;
    private static final MutableSLDFactory SLD_FACTORY;

    static{
        STYLE_FACTORY = DefaultStyleFactory.provider();
        FILTER_FACTORY = FilterUtilities.FF;
        SLD_FACTORY = new DefaultSLDFactory();
    }

    private static MarshallerPool POOL;
    private static SLD100toGTTransformer TRANSFORMER_GT = null;
    private static GTtoSLD100Transformer TRANSFORMER_SLD = null;


    //FILES -------------------------------------
    private static File FILE_SLD = null;
    private static File TEST_FILE_SLD = null;
    private static File FILE_SLD_2 = null;
    private static File TEST_FILE_SLD_2 = null;



    static {

        POOL = JAXBSLDUtilities.getMarshallerPoolSLD100();

        TRANSFORMER_GT  = new SLD100toGTTransformer(FILTER_FACTORY, STYLE_FACTORY, SLD_FACTORY);
        TRANSFORMER_SLD = new GTtoSLD100Transformer();

        try {
            FILE_SLD = new File( SLD100Test.class.getResource("/org/geotoolkit/sample/SLD_v100.xml").toURI()  );
            FILE_SLD_2 = new File( SLD100Test.class.getResource("/org/geotoolkit/sample/SLD_2_v100.xml").toURI()  );

        } catch (URISyntaxException ex) { ex.printStackTrace(); }

        assertNotNull(FILE_SLD);

        try{
            TEST_FILE_SLD = File.createTempFile("test_sld_v100",".xml");
            TEST_FILE_SLD_2 = File.createTempFile("test_sld_v100_2",".xml");
        }catch(IOException ex){
            ex.printStackTrace();
        }

        //switch to false to avoid temp files to be deleted
        if(true){
            TEST_FILE_SLD.deleteOnExit();
            TEST_FILE_SLD_2.deleteOnExit();
        }
    }


    ////////////////////////////////////////////////////////////////////////////
    // JAXB TEST MARSHELLING AND UNMARSHELLING FOR STYLE ORDERING //////////////
    ////////////////////////////////////////////////////////////////////////////

    @Test
    public void testSLD() throws JAXBException{

        final Unmarshaller UNMARSHALLER = POOL.acquireUnmarshaller();
        final Marshaller MARSHALLER     = POOL.acquireMarshaller();

        //Read test-------------------------------------------------------------
        //----------------------------------------------------------------------
        Object obj =  UNMARSHALLER.unmarshal(FILE_SLD);
        assertNotNull(obj);

        StyledLayerDescriptor jax = (StyledLayerDescriptor) obj;
        MutableStyledLayerDescriptor sld = TRANSFORMER_GT.visit(jax);
        assertNotNull(sld);

        //Details
        assertEquals(sld.getName(), "SLD : name");
        assertEquals(sld.getDescription().getTitle().toString(), "SLD : title");
        assertEquals(sld.getDescription().getAbstract().toString(), "SLD : abstract");

        //libraries, SLD1.0 does not store thoses informations
        assertEquals(sld.libraries().size(), 0);

        //layers
        assertEquals(sld.layers().size(), 2);

        //Named Layer-----------------------------------------------------------
        NamedLayer nl = (NamedLayer) sld.layers().get(0);
        assertEquals(nl.getName(), "Named layer : name");
        //no title, no description in SLD1.0
        List<? extends FeatureTypeConstraint> cons = nl.getConstraints().constraints();
        assertEquals(cons.size(), 1);

        assertNotNull( cons.get(0).getFilter() );
        assertEquals(cons.get(0).getFeatureTypeName().toString(),"Feature type : name");
        assertEquals(cons.get(0).getExtent().size(), 3);

        Extent ext = cons.get(0).getExtent().get(0);
        assertEquals(ext.getName(), "Ext : Name 1");
        assertEquals(ext.getValue(), "Ext : Value 1");

        ext = cons.get(0).getExtent().get(1);
        assertEquals(ext.getName(), "Ext : Name 2");
        assertEquals(ext.getValue(), "Ext : Value 2");

        ext = cons.get(0).getExtent().get(2);
        assertEquals(ext.getName(), "Ext : Name 3");
        assertEquals(ext.getValue(), "Ext : Value 3");

        //Named Style-----------------------------------------------------------
        assertEquals(nl.styles().size(), 1);
        NamedStyle ns = (NamedStyle) nl.styles().get(0);
        assertEquals(ns.getName(), "Named style : name");

        //User Layer------------------------------------------------------------
        UserLayer ul = (UserLayer)sld.layers().get(1);
        assertEquals(ul.getName(), "User layer : name");
        //no title, no description in SLD1.0

        RemoteOWS source = (RemoteOWS) ul.getSource();
        assertEquals(source.getService(), "WFS");
        assertEquals(source.getOnlineResource().getLinkage().toString(), "http://some.site.com/WFS?");

        cons = ((LayerFeatureConstraints)ul.getConstraints()).constraints();
        assertEquals(cons.size(), 1);

        assertNotNull( cons.get(0).getFilter() );
        assertEquals(cons.get(0).getFeatureTypeName().toString(),"Feature type : name");
        assertEquals(cons.get(0).getExtent().size(), 2);

        ext = cons.get(0).getExtent().get(0);
        assertEquals(ext.getName(), "Ext : Name 1");
        assertEquals(ext.getValue(), "Ext : Value 1");

        ext = cons.get(0).getExtent().get(1);
        assertEquals(ext.getName(), "Ext : Name 2");
        assertEquals(ext.getValue(), "Ext : Value 2");

        assertEquals(ul.styles().size(), 1);
        //we dont test the user style, this is done in the SE test


        //Write test------------------------------------------------------------
        //----------------------------------------------------------------------
        StyledLayerDescriptor pvt = TRANSFORMER_SLD.visit(sld, null);
        assertNotNull(pvt);

        assertEquals(pvt.getName(), "SLD : name");
        assertEquals(pvt.getTitle(), "SLD : title");
        assertEquals(pvt.getAbstract(), "SLD : abstract");

        //layers
        assertEquals(pvt.getNamedLayerOrUserLayer().size(), 2);

        //Named Layer-----------------------------------------------------------
        org.geotoolkit.sld.xml.v100.NamedLayer nlt = (org.geotoolkit.sld.xml.v100.NamedLayer) pvt.getNamedLayerOrUserLayer().get(0);
        assertEquals(nlt.getName(), "Named layer : name");
        //no title, no description in SLD1.0
        List<org.geotoolkit.sld.xml.v100.FeatureTypeConstraint> constr = nlt.getLayerFeatureConstraints().getFeatureTypeConstraint();
        assertEquals(constr.size(), 1);

        assertNotNull(constr.get(0).getFilter());
        assertEquals(constr.get(0).getFeatureTypeName(),"Feature type : name");
        assertEquals(constr.get(0).getExtent().size(), 3);

        org.geotoolkit.sld.xml.v100.Extent extx = constr.get(0).getExtent().get(0);
        assertEquals(extx.getName(), "Ext : Name 1");
        assertEquals(extx.getValue(), "Ext : Value 1");

        extx = constr.get(0).getExtent().get(1);
        assertEquals(extx.getName(), "Ext : Name 2");
        assertEquals(extx.getValue(), "Ext : Value 2");

        extx = constr.get(0).getExtent().get(2);
        assertEquals(extx.getName(), "Ext : Name 3");
        assertEquals(extx.getValue(), "Ext : Value 3");

        //Named Style-----------------------------------------------------------
        assertEquals(nlt.getNamedStyleOrUserStyle().size(), 1);
        org.geotoolkit.sld.xml.v100.NamedStyle nst = (org.geotoolkit.sld.xml.v100.NamedStyle) nlt.getNamedStyleOrUserStyle().get(0);
        assertEquals(nst.getName(), "Named style : name");

        //User Layer------------------------------------------------------------
        org.geotoolkit.sld.xml.v100.UserLayer ulx = (org.geotoolkit.sld.xml.v100.UserLayer)pvt.getNamedLayerOrUserLayer().get(1);
        assertEquals(ulx.getName(), "User layer : name");
        //no title, no description in SLD1.0

        org.geotoolkit.sld.xml.v100.RemoteOWS sourcex = (org.geotoolkit.sld.xml.v100.RemoteOWS) ulx.getRemoteOWS();
        assertEquals(sourcex.getService(), "WFS");
        assertEquals(sourcex.getOnlineResource().getHref(), "http://some.site.com/WFS?");

        constr = ulx.getLayerFeatureConstraints().getFeatureTypeConstraint();
        assertEquals(constr.size(), 1);

        assertNotNull(cons.get(0).getFilter());
        assertEquals(cons.get(0).getFeatureTypeName().toString(),"Feature type : name");
        assertEquals(cons.get(0).getExtent().size(), 2);

        ext = cons.get(0).getExtent().get(0);
        assertEquals(ext.getName(), "Ext : Name 1");
        assertEquals(ext.getValue(), "Ext : Value 1");

        ext = cons.get(0).getExtent().get(1);
        assertEquals(ext.getName(), "Ext : Name 2");
        assertEquals(ext.getValue(), "Ext : Value 2");

        assertEquals(ulx.getUserStyle().size(), 1);


        MARSHALLER.marshal(pvt, TEST_FILE_SLD);

        POOL.recycle(MARSHALLER);
        POOL.recycle(UNMARSHALLER);
    }
    
    @Test
    public void testSLD2() throws JAXBException{

        final Unmarshaller UNMARSHALLER = POOL.acquireUnmarshaller();
        final Marshaller MARSHALLER     = POOL.acquireMarshaller();

        //Read test-------------------------------------------------------------
        //----------------------------------------------------------------------
        Object obj =  UNMARSHALLER.unmarshal(FILE_SLD_2);
        assertNotNull(obj);

        StyledLayerDescriptor jax = (StyledLayerDescriptor) obj;
        MutableStyledLayerDescriptor sld = TRANSFORMER_GT.visit(jax);
        assertNotNull(sld);

        //Details
        assertNull(sld.getName());
        assertNull(sld.getDescription().getTitle());
        assertNull(sld.getDescription().getAbstract());

        //libraries, SLD1.0 does not store thoses informations
        assertEquals(sld.libraries().size(), 0);

        //layers
        assertEquals(sld.layers().size(), 1);


        //User Layer------------------------------------------------------------
        UserLayer ul = (UserLayer)sld.layers().get(0);
        assertNull(ul.getName());
        //no title, no description in SLD1.0

        assertEquals(ul.styles().size(), 1);
        //we dont test the user style, this is done in the SE test


        //Write test------------------------------------------------------------
        //----------------------------------------------------------------------
        StyledLayerDescriptor pvt = TRANSFORMER_SLD.visit(sld, null);
        assertNotNull(pvt);

        assertNull(pvt.getName());
        assertNull(pvt.getTitle());
        assertNull(pvt.getAbstract());

        //layers
        assertEquals(pvt.getNamedLayerOrUserLayer().size(), 1);

        //User Layer------------------------------------------------------------
        org.geotoolkit.sld.xml.v100.UserLayer ulx = (org.geotoolkit.sld.xml.v100.UserLayer)pvt.getNamedLayerOrUserLayer().get(0);
        assertNull(ulx.getName());
        //no title, no description in SLD1.0

        assertEquals(ulx.getUserStyle().size(), 1);

        MARSHALLER.marshal(pvt, TEST_FILE_SLD);

        POOL.recycle(MARSHALLER);
        POOL.recycle(UNMARSHALLER);
    }
}
