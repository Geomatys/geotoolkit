/*
 *    Geotoolkit - An Open Source Java GIS Toolkit
 *    http://www.geotoolkit.org
 *
 *    (C) 2025, Geomatys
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
 * Relationship between DGGAL API and Apache SIS API :
 *
 * DGGAL_DGGRS_list                          DGGAL.listDggrs(), DGGALDggrs declares one constant per DGGRS
 * DGGAL_DGGRS_getZoneFromTextID             DiscreteGlobalGridReferenceSystem.Coder.decode(text)
 * DGGAL_DGGRS_getZoneLevel                  Zone.getLocationType().getRefinementLevel()
 * DGGAL_DGGRS_getRefinementRatio            DiscreteGlobalGridSystem.getRefinementRatio()
 * DGGAL_DGGRS_getMaxDGGRSZoneLevel          DiscreteGlobalGridHierarchy.getGrids().size()
 * DGGAL_DGGRS_getZoneWGS84Centroid          Zone.getPosition()
 * DGGAL_DGGRS_getZoneWGS84Vertices          Zone.getGeographicExtent()
 * DGGAL_DGGRS_getZoneCRSVertices            Zone.getGeographicExtent() + any transform
 * DGGAL_DGGRS_getZoneArea                   Zone.getArea()
 * DGGAL_DGGRS_getZoneTextID                 Zone.getIdentifier().toText()
 * DGGAL_DGGRS_getZoneParents                Zone.getParents()
 * DGGAL_DGGRS_getZoneChildren               Zone.getChildren()
 * DGGAL_DGGRS_getZoneNeighbors              Zone.getNeighbors()
 * DGGAL_DGGRS_getZoneCentroidParent         Zone.getFirstParent()
 * DGGAL_DGGRS_getZoneWGS84Extent            Zone.getEnvelope(), computed by SIS from the zone vertices instead
 * DGGAL_DGGRS_countZones                    DiscreteGlobalGrid.getZoneCount()
 * DGGAL_DGGRS_listZones                     DiscreteGlobalGrid.getZones(envelope)
 * DGGAL_DGGRS_getSubZones                   DiscreteGlobalGrid.getZones(parent), Zone.getChildrenAtRelativeDepth(depth)
 * DGGAL_DGGRS_countSubZones                 Zone.countChildrenAtRelativeDepth(depth)
 * DGGAL_DGGRS_getZoneFromWGS84Centroid      DiscreteGlobalGrid.getZone(position), Zone.getFirstParent(level)
 * DGGAL_DGGRS_getSubZoneAtIndex             DiscreteGlobalGrid.getZones(parent).skip(index)
 * DGGAL_DGGRS_getSubZoneCRSCentroids        DiscreteGlobalGrid.getZones(parent) + Zone.getPosition() + any transform
 * DGGAL_DGGRS_getSubZoneWGS84Centroids      DiscreteGlobalGrid.getZones(parent) + Zone.getPosition() + any transform
 * DGGAL_DGGRS_getZoneCRSCentroid            Zone.getPosition() + any transform
 * DGGAL_DGGRS_getZoneCRSExtent              Zone.getEnvelope() + any transform
 * DGGAL_DGGRS_compactZones                  DiscreteGlobalGridHierarchy.compact(zones)
 * DGGAL_DGGRS_areZonesNeighbors             Zone.isNeighbor(other)
 * DGGAL_DGGRS_areZonesSiblings              Zone.isSibling(other)
 * DGGAL_DGGRS_doZonesOverlap                Zone.overlaps(other)
 * DGGAL_DGGRS_isZoneAncestorOf              Zone.isAncestorOf(other, maxRelDepth)
 * DGGAL_DGGRS_isZoneDescendantOf            Zone.isDescendantOf(other, maxRelDepth)
 *
 *
 * The following methods have no equivalent in the API for the given reasons.
 *
 * Operation is handle by SIS in a different API or should not be in a DGGRS API.
 *
 * DGGAL_DGGRS_getZoneRefinedWGS84Vertices   -
 * DGGAL_DGGRS_getZoneRefinedCRSVertices     -
 * DGGAL_DGGRS_getLevelFromMetersPerSubZone  -
 * DGGAL_DGGRS_getLevelFromPixelsAndExtent   -
 * DGGAL_DGGRS_getLevelFromRefZoneArea       -
 * DGGAL_DGGRS_getLevelFromScaleDenominator  -
 * DGGAL_DGGRS_getMetersPerSubZoneFromLevel  -
 * DGGAL_DGGRS_getRefZoneArea                -
 * DGGAL_DGGRS_getScaleDenominatorFromLevel  -
 *
 * Redondant methods.
 *
 * DGGAL_DGGRS_isZoneImmediateChildOf        Zone.isDescendantOf(other, 1)
 * DGGAL_DGGRS_isZoneImmediateParentOf       Zone.isAncestorOf(other, 1)
 * DGGAL_DGGRS_getFirstSubZone               Zone.getChildren().limit(1)
 * DGGAL_DGGRS_getSubZoneIndex               Zone.getChildren().filter(Objects::equals)
 *
 * Behavior is very specific, we fail to see the benefit of those methods.
 *
 * DGGAL_DGGRS_doesZoneContain               -
 * DGGAL_DGGRS_isZoneContainedIn             -
 * DGGAL_DGGRS_zoneHasSubZone                -
 *
 * Methods are needed for C-like programing to allocate array sizes, which is irrevelant in java.
 *
 * DGGAL_DGGRS_countZoneEdges                -
 * DGGAL_DGGRS_getMaxChildren                -
 * DGGAL_DGGRS_getMaxNeighbors               -
 * DGGAL_DGGRS_getMaxParents                 -
 *
 * Methods tighly linked to how DGGAL represent DGGRS internaly, they do not belong in a general API.
 *
 * DGGAL_DGGRS_getZoneCentroidChild          -
 * DGGAL_DGGRS_isZoneCentroidChild           -
 * DGGAL_DGGRS_getIndexMaxDepth              -
 * DGGAL_DGGRS_get64KDepth                   -
 * DGGAL_DGGRS_getMaxDepth                   -
 *
 * Not bound: DGGAL_CRS returns a 32 bits CRSRegistry, which truncates the 64 bits CRS value.
 * DggalCRSRegistry.crs(code, h) computes the CRS value in Java instead.
 *
 * DGGAL_CRS                                 DggalCRSRegistry.crs(code, h)
 *
 */
package org.geotoolkit.dggal;
