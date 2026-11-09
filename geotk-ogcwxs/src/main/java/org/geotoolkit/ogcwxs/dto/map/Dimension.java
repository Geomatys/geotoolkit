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
package org.geotoolkit.ogcwxs.dto.map;

import java.util.Objects;

/**
 * A sample {@code <Dimension>}, with its extent.
 *
 * <blockquote><q>
 * The optional &lt;Dimension&gt; element is used in service metadata to declare that one or more
 * dimensional parameters are relevant to a layer or group of layers.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=51">; OGC WMS 1.3.0</a></small></i></blockquote>
 * <pre>
 * &lt;Dimension name="dimension_name" units=unit_name unitSymbol="symbol"
 * default="default_value" multipleValues="0|1" nearestValue="0|1"
 * current="0|1"&gt;extent&lt;/Dimension&gt;
 * </pre>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #name(String)
 * @see #units(String)
 * @see #unitSymbol(String)
 * @see #value(String)
 * @see #defaultValue(String)
 * @see #multipleValues(Boolean)
 * @see #nearestValue(Boolean)
 * @see #current(Boolean)
 */
public final class Dimension {

    private String name;
    private String units;
    private String unitSymbol;
    private String value;
    private String defaultValue;
    private Boolean multipleValues;
    private Boolean nearestValue;
    private Boolean current;

    public Dimension() {
    }

    /**
     * Gets {@link #name(String) name}.
     *
     * @return the value of {@code name}
     * @see #name(String)
     */
    public String getName() {
        return name;
    }

    /**
     * Sets {@link #name(String) name}.
     *
     * @param name the value to set
     * @see #name(String)
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Name of the dimensional axis.
     *
     * <blockquote><q>
     * Attribute stating name of dimensional axis.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=52">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param name the value to set
     * @return this instance
     * @see #getName()
     * @see #setName(String)
     */
    public Dimension name(String name) {
        setName(name);
        return this;
    }

    /**
     * Gets {@link #units(String) units}.
     *
     * @return the value of {@code units}
     * @see #units(String)
     */
    public String getUnits() {
        return units;
    }

    /**
     * Sets {@link #units(String) units}.
     *
     * @param units the value to set
     * @see #units(String)
     */
    public void setUnits(String units) {
        this.units = units;
    }

    /**
     * Units of the dimensional axis.
     *
     * <blockquote><q>
     * Attribute indicating units of dimensional axis.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=52">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param units the value to set
     * @return this instance
     * @see #getUnits()
     * @see #setUnits(String)
     */
    public Dimension units(String units) {
        setUnits(units);
        return this;
    }

    /**
     * Gets {@link #unitSymbol(String) unitSymbol}.
     *
     * @return the value of {@code unitSymbol}
     * @see #unitSymbol(String)
     */
    public String getUnitSymbol() {
        return unitSymbol;
    }

    /**
     * Sets {@link #unitSymbol(String) unitSymbol}.
     *
     * @param unitSymbol the value to set
     * @see #unitSymbol(String)
     */
    public void setUnitSymbol(String unitSymbol) {
        this.unitSymbol = unitSymbol;
    }

    /**
     * Symbol of the units.
     *
     * <blockquote><q>
     * Attribute specifying symbol.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=52">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param unitSymbol the value to set
     * @return this instance
     * @see #getUnitSymbol()
     * @see #setUnitSymbol(String)
     */
    public Dimension unitSymbol(String unitSymbol) {
        setUnitSymbol(unitSymbol);
        return this;
    }

    /**
     * Gets {@link #value(String) value}.
     *
     * @return the value of {@code value}
     * @see #value(String)
     */
    public String getValue() {
        return value;
    }

    /**
     * Sets {@link #value(String) value}.
     *
     * @param value the value to set
     * @see #value(String)
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * The extent text, listing the available values.
     *
     * <blockquote><q>
     * Text content indicating available value(s) for dimension.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=52">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param value the value to set
     * @return this instance
     * @see #getValue()
     * @see #setValue(String)
     */
    public Dimension value(String value) {
        setValue(value);
        return this;
    }

    /**
     * Gets {@link #defaultValue(String) defaultValue}.
     *
     * @return the value of {@code defaultValue}
     * @see #defaultValue(String)
     */
    public String getDefaultValue() {
        return defaultValue;
    }

