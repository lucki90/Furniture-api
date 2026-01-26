package pl.lucki.furniture_api.domain.jobs.cutting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.jobs.JobCategoryEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryDto;

/**
 * Optimized cutting calculator using Shelf-based bin packing algorithm.
 * Performance optimizations:
 * - Shelf algorithm for rectangle placement: O(shelves) instead of O(width × height)
 * - Single packing strategy (area-descending) - best balance of speed and quality
 * - Simplified cutting length estimation
 * - No redundant cutting length recalculations in optimizeSheetSize()
 */
@Slf4j
public class OptimalCuttingCalculator {

  private static final int MAX_SHEET_LENGTH = 2800;
  private static final int MAX_SHEET_WIDTH = 2070;

  /**
   * Przygotowuje obiekt CuttingDto zawierajacy calkowita dlugosc cięć i cene
   */
  //todo nie liczyc odpadu dla płyt HDF oraz MDF /// dodac info, ze mozna znalezc firme ktora robi bez odpadu
  public List<CuttingDto> calculateToCuttingDto(Set<BoardDto> boardSet, Set<ComponentDto> componentSet) {
    List<CuttingDto> cuttingDtoList = new ArrayList<>();
    Map<BoardGroupingKey, List<BoardDto>> boardsMap = boardSet.stream()
        .flatMap(board -> Collections.nCopies(board.getQuantity(), board).stream())
        .collect(Collectors.groupingBy(
            board -> new BoardGroupingKey(board.getBoardThickness(), board.getColor(), board.getMaterial())
        ));

    boardsMap.forEach((key, boardDtoList) -> {
      // Ulepszone pakowanie: wybór najlepszej heurystyki
      List<Sheet> usedSheets = packRectanglesOptimized(boardDtoList);

      int totalCuttingLength = calculateTotalCuttingLength(usedSheets);
      // zaokraglenie w gore do pelnego metra - tak licza hurtownie
      double totalCuttingInMeters = BigDecimal.valueOf(totalCuttingLength)
          .divide(BigDecimal.valueOf(1000), 0, RoundingMode.CEILING).doubleValue();
      CuttingTypeEnum cuttingTypeEnum = CuttingTypeEnum.getByBoardThickness(key.boardThickness());

      // Type-safe display info for cutting
      CuttingDisplayInfo cuttingInfo = new CuttingDisplayInfo(key.boardThickness(), key.color(), key.material());
      cuttingDtoList.add(
          CuttingDto.builder()
              .category(JobCategoryEnum.BOARD_CUTTING.name())
              .type(cuttingTypeEnum.name())
              .quantity(totalCuttingInMeters)
              .additionalInfo(cuttingInfo.toTranslationKeys())
              .thickness(key.boardThickness())
              .material(key.material())
              .color(key.color())
              .build()
      );

      // cena odpadu z pierwszej znalezionej plyty z ceną (jeśli jest)
      BigDecimal sheetWastePrice = boardDtoList.stream()
          .filter(boardDto -> boardDto.getPriceEntry() != null && boardDto.getPriceEntry().hasPrice())
          .map(boardDto -> boardDto.getPriceEntry().getPrice())
          .findFirst().orElse(BigDecimal.ZERO);

      double wasteArea = BigDecimal.valueOf(calculateTotalWasteArea(usedSheets))
          .divide(new BigDecimal(1_000_000), 6, RoundingMode.HALF_UP)
          .setScale(2, RoundingMode.HALF_UP).doubleValue();

      // Type-safe display info for waste
      WasteDisplayInfo wasteInfo = new WasteDisplayInfo(key.boardThickness(), key.color(), key.material());
      componentSet.add(SheetWasteDto.builder()
          .category(ComponentCategoryEnum.SHEET_WASTE.name())
          .model(wasteInfo.toModelKey())
          .quantity(wasteArea)
          .additionalInfo(wasteInfo.toTranslationKeys())
          .priceEntry(PriceEntryDto.builder()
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
   * Fast packing using single strategy (area-descending).
   * This provides good results for typical furniture board layouts
   * with much better performance than testing multiple strategies.
   */
  private List<Sheet> packRectanglesOptimized(List<BoardDto> boardDtoList) {
    if (boardDtoList.isEmpty()) {
      return new ArrayList<>();
    }

    // Sort by area descending (largest first) - best general-purpose heuristic
    List<Rectangle> rectangles = buildRectanglesSortedByArea(boardDtoList);
    return placeRectangles(rectangles);
  }

  /**
   * Builds rectangle list sorted by area (descending).
   * Largest rectangles first gives best packing results in most cases.
   */
  private List<Rectangle> buildRectanglesSortedByArea(List<BoardDto> boards) {
    // Sort by area descending, then by max side descending for tie-breaking
    Comparator<BoardDto> cmp = Comparator
        .<BoardDto>comparingInt(b -> b.getSideX() * b.getSideY()).reversed()
        .thenComparingInt(b -> Math.max(b.getSideX(), b.getSideY())).reversed();

    return boards.stream()
        .sorted(cmp)
        .map(b -> new Rectangle(b.getSideX(), b.getSideY()))
        .toList();
  }

  /**
   * Prosty first-fit na istniejących arkuszach, z utworzeniem nowego gdy brak miejsca. Po zakończeniu optymalizuje
   * rozmiar każdego arkusza.
   */
  private List<Sheet> placeRectangles(List<Rectangle> rectangles) {
    List<Sheet> usedSheets = new ArrayList<>();
    for (Rectangle rectangle : rectangles) {
      boolean placed = false;

      // Spróbuj na już używanych arkuszach (first-fit)
      for (Sheet sheet : usedSheets) {
        if (sheet.placeRectangle(rectangle)) {
          placed = true;
          break;
        }
      }

      // Jeśli nie weszło — otwórz nowy arkusz
      if (!placed) {
        Sheet newSheet = new Sheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH, new ArrayList<>());
        if (newSheet.placeRectangle(rectangle)) {
          usedSheets.add(newSheet);
        } else {
          // Prostokąt większy niż arkusz — nie do upakowania
          throw new IllegalArgumentException("Rectangle " + rectangle + " is too large to fit on a single sheet.");
        }
      }
    }

    usedSheets.forEach(Sheet::optimizeSheetSize);
    return usedSheets;
  }

  /**
   * Oblicza całkowitą długość cięć dla wszystkich arkuszy.
   */
  public int calculateTotalCuttingLength(List<Sheet> sheets) {
    int total = 0;
    for (Sheet sheet : sheets) {
      total += sheet.calculateCuttingLength();
    }
    return total;
  }

  /**
   * Arkusze potrzebne do ciecia plyty oraz zaznacza playty wycinane na danym arkuszu.
   */
  public List<Sheet> packRectangles(List<BoardDto> boardDtoList) {
    return packRectanglesOptimized(boardDtoList);
  }

  public int calculateTotalWasteArea(List<Sheet> sheets) {
    int total = 0;
    for (Sheet sheet : sheets) {
      total += sheet.calculateWasteArea();
    }
    return total;
  }
}

record BoardGroupingKey(int boardThickness, String color, String material) {

}

/**
 * Type-safe display info for cutting jobs. Generates translation keys for frontend display.
 */
record CuttingDisplayInfo(int thicknessMm, String color, String material) {

  private static final String MM_SUFFIX = " mm";
  private static final String COLOR_PREFIX = "COLOR.";
  private static final String MATERIAL_PREFIX = "MATERIAL.";

  List<String> toTranslationKeys() {
    return List.of(
        thicknessMm + MM_SUFFIX,
        COLOR_PREFIX + color.toUpperCase(),
        MATERIAL_PREFIX + material.toUpperCase()
    );
  }
}

/**
 * Type-safe display info for sheet waste. Generates translation keys and model key for frontend display.
 */
record WasteDisplayInfo(int thicknessMm, String color, String material) {

  private static final String MM_SUFFIX = " mm";
  private static final String COLOR_PREFIX = "COLOR.";
  private static final String MATERIAL_PREFIX = "MATERIAL.";

  String toModelKey() {
    return MATERIAL_PREFIX + material.toUpperCase();
  }

  List<String> toTranslationKeys() {
    return List.of(
        thicknessMm + MM_SUFFIX,
        COLOR_PREFIX + color.toUpperCase()
    );
  }
}
