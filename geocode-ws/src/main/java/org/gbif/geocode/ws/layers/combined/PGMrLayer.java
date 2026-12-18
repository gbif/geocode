package org.gbif.geocode.ws.layers.combined;

import org.gbif.geocode.api.cache.Layer;
import org.gbif.geocode.api.model.Location;

import java.util.ArrayList;
import java.util.List;

public class PGMrLayer implements Layer {
  final Layer[] layers;

  public PGMrLayer(Layer... pgMrLayers) {
    this.layers = pgMrLayers;
  }

  /**
   * Query the underlying layers.
   */
  public final List<Location> query(double latitude, double longitude, double uncertaintyDegrees) {
    List<Location> found = new ArrayList<>();

    // Copy rather than calling setType on the results: they may be shared, cached instances
    // belonging to the MR_EEZ/MR_IHO/MR_LME layers, used concurrently by other requests.
    for (Layer layer : layers) {
      for (Location l : layer.query(latitude, longitude, uncertaintyDegrees)) {
        found.add(new Location(l.getId(), "MR", l.getSource(), l.getTitle(), l.getIsoCountryCode2Digit(),
          l.getDistance(), l.getDistanceMeters()));
      }
    }

    return found;
  }

  /**
   * Layer name, used in API responses and logging.
   */
  public String name() {
    return "PG_MR";
  }

  /**
   * Layer source (e.g. a URL), used in API responses.
   */
  public String source() {
    return "https://www.marineregions.org/sources.php";
  }
}
