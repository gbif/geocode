package org.gbif.geocode.ws.resource;

import org.gbif.ws.WebApplicationException;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

/**
 * Checks on request parameters shared by the resources.
 *
 * Error messages never echo the request values back.
 */
final class RequestValidation {

  /** Longest feature identifier accepted. Real identifiers (GADM gids, ISO codes, MRGIDs) are far shorter. */
  static final int MAX_ID_LENGTH = 64;

  private static final Pattern CONTROL_CHARACTERS = Pattern.compile("\\p{Cntrl}");

  private RequestValidation() {}

  /**
   * Normalizes an optional feature identifier: blank becomes null.
   *
   * @throws WebApplicationException 400 if the identifier is too long or contains control characters
   */
  static String validateId(String id) {
    if (id == null || id.trim().isEmpty()) {
      return null;
    }
    if (id.length() > MAX_ID_LENGTH || CONTROL_CHARACTERS.matcher(id).find()) {
      throw badRequest("Invalid id.");
    }
    return id;
  }

  static WebApplicationException badRequest(String message) {
    return new WebApplicationException(message, HttpStatus.BAD_REQUEST, MediaType.TEXT_PLAIN);
  }

  static WebApplicationException notFound(String message) {
    return new WebApplicationException(message, HttpStatus.NOT_FOUND, MediaType.TEXT_PLAIN);
  }
}
