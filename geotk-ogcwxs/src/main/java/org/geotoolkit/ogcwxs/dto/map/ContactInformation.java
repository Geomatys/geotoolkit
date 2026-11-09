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
 * The {@code <ContactInformation>} of the service, flattened.
 *
 * <blockquote><q>
 * Information about a contact person for the service.
 * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=61">; OGC WMS 1.3.0</a></small></i></blockquote>
 *
 * @author Quentin Bialota (Geomatys)
 * @see #contactPerson(String)
 * @see #contactOrganization(String)
 * @see #contactPosition(String)
 * @see #addressType(String)
 * @see #address(String)
 * @see #city(String)
 * @see #stateOrProvince(String)
 * @see #postCode(String)
 * @see #country(String)
 * @see #voiceTelephone(String)
 * @see #facsimileTelephone(String)
 * @see #electronicMailAddress(String)
 */
public final class ContactInformation {

    private String contactPerson;
    private String contactOrganization;
    private String contactPosition;
    private String addressType;
    private String address;
    private String city;
    private String stateOrProvince;
    private String postCode;
    private String country;
    private String voiceTelephone;
    private String facsimileTelephone;
    private String electronicMailAddress;

    public ContactInformation() {
    }

    /**
     * Gets {@link #contactPerson(String) contactPerson}.
     *
     * @return the value of {@code contactPerson}
     * @see #contactPerson(String)
     */
    public String getContactPerson() {
        return contactPerson;
    }

    /**
     * Sets {@link #contactPerson(String) contactPerson}.
     *
     * @param contactPerson the value to set
     * @see #contactPerson(String)
     */
    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    /**
     * Name of the contact person.
     *
     * <blockquote><q>
     * &lt;element name="ContactPerson" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=61">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param contactPerson the value to set
     * @return this instance
     * @see #getContactPerson()
     * @see #setContactPerson(String)
     */
    public ContactInformation contactPerson(String contactPerson) {
        setContactPerson(contactPerson);
        return this;
    }

    /**
     * Gets {@link #contactOrganization(String) contactOrganization}.
     *
     * @return the value of {@code contactOrganization}
     * @see #contactOrganization(String)
     */
    public String getContactOrganization() {
        return contactOrganization;
    }

    /**
     * Sets {@link #contactOrganization(String) contactOrganization}.
     *
     * @param contactOrganization the value to set
     * @see #contactOrganization(String)
     */
    public void setContactOrganization(String contactOrganization) {
        this.contactOrganization = contactOrganization;
    }

    /**
     * Organisation of the contact person.
     *
     * <blockquote><q>
     * &lt;element name="ContactOrganization" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=61">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param contactOrganization the value to set
     * @return this instance
     * @see #getContactOrganization()
     * @see #setContactOrganization(String)
     */
    public ContactInformation contactOrganization(String contactOrganization) {
        setContactOrganization(contactOrganization);
        return this;
    }

    /**
     * Gets {@link #contactPosition(String) contactPosition}.
     *
     * @return the value of {@code contactPosition}
     * @see #contactPosition(String)
     */
    public String getContactPosition() {
        return contactPosition;
    }

    /**
     * Sets {@link #contactPosition(String) contactPosition}.
     *
     * @param contactPosition the value to set
     * @see #contactPosition(String)
     */
    public void setContactPosition(String contactPosition) {
        this.contactPosition = contactPosition;
    }

    /**
     * Position of the contact person.
     *
     * <blockquote><q>
     * &lt;element name="ContactPosition" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=61">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param contactPosition the value to set
     * @return this instance
     * @see #getContactPosition()
     * @see #setContactPosition(String)
     */
    public ContactInformation contactPosition(String contactPosition) {
        setContactPosition(contactPosition);
        return this;
    }

    /**
     * Gets {@link #addressType(String) addressType}.
     *
     * @return the value of {@code addressType}
     * @see #addressType(String)
     */
    public String getAddressType() {
        return addressType;
    }

    /**
     * Sets {@link #addressType(String) addressType}.
     *
     * @param addressType the value to set
     * @see #addressType(String)
     */
    public void setAddressType(String addressType) {
        this.addressType = addressType;
    }

