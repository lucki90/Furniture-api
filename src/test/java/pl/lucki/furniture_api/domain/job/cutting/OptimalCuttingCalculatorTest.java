package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.job.JobCategoryEnum;
import pl.lucki.furniture_api.domain.job.exception.JobServiceException;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OptimalCuttingCalculatorTest {

    // Default sheet configuration values (matching DB defaults)
    private static final int MAX_SHEET_WIDTH = 2070;
    private static final int MAX_SHEET_LENGTH = 2800;
    private static final int HALF_SHEET_WIDTH = 1035;
    private static final int HALF_SHEET_LENGTH = 1400;
    private static final int MM_IN_METER = 1000;
    private static final double CUTTING_LENGTH_FACTOR = 0.55;
    private static final int CUTTING_THICKNESS_THRESHOLD = 20;

    private static final int[][] AVAILABLE_SHEET_SIZES = {
            {MAX_SHEET_WIDTH, MAX_SHEET_LENGTH},
            {HALF_SHEET_WIDTH, MAX_SHEET_LENGTH},
            {MAX_SHEET_WIDTH, HALF_SHEET_LENGTH},
            {HALF_SHEET_WIDTH, HALF_SHEET_LENGTH}
    };

    @Mock
    private SheetConfigProvider sheetConfigProvider;

    @Mock
    private pl.lucki.furniture_api.infrastructure.service.job.JobCatalogService jobCatalogService;

    private OptimalCuttingCalculator calculator;

    @BeforeEach
    void setUp() {
        when(sheetConfigProvider.getMaxSheetWidth()).thenReturn(MAX_SHEET_WIDTH);
        when(sheetConfigProvider.getMaxSheetLength()).thenReturn(MAX_SHEET_LENGTH);
        when(sheetConfigProvider.getHalfSheetWidth()).thenReturn(HALF_SHEET_WIDTH);
        when(sheetConfigProvider.getHalfSheetLength()).thenReturn(HALF_SHEET_LENGTH);
        when(sheetConfigProvider.getMmInMeter()).thenReturn(MM_IN_METER);
        when(sheetConfigProvider.getCuttingLengthFactor()).thenReturn(CUTTING_LENGTH_FACTOR);
        when(sheetConfigProvider.getAvailableSheetSizes()).thenReturn(AVAILABLE_SHEET_SIZES);
        when(sheetConfigProvider.getCuttingThicknessThreshold()).thenReturn(CUTTING_THICKNESS_THRESHOLD);
        // Mode-based overloads (used by createNewSheetAndPlace)
        when(sheetConfigProvider.getMaxSheetWidth(WasteSheetSizeMode.FULL)).thenReturn(MAX_SHEET_WIDTH);
        when(sheetConfigProvider.getMaxSheetLength(WasteSheetSizeMode.FULL)).thenReturn(MAX_SHEET_LENGTH);
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.FULL)).thenReturn(AVAILABLE_SHEET_SIZES);
        when(sheetConfigProvider.getMaxSheetWidth(WasteSheetSizeMode.HALF)).thenReturn(HALF_SHEET_WIDTH);
        when(sheetConfigProvider.getMaxSheetLength(WasteSheetSizeMode.HALF)).thenReturn(MAX_SHEET_LENGTH);
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.HALF)).thenReturn(
                new int[][]{{HALF_SHEET_WIDTH, MAX_SHEET_LENGTH}, {HALF_SHEET_WIDTH, HALF_SHEET_LENGTH}});
        when(sheetConfigProvider.getMaxSheetWidth(WasteSheetSizeMode.QUARTER)).thenReturn(HALF_SHEET_WIDTH);
        when(sheetConfigProvider.getMaxSheetLength(WasteSheetSizeMode.QUARTER)).thenReturn(HALF_SHEET_LENGTH);
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.QUARTER)).thenReturn(
                new int[][]{{HALF_SHEET_WIDTH, HALF_SHEET_LENGTH}});

        calculator = new OptimalCuttingCalculator(sheetConfigProvider, jobCatalogService);
    }

    private Sheet createTestSheet(int width, int height) {
        return Sheet.create(width, height, AVAILABLE_SHEET_SIZES, CUTTING_LENGTH_FACTOR);
    }

    private Set<BoardDto> createBaseOneDoorCabinetBoards() {
        Set<BoardDto> boards = new HashSet<>();
        boards.add(BoardDto.builder()
                .boardName("FRONT_NAME")
                .sideX(712)
                .sideY(394)
                .quantity(1)
                .boardThickness(18)
                .veneerX(2)
                .veneerY(2)
                .color("WHITE")
                .veneerColor("WHITE")
                .material("CHIPBOARD")
                .build());
        boards.add(BoardDto.builder()
                .boardName("SHELF_NAME")
                .sideX(474)
                .sideY(363)
                .quantity(1)
                .boardThickness(18)
                .veneerX(0)
                .veneerY(1)
                .color("WHITE")
                .veneerColor("WHITE")
                .material("CHIPBOARD")
                .build());
        boards.add(BoardDto.builder()
                .boardName("SIDE_NAME")
                .sideX(718)
                .sideY(476)
                .quantity(2)
                .boardThickness(18)
                .veneerX(1)
                .veneerY(2)
                .color("WHITE")
                .veneerColor("WHITE")
                .material("CHIPBOARD")
                .build());
        boards.add(BoardDto.builder()
                .boardName("TOP_WREATH_NAME")
                .sideX(80)
                .sideY(364)
                .quantity(2)
                .boardThickness(18)
                .veneerX(0)
                .veneerY(2)
                .color("WHITE")
                .veneerColor("WHITE")
                .material("CHIPBOARD")
                .build());
        boards.add(BoardDto.builder()
                .boardName("WREATH_NAME")
                .sideX(476)
                .sideY(364)
                .quantity(1)
                .boardThickness(18)
                .veneerX(0)
                .veneerY(1)
                .color("WHITE")
                .veneerColor("WHITE")
                .material("CHIPBOARD")
                .build());
        return boards;
    }

    @Nested
    class CalculateMethod {

        @Test
        void shouldReturnEmptyResultForNullBoardSet() {
            // when
            CuttingCalculationResult result = calculator.calculate(null);

            // then
            assertThat(result).isNotNull();
            assertThat(result.cuttingJobs()).isEmpty();
            assertThat(result.wasteComponents()).isEmpty();
        }

        @Test
        void shouldReturnEmptyResultForEmptyBoardSet() {
            // given
            Set<BoardDto> emptySet = new HashSet<>();

            // when
            CuttingCalculationResult result = calculator.calculate(emptySet);

            // then
            assertThat(result).isNotNull();
            assertThat(result.cuttingJobs()).isEmpty();
            assertThat(result.wasteComponents()).isEmpty();
        }

        @Test
        void shouldReturnCuttingJobAndWasteForSingleBoard() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500)
                    .sideY(600)
                    .quantity(1)
                    .boardThickness(18)
                    .color("WHITE")
                    .material("CHIPBOARD")
                    .build();

            Set<BoardDto> boardSet = Set.of(board);

            // when
            CuttingCalculationResult result = calculator.calculate(boardSet);

            // then
            assertThat(result.cuttingJobs()).hasSize(1);
            assertThat(result.wasteComponents()).hasSize(1);

            CuttingDto cuttingJob = result.cuttingJobs().get(0);
            assertThat(cuttingJob.getCategory()).isEqualTo(JobCategoryEnum.BOARD_CUTTING.name());
            assertThat(cuttingJob.getType()).isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20.name());
            assertThat(cuttingJob.getThickness()).isEqualTo(18);
            assertThat(cuttingJob.getColor()).isEqualTo("WHITE");
            assertThat(cuttingJob.getMaterial()).isEqualTo("CHIPBOARD");
        }

        @Test
        void shouldGroupBoardsByThicknessColorAndMaterial() {
            // given
            BoardDto board1 = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();
            BoardDto board2 = BoardDto.builder()
                    .sideX(400).sideY(500).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();
            BoardDto board3 = BoardDto.builder()
                    .sideX(300).sideY(400).quantity(1)
                    .boardThickness(25).color("BLACK").material("MDF")
                    .build();

            Set<BoardDto> boardSet = Set.of(board1, board2, board3);

            // when
            CuttingCalculationResult result = calculator.calculate(boardSet, CuttingSettings.ALL_ENABLED);

            // then
            assertThat(result.cuttingJobs()).hasSize(2);
            assertThat(result.wasteComponents()).hasSize(2);
        }

        @Test
        void shouldUseCuttingTypeLessThan20ForThinBoards() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(16).color("WHITE").material("CHIPBOARD")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            assertThat(result.cuttingJobs().get(0).getType())
                    .isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20.name());
        }

        @Test
        void shouldUseCuttingTypeMoreThan20ForThickBoards() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(25).color("WHITE").material("CHIPBOARD")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            assertThat(result.cuttingJobs().get(0).getType())
                    .isEqualTo(CuttingTypeEnum.NORMAL_MORE_THAN_20.name());
        }

        @Test
        void shouldIncludeAdditionalInfoWithTranslationKeys() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            CuttingDto cuttingJob = result.cuttingJobs().get(0);
            assertThat(cuttingJob.getAdditionalInfo())
                    .contains("18 mm", "COLOR.WHITE", "MATERIAL.CHIPBOARD");
        }

        @Test
        void shouldCalculateWasteWithCorrectCategory() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            SheetWasteDto wasteDto = result.wasteComponents().get(0);
            assertThat(wasteDto.getCategory()).isEqualTo(ComponentCategoryEnum.SHEET_WASTE.name());
        }

        @Test
        void shouldUseWastePriceFromBoardPriceEntry() {
            // given
            BigDecimal boardPrice = new BigDecimal("150.00");
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .priceEntry(PriceEntryDto.builder().price(boardPrice).unit("m2").build())
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            SheetWasteDto wasteDto = result.wasteComponents().get(0);
            assertThat(wasteDto.getPriceEntry().getPrice()).isEqualTo(boardPrice);
        }

        @Test
        void shouldHandleBoardQuantityGreaterThanOne() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(3)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            assertThat(result.cuttingJobs()).hasSize(1);
            // Cutting length should reflect 3 boards
            assertThat(result.cuttingJobs().get(0).getQuantity()).isPositive();
        }

        @Test
        void shouldReduceWasteWhenAdditionalBoardFitsOnSameSheet() {
            // arrange
            BoardDto firstBoard = BoardDto.builder()
                    .sideX(700).sideY(700).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();
            BoardDto secondBoard = BoardDto.builder()
                    .sideX(300).sideY(700).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();

            // act
            CuttingCalculationResult singleBoardResult = calculator.calculate(Set.of(firstBoard),
                    CuttingSettings.ALL_ENABLED);
            CuttingCalculationResult combinedBoardsResult = calculator.calculate(
                    Set.of(firstBoard, secondBoard),
                    CuttingSettings.ALL_ENABLED);

            // assert
            assertThat(singleBoardResult.wasteComponents()).singleElement()
                    .extracting(SheetWasteDto::getQuantity)
                    .isEqualTo(0.96d);
            assertThat(combinedBoardsResult.wasteComponents()).singleElement()
                    .extracting(SheetWasteDto::getQuantity)
                    .isEqualTo(0.75d);
            assertThat(combinedBoardsResult.wasteComponents().get(0).getQuantity())
                    .isLessThan(singleBoardResult.wasteComponents().get(0).getQuantity());
            assertThat(singleBoardResult.cuttingJobs()).hasSize(1);
            assertThat(combinedBoardsResult.cuttingJobs()).hasSize(1);
        }

        @Test
        void shouldReproduceObservedWasteForTwoIdenticalBaseOneDoorCabinets() {
            // arrange
            Set<BoardDto> singleCabinetBoards = createBaseOneDoorCabinetBoards();
            Set<BoardDto> twoCabinetsBoards = new HashSet<>();
            singleCabinetBoards.forEach(board -> {
                BoardDto doubledBoard = board.copy();
                doubledBoard.setQuantity(board.getQuantity() * 2);
                twoCabinetsBoards.add(doubledBoard);
            });

            // act
            CuttingCalculationResult singleCabinetResult = calculator.calculate(singleCabinetBoards,
                    CuttingSettings.ALL_ENABLED);
            CuttingCalculationResult twoCabinetsResult = calculator.calculate(twoCabinetsBoards,
                    CuttingSettings.ALL_ENABLED);
            List<Sheet> twoCabinetsSheets = calculator.packRectangles(
                    twoCabinetsBoards.stream()
                            .flatMap(board -> java.util.Collections.nCopies(board.getQuantity(), board).stream())
                            .toList());
            twoCabinetsSheets.forEach(Sheet::optimizeSheetSize);

            // assert
            assertThat(singleCabinetResult.wasteComponents())
                    .singleElement()
                    .extracting(SheetWasteDto::getQuantity)
                    .isEqualTo(1.53d);
            assertThat(twoCabinetsResult.wasteComponents())
                    .singleElement()
                    .extracting(SheetWasteDto::getQuantity)
                    .isEqualTo(3.06d);
            assertThat(twoCabinetsResult.cuttingJobs()).hasSize(1);
            assertThat(twoCabinetsSheets).hasSize(1);
            assertThat(twoCabinetsSheets.get(0))
                    .extracting(Sheet::getWidth, Sheet::getHeight)
                    .containsExactly(2070, 2800);
        }

        @Test
        void shouldCalculateCuttingLengthInMeters() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(1000).sideY(1000).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            // Cutting length should be positive and represent meters (rounded up)
            assertThat(result.cuttingJobs().get(0).getQuantity()).isPositive();
        }
    }

    @Nested
    class TotalCuttingLength {

        @Test
        void shouldCalculateTotalCuttingLength() {
            // given
            Sheet sheet1 = createTestSheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH);
            sheet1.placeRectangle(new Rectangle(1000, 1000));
            sheet1.placeRectangle(new Rectangle(1000, 1000));

            Sheet sheet2 = createTestSheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH);
            sheet2.placeRectangle(new Rectangle(500, 500));

            List<Sheet> usedSheets = List.of(sheet1, sheet2);
            usedSheets.forEach(Sheet::optimizeSheetSize);

            // when
            int totalCuttingLength = calculator.calculateTotalCuttingLength(usedSheets);

            // then - approximation used for speed, verify it's reasonable
            assertThat(totalCuttingLength).isEqualTo(5500);
        }

        @Test
        void shouldCalculateTotalCuttingLengthForComplexLayout() {
            // given
            Sheet sheet1 = createTestSheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH);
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
            assertThat(totalCuttingLength).isEqualTo(10450);
        }

        @Test
        void shouldCalculateTotalCuttingLengthForTwoRectangles() {
            // given
            Sheet sheet1 = createTestSheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH);
            sheet1.placeRectangle(new Rectangle(700, 700));
            sheet1.placeRectangle(new Rectangle(400, 400));

            List<Sheet> usedSheets = List.of(sheet1);
            usedSheets.forEach(Sheet::optimizeSheetSize);

            // when
            int totalCuttingLength = calculator.calculateTotalCuttingLength(usedSheets);

            // then - approximation used for speed
            assertThat(totalCuttingLength).isEqualTo(2420);
        }

        @Test
        void shouldReturnZeroForEmptySheetList() {
            // given
            List<Sheet> emptySheets = List.of();

            // when
            int totalCuttingLength = calculator.calculateTotalCuttingLength(emptySheets);

            // then
            assertThat(totalCuttingLength).isZero();
        }

        @Test
        void shouldReturnZeroForSheetWithNoRectangles() {
            // given
            Sheet emptySheet = createTestSheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH);
            List<Sheet> sheets = List.of(emptySheet);

            // when
            int totalCuttingLength = calculator.calculateTotalCuttingLength(sheets);

            // then
            assertThat(totalCuttingLength).isZero();
        }
    }

    @Nested
    class TotalWasteArea {

        @Test
        void shouldCalculateTotalWasteArea() {
            // given
            Sheet sheet1 = createTestSheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH);
            sheet1.placeRectangle(new Rectangle(1000, 1000));
            sheet1.placeRectangle(new Rectangle(1000, 1000));

            Sheet sheet2 = createTestSheet(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH);
            sheet2.placeRectangle(new Rectangle(500, 500));

            List<Sheet> usedSheets = List.of(sheet1, sheet2);
            usedSheets.forEach(Sheet::optimizeSheetSize);

            // when
            int totalWasteArea = calculator.calculateTotalWasteArea(usedSheets);

            // then - Waste area should be positive (some waste expected)
            assertThat(totalWasteArea).isEqualTo(2097000);
        }

        @Test
        void shouldReturnZeroForEmptySheetList() {
            // given
            List<Sheet> emptySheets = List.of();

            // when
            int totalWasteArea = calculator.calculateTotalWasteArea(emptySheets);

            // then
            assertThat(totalWasteArea).isZero();
        }

        @Test
        void shouldReturnFullSheetAreaForSheetWithNoRectangles() {
            // given
            Sheet emptySheet = createTestSheet(1000, 2000);
            List<Sheet> sheets = List.of(emptySheet);

            // when
            int totalWasteArea = calculator.calculateTotalWasteArea(sheets);

            // then
            assertThat(totalWasteArea).isEqualTo(1000 * 2000);
        }
    }

    @Nested
    class PackRectangles {

        @Test
        void shouldPackRectanglesIntoSheetsCorrectly() {
            // given
            List<BoardDto> boards = List.of(
                    BoardDto.builder().sideX(1000).sideY(1000).quantity(1).build(),
                    BoardDto.builder().sideX(500).sideY(500).quantity(1).build()
            );

            // when
            List<Sheet> sheets = calculator.packRectangles(boards);

            // then
            assertThat(sheets).isNotEmpty();
            assertThat(sheets.stream().flatMap(sheet -> sheet.getPlacedRectangles().stream()))
                    .hasSize(2);
        }

        @Test
        void shouldReturnEmptyListForEmptyBoardList() {
            // given
            List<BoardDto> emptyBoards = List.of();

            // when
            List<Sheet> sheets = calculator.packRectangles(emptyBoards);

            // then
            assertThat(sheets).isEmpty();
        }

        @Test
        void shouldSortBoardsByAreaDescending() {
            // given - smaller boards listed first
            List<BoardDto> boards = List.of(
                    BoardDto.builder().sideX(200).sideY(200).quantity(1).build(),
                    BoardDto.builder().sideX(1000).sideY(1000).quantity(1).build(),
                    BoardDto.builder().sideX(500).sideY(500).quantity(1).build()
            );

            // when
            List<Sheet> sheets = calculator.packRectangles(boards);

            // then - all rectangles should be placed
            int totalRectangles = sheets.stream()
                    .mapToInt(s -> s.getPlacedRectangles().size())
                    .sum();
            assertThat(totalRectangles).isEqualTo(3);
        }

        @Test
        void shouldCreateNewSheetWhenRectangleDoesNotFit() {
            // given - two large rectangles that won't fit on one sheet together
            List<BoardDto> boards = List.of(
                    BoardDto.builder().sideX(2000).sideY(2000).quantity(1).build(),
                    BoardDto.builder().sideX(2000).sideY(2000).quantity(1).build()
            );

            // when
            List<Sheet> sheets = calculator.packRectangles(boards);

            // then
            assertThat(sheets).hasSize(2);
        }

        @Test
        void shouldThrowJobServiceExceptionForOversizedRectangle() {
            // given - rectangle larger than max sheet size
            List<BoardDto> boards = List.of(
                    BoardDto.builder().sideX(3000).sideY(3000).quantity(1).build()
            );

            // when/then
            assertThatThrownBy(() -> calculator.packRectangles(boards))
                    .isInstanceOf(JobServiceException.class)
                    .extracting("code")
                    .isEqualTo("ex.calculation.job.rectangle.too.large");
        }

        @Test
        void shouldOptimizeSheetSizesAfterPacking() {
            // given - small rectangles that don't need full sheet
            List<BoardDto> boards = List.of(
                    BoardDto.builder().sideX(500).sideY(500).quantity(1).build()
            );

            // when
            List<Sheet> sheets = calculator.packRectangles(boards);

            // then - sheet should be optimized to smaller size
            Sheet sheet = sheets.get(0);
            assertThat(sheet.getWidth() * sheet.getHeight())
                    .isLessThan(MAX_SHEET_WIDTH * MAX_SHEET_LENGTH);
        }
    }

    @Nested
    class BoardGroupingKeyTests {

        @Test
        void shouldGroupBoardsWithSameKeyTogether() {
            // given
            BoardDto board1 = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();
            BoardDto board2 = BoardDto.builder()
                    .sideX(300).sideY(400).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();

            Set<BoardDto> boardSet = Set.of(board1, board2);

            // when
            CuttingCalculationResult result = calculator.calculate(boardSet);

            // then - should be grouped into single cutting job
            assertThat(result.cuttingJobs()).hasSize(1);
        }

        @Test
        void shouldSeparateBoardsWithDifferentThickness() {
            // given
            BoardDto board1 = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();
            BoardDto board2 = BoardDto.builder()
                    .sideX(300).sideY(400).quantity(1)
                    .boardThickness(25).color("WHITE").material("CHIPBOARD")
                    .build();

            Set<BoardDto> boardSet = Set.of(board1, board2);

            // when
            CuttingCalculationResult result = calculator.calculate(boardSet);

            // then - should be separate cutting jobs
            assertThat(result.cuttingJobs()).hasSize(2);
        }

        @Test
        void shouldSeparateBoardsWithDifferentColor() {
            // given
            BoardDto board1 = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();
            BoardDto board2 = BoardDto.builder()
                    .sideX(300).sideY(400).quantity(1)
                    .boardThickness(18).color("BLACK").material("CHIPBOARD")
                    .build();

            Set<BoardDto> boardSet = Set.of(board1, board2);

            // when
            CuttingCalculationResult result = calculator.calculate(boardSet);

            // then - should be separate cutting jobs
            assertThat(result.cuttingJobs()).hasSize(2);
        }

        @Test
        void shouldSeparateBoardsWithDifferentMaterial() {
            // given
            BoardDto board1 = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();
            BoardDto board2 = BoardDto.builder()
                    .sideX(300).sideY(400).quantity(1)
                    .boardThickness(18).color("WHITE").material("MDF")
                    .build();

            Set<BoardDto> boardSet = Set.of(board1, board2);

            // when
            CuttingCalculationResult result = calculator.calculate(boardSet);

            // then - should be separate cutting jobs
            assertThat(result.cuttingJobs()).hasSize(2);
        }
    }

    @Nested
    class DisplayInfoRecords {

        @Test
        void shouldGenerateCorrectTranslationKeysForCutting() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("BLACK").material("MDF")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            CuttingDto cuttingJob = result.cuttingJobs().get(0);
            assertThat(cuttingJob.getAdditionalInfo())
                    .containsExactlyInAnyOrder("18 mm", "COLOR.BLACK", "MATERIAL.MDF");
        }

        @Test
        void shouldGenerateCorrectModelKeyForWaste() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board));

            // then
            SheetWasteDto wasteDto = result.wasteComponents().get(0);
            assertThat(wasteDto.getModel()).isEqualTo("MATERIAL.CHIPBOARD");
        }

        @Test
        void shouldGenerateCorrectAdditionalInfoForWaste() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500).sideY(600).quantity(1)
                    .boardThickness(25).color("RED").material("MDF")
                    .build();

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(board), CuttingSettings.ALL_ENABLED);

            // then
            SheetWasteDto wasteDto = result.wasteComponents().get(0);
            assertThat(wasteDto.getAdditionalInfo())
                    .containsExactlyInAnyOrder("25 mm", "COLOR.RED");
        }
    }

    @Nested
    class SheetSizeModeTests {

        private BoardDto smallBoard() {
            return BoardDto.builder()
                    .sideX(400).sideY(500).quantity(1)
                    .boardThickness(18).color("WHITE").material("CHIPBOARD")
                    .build();
        }

        @Test
        void fullModeShouldProduceCuttingJob() {
            // given
            CuttingSettings settings = CuttingSettings.of(true, false, false, false, WasteSheetSizeMode.FULL);

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(smallBoard()), settings);

            // then
            assertThat(result.cuttingJobs()).hasSize(1);
            assertThat(result.wasteComponents()).hasSize(1);
        }

        @Test
        void halfModeShouldProduceCuttingJob() {
            // given
            CuttingSettings settings = CuttingSettings.of(true, false, false, false, WasteSheetSizeMode.HALF);

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(smallBoard()), settings);

            // then
            assertThat(result.cuttingJobs()).hasSize(1);
            assertThat(result.wasteComponents()).hasSize(1);
        }

        @Test
        void quarterModeShouldProduceCuttingJob() {
            // given
            CuttingSettings settings = CuttingSettings.of(true, false, false, false, WasteSheetSizeMode.QUARTER);

            // when
            CuttingCalculationResult result = calculator.calculate(Set.of(smallBoard()), settings);

            // then
            assertThat(result.cuttingJobs()).hasSize(1);
            assertThat(result.wasteComponents()).hasSize(1);
        }

        @Test
        void cuttingSettingsDefaultSheetSizeModeShouldBeFull() {
            assertThat(CuttingSettings.DEFAULT.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.FULL);
        }

        @Test
        void cuttingSettingsBackwardCompatConstructorShouldUseFull() {
            CuttingSettings settings = new CuttingSettings(WasteFilterSettings.DEFAULT, false);
            assertThat(settings.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.FULL);
        }
    }

    @Nested
    class MetadataValidationTests {

        @Test
        void shouldThrowWhenBoardColorMissingForCuttingMetadata() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500)
                    .sideY(600)
                    .quantity(1)
                    .boardThickness(18)
                    .material("CHIPBOARD")
                    .build();
            Set<BoardDto> boards = Set.of(board);

            // when
            JobServiceException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    JobServiceException.class,
                    () -> calculator.calculate(boards)
            );

            // then
            assertThat(exception.getCode()).isEqualTo("ex.calculation.job.board.metadata.missing");
            assertThat(exception.getLogMessage()).contains("color");
        }

        @Test
        void shouldThrowWhenBoardMaterialMissingForWasteMetadata() {
            // given
            BoardDto board = BoardDto.builder()
                    .sideX(500)
                    .sideY(600)
                    .quantity(1)
                    .boardThickness(18)
                    .color("WHITE")
                    .build();
            Set<BoardDto> boards = Set.of(board);

            // when
            JobServiceException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    JobServiceException.class,
                    () -> calculator.calculate(boards)
            );

            // then
            assertThat(exception.getCode()).isEqualTo("ex.calculation.job.board.metadata.missing");
            assertThat(exception.getLogMessage()).contains("material");
        }
    }
}
