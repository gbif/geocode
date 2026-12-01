package org.gbif.geocode.api.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Key Biodiversity Area (KBA) metadata.
 */
public class KeyBiodiversityArea {

  private Long id;

  /** International name, followed by the national name in brackets if that differs. */
  private String name;

  private String internationalName;

  private String nationalName;

  private String region;

  private String country;

  /** ISO 3166-1 alpha-3 codes of the countries the site is in (usually one). */
  private List<String> isoCountryCodes;

  private String kbaStatus;

  private String kbaClass;

  private String ibaStatus;

  private String legacyKba;

  private String azeStatus;

  private BigDecimal siteAreaKm2;

  private String lastUpdate;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getInternationalName() {
    return internationalName;
  }

  public void setInternationalName(String internationalName) {
    this.internationalName = internationalName;
  }

  public String getNationalName() {
    return nationalName;
  }

  public void setNationalName(String nationalName) {
    this.nationalName = nationalName;
  }

  public String getRegion() {
    return region;
  }

  public void setRegion(String region) {
    this.region = region;
  }

  public String getCountry() {
    return country;
  }

  public void setCountry(String country) {
    this.country = country;
  }

  public List<String> getIsoCountryCodes() {
    return isoCountryCodes;
  }

  public void setIsoCountryCodes(List<String> isoCountryCodes) {
    this.isoCountryCodes = isoCountryCodes;
  }

  public String getKbaStatus() {
    return kbaStatus;
  }

  public void setKbaStatus(String kbaStatus) {
    this.kbaStatus = kbaStatus;
  }

  public String getKbaClass() {
    return kbaClass;
  }

  public void setKbaClass(String kbaClass) {
    this.kbaClass = kbaClass;
  }

  public String getIbaStatus() {
    return ibaStatus;
  }

  public void setIbaStatus(String ibaStatus) {
    this.ibaStatus = ibaStatus;
  }

  public String getLegacyKba() {
    return legacyKba;
  }

  public void setLegacyKba(String legacyKba) {
    this.legacyKba = legacyKba;
  }

  public String getAzeStatus() {
    return azeStatus;
  }

  public void setAzeStatus(String azeStatus) {
    this.azeStatus = azeStatus;
  }

  public BigDecimal getSiteAreaKm2() {
    return siteAreaKm2;
  }

  public void setSiteAreaKm2(BigDecimal siteAreaKm2) {
    this.siteAreaKm2 = siteAreaKm2;
  }

  public String getLastUpdate() {
    return lastUpdate;
  }

  public void setLastUpdate(String lastUpdate) {
    this.lastUpdate = lastUpdate;
  }
}
