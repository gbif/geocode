package org.gbif.geocode.ws.client;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.api.model.common.paging.PagingResponse;
import org.gbif.geocode.api.model.MarineRegion;
import org.gbif.geocode.api.model.MarineRegionLayer;
import org.gbif.geocode.api.service.MarineRegionService;

import java.util.Set;

import jakarta.annotation.Nullable;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping(value = "geocode/marineRegions", produces = MediaType.APPLICATION_JSON_VALUE)
public interface MarineRegionWsClient extends MarineRegionService {

  @GetMapping("{mrgid}")
  @Override
  MarineRegion get(@PathVariable("mrgid") Long mrgid);

  @GetMapping("search")
  @Override
  PagingResponse<MarineRegion> search(@Nullable @RequestParam(value = "q", required = false) String query,
                                      @Nullable @RequestParam(value = "layer", required = false) Set<MarineRegionLayer> layers,
                                      @Nullable @RequestParam(value = "isoCode", required = false) String isoCode,
                                      @Nullable Pageable page);
}
