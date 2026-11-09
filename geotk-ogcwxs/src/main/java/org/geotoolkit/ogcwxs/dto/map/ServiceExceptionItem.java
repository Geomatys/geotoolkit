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
 * A {@code <ServiceException>} of a report.
 *
 * <blockquote><q>
 * Individual error messages appear as &lt;ServiceException&gt; elements within the
 * &lt;ServiceExceptionReport&gt; element.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=70">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #code(String)
 * @see #locator(String)
 * @see #message(String)
 */
public final class ServiceExceptionItem {

    private String code;
    private String locator;
    private String message;

    public ServiceExceptionItem() {
    }

    /**
     * Gets {@link #code(String) code}.
     *
     * @return the value of {@code code}
     * @see #code(String)
     */
    public String getCode() {
        return code;
    }

    /**
     * Sets {@link #code(String) code}.
     *
     * @param code the value to set
     * @see #code(String)
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * The exception code.
     *
     * <blockquote><q>
     * This International Standard defines several exception codes in Table E.1.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=71">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param code the value to set
     * @return this instance
     * @see #getCode()
     * @see #setCode(String)
     */
    public ServiceExceptionItem code(String code) {
        setCode(code);
        return this;
    }

    /**
     * Gets {@link #locator(String) locator}.
     *
     * @return the value of {@code locator}
     * @see #locator(String)
     */
    public String getLocator() {
        return locator;
    }

    /**
     * Sets {@link #locator(String) locator}.
     *
     * @param locator the value to set
     * @see #locator(String)
     */
    public void setLocator(String locator) {
        this.locator = locator;
    }

    /**
     * Which part of the request caused the exception.
     *
     * <blockquote><q>
     * The "locator" attribute defined below is an optional string that a server may use to indicate what
     * part(s) of a service request caused the exception to be generated.
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=70">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param locator the value to set
     * @return this instance
     * @see #getLocator()
     * @see #setLocator(String)
     */
    public ServiceExceptionItem locator(String locator) {
        setLocator(locator);
        return this;
    }

    /**
     * Gets {@link #message(String) message}.
     *
     * @return the value of {@code message}
     * @see #message(String)
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets {@link #message(String) message}.
     *
     * @param message the value to set
     * @see #message(String)
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * The message text.
     *
     * <blockquote><q>
     * The messages can be formatted either as chunks of plain text or, if included in a character data
     * (CDATA) section, as XML-like text containing angle brackets
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=70">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param message the value to set
     * @return this instance
     * @see #getMessage()
     * @see #setMessage(String)
     */
    public ServiceExceptionItem message(String message) {
        setMessage(message);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final ServiceExceptionItem other = (ServiceExceptionItem) obj;
        return Objects.equals(code, other.code)
                && Objects.equals(locator, other.locator)
                && Objects.equals(message, other.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, locator, message);
    }

    @Override
    public String toString() {
        return "ServiceExceptionItem[code=" + code + ", locator=" + locator + ", message=" + message + "]";
    }
}
