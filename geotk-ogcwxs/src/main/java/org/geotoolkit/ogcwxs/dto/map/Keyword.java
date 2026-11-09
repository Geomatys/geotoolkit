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
 * A {@code <Keyword>} of a {@code <KeywordList>}.
 *
 * <blockquote><q>
 * Each keyword may be accompanied by a “vocabulary” attribute to indicate the defining authority for
 * that keyword.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #value(String)
 * @see #vocabulary(String)
 */
public final class Keyword {

    private String value;
    private String vocabulary;

    public Keyword() {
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
     * The keyword text.
     *
     * <blockquote><q>
     * A list of keywords or keyword phrases describing the server as a whole should be included to help
     * catalogue searching.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param value the value to set
     * @return this instance
     * @see #getValue()
     * @see #setValue(String)
     */
    public Keyword value(String value) {
        setValue(value);
        return this;
    }

    /**
     * Gets {@link #vocabulary(String) vocabulary}.
     *
     * @return the value of {@code vocabulary}
     * @see #vocabulary(String)
     */
    public String getVocabulary() {
        return vocabulary;
    }

    /**
     * Sets {@link #vocabulary(String) vocabulary}.
     *
     * @param vocabulary the value to set
     * @see #vocabulary(String)
     */
    public void setVocabulary(String vocabulary) {
        this.vocabulary = vocabulary;
    }

    /**
     * The authority defining the keyword.
     *
     * <blockquote><q>
     * One “vocabulary” attribute value is defined by this International Standard: the value “ISO
     * 19115:2003” refers to the metadata topic category codes defined in ISO 19115:2003, B.5.27
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=23">; OGC WMS 1.3.0</a></small></i></blockquote>
     * <br>
     * <ul>
     * <li>Optional, no particular vocabulary is mandated.</li>
     * </ul>
     *
     * @param vocabulary the value to set
     * @return this instance
     * @see #getVocabulary()
     * @see #setVocabulary(String)
     */
    public Keyword vocabulary(String vocabulary) {
        setVocabulary(vocabulary);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final Keyword other = (Keyword) obj;
        return Objects.equals(value, other.value)
                && Objects.equals(vocabulary, other.vocabulary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, vocabulary);
    }

    @Override
    public String toString() {
        return "Keyword[value=" + value + ", vocabulary=" + vocabulary + "]";
    }
}
