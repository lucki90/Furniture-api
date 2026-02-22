package pl.lucki.furniture_api.domain.job.cutting;

/**
 * Represents a placed rectangle on a sheet with its coordinates.
 *
 * @param rectangle   the rectangle being placed
 * @param coordinateX the X coordinate (left edge) of the placement in mm
 * @param coordinateY the Y coordinate (bottom edge) of the placement in mm
 */
public record RectanglePlacement(Rectangle rectangle, int coordinateX, int coordinateY) {

    /**
     * Returns the right edge X coordinate of the placed rectangle.
     *
     * @return coordinateX + rectangle width
     */
    public int rightEdge() {
        return coordinateX + rectangle.width();
    }

    /**
     * Returns the top edge Y coordinate of the placed rectangle.
     *
     * @return coordinateY + rectangle height
     */
    public int topEdge() {
        return coordinateY + rectangle.height();
    }
}
