package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Represents a rectangle with width and height dimensions for cutting optimization.
 *
 * @param width  the width of the rectangle in mm
 * @param height the height of the rectangle in mm
 */
public record Rectangle(int width, int height) {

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
