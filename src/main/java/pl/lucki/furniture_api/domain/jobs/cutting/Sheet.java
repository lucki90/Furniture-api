package pl.lucki.furniture_api.domain.jobs.cutting;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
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

  public boolean placeRectangle(Rectangle rectangle) {
    for (int x = 0; x <= width - rectangle.getWidth(); x++) {
      for (int y = 0; y <= height - rectangle.getHeight(); y++) {
        if (canPlaceAt(x, y, rectangle)) {
          placedRectangles.add(new RectanglePlacement(rectangle, x, y));
          return true;
        }
      }
    }
    return false;
  }

  private boolean canPlaceAt(int x, int y, Rectangle rectangle) {
    return placedRectangles.stream().noneMatch(placement ->
        x < placement.getCoordinateX() + placement.getRectangle().getWidth() &&
            x + rectangle.getWidth() > placement.getCoordinateX() &&
            y < placement.getCoordinateY() + placement.getRectangle().getHeight() &&
            y + rectangle.getHeight() > placement.getCoordinateY()
    );
  }

  //nie wiem jak zaimplementowac idealne wyliczanie cięć - cięcie jest liczone z lekkim zapasem
  public int calculateCuttingLength() {
    if (placedRectangles == null || placedRectangles.isEmpty()) {
      return 0;
    }

    // Ustaw na true, jeśli hurtownia dolicza cięcie krawędzi formatki
    final boolean includeSheetPerimeter = false;

    java.util.Map<Integer, java.util.List<IntInterval>> vertical = new java.util.HashMap<>();
    java.util.Map<Integer, java.util.List<IntInterval>> horizontal = new java.util.HashMap<>();

    for (RectanglePlacement p : placedRectangles) {
      int x1 = p.getCoordinateX();
      int y1 = p.getCoordinateY();
      int x2 = x1 + p.getRectangle().getWidth();
      int y2 = y1 + p.getRectangle().getHeight();

      // pionowe krawędzie prostokąta
      addInterval(vertical, x1, y1, y2);
      addInterval(vertical, x2, y1, y2);
      // poziome krawędzie prostokąta
      addInterval(horizontal, y1, x1, x2);
      addInterval(horizontal, y2, x1, x2);
    }

    if (includeSheetPerimeter) {
      addInterval(vertical, 0, 0, height);
      addInterval(vertical, width, 0, height);
      addInterval(horizontal, 0, 0, width);
      addInterval(horizontal, height, 0, width);
    }

    return unionLength(vertical) + unionLength(horizontal);
  }

  // dodaje odcinek [a,b) do mapy linii (x lub y)
  private static void addInterval(java.util.Map<Integer, java.util.List<IntInterval>> map, int key, int a, int b) {
    int start = Math.min(a, b);
    int end = Math.max(a, b);
    if (start == end) {
      return;
    }
    map.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(new IntInterval(start, end));
  }

  // sumuje długość zmergowanych odcinków na każdej linii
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

  // prosty przedział całkowitoliczbowy
  private static final class IntInterval {

    final int start, end;

    IntInterval(int start, int end) {
      if (start > end) {
        throw new IllegalArgumentException("start > end");
      }
      this.start = start;
      this.end = end;
    }
  }

  private static int getEdge(int cordinate1, int coordinate2, int coordinate3, int coordinate4, int calculatedEdge) {
    if (cordinate1 == coordinate2
        && coordinate3 == coordinate4) {
      calculatedEdge = 0; // Krawędź już przecięta
    }
    return calculatedEdge;
  }

  public int calculateWasteArea() {
    int usedArea = getUsedArea();
    return (width * height) - usedArea;
  }

  private int getUsedArea() {
    return placedRectangles.stream()
        .mapToInt(placement -> placement.getRectangle().getWidth() * placement.getRectangle().getHeight())
        .sum();
  }

  public void optimizeSheetSize() {
    // Predefined smaller sheet sizes
    int requiredWidth = calculateUsedWidth();
    int requiredHeight = calculateUsedHeight();

    int optimalWidth = width;
    int optimalHeight = height;
    int optimalCuttingLength = calculateCuttingLength();

    // Find the smallest sheet that fits the required dimensions
    for (int[] size : AVAILABLE_SHEET_SIZES) {
      int smallerWidth = size[0];
      int smallerHeight = size[1];

      // Check if the smaller format fits the rectangles
      if (requiredWidth <= smallerWidth && requiredHeight <= smallerHeight || (requiredWidth <= smallerHeight
          && requiredHeight <= smallerWidth)) {
        // Update optimal dimensions if this format is smaller
        if (smallerWidth * smallerHeight <= optimalWidth * optimalHeight) {
          int actualSheetCuttingLength = Sheet.builder()
              .width(smallerWidth)
              .height(smallerHeight)
              .placedRectangles(this.placedRectangles).build()
              .calculateCuttingLength();
          if (optimalCuttingLength > actualSheetCuttingLength) {
            optimalWidth = smallerWidth;
            optimalHeight = smallerHeight;
            optimalCuttingLength = actualSheetCuttingLength;
          }
        }

      }
    }
    this.setWidth(optimalWidth);
    this.setHeight(optimalHeight);

  }

  private int calculateUsedWidth() {
    return this.getPlacedRectangles().stream()
        .mapToInt(placement -> placement.getCoordinateX() + placement.getRectangle().getWidth())
        .max()
        .orElse(0);
  }

  private int calculateUsedHeight() {
    return this.getPlacedRectangles().stream()
        .mapToInt(placement -> placement.getCoordinateY() + placement.getRectangle().getHeight())
        .max()
        .orElse(0);
  }
}
