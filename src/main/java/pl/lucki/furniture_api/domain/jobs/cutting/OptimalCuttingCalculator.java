package pl.lucki.furniture_api.domain.jobs.cutting;

import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.jobs.JobCategoryEnum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class OptimalCuttingCalculator {

    private static final int MAX_SHEET_LENGTH = 2800;
    private static final int MAX_SHEET_WIDTH = 2070;
    private static final int HALF_SHEET_LENGTH = 1400;
    private static final int HALF_SHEET_WIDTH = 1035;
    private static final int SURPLUS = 26;
    private static final Rectangle QUARTER_SHEET = new Rectangle(HALF_SHEET_LENGTH - SURPLUS, HALF_SHEET_WIDTH - SURPLUS);
    private static final Rectangle HALF_SHEET = new Rectangle(HALF_SHEET_LENGTH - SURPLUS, MAX_SHEET_WIDTH - SURPLUS);
    private static final Rectangle BIG_SHEET = new Rectangle(MAX_SHEET_LENGTH - SURPLUS, MAX_SHEET_WIDTH - SURPLUS);
    private static final String COLOR_KEY = "GENERAL.color.";
    private static final String MATERIAL_KEY = "GENERAL.material.";
    private static final String MM = " mm";
    private final List<Rectangle> availableSheets = Arrays.asList(QUARTER_SHEET, HALF_SHEET, BIG_SHEET);

    /**
     * Przygotowuje obiekt CuttingDto zawierajacy calkowita dlugosc cięć i cene
     */
    //todo zwrocic ilosc odpadu za ktory placimy /// dodac info, ze mozna znalezc firme ktora robi bez odpadu
    public List<CuttingDto> calculateToCuttingDto(Set<BoardDto> boardSet) {
        List<CuttingDto> cuttingDtoList = new ArrayList<>();
        Map<BoardGroupingKey, List<BoardDto>> boardsMap = boardSet.stream()
                .flatMap(board -> Collections.nCopies(board.getQuantity(), board).stream())
                .collect(Collectors.groupingBy(
                        board -> new BoardGroupingKey(board.getBoardThickness(), board.getColor(), board.getMaterial())
                ));

        boardsMap.forEach((key, boardDtoList) -> {
            int totalCuttingLength = calculateTotalCuttingLength(packRectangles(boardDtoList));
            double totalCuttingInMeters = (double) totalCuttingLength / 1000;
            CuttingTypeEnum cuttingTypeEnum = CuttingTypeEnum.getByBoardThickness(key.boardThickness());
            cuttingDtoList.add(
                    CuttingDto.builder()
                            .category(JobCategoryEnum.BOARD_CUTTING.getCategory())
                            .type(cuttingTypeEnum.getType())
                            .quantity(totalCuttingInMeters)
                            .additionalInfo(Arrays.asList(key.boardThickness() + MM,
                                    COLOR_KEY + key.color(),
                                    MATERIAL_KEY + key.material()
                            ))
                            .thickness(key.boardThickness())
                            .material(key.material())
                            .color(key.color())
                            .build()
            );
        });

        return cuttingDtoList;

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
     * Arkusze potrzebne do ciecia plyty oraz zaznacza playty wycinane na danym arkuszu.
     */
    public List<Sheet> packRectangles(List<BoardDto> boardDtoList) {
        List<Rectangle> rectangles = convertBoardToRectangleList(boardDtoList);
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

    private List<Rectangle> convertBoardToRectangleList(List<BoardDto> boardList) {
        return boardList.stream()
                .map(board -> new Rectangle(board.getSideX(), board.getSideY()))
                .toList();
    }
}

record BoardGroupingKey(int boardThickness, String color, String material) {
}