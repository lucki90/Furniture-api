package pl.lucki.furniture_api.domain.job.cutting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a sheet of material for cutting optimization. Uses optimized Shelf-based algorithm for fast rectangle
 * placement.
 */
@Getter
@Setter
public class Sheet {

    private int width;
    private int height;
    private List<RectanglePlacement> placedRectangles;

    // Shelf-based state for fast placement
    private List<ShelfSlot> shelves;

    // Configuration from database
    private final int[][] availableSheetSizes;
    private final double cuttingLengthFactor;

    /**
     * Creates a new sheet with given dimensions and configuration.
     */
    public Sheet(int width, int height, List<RectanglePlacement> placedRectangles,
            int[][] availableSheetSizes, double cuttingLengthFactor) {
        this.width = width;
        this.height = height;
        this.placedRectangles = placedRectangles;
        this.shelves = null; // initialized lazily in placeRectangle
        this.availableSheetSizes = availableSheetSizes;
        this.cuttingLengthFactor = cuttingLengthFactor;
    }

    /**
     * Factory method for creating new sheets with configuration.
     */
    public static Sheet create(int width, int height, int[][] availableSheetSizes, double cuttingLengthFactor) {
        return new Sheet(width, height, new ArrayList<>(), availableSheetSizes, cuttingLengthFactor);
    }

    /**
     * Fast rectangle placement using Shelf algorithm. Complexity: O(shelves) instead of O(width × height).
     */
    public boolean placeRectangle(Rectangle rectangle) {
        int rw = rectangle.width();
        int rh = rectangle.height();

        boolean canFitNormal = rw <= width && rh <= height;
        // Rotation is only attempted when the rectangle explicitly allows it
        boolean canFitRotated = rectangle.canRotate() && rh <= width && rw <= height;

        if (!canFitNormal && !canFitRotated) {
            return false;
        }

        if (shelves == null) {
            shelves = new ArrayList<>();
        }

        // Try to place on existing shelf (prefer normal orientation)
        if (canFitNormal && tryPlaceOnShelf(rectangle, rw, rh)) {
            return true;
        }

        // Try rotated orientation on existing shelf (only when rotation is allowed)
        if (canFitRotated && rw != rh) {
            Rectangle rotated = new Rectangle(rh, rw);
            if (tryPlaceOnShelf(rotated, rh, rw)) {
                return true;
            }
        }

        int newShelfY = getCurrentShelfEndY();

        // Create new shelf for normal orientation
        if (canFitNormal && newShelfY + rh <= height) {
            shelves.add(new ShelfSlot(newShelfY, rh, rw));
            placedRectangles.add(new RectanglePlacement(rectangle, 0, newShelfY));
            return true;
        }

        // Try rotated orientation for new shelf (only when rotation is allowed)
        if (canFitRotated && rw != rh && newShelfY + rw <= height) {
            Rectangle rotated = new Rectangle(rh, rw);
            shelves.add(new ShelfSlot(newShelfY, rw, rh));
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
            int endY = s.y() + s.height();
            if (endY > maxY) {
                maxY = endY;
            }
        }
        return maxY;
    }

    private boolean tryPlaceOnShelf(Rectangle rect, int rw, int rh) {
        for (int i = 0; i < shelves.size(); i++) {
            ShelfSlot shelf = shelves.get(i);
            if (rh <= shelf.height() && shelf.usedWidth() + rw <= width) {
                placedRectangles.add(new RectanglePlacement(rect, shelf.usedWidth(), shelf.y()));
                shelves.set(i, shelf.withAddedWidth(rw));
                return true;
            }
        }
        return false;
    }

    /**
     * Simple shelf tracking for fast placement.
     *
     * @param y         Y position of shelf
     * @param height    height of shelf (tallest item)
     * @param usedWidth how much width is used
     */
    private record ShelfSlot(int y, int height, int usedWidth) {

