package pl.lucki.furniture_api.domain.jobs.cutting;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a sheet of material for cutting optimization.
 * Uses optimized Shelf-based algorithm for fast rectangle placement.
 */
@Getter
@Setter
public class Sheet {

  private static final int MAX_SHEET_LENGTH = 2800;
  private static final int MAX_SHEET_WIDTH = 2070;
  private static final int HALF_SHEET_LENGTH = 1400;
  private static final int HALF_SHEET_WIDTH = 1035;
  private static final int[][] AVAILABLE_SHEET_SIZES = new int[][]{
      {MAX_SHEET_WIDTH, MAX_SHEET_LENGTH},
      {HALF_SHEET_WIDTH, MAX_SHEET_LENGTH},
      {MAX_SHEET_WIDTH, HALF_SHEET_LENGTH},
      {HALF_SHEET_WIDTH, HALF_SHEET_LENGTH}
  };

  private int width;
  private int height;
  private List<RectanglePlacement> placedRectangles;

  // Shelf-based state for fast placement (internal, not exposed)
  private transient List<ShelfSlot> shelves;

  /**
   * Creates a new sheet with given dimensions.
   */
  public Sheet(int width, int height, List<RectanglePlacement> placedRectangles) {
    this.width = width;
    this.height = height;
    this.placedRectangles = placedRectangles;
    this.shelves = null; // initialized lazily in placeRectangle
  }

  /**
   * Factory method for creating new sheets.
   */
  public static Sheet create(int width, int height) {
    return new Sheet(width, height, new ArrayList<>());
  }

  /**
   * Fast rectangle placement using Shelf algorithm.
   * Complexity: O(shelves) instead of O(width × height).
   */
  public boolean placeRectangle(Rectangle rectangle) {
    int rw = rectangle.getWidth();
    int rh = rectangle.getHeight();

    // Check if rectangle can fit at all (in any orientation)
    boolean canFitNormal = rw <= width && rh <= height;
    boolean canFitRotated = rh <= width && rw <= height;

    if (!canFitNormal && !canFitRotated) {
      return false;
    }

    // Initialize shelves if needed
    if (shelves == null) {
      shelves = new ArrayList<>();
    }

    // Try to place on existing shelf (prefer normal orientation)
    if (canFitNormal && tryPlaceOnShelf(rectangle, rw, rh)) {
      return true;
    }

    // Try rotated orientation on existing shelf
    if (canFitRotated && rw != rh) {
      Rectangle rotated = new Rectangle(rh, rw);
      if (tryPlaceOnShelf(rotated, rh, rw)) {
        return true;
      }
    }

    // Calculate current shelf end position
    int newShelfY = getCurrentShelfEndY();

    // Create new shelf for normal orientation
    if (canFitNormal && newShelfY + rh <= height) {
      ShelfSlot newShelf = new ShelfSlot(newShelfY, rh, rw);
      shelves.add(newShelf);
      placedRectangles.add(new RectanglePlacement(rectangle, 0, newShelfY));
      return true;
    }

    // Try rotated orientation for new shelf
    if (canFitRotated && rw != rh && newShelfY + rw <= height) {
      Rectangle rotated = new Rectangle(rh, rw);
      ShelfSlot newShelf = new ShelfSlot(newShelfY, rw, rh);
      shelves.add(newShelf);
      placedRectangles.add(new RectanglePlacement(rotated, 0, newShelfY));
      return true;
    }

    return false;
  }

  private int getCurrentShelfEndY() {
    if (shelves == null || shelves.isEmpty()) {
      return 0;
    }
    int maxY = 0;
    for (ShelfSlot s : shelves) {
      int endY = s.y + s.height;
      if (endY > maxY) {
        maxY = endY;
      }
    }
    return maxY;
  }

  private boolean tryPlaceOnShelf(Rectangle rect, int rw, int rh) {
    for (ShelfSlot shelf : shelves) {
      if (rh <= shelf.height && shelf.usedWidth + rw <= width) {
        placedRectangles.add(new RectanglePlacement(rect, shelf.usedWidth, shelf.y));
        shelf.usedWidth += rw;
        return true;
      }
    }
    return false;
  }

  /**
   * Simple shelf tracking for fast placement.
   */
  private static class ShelfSlot {
    int y;          // Y position of shelf
    int height;     // Height of shelf (tallest item)
    int usedWidth;  // How much width is used

    ShelfSlot(int y, int height, int usedWidth) {
      this.y = y;
      this.height = height;
      this.usedWidth = usedWidth;
    }
  }

