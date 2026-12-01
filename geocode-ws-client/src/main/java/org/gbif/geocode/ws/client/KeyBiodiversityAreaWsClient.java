package org.gbif.geocode.ws.client;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.api.model.common.paging.PagingResponse;
import org.gbif.geocode.api.model.KeyBiodiversityArea;
import org.gbif.geocode.api.service.KeyBiodiversityAreaService;

import java.util.Set;

import jakarta.annotation.Nullable;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping(value = "geocode/kba", produces = MediaType.APPLICATION_JSON_VALUE)
public interface KeyBiodiversityAreaWsClient extends KeyBiodiversityAreaService {

  @GetMapping("{id}")
  @Override
  KeyBiodiversityArea get(@PathVariable("id") Long id);

  @GetMapping("search")
  @Override
  PagingResponse<KeyBiodiversityArea> search(@Nullable @RequestParam(value = "q", required = false) String query,
                                             @Nullable @RequestParam(value = "isoCode", required = false) String isoCode,
                                             @Nullable @RequestParam(value = "kbaStatus", required = false) Set<String> kbaStatus,
                                             @Nullable @RequestParam(value = "kbaClass", required = false) Set<String> kbaClass,
                                             @Nullable @RequestParam(value = "ibaStatus", required = false) Set<String> ibaStatus,
                                             @Nullable Pageable page);
}
