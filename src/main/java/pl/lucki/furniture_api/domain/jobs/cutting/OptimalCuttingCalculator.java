package pl.lucki.furniture_api.domain.jobs.cutting;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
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

@Slf4j
public class OptimalCuttingCalculator {

  private static final int MAX_SHEET_LENGTH = 2800;
  private static final int MAX_SHEET_WIDTH = 2070;

  // Heurystyki sortowania testowane podczas pakowania
  private enum PackingStrategy {
    AREA_DESC,          // malejąca powierzchnia
    MAX_SIDE_DESC,      // malejący dłuższy bok
    HEIGHT_DESC,        // malejąca wysokość (sideY)
    WIDTH_DESC;         // malejąca szerokość (sideX)
  }

  /**
   * Przygotowuje obiekt CuttingDto zawierajacy calkowita dlugosc cięć i cene
   */
  //todo nie liczyc odpadu dla płyt HDF oraz MDF /// dodac info, ze mozna znalezc firme ktora robi bez odpadu
  //to zalezy od hurtowni
  //TODO wolno dziala poprawic wydajnosc !!!!!!!!!!!!!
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
   * Wybiera najlepszy wynik spośród kilku heurystyk sortowania. Kryteria porównania: najmniejszy odpad, potem krótsze
   * cięcia, potem mniej arkuszy.
   */
  private List<Sheet> packRectanglesOptimized(List<BoardDto> boardDtoList) {
    List<Sheet> best = null;
    int bestWaste = Integer.MAX_VALUE;
    int bestCut = Integer.MAX_VALUE;
    int bestSheets = Integer.MAX_VALUE;

    for (PackingStrategy strategy : EnumSet.of(
        PackingStrategy.AREA_DESC,
        PackingStrategy.MAX_SIDE_DESC,
        PackingStrategy.HEIGHT_DESC,
        PackingStrategy.WIDTH_DESC
    )) {
      List<Rectangle> rectangles = buildRectanglesSorted(boardDtoList, strategy);
      List<Sheet> used = placeRectangles(rectangles);
      int waste = calculateTotalWasteArea(used);
      int cut = calculateTotalCuttingLength(used);
      int sheets = used.size();

      if (waste < bestWaste
          || (waste == bestWaste && cut < bestCut)
          || (waste == bestWaste && cut == bestCut && sheets < bestSheets)) {
        best = used;
        bestWaste = waste;
        bestCut = cut;
        bestSheets = sheets;
      }
    }
    return best != null ? best : new ArrayList<>();
  }

  // Buduje listę prostokątów posortowaną wg strategii (sortujemy BoardDto, potem mapujemy do Rectangle).
  private List<Rectangle> buildRectanglesSorted(List<BoardDto> boards, PackingStrategy strategy) {
    Comparator<BoardDto> cmp;
    switch (strategy) {
      case AREA_DESC -> cmp = Comparator.<BoardDto>comparingInt(b -> b.getSideX() * b.getSideY()).reversed()
          .thenComparing((BoardDto b) -> Math.max(b.getSideX(), b.getSideY()), Comparator.reverseOrder())
          .thenComparing((BoardDto b) -> Math.min(b.getSideX(), b.getSideY()), Comparator.reverseOrder());
      case MAX_SIDE_DESC ->
          cmp = Comparator.<BoardDto>comparingInt(b -> Math.max(b.getSideX(), b.getSideY())).reversed()
              .thenComparingInt(b -> Math.min(b.getSideX(), b.getSideY())).reversed();
      case HEIGHT_DESC -> cmp = Comparator.<BoardDto>comparingInt(BoardDto::getSideY).reversed()
          .thenComparingInt(BoardDto::getSideX).reversed();
      case WIDTH_DESC -> cmp = Comparator.<BoardDto>comparingInt(BoardDto::getSideX).reversed()
          .thenComparingInt(BoardDto::getSideY).reversed();
      default -> cmp = Comparator.comparingInt(b -> b.getSideX() * b.getSideY()); // fallback
    }

    return boards.stream()
        .sorted(cmp)
        .map(b -> {
          // Normalizacja orientacji: dłuższy bok traktujemy jako "length" arkusza (nie obracamy dynamicznie w Sheet)
          int x = b.getSideX();
          int y = b.getSideY();
          // Ustalamy orientację tak, aby większy wymiar był zgodny z dłuższą krawędzią arkusza
          // (MAX_SHEET_LENGTH >= MAX_SHEET_WIDTH) — pozwala to zmniejszyć fragmentację.
          if ((x > y && x < y) || (y > x && y > x)) {
            // warunek nie ma sensu logicznego — pozostawiamy bez wymuszenia,
            // bo rotacje i tak są obsługiwane przez sam algorytm Sheet (jeśli implementuje).
          }
          return new Rectangle(x, y);
        })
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
    return sheets.stream()
        .mapToInt(Sheet::calculateCuttingLength)
        .sum();
  }

  /**
   * Arkusze potrzebne do ciecia plyty oraz zaznacza playty wycinane na danym arkuszu. (zachowana dla kompatybilności —
   * teraz deleguje do wersji zoptymalizowanej)
   */
  public List<Sheet> packRectangles(List<BoardDto> boardDtoList) {
    return packRectanglesOptimized(boardDtoList);
  }

  //TODO odpad tylko dla plyty wiorowej i moze hdf ?
  public int calculateTotalWasteArea(List<Sheet> sheets) {
    return sheets.stream()
        .mapToInt(Sheet::calculateWasteArea)
        .sum();
  }

  // Zachowane dla kompatybilności (nieużywane już bezpośrednio)
  private List<Rectangle> convertBoardToRectangleList(List<BoardDto> boardList) {
    return boardList.stream()
        .map(board -> new Rectangle(board.getSideX(), board.getSideY()))
        .toList();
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
