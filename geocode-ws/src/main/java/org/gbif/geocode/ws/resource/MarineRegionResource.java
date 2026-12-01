package org.gbif.geocode.ws.resource;

import org.gbif.api.model.common.paging.Pageable;
import org.gbif.api.model.common.paging.PagingResponse;
import org.gbif.geocode.api.model.MarineRegion;
import org.gbif.geocode.api.model.MarineRegionLayer;
import org.gbif.geocode.api.service.MarineRegionService;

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
 * Lookup and search of Marine Regions polygons (EEZ, IHO sea areas, LMEs).
 *
 * The polygons themselves are available as GeoJSON from {@code /geocode/feature/mr_eez.json?id={mrgid}} etc.
 */
@RestController
@RequestMapping(value = "geocode/marineRegions", produces = MediaType.APPLICATION_JSON_VALUE)
@CrossOrigin(
  allowedHeaders = {"authorization", "content-type"},
  exposedHeaders = {
    "Access-Control-Allow-Origin",
    "Access-Control-Allow-Methods",
    "Access-Control-Allow-Headers"
  })
@Validated
public class MarineRegionResource implements MarineRegionService {

  private final MarineRegionService service;

  public MarineRegionResource(MarineRegionService service) {
    this.service = service;
  }

  @Tag(name = "Marine Regions")
  @Operation(
    operationId = "getMarineRegion",
    summary = "Details for a Marine Region",
    description = "Details for a single Marine Region (EEZ, IHO sea area or Large Marine Ecosystem) polygon."
  )
  @Parameter(
    name = "mrgid",
    description = "Marine Regions Gazetteer identifier (MRGID).",
    in = ParameterIn.PATH,
    example = "5674")
  @ApiResponse(
    responseCode = "200",
    description = "Marine Region returned.")
  @ApiResponse(
    responseCode = "404",
    description = "Marine Region unknown.",
    content = @Content)
  @GetMapping("{mrgid}")
  @Override
  public MarineRegion get(@PathVariable("mrgid") Long mrgid) {
    MarineRegion region = service.get(mrgid);
    if (region == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Marine Region " + mrgid + " not found");
    }
    return region;
  }

  @Tag(name = "Marine Regions")
  @Operation(
    operationId = "marineRegionSearch",
    summary = "Search for Marine Regions",
    description = "Search for Marine Region polygons by name, layer and/or territory ISO code. " +
      "Exact and prefix name matches are ranked first."
  )
  @Parameter(
    name = "q",
    description = "Case- and accent-insensitive substring of the region name.",
    in = ParameterIn.QUERY,
    example = "Danish")
  @Parameter(
    name = "layer",
    description = "Limit to these layers. May be repeated. All layers are searched if omitted.",
    in = ParameterIn.QUERY,
    example = "MR_EEZ")
  @Parameter(
    name = "isoCode",
    description = "ISO 3166-1 alpha-3 or alpha-2 territory code, matched against `iso_ter1`, `iso_ter2` and `iso_ter3`. " +
      "Only EEZ polygons have these codes.",
    in = ParameterIn.QUERY,
    example = "DNK")
  @ApiResponse(
    responseCode = "200",
    description = "Page of Marine Regions.")
  @ApiResponse(
    responseCode = "400",
    description = "Invalid layer.",
    content = @Content)
  @GetMapping("search")
  @Override
  public PagingResponse<MarineRegion> search(@RequestParam(value = "q", required = false) String q,
                                             @RequestParam(value = "layer", required = false) Set<MarineRegionLayer> layers,
                                             @RequestParam(value = "isoCode", required = false) String isoCode,
                                             Pageable page) {
    return service.search(q, layers, isoCode, page);
  }
}
