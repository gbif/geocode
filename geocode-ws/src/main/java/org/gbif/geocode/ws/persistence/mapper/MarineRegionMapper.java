package org.gbif.geocode.ws.persistence.mapper;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.geocode.api.model.MarineRegion;
import org.gbif.geocode.api.model.MarineRegionLayer;

import java.util.List;
import java.util.Set;

import jakarta.annotation.Nullable;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MarineRegionMapper {

  MarineRegion get(@Param("mrgid") Long mrgid);

  List<MarineRegion> search(@Nullable @Param("query") String query,
                            @Nullable @Param("layers") Set<MarineRegionLayer> layers,
                            @Nullable @Param("isoCode") String isoCode,
                            @Nullable @Param("page") Pageable page);

  long searchCount(@Nullable @Param("query") String query,
                   @Nullable @Param("layers") Set<MarineRegionLayer> layers,
                   @Nullable @Param("isoCode") String isoCode);
}
