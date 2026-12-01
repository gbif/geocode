package org.gbif.geocode.api.model;

import java.util.List;

/**
 * Marine Region metadata (EEZ, IHO sea area or LME).
 */
public class MarineRegion {

  private Long mrgid;

  private String id;

  private MarineRegionLayer layer;

  private String name;

  /** EEZ only: region type (200NM, Overlapping claim, Joint regime, High Seas). */
  private String type;

  /** EEZ only: ISO 3166-1 alpha-3 codes of the territories (iso_ter1, iso_ter2, iso_ter3). */
  private List<String> isoTerritoryCodes;

  /** EEZ only: ISO 3166-1 alpha-3 codes of the sovereigns (iso_sov1, iso_sov2, iso_sov3). */
  private List<String> isoSovereignCodes;

  public Long getMrgid() {
    return mrgid;
  }

  public void setMrgid(Long mrgid) {
    this.mrgid = mrgid;
  }

  /** Marine Regions URI, e.g. http://marineregions.org/mrgid/5688, matching the id returned by the reverse geocoder. */
  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public MarineRegionLayer getLayer() {
    return layer;
  }

  public void setLayer(MarineRegionLayer layer) {
    this.layer = layer;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public List<String> getIsoTerritoryCodes() {
    return isoTerritoryCodes;
  }

  public void setIsoTerritoryCodes(List<String> isoTerritoryCodes) {
    this.isoTerritoryCodes = isoTerritoryCodes;
  }

  public List<String> getIsoSovereignCodes() {
    return isoSovereignCodes;
  }

  public void setIsoSovereignCodes(List<String> isoSovereignCodes) {
    this.isoSovereignCodes = isoSovereignCodes;
  }
}
