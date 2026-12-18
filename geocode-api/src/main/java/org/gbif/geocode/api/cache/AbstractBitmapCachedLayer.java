package org.gbif.geocode.api.cache;

import org.gbif.geocode.api.model.Location;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Represents a single geo-layer and its bitmap cache.
 * <p>
 * Thread-safe: the bitmap is read-only after construction, the colour → locations table is a lock-free
 * {@link AtomicReferenceArray} (or a {@link ConcurrentHashMap} for images with very many colours), and the
 * statistics are {@link LongAdder}s.
 */
public abstract class AbstractBitmapCachedLayer implements Layer {
  private final Logger LOG = LoggerFactory.getLogger(getClass());

  // Border colour must be queried
  private static final int BORDER = 0x000000;
  // Empty colour is not part of this layer (e.g. ocean for a land layer)
  private static final int EMPTY = 0xFFFFFF;

  // Queries with an uncertainty above this can't be answered from the bitmap.
  static final double BITMAP_UNCERTAINTY_DEGREES = 0.05d;

  // Roughly how often to log statistics (sampled, to avoid a contended counter on every query).
  private static final int LOG_EVERY = 100_000;

  // Bitmap image cache
  private final ColourGrid grid;
  // Maximum number of locations in a coloured part of the map
  private final int maxLocations;

  // Colour → locations. Indexed by palette index where possible, otherwise keyed by RGB colour.
  private final AtomicReferenceArray<List<Location>> colourKeyByIndex;
  private final Map<Integer, List<Location>> colourKeyByRgb;

  public final LongAdder queries = new LongAdder();
  public final LongAdder border = new LongAdder();
  public final LongAdder empty = new LongAdder();
  public final LongAdder miss = new LongAdder();
  public final LongAdder hit = new LongAdder();

  public AbstractBitmapCachedLayer(InputStream bitmap) {
    this(bitmap, 1);
  }

  public AbstractBitmapCachedLayer(InputStream bitmap, int maxLocations) {
    try {
      BufferedImage img = ImageIO.read(bitmap);
      grid = new ColourGrid(img);
      // img is now unreferenced, so the 3–4 bytes/pixel decoded image can be garbage collected.
    } catch (IOException e) {
      throw new RuntimeException("Unable to load map image", e);
    }
    this.maxLocations = maxLocations;

    if (grid.paletteSize() != ColourGrid.NO_INDEX) {
      colourKeyByIndex = new AtomicReferenceArray<>(grid.paletteSize());
      colourKeyByRgb = null;
    } else {
      colourKeyByIndex = null;
      colourKeyByRgb = new ConcurrentHashMap<>();
    }
  }

  /**
   * Layer name, used in API responses and logging.
   */
  public abstract String name();

  /**
   * Layer source (e.g. a URL), used in API responses.
   */
  public abstract String source();

  /**
   * Maximum uncertainty distance, in degrees, to allow for queries to this layer.
   */
  public abstract double adjustUncertainty(double uncertaintyDegrees, double latitude);

  /**
   * Query the layer, using the bitmap cache first if the uncertainty allows it.
   */
  public final List<Location> query(double latitude, double longitude, double uncertaintyDegrees) {
    if (uncertaintyDegrees > BITMAP_UNCERTAINTY_DEGREES) { // TODO per layer
      return queryDatasource(latitude, longitude, adjustUncertainty(uncertaintyDegrees, latitude));
    }

    int pixel = grid.pixel(latitude, longitude);
    List<Location> found = checkPixel(pixel, latitude, longitude);

    if (found == null) {
      found = queryDatasource(latitude, longitude, adjustUncertainty(uncertaintyDegrees, latitude));
      putPixel(pixel, latitude, longitude, found);
    }

    return found;
  }

  /**
   * Pixel offset of a coordinate in the cache bitmap, for {@link #checkPixel} and {@link #putPixel}.
   */
  int pixel(double lat, double lng) {
    return grid.pixel(lat, lng);
  }

  /**
   * Query the underlying datasource (PostGIS, shapefile etc).
   */
  protected abstract List<Location> queryDatasource(double latitude, double longitude, double uncertainty);

  /**
   * Check the colour of a pixel from the map image to determine the country.
   * @return Locations or null if the bitmap can't answer.
   */
  List<Location> checkPixel(int pixel, double lat, double lng) {
    int colour = grid.colourAt(pixel);
    List<Location> locations;

    switch (colour) {
      case BORDER:
        border.increment();
        locations = null;
        break;

      case EMPTY:
        empty.increment();
        locations = Collections.emptyList();
        break;

      default:
        locations = getCached(pixel, colour);
        if (locations == null) {
          miss.increment();
        } else {
          hit.increment();
        }
    }

    if (LOG.isTraceEnabled()) {
      LOG.trace("LatLong {},{} has pixel {} with colour {} ({})", lat, lng, grid.describe(pixel), hex(colour),
        colour == BORDER ? "BORDER" : colour == EMPTY ? "EMPTY" : locations == null ? "MISS" : "HIT");
    }

    queries.increment();
    if (ThreadLocalRandom.current().nextInt(LOG_EVERY) == 0) {
      LOG.info("{} did ~{} cache lookups: {} border, {} empty, {} hit, {} miss.",
        name(), queries.sum(), border.sum(), empty.sum(), hit.sum(), miss.sum());
    }

    return locations;
  }

  /**
   * Store a result in the bitmap cache, if it's not a border region.
   */
  void putPixel(int pixel, double lat, double lng, List<Location> locations) {
    int colour = grid.colourAt(pixel);
    if (colour == BORDER || colour == EMPTY || locations == null) {
      return;
    }

    if (getCached(pixel, colour) != null) {
      return;
    }

    if (locations.isEmpty() || locations.size() > maxLocations) {
      LOG.error("{} (max {}) locations for a colour! {} (LL {},{}; pixel {}); locations {}",
        locations.size(), maxLocations, hex(colour), lat, lng, grid.describe(pixel), joinLocations(locations));
      return;
    }

    if (LOG.isTraceEnabled()) {
      LOG.trace("LatLong {},{} has pixel {} with colour {} (STORE) {}", lat, lng, grid.describe(pixel), hex(colour),
        joinLocations(locations));
    }

    // Store an immutable copy, so neither the caller nor later readers can modify the shared cached value.
    List<Location> stored = List.copyOf(locations);
    int key = grid.keyAt(pixel);
    if (key != ColourGrid.NO_INDEX) {
      colourKeyByIndex.compareAndSet(key, null, stored);
    } else {
      colourKeyByRgb.putIfAbsent(colour, stored);
    }
  }

  private List<Location> getCached(int pixel, int colour) {
    int key = grid.keyAt(pixel);
    return key != ColourGrid.NO_INDEX ? colourKeyByIndex.get(key) : colourKeyByRgb.get(colour);
  }

  private static String hex(int colour) {
    return String.format("#%06x", colour);
  }

  /**
   * Only used for the log message.
   */
  private static String joinLocations(List<Location> loc) {
    return loc.stream().map(Location::getId).collect(Collectors.joining(", ")) + " " +
      loc.stream().map(l -> String.valueOf(l.getDistance())).collect(Collectors.joining(", "));
  }
}
