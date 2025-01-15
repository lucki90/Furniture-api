package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.Builder;
import lombok.Data;

import java.util.List;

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
        int cuttingLength = 0;

        // 1. Dodaj cięcia brzegów formatki (4 mm od każdej krawędzi)
        // Cięcie dolnej krawędzi (poziome)
        cuttingLength += height; // Pełna długość formatki
        // Cięcie prawej krawędzi (pionowe)
        cuttingLength += width; // Pełna szerokość formatki

        // 2. Oblicz cięcia wewnętrzne potrzebne do wycięcia prostokątów
        for (RectanglePlacement placement1 : placedRectangles) {
            Rectangle rectangle1 = placement1.getRectangle();
            int placement1X = placement1.getCoordinateX();
            int placement1Y = placement1.getCoordinateY();

            // Krawędzie prostokąta
            int topEdge = rectangle1.getWidth();   // Górna krawędź
            int leftEdge = rectangle1.getHeight(); // Lewa krawędź
            int bottomEdge = rectangle1.getWidth(); // Dolna krawędź
            int rightEdge = rectangle1.getHeight(); // Prawa krawędź

            // Sprawdzanie wspólnych krawędzi z innymi prostokątami
            for (RectanglePlacement placement2 : placedRectangles) {
                if (placement1 == placement2) {
                    continue;
                }

                Rectangle rectangle2 = placement2.getRectangle();
                int placement2X = placement2.getCoordinateX();
                int placement2Y = placement2.getCoordinateY();

                // Górna krawędź wspólna
                topEdge = getEdge(placement1X, placement2X, placement1Y,
                        placement2Y + rectangle2.getHeight(), topEdge);
                // Lewa krawędź wspólna
                leftEdge = getEdge(placement1Y, placement2Y, placement1X,
                        placement2X + rectangle2.getWidth(), leftEdge);
                // Dolna krawędź wspólna
                bottomEdge = getEdge(placement1X, placement2X,
                        placement1Y + rectangle1.getHeight(), placement2Y, bottomEdge);
                // Prawa krawędź wspólna
                rightEdge = getEdge(placement1Y, placement2Y,
                        placement1X + rectangle1.getWidth(), placement2X, rightEdge);
            }
//todo dokonczyc testy wyliczania ciec, optymalizacji formatek i wyliczania odpadow
            // Dodaj cięcia dla tego prostokąta
            cuttingLength += topEdge + leftEdge + bottomEdge + rightEdge;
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
                if (requiredWidth <= smallerWidth && requiredHeight <= smallerHeight || (requiredWidth <= smallerHeight && requiredHeight <= smallerWidth)) {
                    // Update optimal dimensions if this format is smaller
                    if (smallerWidth * smallerHeight <= optimalWidth * optimalHeight) {
                        int actualSheetCuttingLength =Sheet.builder()
                                .width(smallerWidth)
                                .height(smallerHeight)
                                .placedRectangles(this.placedRectangles).build()
                                .calculateCuttingLength();
                        if (optimalCuttingLength > actualSheetCuttingLength){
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
