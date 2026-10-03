package pl.lucki.furniture_api.domain.job.cutting;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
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
import pl.lucki.furniture_api.domain.job.cutting.model.PanelPlacement;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.supplier.ConfigStockSheetSupplier;
import pl.lucki.furniture_api.domain.job.exception.JobServiceException;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;
import pl.lucki.furniture_api.infrastructure.service.job.JobCatalogService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OptimalCuttingCalculatorTest {

    private static final int MAX_SHEET_WIDTH = 2070;
    private static final int MAX_SHEET_LENGTH = 2800;
    private static final int HALF_SHEET_WIDTH = 1035;
    private static final int HALF_SHEET_LENGTH = 1400;
    private static final int MM_IN_METER = 1000;
    private static final double CUTTING_LENGTH_FACTOR = 1.0;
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
    private JobCatalogService jobCatalogService;

    private OptimalCuttingCalculator calculator;

    @BeforeEach
    void setUp() {
        when(sheetConfigProvider.getMmInMeter()).thenReturn(MM_IN_METER);
        when(sheetConfigProvider.getCuttingLengthFactor()).thenReturn(CUTTING_LENGTH_FACTOR);
        when(sheetConfigProvider.getCuttingThicknessThreshold()).thenReturn(CUTTING_THICKNESS_THRESHOLD);
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.FULL)).thenReturn(AVAILABLE_SHEET_SIZES);
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.HALF)).thenReturn(
                new int[][]{{HALF_SHEET_WIDTH, MAX_SHEET_LENGTH}, {HALF_SHEET_WIDTH, HALF_SHEET_LENGTH}});
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.QUARTER)).thenReturn(
                new int[][]{{HALF_SHEET_WIDTH, HALF_SHEET_LENGTH}});

        calculator = new OptimalCuttingCalculator(
                sheetConfigProvider,
                jobCatalogService,
                new ConfigStockSheetSupplier(sheetConfigProvider));
    }

    private BoardDto board(int sideX, int sideY, int quantity) {
        return BoardDto.builder()
                .boardName("SIDE_NAME")
                .sideX(sideX)
                .sideY(sideY)
                .quantity(quantity)
                .boardThickness(18)
                .color("WHITE")
                .material("CHIPBOARD")
                .build();
    }

    private Set<BoardDto> createBaseOneDoorCabinetBoards() {
        Set<BoardDto> boards = new HashSet<>();
        boards.add(boardWithName("FRONT_NAME", 712, 394, 1));
        boards.add(boardWithName("SHELF_NAME", 474, 363, 1));
        boards.add(boardWithName("SIDE_NAME", 718, 476, 2));
        boards.add(boardWithName("TOP_WREATH_NAME", 80, 364, 2));
        boards.add(boardWithName("WREATH_NAME", 476, 364, 1));
        return boards;
    }

    private BoardDto boardWithName(String name, int sideX, int sideY, int quantity) {
        return BoardDto.builder()
                .boardName(name)
                .sideX(sideX)
                .sideY(sideY)
                .quantity(quantity)
                .boardThickness(18)
                .color("WHITE")
                .material("CHIPBOARD")
                .build();
    }

    @Nested
    class CalculateMethod {

        @Test
        void shouldReturnEmptyResultForNullBoardSet() {
            CuttingCalculationResult result = calculator.calculate(null);

            assertThat(result.cuttingJobs()).isEmpty();
            assertThat(result.wasteComponents()).isEmpty();
            assertThat(result.sheetLayouts()).isEmpty();
        }

        @Test
        void shouldReturnEmptyResultForEmptyBoardSet() {
            CuttingCalculationResult result = calculator.calculate(Set.of());

            assertThat(result.cuttingJobs()).isEmpty();
            assertThat(result.wasteComponents()).isEmpty();
            assertThat(result.sheetLayouts()).isEmpty();
        }

        @Test
        void shouldReturnCuttingJobWasteAndLayoutForSingleBoard() {
            CuttingCalculationResult result = calculator.calculate(Set.of(board(500, 600, 1)));

            assertThat(result.cuttingJobs()).singleElement().satisfies(cuttingJob -> {
                assertThat(cuttingJob.getCategory()).isEqualTo(JobCategoryEnum.BOARD_CUTTING.name());
                assertThat(cuttingJob.getType()).isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20.name());
                assertThat(cuttingJob.getThickness()).isEqualTo(18);
                assertThat(cuttingJob.getColor()).isEqualTo("WHITE");
                assertThat(cuttingJob.getMaterial()).isEqualTo("CHIPBOARD");
            });
            assertThat(result.wasteComponents()).hasSize(1);
            assertThat(result.sheetLayouts()).singleElement()
                    .extracting(layout -> layout.placements().size())
                    .isEqualTo(1);
        }

        @Test
        void shouldGroupBoardsByThicknessColorAndMaterial() {
            BoardDto first = board(500, 600, 1);
            BoardDto second = board(400, 500, 1);
            BoardDto third = board(300, 400, 1).toBuilder()
                    .boardThickness(25)
                    .color("BLACK")
                    .material("MDF")
                    .build();

            CuttingCalculationResult result = calculator.calculate(
                    Set.of(first, second, third), CuttingSettings.ALL_ENABLED);

            assertThat(result.cuttingJobs()).hasSize(2);
            assertThat(result.wasteComponents()).hasSize(2);
            assertThat(result.sheetLayouts()).hasSize(2);
        }

        @Test
        void shouldUseCuttingTypeBasedOnThickness() {
            BoardDto thin = board(500, 600, 1).toBuilder().boardThickness(16).build();
            BoardDto thick = board(500, 600, 1).toBuilder().boardThickness(25).build();

            assertThat(calculator.calculate(Set.of(thin)).cuttingJobs().get(0).getType())
                    .isEqualTo(CuttingTypeEnum.NORMAL_LESS_THAN_20.name());
            assertThat(calculator.calculate(Set.of(thick)).cuttingJobs().get(0).getType())
                    .isEqualTo(CuttingTypeEnum.NORMAL_MORE_THAN_20.name());
        }

        @Test
        void shouldUseWastePriceFromBoardPriceEntry() {
            BigDecimal boardPrice = new BigDecimal("150.00");
            BoardDto pricedBoard = board(500, 600, 1).toBuilder()
                    .priceEntry(PriceEntryDto.builder().price(boardPrice).unit("m2").build())
                    .build();

            SheetWasteDto waste = calculator.calculate(Set.of(pricedBoard)).wasteComponents().get(0);

            assertThat(waste.getPriceEntry().getPrice()).isEqualTo(boardPrice);
            assertThat(waste.getTotalPrice()).isEqualByComparingTo(
                    boardPrice.multiply(BigDecimal.valueOf(waste.getQuantity())));
        }

        @Test
        void shouldCalculateWasteFromFreeRectangles() {
            CuttingCalculationResult result = calculator.calculate(Set.of(board(500, 600, 1)));

            long freeArea = result.sheetLayouts().stream().mapToLong(SheetLayout::freeArea).sum();
            double expectedSquareMeters = BigDecimal.valueOf(freeArea)
                    .divide(BigDecimal.valueOf(1_000_000), 6, RoundingMode.HALF_UP)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();

            assertThat(result.wasteComponents()).singleElement()
                    .extracting(SheetWasteDto::getQuantity)
                    .isEqualTo(expectedSquareMeters);
        }

        @Test
        void shouldReduceWasteWhenAdditionalBoardFitsOnSameSheet() {
            BoardDto firstBoard = board(700, 700, 1);
            BoardDto secondBoard = board(300, 700, 1);

            CuttingCalculationResult single = calculator.calculate(Set.of(firstBoard), CuttingSettings.ALL_ENABLED);
            CuttingCalculationResult combined = calculator.calculate(
                    Set.of(firstBoard, secondBoard), CuttingSettings.ALL_ENABLED);

            assertThat(single.wasteComponents().get(0).getQuantity()).isEqualTo(5.30d);
            // Boki wchodzą do packera wysokością (sideX) wzdłuż słoja — domyślny kierunek grupy SIDE.
            assertThat(combined.wasteComponents().get(0).getQuantity()).isEqualTo(5.08d);
            assertThat(combined.wasteComponents().get(0).getQuantity())
                    .isLessThan(single.wasteComponents().get(0).getQuantity());
            assertThat(single.sheetLayouts()).hasSize(1);
            assertThat(combined.sheetLayouts()).hasSize(1);
        }

        @Test
        void shouldReproduceDeterministicLayoutForTwoIdenticalBaseOneDoorCabinets() {
            Set<BoardDto> singleCabinetBoards = createBaseOneDoorCabinetBoards();
            Set<BoardDto> twoCabinetsBoards = new HashSet<>();
            singleCabinetBoards.forEach(source -> {
                BoardDto doubled = source.copy();
                doubled.setQuantity(source.getQuantity() * 2);
                twoCabinetsBoards.add(doubled);
            });

            CuttingCalculationResult single = calculator.calculate(singleCabinetBoards, CuttingSettings.ALL_ENABLED);
            CuttingCalculationResult doubled = calculator.calculate(twoCabinetsBoards, CuttingSettings.ALL_ENABLED);

            assertThat(single.sheetLayouts()).hasSize(1);
            assertThat(doubled.sheetLayouts()).hasSize(1);
            assertThat(doubled.sheetLayouts().get(0).placements()).hasSize(14);
            assertThat(doubled.wasteComponents().get(0).getQuantity())
                    .isLessThan(single.wasteComponents().get(0).getQuantity());
        }

        @Test
        void shouldCalculateCuttingLengthFromLayoutAndRoundUpToMeters() {
            CuttingCalculationResult result = calculator.calculate(Set.of(board(1000, 1000, 1)));

            long cutLength = result.sheetLayouts().stream().mapToLong(SheetLayout::cutLength).sum();
            double expectedMeters = BigDecimal.valueOf(cutLength)
                    .multiply(BigDecimal.valueOf(CUTTING_LENGTH_FACTOR))
                    .divide(BigDecimal.valueOf(MM_IN_METER), 0, RoundingMode.CEILING)
                    .doubleValue();

            assertThat(result.cuttingJobs().get(0).getQuantity()).isEqualTo(expectedMeters);
        }

        @Test
        void shouldApplyCuttingLengthCalibrationFactor() {
            when(sheetConfigProvider.getCuttingLengthFactor()).thenReturn(0.55);

            CuttingCalculationResult result = calculator.calculate(Set.of(board(1000, 1000, 1)));
            long cutLength = result.sheetLayouts().stream().mapToLong(SheetLayout::cutLength).sum();
            double expectedMeters = BigDecimal.valueOf(cutLength)
                    .multiply(BigDecimal.valueOf(0.55))
                    .divide(BigDecimal.valueOf(MM_IN_METER), 0, RoundingMode.CEILING)
                    .doubleValue();

            assertThat(result.cuttingJobs().get(0).getQuantity()).isEqualTo(expectedMeters);
        }

        @Test
        void shouldThrowJobServiceExceptionForOversizedRectangle() {
            BoardDto oversized = board(3000, 3000, 1);

            assertThatThrownBy(() -> calculator.calculate(Set.of(oversized)))
                    .isInstanceOf(JobServiceException.class)
                    .extracting("code")
                    .isEqualTo("ex.calculation.job.rectangle.too.large");
        }
    }

    @Nested
    class DisplayInfoRecords {

        @Test
        void shouldGenerateCorrectTranslationKeysForCutting() {
            BoardDto mdf = board(500, 600, 1).toBuilder()
                    .boardThickness(18)
                    .color("BLACK")
                    .material("MDF")
                    .build();

            assertThat(calculator.calculate(Set.of(mdf)).cuttingJobs().get(0).getAdditionalInfo())
                    .containsExactlyInAnyOrder("18 mm", "COLOR.BLACK", "MATERIAL.MDF");
        }

        @Test
        void shouldGenerateCorrectWasteDisplayInfo() {
            BoardDto mdf = board(500, 600, 1).toBuilder()
                    .boardThickness(25)
                    .color("RED")
                    .material("MDF")
                    .build();

            SheetWasteDto waste = calculator.calculate(Set.of(mdf), CuttingSettings.ALL_ENABLED)
                    .wasteComponents().get(0);

            assertThat(waste.getCategory()).isEqualTo(ComponentCategoryEnum.SHEET_WASTE.name());
            assertThat(waste.getModel()).isEqualTo("MATERIAL.MDF");
            assertThat(waste.getAdditionalInfo()).containsExactlyInAnyOrder("25 mm", "COLOR.RED");
        }
    }

    @Nested
    class SheetSizeModeTests {

        @Test
        void shouldUseSheetPoolSelectedByMode() {
            BoardDto smallBoard = board(400, 500, 1);

            CuttingCalculationResult full = calculator.calculate(
                    Set.of(smallBoard), CuttingSettings.of(true, false, false, false, WasteSheetSizeMode.FULL));
            CuttingCalculationResult half = calculator.calculate(
                    Set.of(smallBoard), CuttingSettings.of(true, false, false, false, WasteSheetSizeMode.HALF));
            CuttingCalculationResult quarter = calculator.calculate(
                    Set.of(smallBoard), CuttingSettings.of(true, false, false, false, WasteSheetSizeMode.QUARTER));

            assertThat(full.sheetLayouts().get(0).stockSpec())
                    .extracting(spec -> spec.width(), spec -> spec.height())
                    .containsExactly(MAX_SHEET_WIDTH, MAX_SHEET_LENGTH);
            assertThat(half.sheetLayouts().get(0).stockSpec())
                    .extracting(spec -> spec.width(), spec -> spec.height())
                    .containsExactly(HALF_SHEET_WIDTH, MAX_SHEET_LENGTH);
            assertThat(quarter.sheetLayouts().get(0).stockSpec())
                    .extracting(spec -> spec.width(), spec -> spec.height())
                    .containsExactly(HALF_SHEET_WIDTH, HALF_SHEET_LENGTH);
        }

        @Test
        void backwardCompatibleSettingsShouldUseFullSheet() {
            CuttingSettings settings = new CuttingSettings(WasteFilterSettings.DEFAULT, false);

            assertThat(settings.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.FULL);
        }
    }

    @Nested
    class ReferenceFixtureProperties {

        // Zanonimizowane żądanie referencyjne wersjonowane w repozytorium; czytane z classpath,
        // więc test nie zależy od katalogu roboczego JVM ani od katalogów poza checkoutem.
        private static final String REFERENCE_FIXTURE = "cutting/request.sanitized.json";

        @Test
        void shouldPreserveGuillotineLayoutPropertiesForSanitizedReferenceRequest() throws Exception {
            JsonNode request = readReferenceFixture();
            List<BoardDto> boards = fixtureBoards(request.path("panels"));
            JsonNode stock = request.path("stockPanels").path(0);
            int stockWidth = stock.path("width").asInt();
            int stockHeight = stock.path("height").asInt();
            assertCompleteReferenceFixture(boards, stockWidth, stockHeight);
            when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.FULL))
                    .thenReturn(new int[][]{{stockWidth, stockHeight}});

            CuttingCalculationResult result = calculator.calculate(
                    Set.copyOf(boards), CuttingSettings.ALL_ENABLED);

            int expectedPlacementCount = boards.stream().mapToInt(BoardDto::getQuantity).sum();
            long expectedMaterialCount = boards.stream().map(BoardDto::getMaterial).distinct().count();
            assertThat(result.cuttingJobs()).hasSize((int) expectedMaterialCount);
            assertThat(result.wasteComponents()).hasSize((int) expectedMaterialCount);
            assertThat(result.sheetLayouts()).isNotEmpty();
            assertThat(result.sheetLayouts().stream().mapToInt(layout -> layout.placements().size()).sum())
                    .isEqualTo(expectedPlacementCount);

            result.sheetLayouts().forEach(this::assertLayoutProperties);
        }

        private JsonNode readReferenceFixture() throws IOException {
            try (InputStream input = getClass().getClassLoader().getResourceAsStream(REFERENCE_FIXTURE)) {
                if (input == null) {
                    throw new IllegalStateException(
                            "Brak zasobu testowego na classpath: " + REFERENCE_FIXTURE
                                    + " (oczekiwany w src/test/resources)");
                }
                return new ObjectMapper().readTree(input);
            }
        }

        // Strażnik danych wejściowych: pusta lub zubożona fixture spełniłaby asercje układu trywialnie.
        private void assertCompleteReferenceFixture(List<BoardDto> boards, int stockWidth, int stockHeight) {
            assertThat(boards).as("aktywne, prawidłowe pozycje fixture").hasSize(5);
            assertThat(boards.stream().mapToInt(BoardDto::getQuantity).sum())
                    .as("łączna liczba sztuk w fixture").isEqualTo(26);
            assertThat(boards).extracting(BoardDto::getMaterial)
                    .as("materiały w fixture").containsOnly("CHIPBOARD", "MDF");
            assertThat(stockWidth).as("szerokość arkusza z fixture").isEqualTo(2800);
            assertThat(stockHeight).as("wysokość arkusza z fixture").isEqualTo(2070);
        }

        private List<BoardDto> fixtureBoards(JsonNode panels) {
            List<BoardDto> boards = new ArrayList<>();
            panels.forEach(panel -> {
                if (panel.path("enabled").asBoolean() && !panel.path("isInvalid").asBoolean()) {
                    boards.add(BoardDto.builder()
                            .boardName("FIXTURE_" + panel.path("id").asText())
                            .sideX(panel.path("width").asInt())
                            .sideY(panel.path("height").asInt())
                            .quantity(panel.path("count").asInt())
                            .boardThickness(18)
                            .color("FIXTURE")
                            .material(panel.path("material").asText())
                            .build());
                }
            });
            return boards;
        }

        private void assertLayoutProperties(SheetLayout layout) {
            assertThat(layout.usedArea() + layout.freeArea() + layout.kerfArea())
                    .isEqualTo(layout.sheetArea());
            assertThat(layout.cuts()).allSatisfy(cut -> assertThat(cut.length()).isPositive());
            assertThat(layout.placements()).allSatisfy(placement -> {
                assertThat(placement.x()).isGreaterThanOrEqualTo(0);
                assertThat(placement.y()).isGreaterThanOrEqualTo(0);
                assertThat(placement.x() + placement.width()).isLessThanOrEqualTo(layout.stockSpec().width());
                assertThat(placement.y() + placement.height()).isLessThanOrEqualTo(layout.stockSpec().height());
            });
            assertNoOverlaps(layout.placements());
        }

        private void assertNoOverlaps(List<PanelPlacement> placements) {
            for (int leftIndex = 0; leftIndex < placements.size(); leftIndex++) {
                PanelPlacement left = placements.get(leftIndex);
                for (int rightIndex = leftIndex + 1; rightIndex < placements.size(); rightIndex++) {
                    PanelPlacement right = placements.get(rightIndex);
                    boolean separated = left.x() + left.width() <= right.x()
                            || right.x() + right.width() <= left.x()
                            || left.y() + left.height() <= right.y()
                            || right.y() + right.height() <= left.y();
                    assertThat(separated).isTrue();
                }
            }
        }
    }

    @Nested
    class MetadataValidationTests {

        @Test
        void shouldThrowWhenBoardColorMissingForCuttingMetadata() {
            BoardDto invalid = board(500, 600, 1).toBuilder().color(null).build();

            JobServiceException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    JobServiceException.class,
                    () -> calculator.calculate(Set.of(invalid)));

            assertThat(exception.getCode()).isEqualTo("ex.calculation.job.board.metadata.missing");
            assertThat(exception.getLogMessage()).contains("color");
        }

        @Test
        void shouldThrowWhenBoardMaterialMissingForCuttingMetadata() {
            BoardDto invalid = board(500, 600, 1).toBuilder().material(null).build();

            JobServiceException exception = org.junit.jupiter.api.Assertions.assertThrows(
                    JobServiceException.class,
                    () -> calculator.calculate(Set.of(invalid)));

            assertThat(exception.getCode()).isEqualTo("ex.calculation.job.board.metadata.missing");
            assertThat(exception.getLogMessage()).contains("material");
        }
    }
}
