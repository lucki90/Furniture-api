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
        for (RectanglePlacement placement1 : placedRectangles) {
            Rectangle rectangle1 = placement1.getRectangle();
            int placement1CoordinateX = placement1.getCoordinateX();
            int placement1CoordinateY = placement1.getCoordinateY();

            // Krawędzie prostokąta
            int topEdge = rectangle1.getWidth();  // Górna krawędź
            int leftEddge = rectangle1.getHeight(); // Lewa krawędź
            int bottomEdge = rectangle1.getWidth(); // Dolna krawędź
            int rightEdge = rectangle1.getHeight(); // Prawa krawędź

            // Sprawdzanie wspólnych krawędzi z innymi prostokątami
            for (RectanglePlacement placement2 : placedRectangles) {
                if (placement1 == placement2) {
                    continue;
                }

                Rectangle rectangle2 = placement2.getRectangle();
                int placement2CoordinateX = placement2.getCoordinateX();
                int placement2CoordinateY = placement2.getCoordinateY();

                // Górna krawędź wspólna
                topEdge = getEdge(placement1CoordinateX, placement2CoordinateX, placement1CoordinateY,
                        placement2CoordinateY + rectangle2.getHeight(), topEdge);
                // Lewa krawędź wspólna
                leftEddge = getEdge(placement1CoordinateY, placement2CoordinateY, placement1CoordinateX,
                        placement2CoordinateX + rectangle2.getWidth(), leftEddge);
                // Dolna krawędź wspólna
                bottomEdge = getEdge(placement1CoordinateX, placement2CoordinateX,
                        placement1CoordinateY + rectangle1.getHeight(), placement2CoordinateY, bottomEdge);
                // Prawa krawędź wspólna
                rightEdge = getEdge(placement1CoordinateY, placement2CoordinateY,
                        placement1CoordinateX + rectangle1.getWidth(), placement2CoordinateX, rightEdge);
            }
            cuttingLength += topEdge + leftEddge + bottomEdge + rightEdge;
        }

        return cuttingLength;
    }

    private static int getEdge(int cordinate1, int coordinate2, int coordinate3, int coordinate4, int calculatedEdge) {
        if (cordinate1 == coordinate2
                && coordinate3 == coordinate4) {
            calculatedEdge = 0; // Krawędź już przecięta
        }
        return calculatedEdge;
    }

}
