package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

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
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;

/**
 * Integration tests for waste filtering and grain-continuity in OptimalCuttingCalculator.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class WasteFilterIntegrationTest {

    private static final int MAX_SHEET_WIDTH = 2070;
    private static final int MAX_SHEET_LENGTH = 2800;
    private static final int HALF_SHEET_WIDTH = 1035;
    private static final int HALF_SHEET_LENGTH = 1400;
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
        when(sheetConfigProvider.getMmInMeter()).thenReturn(1000);
        when(sheetConfigProvider.getCuttingLengthFactor()).thenReturn(0.55);
        when(sheetConfigProvider.getAvailableSheetSizes()).thenReturn(AVAILABLE_SHEET_SIZES);
        when(sheetConfigProvider.getCuttingThicknessThreshold()).thenReturn(20);
        when(sheetConfigProvider.getMaxSheetWidth(WasteSheetSizeMode.FULL)).thenReturn(MAX_SHEET_WIDTH);
        when(sheetConfigProvider.getMaxSheetLength(WasteSheetSizeMode.FULL)).thenReturn(MAX_SHEET_LENGTH);
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.FULL)).thenReturn(AVAILABLE_SHEET_SIZES);
        calculator = new OptimalCuttingCalculator(sheetConfigProvider, jobCatalogService);
    }

    private BoardDto board(String material, String boardName, int sideX, int sideY) {
        return BoardDto.builder()
                .material(material)
                .boardName(boardName)
                .sideX(sideX)
                .sideY(sideY)
                .boardThickness(18)
                .color("WHITE")
                .quantity(1)
                .build();
    }

    @Nested
    class WasteFiltering {

        @Test
        void chipboardShouldGenerateWasteWhenEnabled() {
            Set<BoardDto> boards = Set.of(board("CHIPBOARD", BoardNameEnum.SIDE_NAME.name(), 720, 560));
            CuttingSettings settings = new CuttingSettings(new WasteFilterSettings(true, false, false), false);

            CuttingCalculationResult result = calculator.calculate(boards, settings);

            assertThat(result.wasteComponents()).hasSize(1);
            assertThat(result.cuttingJobs()).hasSize(1);
        }

        @Test
        void chipboardShouldNotGenerateWasteWhenDisabled() {
            Set<BoardDto> boards = Set.of(board("CHIPBOARD", BoardNameEnum.SIDE_NAME.name(), 720, 560));
            CuttingSettings settings = new CuttingSettings(new WasteFilterSettings(false, false, false), false);

            CuttingCalculationResult result = calculator.calculate(boards, settings);

            assertThat(result.wasteComponents()).isEmpty();
            // Cutting job still generated regardless
            assertThat(result.cuttingJobs()).hasSize(1);
        }

        @Test
        void hdfShouldNotGenerateWasteByDefault() {
            Set<BoardDto> boards = Set.of(board("HDF", BoardNameEnum.HDF_NAME.name(), 700, 540));
            CuttingSettings settings = CuttingSettings.DEFAULT;

            CuttingCalculationResult result = calculator.calculate(boards, settings);

            assertThat(result.wasteComponents()).isEmpty();
        }

        @Test
        void hdfShouldGenerateWasteWhenExplicitlyEnabled() {
            Set<BoardDto> boards = Set.of(board("HDF", BoardNameEnum.HDF_NAME.name(), 700, 540));
            CuttingSettings settings = new CuttingSettings(new WasteFilterSettings(true, true, false), false);

            CuttingCalculationResult result = calculator.calculate(boards, settings);

            assertThat(result.wasteComponents()).hasSize(1);
        }

        @Test
        void mixedMaterialsShouldFilterSelectively() {
            // chipboard: enabled, HDF: disabled
            Set<BoardDto> boards = Set.of(
                    board("CHIPBOARD", BoardNameEnum.SIDE_NAME.name(), 720, 560),
                    board("HDF", BoardNameEnum.HDF_NAME.name(), 700, 540)
            );
            CuttingSettings settings = new CuttingSettings(new WasteFilterSettings(true, false, false), false);

            CuttingCalculationResult result = calculator.calculate(boards, settings);

            // 1 waste (chipboard only), 2 cutting jobs
            assertThat(result.wasteComponents()).hasSize(1);
            assertThat(result.cuttingJobs()).hasSize(2);
        }
    }

    @Nested
    class GrainContinuity {

        @Test
        void grainSensitiveBoardShouldGetCanRotateFalseWhenEnabled() {
            // When grain continuity is on, fronts (FRONT_NAME) should not be rotated.
            // We test this indirectly: a board that can only fit in one orientation should
            // still be packed successfully.
            BoardDto front = board("CHIPBOARD", BoardNameEnum.FRONT_NAME.name(), 400, 700);
            Set<BoardDto> boards = Set.of(front);
            CuttingSettings settings = new CuttingSettings(WasteFilterSettings.DEFAULT, true);

            // Should not throw — board can fit in original orientation
            CuttingCalculationResult result = calculator.calculate(boards, settings);
            assertThat(result.cuttingJobs()).hasSize(1);
        }

        @Test
        void nonGrainSensitiveBoardCanBeRotatedEvenWhenGrainEnabled() {
            // HDF board with grain continuity enabled — HDF is not grain sensitive → can rotate
            BoardDto hdf = board("HDF", BoardNameEnum.HDF_NAME.name(), 540, 700);
            Set<BoardDto> boards = Set.of(hdf);
            CuttingSettings settings = new CuttingSettings(WasteFilterSettings.ALL_ENABLED, true);

            CuttingCalculationResult result = calculator.calculate(boards, settings);
            assertThat(result.cuttingJobs()).hasSize(1);
        }

        @Test
        void grainContinuityDisabledAllowsRotation() {
            BoardDto front = board("CHIPBOARD", BoardNameEnum.FRONT_NAME.name(), 400, 700);
            Set<BoardDto> boards = Set.of(front);
            CuttingSettings settings = new CuttingSettings(WasteFilterSettings.DEFAULT, false);

            CuttingCalculationResult result = calculator.calculate(boards, settings);
            assertThat(result.cuttingJobs()).hasSize(1);
        }
    }
}
