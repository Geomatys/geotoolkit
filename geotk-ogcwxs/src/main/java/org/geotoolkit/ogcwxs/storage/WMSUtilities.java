/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2012, Geomatys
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
package org.geotoolkit.ogcwxs.storage;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TimeZone;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.measure.Unit;
import org.apache.sis.coverage.grid.GridGeometry;
import org.apache.sis.coverage.grid.GridOrientation;
import org.apache.sis.coverage.grid.IncompleteGridGeometryException;
import org.apache.sis.geometry.GeneralEnvelope;
import org.apache.sis.referencing.internal.shared.GeodeticObjectBuilder;
import org.apache.sis.measure.Units;
import org.apache.sis.referencing.CRS;
import org.apache.sis.referencing.CommonCRS;
import org.apache.sis.referencing.crs.AbstractCRS;
import org.apache.sis.referencing.crs.DefaultEngineeringCRS;
import org.apache.sis.referencing.cs.AbstractCS;
import org.apache.sis.referencing.cs.AxesConvention;
import org.apache.sis.referencing.cs.DefaultCoordinateSystemAxis;
import org.apache.sis.referencing.datum.DefaultEngineeringDatum;
import org.apache.sis.temporal.LenientDateFormat;
import org.apache.sis.util.ArgumentChecks;
import org.geotoolkit.client.CapabilitiesException;
import org.geotoolkit.coverage.grid.EstimatedGridGeometry;
import org.geotoolkit.referencing.ReferencingUtilities;
import org.geotoolkit.temporal.object.ISODateParser;
import org.geotoolkit.temporal.util.PeriodUtilities;
import org.geotoolkit.ogcwxs.dto.map.BoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Capabilities;
import org.geotoolkit.ogcwxs.dto.map.Dimension;
import org.geotoolkit.ogcwxs.dto.map.GeographicBoundingBox;
import org.geotoolkit.ogcwxs.dto.map.Layer;
import org.geotoolkit.ogcwxs.dto.map.Style;
import org.geotoolkit.ogcwxs.xml.map.WMSVersion;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.cs.AxisDirection;
import org.opengis.referencing.cs.CoordinateSystemAxis;
import org.opengis.util.FactoryException;

/**
 * Convinient WMS methods.
 *
 * @author Johann Sorel (Geomatys)
 * @module
 */
public final class WMSUtilities {

    private static final Logger LOGGER = Logger.getLogger("org.geotoolkit.wms");

    private static final SimpleDateFormat PERIOD_DATE_FORMAT = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
    static {
        PERIOD_DATE_FORMAT.setTimeZone(TimeZone.getTimeZone("GMT+0"));
    }

    private WMSUtilities() {}

    /**
     * Verify if the server supports the given {@linkplain CoordinateReferenceSystem crs}.
     *
     * @param server web map server
     * @param layername wms layer name
     * @param crs The {@linkplain CoordinateReferenceSystem crs} to test.
     * @return {@code True} if the given {@linkplain CoordinateReferenceSystem crs} is present
     *         in the list of supported crs in the GetCapabilities response. {@code False} otherwise.
     * @throws FactoryException
     * @throws CapabilitiesException if failed to read capabilities or layer name does not exist in document
     */
    public static boolean supportCRS(final WebMapClient server, final String layername, final CoordinateReferenceSystem crs)
            throws FactoryException, CapabilitiesException {
        ArgumentChecks.ensureNonNull("server", server);
        ArgumentChecks.ensureNonNull("layer name", layername);

        final List<Layer> stack = server.getServiceCapabilities().getLayerStackFromName(layername);

        if(!stack.isEmpty()){
            final String srid = ReferencingUtilities.lookupIdentifier(crs, true);
            if(srid == null){
                //current crs has no knowned id, we can ask the server for this crs
                return false;
            }

            //start by the most accurate layer
            for(int i=stack.size()-1; i>=0; i--){
                for (String str : stack.get(i).getCrs()) {
                    if (srid.equalsIgnoreCase(str)) {
                        return true;
                    }
                }
            }
        }else{
            throw new CapabilitiesException(
                    "Layer : "+layername+" could not be found in the getCapabilities. "
                    + "This can be caused by an incorrect layer name "
                    + "(check case-sensitivity) or a non-compliant wms serveur.");
        }

        return false;
    }

