package pl.lucki.furniture_api.domain.jobs.cutting;

import pl.lucki.furniture_api.domain.dto.FurnitureBoard;
import pl.lucki.furniture_api.domain.jobs.JobTypeEnum;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class OptimalCuttingCalculator {

    private static final int MAX_SHEET_LENGTH = 2800;
    private static final int MAX_SHEET_WIDTH = 2070;
    private static final int HALF_SHEET_LENGTH = 1400;
    private static final int HALF_SHEET_WIDTH = 1035;
    private static final int SURPLUS = 26;
    private final List<Rectangle> availableSheets = Arrays.asList(
            new Rectangle(MAX_SHEET_LENGTH - SURPLUS, MAX_SHEET_WIDTH - SURPLUS),
            new Rectangle(HALF_SHEET_LENGTH - SURPLUS, MAX_SHEET_WIDTH - SURPLUS),
            new Rectangle(HALF_SHEET_LENGTH - SURPLUS, HALF_SHEET_WIDTH - SURPLUS)
    );

    /**
     * Przygotowuje obiekt CuttingDto zawierajacy calkowita dlugosc cięć i cene
     * //TODO nalezy podzielic plyty ze wzgledu na grubosc bo np. plyty powyzej 20mm grubosci maja drozsza uslugę
     */
    public CuttingDto calculateToCuttingDto(List<FurnitureBoard> boardList) {
        int totalCuttingLength = calculateTotalCuttingLength(calcAllSheetsForAllBoardTypes(boardList));
        int totalCuttingInMeters = totalCuttingLength / 1000;
        BigDecimal pricePerUnit = new BigDecimal("3.5");

        return CuttingDto.builder()
                .name(JobTypeEnum.BOARD_CUTTING.getTranslationKey())
                .pricePerUnit(pricePerUnit) //TODO pobieranie z bazy
                .quantity(totalCuttingInMeters)
                .quantityUnit("mb") //todo tez z bazy ?
                .totalPrice(pricePerUnit.multiply(new BigDecimal(totalCuttingInMeters)))
                .build();

    }

    /**
     * Oblicza całkowitą długość cięć dla wszystkich arkuszy.
     */
    public int calculateTotalCuttingLength(List<Sheet> sheets) {
        return sheets.stream()
                .mapToInt(Sheet::calculateCuttingLength)
                .sum();
    }

    /**
     * grupuje plyty ze wzgledu na ich typ i dla kazdego typi wywoluje metode packRectangles
     */
    public List<Sheet> calcAllSheetsForAllBoardTypes(List<FurnitureBoard> boardSet) {
        Map<BoardGroupingKey, List<FurnitureBoard>> boardsMap = boardSet.stream()
                .collect(Collectors.groupingBy(
                        board -> new BoardGroupingKey(board.getBoardThickness(), board.getColor(), board.isVarnished())
                ));

        return boardsMap.values()
                .stream()
                .flatMap(boardList -> packRectangles(boardList).stream())
                .toList();

    }

    /**
     * Arkusze potrzebne do ciecia plyty oraz zaznacza playty wycinane na danym arkuszu.
     */
    public List<Sheet> packRectangles(List<FurnitureBoard> furnitureBoardList) {
        List<Rectangle> rectangles = convertBoardToRectangleList(furnitureBoardList);
        List<Sheet> usedSheets = new ArrayList<>();

        for (Rectangle rectangle : rectangles) {
            boolean placed = false;

            for (Rectangle sheetSize : availableSheets.stream()
                    .sorted(Comparator.comparingInt(s -> s.getWidth() * s.getHeight()))
                    .toList()) {
                placed = tryPlaceRectangleOnSheets(usedSheets, rectangle, sheetSize);
                if (placed) break;
            }

            if (!placed) {
                throw new IllegalArgumentException("Cannot fit rectangle " + rectangle + " on any sheet.");
            }
        }

        return usedSheets;
    }

    private boolean tryPlaceRectangleOnSheets(List<Sheet> usedSheets, Rectangle rectangle, Rectangle sheetSize) {
        Optional<Sheet> existingSheet = findExistingSheet(usedSheets, sheetSize, rectangle);
        if (existingSheet.isPresent()) return true;

        Sheet newSheet = createNewSheet(sheetSize, rectangle);
        if (newSheet != null) {
            usedSheets.add(newSheet);
            return true;
        }
        return false;
    }

    private Optional<Sheet> findExistingSheet(List<Sheet> usedSheets, Rectangle sheetSize, Rectangle rectangle) {
        return usedSheets.stream()
                .filter(sheet -> sheet.getWidth() == sheetSize.getWidth() && sheet.getHeight() == sheetSize.getHeight())
                .filter(sheet -> sheet.placeRectangle(rectangle))
                .findFirst();
    }

    private Sheet createNewSheet(Rectangle sheetSize, Rectangle rectangle) {
        Sheet newSheet = new Sheet(sheetSize.getWidth(), sheetSize.getHeight());
        if (newSheet.placeRectangle(rectangle)) {
            return newSheet;
        }
        return null;
    }

    private List<Rectangle> convertBoardToRectangleList(List<FurnitureBoard> boardList) {
        return boardList.stream()
                .map(board -> new Rectangle(board.getSideX(), board.getSideY()))
                .toList();
    }
}

record BoardGroupingKey(int boardThickness, String color, boolean varnished) {
}