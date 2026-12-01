package org.gbif.geocode.ws.service;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.api.model.common.paging.PagingResponse;
import org.gbif.geocode.api.model.MarineRegion;
import org.gbif.geocode.api.model.MarineRegionLayer;
import org.gbif.geocode.api.service.MarineRegionService;
import org.gbif.geocode.ws.persistence.mapper.MarineRegionMapper;

import java.util.List;
import java.util.Set;

import com.google.common.base.Strings;
import org.springframework.stereotype.Service;

@Service
public class MarineRegionServiceImpl implements MarineRegionService {

  private final MarineRegionMapper mapper;

  public MarineRegionServiceImpl(MarineRegionMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public MarineRegion get(Long mrgid) {
    return mapper.get(mrgid);
  }

  @Override
  public PagingResponse<MarineRegion> search(String query, Set<MarineRegionLayer> layers, String isoCode, Pageable page) {
    String q = query == null ? null : Strings.emptyToNull(query.trim());
    String iso = isoCode == null ? null : Strings.emptyToNull(isoCode.trim());
    List<MarineRegion> results = mapper.search(q, layers, iso, page);
    long count = mapper.searchCount(q, layers, iso);
    return new PagingResponse<>(page, count, results);
  }
}
