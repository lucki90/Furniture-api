package pl.lucki.furniture_api.domain.jobs.cutting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.board.BoardDto;

class OptimalCuttingCalculatorTest {

  @Test
  void shouldCalculateTotalCuttingLength() {
    //given
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    Sheet sheet1 = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();
    sheet1.placeRectangle(Rectangle.builder().width(1000).height(1000).build());
    sheet1.placeRectangle(Rectangle.builder().width(1000).height(1000).build());

    Sheet sheet2 = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();
    sheet2.placeRectangle(Rectangle.builder().width(500).height(500).build());

    List<Sheet> usedSheets = List.of(sheet1, sheet2);
    usedSheets.forEach(Sheet::optimizeSheetSize);
    //when
    int totalCuttingLength = calculator.calculateTotalCuttingLength(usedSheets);
    assertThat(totalCuttingLength).isEqualTo(9000);
  }


  @Test
  void shouldCalculateTotalCuttingLength2() {
    //given
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    Sheet sheet1 = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();
    sheet1.placeRectangle(Rectangle.builder().width(700).height(700).build());
    sheet1.placeRectangle(Rectangle.builder().width(700).height(700).build());
    sheet1.placeRectangle(Rectangle.builder().width(700).height(700).build());
    sheet1.placeRectangle(Rectangle.builder().width(600).height(800).build());
    sheet1.placeRectangle(Rectangle.builder().width(700).height(1100).build());
    sheet1.placeRectangle(Rectangle.builder().width(300).height(300).build());
    sheet1.placeRectangle(Rectangle.builder().width(1200).height(300).build());
    sheet1.placeRectangle(Rectangle.builder().width(500).height(1600).build());
    sheet1.placeRectangle(Rectangle.builder().width(400).height(1300).build());
    sheet1.placeRectangle(Rectangle.builder().width(600).height(900).build());

    List<Sheet> usedSheets = List.of(sheet1);
    usedSheets.forEach(Sheet::optimizeSheetSize);
    //when
    int totalCuttingLength = calculator.calculateTotalCuttingLength(usedSheets);
    assertThat(totalCuttingLength).isEqualTo(20400);
  }

  @Test
  void shouldCalculateTotalCuttingLength3() {
    //given
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    Sheet sheet1 = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();
    sheet1.placeRectangle(Rectangle.builder().width(700).height(700).build());
    sheet1.placeRectangle(Rectangle.builder().width(400).height(400).build());

    List<Sheet> usedSheets = List.of(sheet1);
    usedSheets.forEach(Sheet::optimizeSheetSize);
    //when
    int totalCuttingLength = calculator.calculateTotalCuttingLength(usedSheets);
    assertThat(totalCuttingLength).isEqualTo(4000);
  }

  @Test
  void shouldCalculateTotalWasteArea() {
    OptimalCuttingCalculator calculator = new OptimalCuttingCalculator();
    Sheet sheet1 = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();
    sheet1.placeRectangle(Rectangle.builder().width(1000).height(1000).build());
    sheet1.placeRectangle(Rectangle.builder().width(1000).height(1000).build());

    Sheet sheet2 = Sheet.builder().width(2070).height(2800).placedRectangles(new ArrayList<>()).build();
    sheet2.placeRectangle(Rectangle.builder().width(500).height(500).build());
    List<Sheet> usedSheets = List.of(sheet1, sheet2);
    usedSheets.forEach(Sheet::optimizeSheetSize);

    int totalWasteArea = calculator.calculateTotalWasteArea(usedSheets);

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
