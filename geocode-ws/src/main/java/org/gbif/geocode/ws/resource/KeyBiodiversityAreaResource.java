package org.gbif.geocode.ws.resource;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.api.model.common.paging.PagingResponse;
import org.gbif.geocode.api.model.KeyBiodiversityArea;
import org.gbif.geocode.api.service.KeyBiodiversityAreaService;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Lookup and search of Key Biodiversity Area polygons.
 *
 * The polygons themselves are available as GeoJSON from {@code /geocode/feature/kba.json?id={id}}.
 */
@RestController
@RequestMapping(value = "geocode/kba", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(
  allowedHeaders = {"authorization", "content-type"},
  exposedHeaders = {
    "Access-Control-Allow-Origin",
    "Access-Control-Allow-Methods",
    "Access-Control-Allow-Headers"
  })
@Validated
public class KeyBiodiversityAreaResource implements KeyBiodiversityAreaService {

  private final KeyBiodiversityAreaService service;

  public KeyBiodiversityAreaResource(KeyBiodiversityAreaService service) {
    this.service = service;
  }

  @Tag(name = "Key Biodiversity Areas")
  @Operation(
    operationId = "getKeyBiodiversityArea",
    summary = "Details for a Key Biodiversity Area",
    description = "Details for a single Key Biodiversity Area (KBA) polygon."
  )
  @Parameter(
    name = "id",
    description = "KBA site record identifier (SitRecID).",
    in = ParameterIn.PATH,
    example = "19")
  @ApiResponse(
    responseCode = "200",
    description = "Key Biodiversity Area returned.")
  @ApiResponse(
    responseCode = "404",
    description = "Key Biodiversity Area unknown.",
    content = @Content)
  @GetMapping("{id}")
  @Override
  public KeyBiodiversityArea get(@PathVariable("id") Long id) {
    KeyBiodiversityArea kba = service.get(id);
    if (kba == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Key Biodiversity Area " + id + " not found");
    }
    return kba;
  }

  @Tag(name = "Key Biodiversity Areas")
  @Operation(
    operationId = "keyBiodiversityAreaSearch",
    summary = "Search for Key Biodiversity Areas",
    description = "Search for Key Biodiversity Area polygons by name, country and/or status. " +
      "Exact and prefix name matches are ranked first."
  )
  @Parameter(
    name = "q",
    description = "Case- and accent-insensitive substring of the international or national name.",
    in = ParameterIn.QUERY,
    example = "Andorra")
  @Parameter(
    name = "isoCode",
    description = "ISO 3166-1 alpha-3 or alpha-2 country code.",
    in = ParameterIn.QUERY,
    example = "CZ")
  @Parameter(
    name = "kbaStatus",
    description = "Limit to these KBA statuses (case-insensitive). May be repeated.",
    in = ParameterIn.QUERY,
    example = "confirmed")
  @Parameter(
    name = "kbaClass",
    description = "Limit to these KBA classes (case-insensitive), e.g. `Global`, `Regional`, `Global/Regional TBD`. " +
      "May be repeated.",
    in = ParameterIn.QUERY,
    example = "Global")
  @Parameter(
    name = "ibaStatus",
    description = "Limit to these Important Bird and Biodiversity Area statuses (case-insensitive), " +
      "e.g. `confirmed`, `superseded`, `de-listed`. May be repeated.",
    in = ParameterIn.QUERY,
    example = "confirmed")
  @ApiResponse(
    responseCode = "200",
    description = "Page of Key Biodiversity Areas.")
  @GetMapping("search")
  @Override
  public PagingResponse<KeyBiodiversityArea> search(@RequestParam(value = "q", required = false) String q,
                                                    @RequestParam(value = "isoCode", required = false) String isoCode,
                                                    @RequestParam(value = "kbaStatus", required = false) Set<String> kbaStatus,
                                                    @RequestParam(value = "kbaClass", required = false) Set<String> kbaClass,
                                                    @RequestParam(value = "ibaStatus", required = false) Set<String> ibaStatus,
                                                    Pageable page) {
    return service.search(q, isoCode, kbaStatus, kbaClass, ibaStatus, page);
  }
}
