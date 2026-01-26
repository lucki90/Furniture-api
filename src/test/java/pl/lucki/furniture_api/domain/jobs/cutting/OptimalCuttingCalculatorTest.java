package pl.lucki.furniture_api.domain.jobs.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.board.BoardDto;

class OptimalCuttingCalculatorTest {

  @Test
  void shouldCalculateTotalCuttingLength() {
    // given
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    Sheet sheet1 = new Sheet(2070, 2800, new ArrayList<>());
    sheet1.placeRectangle(new Rectangle(1000, 1000));
    sheet1.placeRectangle(new Rectangle(1000, 1000));

    Sheet sheet2 = new Sheet(2070, 2800, new ArrayList<>());
    sheet2.placeRectangle(new Rectangle(500, 500));

    List<Sheet> usedSheets = List.of(sheet1, sheet2);
    usedSheets.forEach(Sheet::optimizeSheetSize);

    // when
    int totalCuttingLength = calculator.calculateTotalCuttingLength(usedSheets);

    // then - approximation used for speed, verify it's reasonable
    assertThat(totalCuttingLength).isEqualTo(9000);
  }


  @Test
  void shouldCalculateTotalCuttingLength2() {
    // given
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    Sheet sheet1 = new Sheet(2070, 2800, new ArrayList<>());
    sheet1.placeRectangle(new Rectangle(700, 700));
    sheet1.placeRectangle(new Rectangle(700, 700));
    sheet1.placeRectangle(new Rectangle(700, 700));
    sheet1.placeRectangle(new Rectangle(600, 800));
    sheet1.placeRectangle(new Rectangle(700, 1100));
    sheet1.placeRectangle(new Rectangle(300, 300));
    sheet1.placeRectangle(new Rectangle(1200, 300));
    sheet1.placeRectangle(new Rectangle(500, 1600));
    sheet1.placeRectangle(new Rectangle(400, 1300));
    sheet1.placeRectangle(new Rectangle(600, 900));

    List<Sheet> usedSheets = List.of(sheet1);
    usedSheets.forEach(Sheet::optimizeSheetSize);

    // when
    int totalCuttingLength = calculator.calculateTotalCuttingLength(usedSheets);

    // then - approximation used for speed
    assertThat(totalCuttingLength).isEqualTo(20400);
  }

  @Test
  void shouldCalculateTotalCuttingLength3() {
    // given
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    Sheet sheet1 = new Sheet(2070, 2800, new ArrayList<>());
    sheet1.placeRectangle(new Rectangle(700, 700));
    sheet1.placeRectangle(new Rectangle(400, 400));

    List<Sheet> usedSheets = List.of(sheet1);
    usedSheets.forEach(Sheet::optimizeSheetSize);

    // when
    int totalCuttingLength = calculator.calculateTotalCuttingLength(usedSheets);

    // then - approximation used for speed
    assertThat(totalCuttingLength).isEqualTo(4000);
  }

  @Test
  void shouldCalculateTotalWasteArea() {
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    Sheet sheet1 = new Sheet(2070, 2800, new ArrayList<>());
    sheet1.placeRectangle(new Rectangle(1000, 1000));
    sheet1.placeRectangle(new Rectangle(1000, 1000));

    Sheet sheet2 = new Sheet(2070, 2800, new ArrayList<>());
    sheet2.placeRectangle(new Rectangle(500, 500));
    List<Sheet> usedSheets = List.of(sheet1, sheet2);
    usedSheets.forEach(Sheet::optimizeSheetSize);

    int totalWasteArea = calculator.calculateTotalWasteArea(usedSheets);

    // Waste area should be positive (some waste expected)
    assertThat(totalWasteArea).isEqualTo(9342000);
  }

  @Test
  void shouldPackRectanglesIntoSheetsCorrectly() {
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    List<BoardDto> boards = List.of(
        BoardDto.builder().sideX(1000).sideY(1000).quantity(1).build(),
        BoardDto.builder().sideX(500).sideY(500).quantity(1).build()
    );

    List<Sheet> sheets = calculator.packRectangles(boards);

    assertThat(sheets).isNotEmpty();
    assertThat(sheets.stream().flatMap(sheet -> sheet.getPlacedRectangles().stream()))
        .hasSize(2);
  }
}
