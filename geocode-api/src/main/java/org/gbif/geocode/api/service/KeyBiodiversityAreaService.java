package org.gbif.geocode.api.service;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.api.model.common.paging.PagingResponse;
import org.gbif.geocode.api.model.KeyBiodiversityArea;

import java.util.Set;

import jakarta.annotation.Nullable;

public interface KeyBiodiversityAreaService {

  /**
   * A single KBA by its site record id (SitRecID).
   */
  KeyBiodiversityArea get(Long id);

  /**
   * Search KBAs.
   *
   * @param query     case- and accent-insensitive substring of the international or national name
   * @param isoCode   ISO 3166-1 alpha-3 or alpha-2 country code
   * @param kbaStatus limit to these KBA statuses (case-insensitive)
   * @param kbaClass  limit to these KBA classes (case-insensitive)
   * @param ibaStatus limit to these IBA statuses (case-insensitive)
   */
  PagingResponse<KeyBiodiversityArea> search(@Nullable String query,
                                             @Nullable String isoCode,
                                             @Nullable Set<String> kbaStatus,
                                             @Nullable Set<String> kbaClass,
                                             @Nullable Set<String> ibaStatus,
                                             @Nullable Pageable page);
}
