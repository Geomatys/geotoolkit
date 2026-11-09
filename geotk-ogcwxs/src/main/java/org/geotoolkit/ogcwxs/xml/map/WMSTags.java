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
package org.geotoolkit.ogcwxs.xml.map;

/**
 * Element and attribute names of the WMS capabilities documents, with their namespaces.
 *
 * @author Quentin Bialota (Geomatys)
 */
final class WMSTags {
    private WMSTags() {}

    /** Namespace of the WMS 1.3.0 elements. WMS 1.1.1 elements have no namespace. */
    static final String WMS = "http://www.opengis.net/wms";
    static final String XLINK = "http://www.w3.org/1999/xlink";
    static final String SLD = "http://www.opengis.net/sld";
    /** Namespace of the WMS 1.3.0 service exception reports. WMS 1.1.1 reports have no namespace. */
    static final String OGC = "http://www.opengis.net/ogc";

    // Roots
    static final String WMS_CAPABILITIES = "WMS_Capabilities";
    static final String WMT_MS_CAPABILITIES = "WMT_MS_Capabilities";
    static final String SERVICE_EXCEPTION_REPORT = "ServiceExceptionReport";
    static final String SERVICE_EXCEPTION = "ServiceException";
    static final String CODE = "code";
    static final String LOCATOR = "locator";

    // Elements
    static final String SERVICE = "Service";
    static final String CAPABILITY = "Capability";
    static final String REQUEST = "Request";
    static final String EXCEPTION = "Exception";
    static final String LAYER = "Layer";
    static final String NAME = "Name";
    static final String TITLE = "Title";
    static final String ABSTRACT = "Abstract";
    static final String KEYWORD_LIST = "KeywordList";
    static final String KEYWORD = "Keyword";
    static final String ONLINE_RESOURCE = "OnlineResource";
    static final String CONTACT_INFORMATION = "ContactInformation";
    static final String CONTACT_PERSON_PRIMARY = "ContactPersonPrimary";
    static final String CONTACT_PERSON = "ContactPerson";
    static final String CONTACT_ORGANIZATION = "ContactOrganization";
    static final String CONTACT_POSITION = "ContactPosition";
    static final String CONTACT_ADDRESS = "ContactAddress";
    static final String ADDRESS_TYPE = "AddressType";
    static final String ADDRESS = "Address";
    static final String CITY = "City";
    static final String STATE_OR_PROVINCE = "StateOrProvince";
    static final String POST_CODE = "PostCode";
    static final String COUNTRY = "Country";
    static final String CONTACT_VOICE_TELEPHONE = "ContactVoiceTelephone";
    static final String CONTACT_FACSIMILE_TELEPHONE = "ContactFacsimileTelephone";
    static final String CONTACT_ELECTRONIC_MAIL_ADDRESS = "ContactElectronicMailAddress";
    static final String FEES = "Fees";
    static final String ACCESS_CONSTRAINTS = "AccessConstraints";
    static final String LAYER_LIMIT = "LayerLimit";
    static final String MAX_WIDTH = "MaxWidth";
    static final String MAX_HEIGHT = "MaxHeight";
    static final String FORMAT = "Format";
    static final String DCP_TYPE = "DCPType";
    static final String HTTP = "HTTP";
    static final String GET = "Get";
    static final String POST = "Post";
    static final String CRS = "CRS";
    static final String EX_GEOGRAPHIC_BOUNDING_BOX = "EX_GeographicBoundingBox";
    static final String WEST_BOUND_LONGITUDE = "westBoundLongitude";
    static final String EAST_BOUND_LONGITUDE = "eastBoundLongitude";
    static final String SOUTH_BOUND_LATITUDE = "southBoundLatitude";
    static final String NORTH_BOUND_LATITUDE = "northBoundLatitude";
    static final String BOUNDING_BOX = "BoundingBox";
    static final String DIMENSION = "Dimension";
    static final String ATTRIBUTION = "Attribution";
    static final String LOGO_URL = "LogoURL";
    static final String AUTHORITY_URL = "AuthorityURL";
    static final String IDENTIFIER = "Identifier";
    static final String METADATA_URL = "MetadataURL";
    static final String DATA_URL = "DataURL";
    static final String FEATURE_LIST_URL = "FeatureListURL";
    static final String STYLE = "Style";
    static final String LEGEND_URL = "LegendURL";
    static final String STYLE_SHEET_URL = "StyleSheetURL";
    static final String STYLE_URL = "StyleURL";
    static final String MIN_SCALE_DENOMINATOR = "MinScaleDenominator";
    static final String MAX_SCALE_DENOMINATOR = "MaxScaleDenominator";

    // WMS 1.1.1 only
    static final String SRS = "SRS";
    static final String LAT_LON_BOUNDING_BOX = "LatLonBoundingBox";
    static final String EXTENT = "Extent";
    static final String SCALE_HINT = "ScaleHint";
    static final String USER_DEFINED_SYMBOLIZATION = "UserDefinedSymbolization";
    static final String VENDOR_SPECIFIC_CAPABILITIES = "VendorSpecificCapabilities";
    static final String MIN = "min";
    static final String MAX = "max";

    // Attributes
    static final String VERSION = "version";
    static final String UPDATE_SEQUENCE = "updateSequence";
    static final String HREF = "href";
    static final String QUERYABLE = "queryable";
    static final String CASCADED = "cascaded";
    static final String OPAQUE = "opaque";
    static final String NO_SUBSETS = "noSubsets";
    static final String FIXED_WIDTH = "fixedWidth";
    static final String FIXED_HEIGHT = "fixedHeight";
    static final String ATTR_CRS = "CRS";
    static final String MINX = "minx";
    static final String MINY = "miny";
    static final String MAXX = "maxx";
    static final String MAXY = "maxy";
    static final String RESX = "resx";
    static final String RESY = "resy";
    static final String ATTR_NAME = "name";
    static final String UNITS = "units";
    static final String UNIT_SYMBOL = "unitSymbol";
    static final String DEFAULT = "default";
    static final String MULTIPLE_VALUES = "multipleValues";
    static final String NEAREST_VALUE = "nearestValue";
    static final String CURRENT = "current";
    static final String VOCABULARY = "vocabulary";
    static final String AUTHORITY = "authority";
    static final String TYPE = "type";
    static final String WIDTH = "width";
    static final String HEIGHT = "height";
}