        ShelfSlot withAddedWidth(int additionalWidth) {
            return new ShelfSlot(y, height, usedWidth + additionalWidth);
        }
    }

    /**
     * Fast cutting length calculation. Uses simplified estimation: sum of all rectangle perimeters multiplied by
     * factor. The factor accounts for shared edges between rectangles. This is faster than exact interval merging and
     * accurate enough for pricing.
     */
    public int calculateCuttingLength() {
        if (placedRectangles == null || placedRectangles.isEmpty()) {
            return 0;
        }

        int totalPerimeter = 0;
        for (RectanglePlacement p : placedRectangles) {
            int w = p.rectangle().width();
            int h = p.rectangle().height();
            totalPerimeter += 2 * (w + h);
        }

        return (int) (totalPerimeter * cuttingLengthFactor);
    }

    /**
     * Exact cutting length calculation using interval merging. Use when precision is critical (slower).
     */
    public int calculateCuttingLengthExact() {
        if (placedRectangles == null || placedRectangles.isEmpty()) {
            return 0;
        }

        Map<Integer, List<IntInterval>> vertical = new HashMap<>();
        Map<Integer, List<IntInterval>> horizontal = new HashMap<>();

        for (RectanglePlacement p : placedRectangles) {
            int x1 = p.coordinateX();
            int y1 = p.coordinateY();
            int x2 = p.rightEdge();
            int y2 = p.topEdge();

            addInterval(vertical, x1, y1, y2);
            addInterval(vertical, x2, y1, y2);
            addInterval(horizontal, y1, x1, x2);
            addInterval(horizontal, y2, x1, x2);
        }

        return unionLength(vertical) + unionLength(horizontal);
    }

    private static void addInterval(Map<Integer, List<IntInterval>> map, int key, int a, int b) {
        int start = Math.min(a, b);
        int end = Math.max(a, b);
        if (start == end) {
            return;
        }
        map.computeIfAbsent(key, k -> new ArrayList<>()).add(new IntInterval(start, end));
    }

    private static int unionLength(Map<Integer, List<IntInterval>> map) {
        int sum = 0;
        for (List<IntInterval> list : map.values()) {
            list.sort(Comparator.comparingInt(IntInterval::start));
            int curStart = -1;
            int curEnd = -1;
            for (IntInterval in : list) {
                if (curEnd < 0) {
                    curStart = in.start();
                    curEnd = in.end();
                } else if (in.start() <= curEnd) {
                    curEnd = Math.max(curEnd, in.end());
                } else {
                    sum += (curEnd - curStart);
                    curStart = in.start();
                    curEnd = in.end();
                }
            }
            if (curEnd >= 0) {
                sum += (curEnd - curStart);
            }
        }
        return sum;
    }

    /**
     * Represents an interval with start and end points for cutting calculations.
     */
    private record IntInterval(int start, int end) {

    }

    public int calculateWasteArea() {
        int usedArea = getUsedArea();
        return (width * height) - usedArea;
    }

    private int getUsedArea() {
        int sum = 0;
        for (RectanglePlacement p : placedRectangles) {
            sum += p.rectangle().width() * p.rectangle().height();
        }
        return sum;
    }

    /**
     * Optimizes sheet size to smallest available format that fits all rectangles.
     */
    public void optimizeSheetSize() {
        int requiredWidth = calculateUsedWidth();
        int requiredHeight = calculateUsedHeight();

        int optimalWidth = width;
        int optimalHeight = height;
        int optimalArea = width * height;

        for (int[] size : availableSheetSizes) {
            int sheetW = size[0];
            int sheetH = size[1];
            int sheetArea = sheetW * sheetH;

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
            int end = p.rightEdge();
            if (end > max) {
                max = end;
            }
        }
        return max;
    }

    private int calculateUsedHeight() {
        int max = 0;
        for (RectanglePlacement p : placedRectangles) {
            int end = p.topEdge();
            if (end > max) {
                max = end;
            }
        }
        return max;
    }
}