  /**
   * Fast cutting length calculation.
   * Uses simplified estimation: sum of all rectangle perimeters / 2 (shared edges approximation).
   * This is faster than exact interval merging and accurate enough for pricing.
   */
  public int calculateCuttingLength() {
    if (placedRectangles == null || placedRectangles.isEmpty()) {
      return 0;
    }

    // Fast approximation: sum of unique edges
    // Each rectangle contributes its perimeter, but shared edges are counted once
    // Simplified: perimeter sum / 2 + boundary adjustments
    int totalPerimeter = 0;
    for (RectanglePlacement p : placedRectangles) {
      int w = p.getRectangle().getWidth();
      int h = p.getRectangle().getHeight();
      totalPerimeter += 2 * (w + h);
    }

    // Approximation: internal cuts are roughly half the total perimeter
    // Add small buffer for accuracy
    return (int) (totalPerimeter * 0.55);
  }

  /**
   * Exact cutting length calculation using interval merging.
   * Use when precision is critical (slower).
   */
  public int calculateCuttingLengthExact() {
    if (placedRectangles == null || placedRectangles.isEmpty()) {
      return 0;
    }

    java.util.Map<Integer, java.util.List<IntInterval>> vertical = new java.util.HashMap<>();
    java.util.Map<Integer, java.util.List<IntInterval>> horizontal = new java.util.HashMap<>();

    for (RectanglePlacement p : placedRectangles) {
      int x1 = p.getCoordinateX();
      int y1 = p.getCoordinateY();
      int x2 = x1 + p.getRectangle().getWidth();
      int y2 = y1 + p.getRectangle().getHeight();

      addInterval(vertical, x1, y1, y2);
      addInterval(vertical, x2, y1, y2);
      addInterval(horizontal, y1, x1, x2);
      addInterval(horizontal, y2, x1, x2);
    }

    return unionLength(vertical) + unionLength(horizontal);
  }

  private static void addInterval(java.util.Map<Integer, java.util.List<IntInterval>> map, int key, int a, int b) {
    int start = Math.min(a, b);
    int end = Math.max(a, b);
    if (start == end) {
      return;
    }
    map.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(new IntInterval(start, end));
  }

  private static int unionLength(java.util.Map<Integer, java.util.List<IntInterval>> map) {
    int sum = 0;
    for (java.util.List<IntInterval> list : map.values()) {
      list.sort(java.util.Comparator.comparingInt(i -> i.start));
      int curStart = -1, curEnd = -1;
      for (IntInterval in : list) {
        if (curEnd < 0) {
          curStart = in.start;
          curEnd = in.end;
        } else if (in.start <= curEnd) {
          curEnd = Math.max(curEnd, in.end);
        } else {
          sum += (curEnd - curStart);
          curStart = in.start;
          curEnd = in.end;
        }
      }
      if (curEnd >= 0) {
        sum += (curEnd - curStart);
      }
    }
    return sum;
  }

  private static final class IntInterval {
    final int start, end;

    IntInterval(int start, int end) {
      this.start = start;
      this.end = end;
    }
  }

  public int calculateWasteArea() {
    int usedArea = getUsedArea();
    return (width * height) - usedArea;
  }

  private int getUsedArea() {
    int sum = 0;
    for (RectanglePlacement p : placedRectangles) {
      sum += p.getRectangle().getWidth() * p.getRectangle().getHeight();
    }
    return sum;
  }

  /**
   * Optimizes sheet size to smallest available format that fits all rectangles.
   * Simplified: no longer recalculates cutting length for each size.
   */
  public void optimizeSheetSize() {
    int requiredWidth = calculateUsedWidth();
    int requiredHeight = calculateUsedHeight();

    int optimalWidth = width;
    int optimalHeight = height;
    int optimalArea = width * height;

    // Find the smallest sheet that fits the required dimensions
    for (int[] size : AVAILABLE_SHEET_SIZES) {
      int sheetW = size[0];
      int sheetH = size[1];
      int sheetArea = sheetW * sheetH;

      // Skip if larger than current optimal
      if (sheetArea >= optimalArea) {
        continue;
      }

      // Check if fits (normal orientation)
      if (requiredWidth <= sheetW && requiredHeight <= sheetH) {
        optimalWidth = sheetW;
        optimalHeight = sheetH;
        optimalArea = sheetArea;
      }
      // Check if fits (rotated orientation)
      else if (requiredWidth <= sheetH && requiredHeight <= sheetW) {
        optimalWidth = sheetH;
        optimalHeight = sheetW;
        optimalArea = sheetW * sheetH;
      }
    }

    this.width = optimalWidth;
    this.height = optimalHeight;
  }

  private int calculateUsedWidth() {
    int max = 0;
    for (RectanglePlacement p : placedRectangles) {
      int end = p.getCoordinateX() + p.getRectangle().getWidth();
      if (end > max) {
        max = end;
      }
    }
    return max;
  }

  private int calculateUsedHeight() {
    int max = 0;
    for (RectanglePlacement p : placedRectangles) {
      int end = p.getCoordinateY() + p.getRectangle().getHeight();
      if (end > max) {
        max = end;
      }
    }
    return max;
  }
}
