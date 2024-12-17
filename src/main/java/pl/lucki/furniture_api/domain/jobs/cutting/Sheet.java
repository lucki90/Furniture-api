package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Builder
@Data
public class Sheet {

    private final int width;
    private final int height;
    private final List<RectanglePlacement> placedRectangles = new ArrayList<>();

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

    public int calculateCuttingLength() {
        int cuttingLength = 0;

        // Dla każdego prostokąta, sprawdź krawędzie i dodaj cięcia, które nie są współdzielone
        for (RectanglePlacement rect1 : placedRectangles) {
            Rectangle r1 = rect1.getRectangle();
            int x1 = rect1.getCoordinateX();
            int y1 = rect1.getCoordinateY();

            // Krawędzie prostokąta
            int top = r1.getWidth();  // Górna krawędź
            int left = r1.getHeight(); // Lewa krawędź
            int bottom = r1.getWidth(); // Dolna krawędź
            int right = r1.getHeight(); // Prawa krawędź

            // Sprawdzanie wspólnych krawędzi z innymi prostokątami
            for (RectanglePlacement rect2 : placedRectangles) {
                if (rect1 == rect2) continue;

                Rectangle r2 = rect2.getRectangle();
                int x2 = rect2.getCoordinateX();
                int y2 = rect2.getCoordinateY();

                // Górna krawędź wspólna
                if (x1 == x2 && y1 == y2 + r2.getHeight()) {
                    top = 0; // Krawędź już przecięta
                }
                // Lewa krawędź wspólna
                if (y1 == y2 && x1 == x2 + r2.getWidth()) {
                    left = 0;
                }
                // Dolna krawędź wspólna
                if (x1 == x2 && y1 + r1.getHeight() == y2) {
                    bottom = 0;
                }
                // Prawa krawędź wspólna
                if (y1 == y2 && x1 + r1.getWidth() == x2) {
                    right = 0;
                }
            }
            cuttingLength += top + left + bottom + right;
        }

        return cuttingLength;
    }

}
