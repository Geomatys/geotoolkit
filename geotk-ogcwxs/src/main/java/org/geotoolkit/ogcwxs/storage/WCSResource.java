/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2010-2026, Geomatys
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

import java.awt.Dimension;
import java.awt.geom.AffineTransform;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;
import org.apache.sis.coverage.Domain;
import org.apache.sis.coverage.SampleDimension;
import org.apache.sis.coverage.grid.GridCoverage;
import org.apache.sis.coverage.grid.GridCoverage2D;
import org.apache.sis.coverage.grid.GridExtent;
import org.apache.sis.coverage.grid.GridGeometry;
import org.apache.sis.coverage.grid.GridOrientation;
import org.apache.sis.coverage.grid.PixelInCell;
import org.apache.sis.geometry.Envelopes;
import org.apache.sis.geometry.GeneralEnvelope;
import org.apache.sis.referencing.CRS;
import org.apache.sis.referencing.internal.shared.AffineTransform2D;
import org.apache.sis.storage.AbstractGridCoverageResource;
import org.apache.sis.storage.DataStore;
import org.apache.sis.storage.DataStoreException;
import org.apache.sis.storage.base.StoreResource;
import org.geotoolkit.client.service.ServiceException;
import org.geotoolkit.internal.referencing.CRSUtilities;
import org.geotoolkit.ogcwxs.request.coverage.GetCoverage;
import org.geotoolkit.referencing.ReferencingUtilities;
import org.geotoolkit.wcs.xml.CoverageInfo;
import org.geotoolkit.wcs.xml.v100.CoverageOfferingBriefType;
import org.geotoolkit.wcs.xml.v200.CoverageSummaryType;
import org.opengis.geometry.Envelope;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.TransformException;
import org.opengis.util.GenericName;

/**
 * Coverage Reference for a WCS coverage offering.
 *
 * @author Cédric Briançon (Geomatys)
 * @author Johann Sorel (Geomatys)
 * @author Quentin Bialota (Geomatys)
 */
public final class WCSResource extends AbstractGridCoverageResource implements StoreResource {

    static final Dimension DEFAULT_SIZE = new Dimension(256, 256);

    private final WebCoverageClient server;
    private final CoverageInfo info;
    private final String format = "image/png";

    //lazily probed, generic band count for this coverage. WCS's DescribeCoverage
    //rangeSet is not parsed here, band names/units are unavailable ; upgrade when real band
    //semantics (name, unit) are needed by a caller.
    private List<SampleDimension> sampleDimensions;

    WCSResource(WebCoverageClient server, CoverageInfo info) {
        super(null, false);
        this.server = server;
        this.info = info;
    }

    /**
     * Extracts the coverage identifier, whose accessor differs by WCS version : {@code CoverageInfo}
     * itself exposes no identifier getter.
     */
    private static String identifierOf(CoverageInfo info) throws DataStoreException {
        if (info instanceof CoverageOfferingBriefType) {
            return ((CoverageOfferingBriefType) info).getName();
        } else if (info instanceof CoverageSummaryType) {
            return ((CoverageSummaryType) info).getCoverageId();
        }
        throw new DataStoreException("Unsupported WCS coverage info type: " + info.getClass());
    }

    @Override
    public Optional<GenericName> getIdentifier() throws DataStoreException {
        return Optional.ofNullable(identifierOf(info)).map(org.geotoolkit.util.NamesExt::create);
    }

    @Override
    public GridGeometry getDomain() throws DataStoreException {
        return new GridGeometry(null, info.getLonLatEnvelope(), GridOrientation.HOMOTHETY);
    }

    @Override
    public synchronized List<SampleDimension> getSampleDimensions() throws DataStoreException {
        if (sampleDimensions == null) {
            //probe a single pixel to learn the band count returned by the server
            sampleDimensions = toSampleDimensions(fetch(getDomain(), new Dimension(1, 1)).getSampleModel().getNumBands());
        }
        return sampleDimensions;
    }

    private static List<SampleDimension> toSampleDimensions(int numBands) {
        final SampleDimension.Builder builder = new SampleDimension.Builder();
        final List<SampleDimension> dims = new java.util.ArrayList<>(numBands);
        for (int i = 0; i < numBands; i++) {
            dims.add(builder.setName(i).build());
            builder.clear();
        }
        return dims;
    }

