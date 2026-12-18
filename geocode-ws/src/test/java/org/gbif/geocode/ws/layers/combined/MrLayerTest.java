package org.gbif.geocode.ws.layers.combined;

import org.gbif.geocode.api.cache.Layer;
import org.gbif.geocode.api.model.Location;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MrLayerTest {

  /** The combined layer must not change the (possibly cached and shared) results of the layers it combines. */
  @Test
  public void testDoesNotModifyLayerResults() {
    Location eez = new Location("1", "MarineRegionsEEZ", "src", "EEZ", "DK", 0d, 0d);
    Location iho = new Location("2", "MarineRegionsIHO", "src", "IHO", null, 1d, 100d);
    Layer eezLayer = layer(eez);
    Layer ihoLayer = layer(iho);

    for (Layer combined : new Layer[] {new MrLayer(eezLayer, ihoLayer), new PGMrLayer(eezLayer, ihoLayer)}) {
      List<Location> found = combined.query(0, 0, 0);

      assertEquals(2, found.size());
      for (Location l : found) {
        assertEquals("MR", l.getType());
      }
      assertEquals("1", found.get(0).getId());
      assertEquals("IHO", found.get(1).getTitle());
      assertEquals(100d, found.get(1).getDistanceMeters());

      assertEquals("MarineRegionsEEZ", eez.getType());
      assertEquals("MarineRegionsIHO", iho.getType());
    }
  }

  private static Layer layer(Location result) {
    return new Layer() {
      public String name() { return "test"; }
      public String source() { return "test"; }
      public List<Location> query(double latitude, double longitude, double uncertaintyDegrees) {
        return List.of(result);
      }
    };
  }
}
