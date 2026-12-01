package org.gbif.geocode.api.service;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.api.model.common.paging.PagingResponse;
import org.gbif.geocode.api.model.MarineRegion;
import org.gbif.geocode.api.model.MarineRegionLayer;

import java.util.Set;

import jakarta.annotation.Nullable;

public interface MarineRegionService {

  /**
   * A single Marine Region by its MRGID.
   */
  MarineRegion get(Long mrgid);

  /**
   * Search Marine Regions.
   *
   * @param query   case- and accent-insensitive substring of the region name
   * @param layers  limit to these layers (all if null or empty)
   * @param isoCode limit to EEZ polygons with this ISO 3166-1 alpha-3 (or alpha-2) code as iso_ter1, iso_ter2 or iso_ter3
   */
  PagingResponse<MarineRegion> search(@Nullable String query,
                                      @Nullable Set<MarineRegionLayer> layers,
                                      @Nullable String isoCode,
                                      @Nullable Pageable page);
}