    /**
     * Find the best original crs of the data in the capabilities.
     *
     * @param server web map server
     * @param layername wms layer name
     */
    public static CoordinateReferenceSystem findOriginalCRS(final WebMapClient server,
            final String layername) throws CapabilitiesException {
        ArgumentChecks.ensureNonNull("server", server);
        ArgumentChecks.ensureNonNull("layer name", layername);

        final List<Layer> stack = server.getServiceCapabilities().getLayerStackFromName(layername);

        if(!stack.isEmpty()){
            //start by the most accurate layer
            for(int i=stack.size()-1; i>=0; i--){
                for (final String srid : stack.get(i).getCrs()) {
                    //search and return the first crs that we succesfuly parsed.
                    try{
                        CoordinateReferenceSystem crs = CRS.forCode(srid);
                        if (crs != null) {
                            return crs;
                        }
                    }catch(FactoryException ex){
                        LOGGER.log(Level.FINE, "Could not parse crs code : {0}", srid);
                    }
                }
            }
        }else{
            throw new CapabilitiesException(
                    "Layer : "+layername+" could not be found in the getCapabilities. "
                    + "This can be caused by an incorrect layer name "
                    + "(check case-sensitivity) or a non-compliant wms serveur.");
        }

        return null;
    }

    /**
     * Search in the getCapabilities the closest date.
     *
     * @param server web map server
     * @param layername wms layer name
     */
    public static Long findClosestDate(final WebMapClient server, final String layername,
            final long date) throws CapabilitiesException {
        ArgumentChecks.ensureNonNull("server", server);
        ArgumentChecks.ensureNonNull("layer name", layername);

        final List<Layer> stack = server.getServiceCapabilities().getLayerStackFromName(layername);

        if(!stack.isEmpty()){
            for(Dimension dim : resolveDimensions(stack)){
                if("time".equalsIgnoreCase(dim.getName()) && dim.getValue() != null){
                    //we found the temporal dimension
                    final ISODateParser parser = new ISODateParser();
                    final String[] dates = dim.getValue().split(",");

                    final long d = date;
                    Long closest = null;
                    for(String str : dates){
                        str = str.replaceAll("\n", "");
                        str = str.trim();
                        long candidate = parser.parseToMillis(str);
                        if(closest == null){
                            closest = candidate;
                        }else if( Math.abs(d-candidate) < Math.abs(d-closest)){
                            closest = candidate;
                        }
                    }

                    return closest;
                }
            }
        }else{
            throw new CapabilitiesException(
                    "Layer : "+layername+" could not be found in the getCapabilities. "
                    + "This can be caused by an incorrect layer name "
                    + "(check case-sensitivity) or a non-compliant wms serveur.");
        }

        return null;
    }