    @Override
    public GridCoverage read(Domain domain, int... range) throws DataStoreException {
        final GridGeometry gg = (domain instanceof GridGeometry) ? (GridGeometry) domain : getDomain();
        if (range != null && range.length != 0) {
            throw new DataStoreException("Source or destination bands can not be used on WCS coverages.");
        }

        GeneralEnvelope env;
        if (gg.isDefined(GridGeometry.ENVELOPE)) {
            env = new GeneralEnvelope(gg.getEnvelope());
        } else {
            env = new GeneralEnvelope(getDomain().getEnvelope());
        }

        final CoordinateReferenceSystem crs = env.getCoordinateReferenceSystem();
        final CoordinateReferenceSystem crs2d;
        try {
            crs2d = CRSUtilities.getCRS2D(crs);
        } catch (TransformException ex) {
            throw new DataStoreException("WCS reading expect a CRS whose first component is 2D.", ex);
        }

        final CoordinateReferenceSystem candidateCRS = env.getDimension() > 2 ? crs : crs2d;
        if (env.getCoordinateReferenceSystem() == null) {
            env.setCoordinateReferenceSystem(candidateCRS);
        } else if (!CRS.equivalent(env.getCoordinateReferenceSystem(), candidateCRS)) {
            try {
                env = GeneralEnvelope.castOrCopy(Envelopes.transform(env, candidateCRS));
            } catch (TransformException ex) {
                throw new DataStoreException("Could not transform coverage envelope to given crs.", ex);
            }
        }

        final Dimension dim;
        if (gg.isDefined(GridGeometry.EXTENT)) {
            final GridExtent extent = gg.getExtent();
            dim = new Dimension((int) extent.getSize(0), (int) extent.getSize(1));
        } else {
            dim = DEFAULT_SIZE;
        }

        try {
            final java.awt.image.RenderedImage image = fetch(new GridGeometry(null, env, null), dim);

            final CoordinateReferenceSystem resultCrs = CRS.getHorizontalComponent(env.getCoordinateReferenceSystem());
            final Envelope env2D = Envelopes.transform(env, resultCrs);
            //grid to crs returned is in corner
            final AffineTransform gridToCRS = ReferencingUtilities.toAffine(dim, env2D);

            final List<SampleDimension> dims = toSampleDimensions(image.getSampleModel().getNumBands());
            final GridExtent extent = new GridExtent(image.getWidth(), image.getHeight());
            final GridGeometry grid = new GridGeometry(extent, PixelInCell.CELL_CORNER, new AffineTransform2D(gridToCRS), resultCrs);
            return new GridCoverage2D(grid, dims, image);
        } catch (TransformException ex) {
            throw new DataStoreException(ex.getMessage(), ex);
        }
    }

    /**
     * Requests {@code GetCoverage} for this coverage over the given domain and decodes the response
     * image.
     */
    private java.awt.image.RenderedImage fetch(GridGeometry domain, Dimension dim) throws DataStoreException {
        final GeneralEnvelope env = new GeneralEnvelope(domain.getEnvelope());

        final String identifier = identifierOf(info);
        final GetCoverage request = new GetCoverage();
        try {
            request.setVersion(server.getVersion());
        } catch (org.geotoolkit.client.CapabilitiesException ex) {
            throw new DataStoreException(ex.getMessage(), ex);
        }
        request.setCoverage(identifier);
        request.setEnvelope(env);
        request.setDimension(dim);
        request.setResponseCRS(env.getCoordinateReferenceSystem());
        request.setFormat(format);

        try {
            final byte[] body = server.getApi().getCoverage(request).send().body();
            final java.awt.image.RenderedImage image = ImageIO.read(new java.io.ByteArrayInputStream(body));
            if (image == null) {
                throw new DataStoreException("Server response for coverage " + identifier + " could not be decoded as an image.");
            }
            return image;
        } catch (IOException | ServiceException ex) {
            throw new DataStoreException(ex.getMessage(), ex);
        }
    }

    @Override
    public DataStore getOriginator() {
        return server;
    }

}