    /**
     * Sets {@link #defaultValue(String) defaultValue}.
     *
     * @param defaultValue the value to set
     * @see #defaultValue(String)
     */
    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    /**
     * The {@code default} attribute.
     *
     * <blockquote><q>
     * Attribute indicating default value that will be used if GetMap request does not specify a value.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=52">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param defaultValue the value to set
     * @return this instance
     * @see #getDefaultValue()
     * @see #setDefaultValue(String)
     */
    public Dimension defaultValue(String defaultValue) {
        setDefaultValue(defaultValue);
        return this;
    }

    /**
     * Gets {@link #multipleValues(Boolean) multipleValues}.
     *
     * @return the value of {@code multipleValues}
     * @see #multipleValues(Boolean)
     */
    public Boolean getMultipleValues() {
        return multipleValues;
    }

    /**
     * Sets {@link #multipleValues(Boolean) multipleValues}.
     *
     * @param multipleValues the value to set
     * @see #multipleValues(Boolean)
     */
    public void setMultipleValues(Boolean multipleValues) {
        this.multipleValues = multipleValues;
    }

    /**
     * Whether multiple values may be requested.
     *
     * <blockquote><q>
     * Boolean attribute indicating whether multiple values of the dimension may be requested.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=52">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Default is 0.</li>
     * </ul>
     *
     * @param multipleValues the value to set
     * @return this instance
     * @see #getMultipleValues()
     * @see #setMultipleValues(Boolean)
     */
    public Dimension multipleValues(Boolean multipleValues) {
        setMultipleValues(multipleValues);
        return this;
    }

    /**
     * Gets {@link #nearestValue(Boolean) nearestValue}.
     *
     * @return the value of {@code nearestValue}
     * @see #nearestValue(Boolean)
     */
    public Boolean getNearestValue() {
        return nearestValue;
    }

    /**
     * Sets {@link #nearestValue(Boolean) nearestValue}.
     *
     * @param nearestValue the value to set
     * @see #nearestValue(Boolean)
     */
    public void setNearestValue(Boolean nearestValue) {
        this.nearestValue = nearestValue;
    }

    /**
     * Whether the nearest value is returned for an approximate request.
     *
     * <blockquote><q>
     * Boolean attribute indicating whether nearest value of the dimension will be returned in response to
     * a request for a nearby value.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=52">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Default is 0.</li>
     * </ul>
     *
     * @param nearestValue the value to set
     * @return this instance
     * @see #getNearestValue()
     * @see #setNearestValue(Boolean)
     */
    public Dimension nearestValue(Boolean nearestValue) {
        setNearestValue(nearestValue);
        return this;
    }

    /**
     * Gets {@link #current(Boolean) current}.
     *
     * @return the value of {@code current}
     * @see #current(Boolean)
     */
    public Boolean getCurrent() {
        return current;
    }

    /**
     * Sets {@link #current(Boolean) current}.
     *
     * @param current the value to set
     * @see #current(Boolean)
     */
    public void setCurrent(Boolean current) {
        this.current = current;
    }

    /**
     * Whether the {@code TIME} parameter may use the keyword {@code current}.
     *
     * <blockquote><q>
     * Boolean attribute valid only for temporal extents (i.e. if attribute name="time").
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=52">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Default is 0.</li>
     * </ul>
     *
     * @param current the value to set
     * @return this instance
     * @see #getCurrent()
     * @see #setCurrent(Boolean)
     */
    public Dimension current(Boolean current) {
        setCurrent(current);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Dimension other = (Dimension) obj;
        return Objects.equals(name, other.name)
                && Objects.equals(units, other.units)
                && Objects.equals(unitSymbol, other.unitSymbol)
                && Objects.equals(value, other.value)
                && Objects.equals(defaultValue, other.defaultValue)
                && Objects.equals(multipleValues, other.multipleValues)
                && Objects.equals(nearestValue, other.nearestValue)
                && Objects.equals(current, other.current);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, units, unitSymbol, value, defaultValue, multipleValues, nearestValue, current);
    }

    @Override
    public String toString() {
        return "Dimension[name=" + name + ", units=" + units + ", unitSymbol=" + unitSymbol + ", value=" + value + ", defaultValue=" + defaultValue + ", multipleValues=" + multipleValues + ", nearestValue=" + nearestValue + ", current=" + current + "]";
    }
}
