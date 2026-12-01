package org.gbif.geocode.ws.service;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.api.model.common.paging.PagingResponse;
import org.gbif.geocode.api.model.KeyBiodiversityArea;
import org.gbif.geocode.api.service.KeyBiodiversityAreaService;
import org.gbif.geocode.ws.persistence.mapper.KeyBiodiversityAreaMapper;

import java.util.List;
import java.util.Set;

import com.google.common.base.Strings;
import org.springframework.stereotype.Service;

@Service
public class KeyBiodiversityAreaServiceImpl implements KeyBiodiversityAreaService {

  private final KeyBiodiversityAreaMapper mapper;

  public KeyBiodiversityAreaServiceImpl(KeyBiodiversityAreaMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public KeyBiodiversityArea get(Long id) {
    return mapper.get(id);
  }

  @Override
  public PagingResponse<KeyBiodiversityArea> search(String query, String isoCode, Set<String> kbaStatus,
                                                    Set<String> kbaClass, Set<String> ibaStatus, Pageable page) {
    String q = query == null ? null : Strings.emptyToNull(query.trim());
    String iso = isoCode == null ? null : Strings.emptyToNull(isoCode.trim());
    List<KeyBiodiversityArea> results = mapper.search(q, iso, kbaStatus, kbaClass, ibaStatus, page);
    long count = mapper.searchCount(q, iso, kbaStatus, kbaClass, ibaStatus);
    return new PagingResponse<>(page, count, results);
  }
}