    /**
     * Find layer grid geometry.
     * This geometry only contains the envelope but may
     * also contain an approximated resolution.
     * Extra dimensions are included in the grid geometry.
     *
     * @param server web map server
     * @param layername wms layer name
     */
    public static GridGeometry getGridGeometry(final WebMapClient server,
            final String layername) throws CapabilitiesException {
        ArgumentChecks.ensureNonNull("server", server);
        ArgumentChecks.ensureNonNull("layer name", layername);

        final Capabilities capa = server.getServiceCapabilities();

        final List<Layer> stack = capa.getLayerStackFromName(layername);
        if (stack.isEmpty()) {
            return null;
        }
        final Layer layer = stack.get(stack.size() - 1);

        GridGeometry layerGrid = getGridGeometry2D(layer, capa.getVersion());

        final List<Dimension> dimensions = resolveDimensions(stack);
        if (layerGrid != null && !dimensions.isEmpty()) {
            final CoordinateReferenceSystem envCRS = layerGrid.getCoordinateReferenceSystem();
            final List<CoordinateReferenceSystem> dimensionsCRS = new ArrayList<CoordinateReferenceSystem>();
            dimensionsCRS.add(envCRS);

            final List<Double> lower = new ArrayList<>();
            final List<Double> upper = new ArrayList<>();
            GeneralEnvelope layerEnvelope = new GeneralEnvelope(layerGrid.getEnvelope());
            lower.add(layerEnvelope.getMinimum(0));
            lower.add(layerEnvelope.getMinimum(1));
            upper.add(layerEnvelope.getMaximum(0));
            upper.add(layerEnvelope.getMaximum(1));

            for (final Dimension dim : dimensions) {

                CoordinateReferenceSystem dimCRS = null;
                final String dimName = dim.getName();
                final String dimUnitSymbol = dim.getUnitSymbol();
                final Unit<?> unit = dimUnitSymbol != null ? Units.valueOf(dimUnitSymbol) : Units.UNITY;

                //create CRS
                if ("time".equals(dimName)) {
                    dimCRS = CommonCRS.Temporal.JAVA.crs();
                } else if ("elevation".equals(dimName)) {
                    dimCRS = CommonCRS.Vertical.ELLIPSOIDAL.crs();
                } else {
                    final DefaultEngineeringDatum dimDatum = new DefaultEngineeringDatum(Collections.singletonMap("name", dimName));
                    final CoordinateSystemAxis csAxis = new DefaultCoordinateSystemAxis(
                            Collections.singletonMap("name", dimName), dimName.substring(0, 1), AxisDirection.UNSPECIFIED, unit);
                    final AbstractCS dimCs = new AbstractCS(Collections.singletonMap("name", dimName), csAxis);
                    dimCRS = new DefaultEngineeringCRS(Collections.singletonMap("name", dimName), dimDatum, null, dimCs);
                }

                double minVal = Double.MIN_VALUE;
                double maxVal = Double.MAX_VALUE;

                //extract discret values
                final String dimValues = dim.getValue();
                if(dimValues != null){
                    if (!CommonCRS.Temporal.JAVA.crs().equals(dimCRS)) {
                        //serie of values
                        final String[] dimStrArray = dimValues.split(",");
                        final double[] dblValues = new double[dimStrArray.length];
                        for (int i = 0; i < dimStrArray.length; i++) {
                            dblValues[i] = Double.valueOf(dimStrArray[i]).doubleValue();
                        }
                        minVal = dblValues[0];
                        maxVal = dblValues[dblValues.length - 1];
                    }else{
                        //might be serie of dates or periods
                        final String[] dimStrArray = dimValues.split(",");
                        final List<Double> dblValues = new ArrayList<Double>();
                        for (int i = 0; i < dimStrArray.length; i++) {
                            final String candidate = dimStrArray[i];
                            //try to parse a period
                            synchronized(PERIOD_DATE_FORMAT){
                                final PeriodUtilities parser = new PeriodUtilities(PERIOD_DATE_FORMAT);
                                try {
                                    final SortedSet<Date> dates = parser.getDatesFromPeriodDescription(candidate);
                                    for(Date date : dates){
                                        dblValues.add((double)date.getTime());
                                    }
                                    continue;
                                } catch (ParseException ex) {
                                    LOGGER.log(Level.FINER, "Value : {0} is not a period", candidate);
                                }
                            }

                            //try to parse a single date
                            try {
                                final Date date = Date.from(LenientDateFormat.parseInstantUTC(candidate));
                                dblValues.add((double)date.getTime());
                                continue;
                            } catch (DateTimeParseException ex) {
                                LOGGER.log(Level.FINER, "Value : {0} is not a date", candidate);
                            }
                        }

                        final double[] values = new double[dblValues.size()];
                        for(int i=0;i<values.length;i++){
                            values[i] = dblValues.get(i);
                        }
                        if(values.length>0){
                            minVal = values[0];
                            maxVal = values[values.length - 1];
                        }
                    }
                }


                //add CRS to list
                if (dimCRS != null) {
                    dimensionsCRS.add(dimCRS);
                    lower.add(minVal);
                    upper.add(maxVal);
                }
            }

            // build new envelope with all dimension CRSs and lower/upper coordinates.
            if (!dimensionsCRS.isEmpty()) {

                final CoordinateReferenceSystem outCRS;
                try {
                    outCRS = new GeodeticObjectBuilder().addName(layer.getName())
                            .createCompoundCRS(dimensionsCRS.toArray(new CoordinateReferenceSystem[dimensionsCRS.size()]));
                } catch (FactoryException ex) {
                    throw new CapabilitiesException("", ex);
                }
                layerEnvelope = new GeneralEnvelope(outCRS);

                //build ordinate list like (xmin, ymin, zmin, xmax, ymax, zmax)
                final List<Double> ordinateList = new ArrayList<Double>(lower);
                ordinateList.addAll(upper);

                final double[] coordinates = new double[ordinateList.size()];
                for (int i = 0; i < ordinateList.size(); i++) {
                    coordinates[i] = ordinateList.get(i);
                }
                layerEnvelope.setEnvelope(coordinates);

                //add additional resolution informations
                try {
                    double[] resolution = layerGrid.getResolution(true);
                    double[] resnd = new double[layerEnvelope.getDimension()];
                    //todo : time and elevation values are not on a regular axis
                    //how can we map those to a correct resolution ?
                    Arrays.fill(resnd, Double.MAX_VALUE);
                    resnd[0] = resolution[0];
                    resnd[1] = resolution[1];

                    layerGrid = new EstimatedGridGeometry(layerEnvelope, resnd);

                } catch (IncompleteGridGeometryException ex) {
                    layerGrid = new GridGeometry(null, layerEnvelope, GridOrientation.HOMOTHETY);
                }
            }
        }

        return layerGrid;
    }

