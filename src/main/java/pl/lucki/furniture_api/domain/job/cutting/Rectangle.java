package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Represents a rectangle with width and height dimensions for cutting optimization.
 *
 * @param width     the width of the rectangle in mm
 * @param height    the height of the rectangle in mm
 * @param canRotate whether the rectangle may be rotated 90° during bin-packing. Set to {@code false} for boards where
 *                  grain direction must be preserved (e.g. fronts, visible sides) when grain-continuity mode is
 *                  active.
 */
public record Rectangle(int width, int height, boolean canRotate) {

    /**
     * Convenience constructor — rotation allowed (backward-compatible default).
     */
    public Rectangle(int width, int height) {
        this(width, height, true);
    }

    /**
     * Calculates the area of the rectangle.
     *
     * @return area in square mm
     */
    public int area() {
        return width * height;
    }

    /**
     * Returns the longer side of the rectangle.
     *
     * @return the maximum of width and height
     */
    public int maxSide() {
        return Math.max(width, height);
    }
}