    /**
     * Type of the address.
     *
     * <blockquote><q>
     * &lt;element name="AddressType" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=61">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param addressType the value to set
     * @return this instance
     * @see #getAddressType()
     * @see #setAddressType(String)
     */
    public ContactInformation addressType(String addressType) {
        setAddressType(addressType);
        return this;
    }

    /**
     * Gets {@link #address(String) address}.
     *
     * @return the value of {@code address}
     * @see #address(String)
     */
    public String getAddress() {
        return address;
    }

    /**
     * Sets {@link #address(String) address}.
     *
     * @param address the value to set
     * @see #address(String)
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Street address.
     *
     * <blockquote><q>
     * &lt;element name="Address" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=61">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param address the value to set
     * @return this instance
     * @see #getAddress()
     * @see #setAddress(String)
     */
    public ContactInformation address(String address) {
        setAddress(address);
        return this;
    }

    /**
     * Gets {@link #city(String) city}.
     *
     * @return the value of {@code city}
     * @see #city(String)
     */
    public String getCity() {
        return city;
    }

    /**
     * Sets {@link #city(String) city}.
     *
     * @param city the value to set
     * @see #city(String)
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * City.
     *
     * <blockquote><q>
     * &lt;element name="City" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=62">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param city the value to set
     * @return this instance
     * @see #getCity()
     * @see #setCity(String)
     */
    public ContactInformation city(String city) {
        setCity(city);
        return this;
    }

    /**
     * Gets {@link #stateOrProvince(String) stateOrProvince}.
     *
     * @return the value of {@code stateOrProvince}
     * @see #stateOrProvince(String)
     */
    public String getStateOrProvince() {
        return stateOrProvince;
    }

    /**
     * Sets {@link #stateOrProvince(String) stateOrProvince}.
     *
     * @param stateOrProvince the value to set
     * @see #stateOrProvince(String)
     */
    public void setStateOrProvince(String stateOrProvince) {
        this.stateOrProvince = stateOrProvince;
    }

    /**
     * State or province.
     *
     * <blockquote><q>
     * &lt;element name="StateOrProvince" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=62">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param stateOrProvince the value to set
     * @return this instance
     * @see #getStateOrProvince()
     * @see #setStateOrProvince(String)
     */
    public ContactInformation stateOrProvince(String stateOrProvince) {
        setStateOrProvince(stateOrProvince);
        return this;
    }

    /**
     * Gets {@link #postCode(String) postCode}.
     *
     * @return the value of {@code postCode}
     * @see #postCode(String)
     */
    public String getPostCode() {
        return postCode;
    }

    /**
     * Sets {@link #postCode(String) postCode}.
     *
     * @param postCode the value to set
     * @see #postCode(String)
     */
    public void setPostCode(String postCode) {
        this.postCode = postCode;
    }

    /**
     * Postal code.
     *
     * <blockquote><q>
     * &lt;element name="PostCode" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=62">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param postCode the value to set
     * @return this instance
     * @see #getPostCode()
     * @see #setPostCode(String)
     */
    public ContactInformation postCode(String postCode) {
        setPostCode(postCode);
        return this;
    }

    /**
     * Gets {@link #country(String) country}.
     *
     * @return the value of {@code country}
     * @see #country(String)
     */
    public String getCountry() {
        return country;
    }

    /**
     * Sets {@link #country(String) country}.
     *
     * @param country the value to set
     * @see #country(String)
     */
    public void setCountry(String country) {
        this.country = country;
    }

    /**
     * Country.
     *
     * <blockquote><q>
     * &lt;element name="Country" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=62">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param country the value to set
     * @return this instance
     * @see #getCountry()
     * @see #setCountry(String)
     */
    public ContactInformation country(String country) {
        setCountry(country);
        return this;
    }

    /**
     * Gets {@link #voiceTelephone(String) voiceTelephone}.
     *
     * @return the value of {@code voiceTelephone}
     * @see #voiceTelephone(String)
     */
    public String getVoiceTelephone() {
        return voiceTelephone;
    }

    /**
     * Sets {@link #voiceTelephone(String) voiceTelephone}.
     *
     * @param voiceTelephone the value to set
     * @see #voiceTelephone(String)
     */
    public void setVoiceTelephone(String voiceTelephone) {
        this.voiceTelephone = voiceTelephone;
    }

