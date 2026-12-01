package org.gbif.geocode.ws.persistence.mapper;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.geocode.api.model.KeyBiodiversityArea;

import java.util.List;
import java.util.Set;

import jakarta.annotation.Nullable;

import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface KeyBiodiversityAreaMapper {

  KeyBiodiversityArea get(@Param("id") Long id);

  List<KeyBiodiversityArea> search(@Nullable @Param("query") String query,
                                   @Nullable @Param("isoCode") String isoCode,
                                   @Nullable @Param("kbaStatus") Set<String> kbaStatus,
                                   @Nullable @Param("kbaClass") Set<String> kbaClass,
                                   @Nullable @Param("ibaStatus") Set<String> ibaStatus,
                                   @Nullable @Param("page") Pageable page);

  long searchCount(@Nullable @Param("query") String query,
                   @Nullable @Param("isoCode") String isoCode,
                   @Nullable @Param("kbaStatus") Set<String> kbaStatus,
                   @Nullable @Param("kbaClass") Set<String> kbaClass,
                   @Nullable @Param("ibaStatus") Set<String> ibaStatus);
}
