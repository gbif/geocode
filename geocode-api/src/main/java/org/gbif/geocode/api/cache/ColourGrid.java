package org.gbif.geocode.api.cache;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * A compact, read-only, thread-safe copy of a cache bitmap, optimized for point lookups.
 * <p>
 * The PNG is decoded once into a palette (distinct RGB colours) and a per-pixel palette index.
 * The cache bitmaps have far fewer than 65,536 colours, so each pixel takes 2 bytes
 * (52 MB for 7200×3600) instead of the 3–4 bytes of the decoded {@link BufferedImage},
 * and a lookup is a single array read rather than {@code BufferedImage.getRGB}, which goes
 * through the image's {@code ColorModel} on every call.
 * <p>
 * If an image ever has more colours than fit in a {@code char}, a plain {@code int[]} of RGB
 * values is used instead.
 */
final class ColourGrid {
  static final int NO_INDEX = -1;

  private final int width;
  private final int height;

  // Exactly one of these is non-null.
  private final char[] indexed;
  private final int[] rgb;

  // Palette index -> RGB colour (only for the indexed representation).
  private final int[] palette;

  ColourGrid(BufferedImage img) {
    width = img.getWidth();
    height = img.getHeight();

    int n = width * height;
    char[] idx = new char[n];
    Map<Integer, Integer> c2i = new HashMap<>();
    int[] pal = new int[256];
    int[] row = new int[width];
    int lastColour = Integer.MIN_VALUE;
    int lastIndex = 0;
    boolean overflow = false;

    rows:
    for (int y = 0; y < height; y++) {
      img.getRGB(0, y, width, 1, row, 0, width);
      int base = y * width;
      for (int x = 0; x < width; x++) {
        int c = row[x] & 0x00FFFFFF; // Ignore possible transparency.
        if (c != lastColour) {
          Integer i = c2i.get(c);
          if (i == null) {
            i = c2i.size();
            if (i > Character.MAX_VALUE) {
              overflow = true;
              break rows;
            }
            c2i.put(c, i);
            if (i >= pal.length) {
              pal = Arrays.copyOf(pal, pal.length * 2);
            }
            pal[i] = c;
          }
          lastColour = c;
          lastIndex = i;
        }
        idx[base + x] = (char) lastIndex;
      }
    }

    if (overflow) {
      indexed = null;
      palette = null;
      rgb = new int[n];
      for (int y = 0; y < height; y++) {
        img.getRGB(0, y, width, 1, rgb, y * width, width);
      }
      for (int i = 0; i < n; i++) {
        rgb[i] &= 0x00FFFFFF;
      }
    } else {
      indexed = idx;
      palette = Arrays.copyOf(pal, c2i.size());
      rgb = null;
    }
  }

  /** Pixel offset for a coordinate, using exactly the same rounding as the original implementation. */
  int pixel(double lat, double lng) {
    // Kept as the same floating-point expression as before, so pixels at exact .5 boundaries round identically.
    int x = (int) Math.round((lng + 180d) / 360d * (width - 1));
    int y = height - 1 - (int) Math.round((lat + 90d) / 180d * (height - 1));
    return y * width + x;
  }

  /** RGB colour of the pixel. */
  int colourAt(int pixel) {
    return indexed != null ? palette[indexed[pixel]] : rgb[pixel];
  }

  /**
   * A small, dense key for the pixel's colour: the palette index if indexed, otherwise NO_INDEX
   * (callers then fall back to keying on the RGB colour).
   */
  int keyAt(int pixel) {
    return indexed != null ? indexed[pixel] : NO_INDEX;
  }

  /** Number of distinct colours, or NO_INDEX if not indexed. */
  int paletteSize() {
    return palette != null ? palette.length : NO_INDEX;
  }

  /** "x,y" image coordinates of a pixel offset, for log messages. */
  String describe(int pixel) {
    return (pixel % width) + "," + (pixel / width);
  }
}