    /**
     * List available styles for given layer
     *
     * @param server web map server
     * @param layername wms layer name
     */
    public static List<Style> findStyleCandidates(final WebMapClient server,
            final String layername) throws CapabilitiesException{
        ArgumentChecks.ensureNonNull("server", server);
        ArgumentChecks.ensureNonNull("layer name", layername);

        final Layer layer = server.getServiceCapabilities().getLayerFromName(layername);
         if(layer != null){
            return layer.getStyles();
        }
        return Collections.emptyList();
    }

    /**
     * Computes the 2D grid geometry of a layer from its first bounding box, or from its geographic
     * bounding box if it has none. The bounding box numbers are placed on the CRS axes according
     * to the version of the capabilities document. In WMS 1.1.1, x is always the longitude:
     *
     * <blockquote><q>
     * When the SRS is a Platte Carrée projection of longitude and latitude coordinates, X refers to the
     * longitudinal axis and Y to the latitudinal axis.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=1081&format=pdf#page=29">; OGC WMS 1.1.1</a></small></i></blockquote>
     *
     * In WMS 1.3.0, the CRS axis order is used:
     *
     * <blockquote><q>
     * minx, miny, maxx, maxy indicate the limits of the bounding box using the axis units and order of the
     * specified CRS.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=26">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     *   <li>1.1.1: the CRS is made {@linkplain AxesConvention#RIGHT_HANDED right-handed} (longitude first for EPSG:4326).</li>
     *   <li>1.3.0 or unknown version: the CRS is used as defined by its authority.</li>
     *   <li>If the bounding box has both {@code resx} and {@code resy}, an {@link EstimatedGridGeometry} is returned.</li>
     * </ul>
     *
     * @param layer the layer, bounding boxes are not inherited from parent layers
     * @param version version of the capabilities document the layer comes from, may be {@code null}
     * @return the grid geometry, or {@code null} if the layer has no bounding box or its CRS is unknown
     */
    public static GridGeometry getGridGeometry2D(final Layer layer, final WMSVersion version) {
        ArgumentChecks.ensureNonNull("layer", layer);
        if (layer.getBoundingBoxes().isEmpty()) {
            final GeographicBoundingBox bbox = layer.getGeographicBoundingBox();
            if (bbox != null) {
                final GeneralEnvelope env = new GeneralEnvelope(CommonCRS.WGS84.normalizedGeographic());
                env.setRange(0, bbox.getWestBoundLongitude(), bbox.getEastBoundLongitude());
                env.setRange(1, bbox.getSouthBoundLatitude(), bbox.getNorthBoundLatitude());
                return new GridGeometry(null, env, GridOrientation.HOMOTHETY);
            }
            return null;
        }

        final BoundingBox bbox = layer.getBoundingBoxes().get(0);
        try {
            CoordinateReferenceSystem crs = CRS.forCode(bbox.getCrs());
            if (version == WMSVersion.v111) {
                crs = AbstractCRS.castOrCopy(crs).forConvention(AxesConvention.RIGHT_HANDED);
            }
            final GeneralEnvelope env = new GeneralEnvelope(crs);
            env.setRange(0, bbox.getMinx(), bbox.getMaxx());
            env.setRange(1, bbox.getMiny(), bbox.getMaxy());
            final Double resx = bbox.getResx();
            final Double resy = bbox.getResy();
            if (resx != null && resy != null) {
                return new EstimatedGridGeometry(env, new double[]{resx, resy});
            }
            return new GridGeometry(null, env, GridOrientation.HOMOTHETY);
        } catch (FactoryException e) {
            LOGGER.warning(e.getMessage());
        }
        return null;
    }

    /**
     * Merges the dimensions of a layer stack: for each dimension name, the value and the unit symbol
     * come from the deepest layer that defines them. This covers WMS 1.1.1 where a child layer may
     * only give the {@code Extent} of a {@code Dimension} declared by its parent.
     *
     * @param stack layers from the root to the target layer
     */
    private static List<Dimension> resolveDimensions(final List<Layer> stack) {
        final Map<String, Dimension> merged = new LinkedHashMap<>();
        for (final Layer layer : stack) {
            for (final Dimension dim : layer.getDimensions()) {
                if (dim.getName() == null) continue;
                final Dimension m = merged.computeIfAbsent(dim.getName(), n -> new Dimension().name(n));
                if (dim.getValue() != null) m.value(dim.getValue());
                if (dim.getUnitSymbol() != null) m.unitSymbol(dim.getUnitSymbol());
            }
        }
        return new ArrayList<>(merged.values());
    }

}
