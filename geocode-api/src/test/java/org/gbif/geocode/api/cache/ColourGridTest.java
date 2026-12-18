package org.gbif.geocode.api.cache;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class ColourGridTest {

  /** An image with few colours uses the palette representation and returns the same colours as the image. */
  @Test
  public void testIndexedMatchesImage() {
    Random rnd = new Random(1);
    int[] colours = new int[1000];
    for (int i = 0; i < colours.length; i++) {
      colours[i] = rnd.nextInt(0x1000000);
    }

    BufferedImage img = new BufferedImage(360, 180, BufferedImage.TYPE_INT_ARGB);
    for (int y = 0; y < img.getHeight(); y++) {
      for (int x = 0; x < img.getWidth(); x++) {
        // Random alpha, which must be ignored.
        img.setRGB(x, y, (rnd.nextInt(256) << 24) | colours[rnd.nextInt(colours.length)]);
      }
    }

    ColourGrid grid = new ColourGrid(img);
    assertNotEquals(ColourGrid.NO_INDEX, grid.paletteSize());
    assertMatches(img, grid, true);
  }

  /** An image with more colours than fit in a char falls back to plain RGB values. */
  @Test
  public void testOverflowMatchesImage() {
    BufferedImage img = new BufferedImage(400, 200, BufferedImage.TYPE_INT_RGB);
    int c = 0;
    for (int y = 0; y < img.getHeight(); y++) {
      for (int x = 0; x < img.getWidth(); x++) {
        img.setRGB(x, y, c++ * 199 & 0xFFFFFF); // 80,000 distinct colours
      }
    }

    ColourGrid grid = new ColourGrid(img);
    assertEquals(ColourGrid.NO_INDEX, grid.paletteSize());
    assertMatches(img, grid, false);
  }

  /** Coordinates map to the expected image corners. */
  @Test
  public void testPixel() {
    BufferedImage img = new BufferedImage(360, 180, BufferedImage.TYPE_INT_RGB);
    ColourGrid grid = new ColourGrid(img);

    assertEquals(0, grid.pixel(90, -180));
    assertEquals(359, grid.pixel(90, 180));
    assertEquals(179 * 360, grid.pixel(-90, -180));
    assertEquals(180 * 360 - 1, grid.pixel(-90, 180));
    assertEquals("359,179", grid.describe(grid.pixel(-90, 180)));
  }

  private static void assertMatches(BufferedImage img, ColourGrid grid, boolean indexed) {
    Map<Integer, Integer> keyForColour = new HashMap<>();
    for (int y = 0; y < img.getHeight(); y++) {
      for (int x = 0; x < img.getWidth(); x++) {
        int pixel = y * img.getWidth() + x;
        int colour = img.getRGB(x, y) & 0xFFFFFF;
        assertEquals(colour, grid.colourAt(pixel), "Colour at " + x + "," + y);

        int key = grid.keyAt(pixel);
        if (indexed) {
          // Each colour has exactly one key.
          assertEquals(keyForColour.computeIfAbsent(colour, k -> key), key);
        } else {
          assertEquals(ColourGrid.NO_INDEX, key);
        }
      }
    }
    if (indexed) {
      assertEquals(keyForColour.size(), grid.paletteSize());
      assertEquals(keyForColour.size(), keyForColour.values().stream().distinct().count());
    }
  }
}