    /**
     * Voice telephone number.
     *
     * <blockquote><q>
     * &lt;element name="ContactVoiceTelephone" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=62">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param voiceTelephone the value to set
     * @return this instance
     * @see #getVoiceTelephone()
     * @see #setVoiceTelephone(String)
     */
    public ContactInformation voiceTelephone(String voiceTelephone) {
        setVoiceTelephone(voiceTelephone);
        return this;
    }

    /**
     * Gets {@link #facsimileTelephone(String) facsimileTelephone}.
     *
     * @return the value of {@code facsimileTelephone}
     * @see #facsimileTelephone(String)
     */
    public String getFacsimileTelephone() {
        return facsimileTelephone;
    }

    /**
     * Sets {@link #facsimileTelephone(String) facsimileTelephone}.
     *
     * @param facsimileTelephone the value to set
     * @see #facsimileTelephone(String)
     */
    public void setFacsimileTelephone(String facsimileTelephone) {
        this.facsimileTelephone = facsimileTelephone;
    }

    /**
     * Facsimile telephone number.
     *
     * <blockquote><q>
     * &lt;element name="ContactFacsimileTelephone" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=62">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param facsimileTelephone the value to set
     * @return this instance
     * @see #getFacsimileTelephone()
     * @see #setFacsimileTelephone(String)
     */
    public ContactInformation facsimileTelephone(String facsimileTelephone) {
        setFacsimileTelephone(facsimileTelephone);
        return this;
    }

    /**
     * Gets {@link #electronicMailAddress(String) electronicMailAddress}.
     *
     * @return the value of {@code electronicMailAddress}
     * @see #electronicMailAddress(String)
     */
    public String getElectronicMailAddress() {
        return electronicMailAddress;
    }

    /**
     * Sets {@link #electronicMailAddress(String) electronicMailAddress}.
     *
     * @param electronicMailAddress the value to set
     * @see #electronicMailAddress(String)
     */
    public void setElectronicMailAddress(String electronicMailAddress) {
        this.electronicMailAddress = electronicMailAddress;
    }

    /**
     * E-mail address.
     *
     * <blockquote><q>
     * &lt;element name="ContactElectronicMailAddress" type="string"/&gt;
     * </q><i><small><a href="https://portal.ogc.org/files/?artifact_id=14416#page=62">; OGC WMS 1.3.0</a></small></i></blockquote>
     *
     * @param electronicMailAddress the value to set
     * @return this instance
     * @see #getElectronicMailAddress()
     * @see #setElectronicMailAddress(String)
     */
    public ContactInformation electronicMailAddress(String electronicMailAddress) {
        setElectronicMailAddress(electronicMailAddress);
        return this;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        final ContactInformation other = (ContactInformation) obj;
        return Objects.equals(contactPerson, other.contactPerson)
                && Objects.equals(contactOrganization, other.contactOrganization)
                && Objects.equals(contactPosition, other.contactPosition)
                && Objects.equals(addressType, other.addressType)
                && Objects.equals(address, other.address)
                && Objects.equals(city, other.city)
                && Objects.equals(stateOrProvince, other.stateOrProvince)
                && Objects.equals(postCode, other.postCode)
                && Objects.equals(country, other.country)
                && Objects.equals(voiceTelephone, other.voiceTelephone)
                && Objects.equals(facsimileTelephone, other.facsimileTelephone)
                && Objects.equals(electronicMailAddress, other.electronicMailAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(contactPerson, contactOrganization, contactPosition, addressType, address, city, stateOrProvince, postCode, country, voiceTelephone, facsimileTelephone, electronicMailAddress);
    }

    @Override
    public String toString() {
        return "ContactInformation[contactPerson=" + contactPerson + ", contactOrganization=" + contactOrganization + ", contactPosition=" + contactPosition + ", addressType=" + addressType + ", address=" + address + ", city=" + city + ", stateOrProvince=" + stateOrProvince + ", postCode=" + postCode + ", country=" + country + ", voiceTelephone=" + voiceTelephone + ", facsimileTelephone=" + facsimileTelephone + ", electronicMailAddress=" + electronicMailAddress + "]";
    }
}
