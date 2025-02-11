package pl.lucki.furniture_api.domain.jobs.cutting;

import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.jobs.JobCategoryEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class OptimalCuttingCalculator {

    private static final int MAX_SHEET_LENGTH = 2800;
    private static final int MAX_SHEET_WIDTH = 2070;
    private static final String COLOR_KEY = "GENERAL.color.";
    private static final String MATERIAL_KEY = "GENERAL.material.";
    private static final String MM = " mm";

    /**
     * Przygotowuje obiekt CuttingDto zawierajacy calkowita dlugosc cięć i cene
     */
    //todo czy dla hdf tez liczyc odpad ? /// dodac info, ze mozna znalezc firme ktora robi bez odpadu
    //to zalezy od hurtowni
    public List<CuttingDto> calculateToCuttingDto(Set<BoardDto> boardSet, Set<ComponentDto> componentSet) {
        List<CuttingDto> cuttingDtoList = new ArrayList<>();
        Map<BoardGroupingKey, List<BoardDto>> boardsMap = boardSet.stream()
                .flatMap(board -> Collections.nCopies(board.getQuantity(), board).stream())
                .collect(Collectors.groupingBy(
                        board -> new BoardGroupingKey(board.getBoardThickness(), board.getColor(), board.getMaterial())
                ));

        boardsMap.forEach((key, boardDtoList) -> {
            List<Sheet> usedSheets = packRectangles(boardDtoList);
            int totalCuttingLength = calculateTotalCuttingLength(usedSheets);
            //zaokraglenie w gore do pelnego metra - tak licza hurtownie
            double totalCuttingInMeters = BigDecimal.valueOf(totalCuttingLength).divide(BigDecimal.valueOf(1000), 0, RoundingMode.CEILING).doubleValue();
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
            //todo spraqwdzic czy obliczanie formatek i odpadów dziala poprawnie
            BigDecimal sheetWastePrice = boardDtoList.stream()
                    .filter(boardDto -> boardDto.getScrapedElement() != null && boardDto.getScrapedElement().getPrice() != null)
                    .map(boardDto -> boardDto.getScrapedElement().getPrice())
                    .findFirst().orElse(BigDecimal.ZERO);

            double wasteArea = BigDecimal.valueOf(calculateTotalWasteArea(usedSheets))
                    .divide(new BigDecimal(1000000), 6, RoundingMode.HALF_UP)
                    .setScale(2, RoundingMode.HALF_UP).doubleValue();
            componentSet.add(SheetWasteDto.builder()
                    .category(ComponentCategoryEnum.SHEET_WASTE.getKey())
                    .model(MATERIAL_KEY + key.material())
                    .quantity(wasteArea)
                    .additionalInfo(Arrays.asList(key.boardThickness() + MM,
                            COLOR_KEY + key.color()
                    ))
                    .scrapedElement(ScrapedElementDto.builder()
                            .price(sheetWastePrice)
                            .unit("m2")
                            .build())
                    .totalPrice(sheetWastePrice.multiply(BigDecimal.valueOf(wasteArea)))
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
            boolean placed = usedSheets.stream().anyMatch(sheet -> sheet.placeRectangle(rectangle));

            if (!placed) {
                Sheet newSheet = new Sheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH, new ArrayList<>());
                if (newSheet.placeRectangle(rectangle)) {
                    usedSheets.add(newSheet);
                } else {
                    throw new IllegalArgumentException("Rectangle " + rectangle + " is too large to fit on a single sheet.");
                }
            }
        }

        usedSheets.forEach(Sheet::optimizeSheetSize);
        return usedSheets;
    }


    //TODO odpad tylko dla plyty wiorowej i moze hdf ?
    public int calculateTotalWasteArea(List<Sheet> sheets) {
        return sheets.stream()
                .mapToInt(Sheet::calculateWasteArea)
                .sum();
    }

    private List<Rectangle> convertBoardToRectangleList(List<BoardDto> boardList) {
        return boardList.stream()
                .map(board -> new Rectangle(board.getSideX(), board.getSideY()))
                .toList();
    }
}

record BoardGroupingKey(int boardThickness, String color, String material) {
}