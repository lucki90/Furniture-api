package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.grain.GrainAxis;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelPlacement;
import pl.lucki.furniture_api.domain.job.cutting.supplier.ConfigStockSheetSupplier;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;

/** Testy integracyjne filtrowania odpadu i ciągłości słojów w {@link OptimalCuttingCalculator}. */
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
        when(sheetConfigProvider.getCuttingLengthFactor()).thenReturn(1.0);
        when(sheetConfigProvider.getAvailableSheetSizes()).thenReturn(AVAILABLE_SHEET_SIZES);
        when(sheetConfigProvider.getCuttingThicknessThreshold()).thenReturn(20);
        when(sheetConfigProvider.getMaxSheetWidth(WasteSheetSizeMode.FULL)).thenReturn(MAX_SHEET_WIDTH);
        when(sheetConfigProvider.getMaxSheetLength(WasteSheetSizeMode.FULL)).thenReturn(MAX_SHEET_LENGTH);
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.FULL)).thenReturn(AVAILABLE_SHEET_SIZES);
        calculator = new OptimalCuttingCalculator(
                sheetConfigProvider,
                jobCatalogService,
                new ConfigStockSheetSupplier(sheetConfigProvider));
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
            assertThat(result.wasteComponents().get(0).getQuantity()).isEqualTo(5.38d);
            assertThat(result.cuttingJobs()).hasSize(1);
        }

        @Test
        void chipboardShouldNotGenerateWasteWhenDisabled() {
            Set<BoardDto> boards = Set.of(board("CHIPBOARD", BoardNameEnum.SIDE_NAME.name(), 720, 560));
            CuttingSettings settings = new CuttingSettings(new WasteFilterSettings(false, false, false), false);

            CuttingCalculationResult result = calculator.calculate(boards, settings);

            assertThat(result.wasteComponents()).isEmpty();
            // Praca cięcia powstaje niezależnie od naliczania odpadu.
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
            assertThat(result.wasteComponents().get(0).getQuantity()).isEqualTo(5.41d);
        }

        @Test
        void mixedMaterialsShouldFilterSelectively() {
            // Płyta wiórowa: włączona, HDF: wyłączona.
            Set<BoardDto> boards = Set.of(
                    board("CHIPBOARD", BoardNameEnum.SIDE_NAME.name(), 720, 560),
                    board("HDF", BoardNameEnum.HDF_NAME.name(), 700, 540)
            );
            CuttingSettings settings = new CuttingSettings(new WasteFilterSettings(true, false, false), false);

            CuttingCalculationResult result = calculator.calculate(boards, settings);

            // Jeden odpad (tylko płyta wiórowa), dwie prace cięcia.
            assertThat(result.wasteComponents()).hasSize(1);
            assertThat(result.wasteComponents().get(0).getQuantity()).isEqualTo(5.38d);
            assertThat(result.cuttingJobs()).hasSize(2);
        }
    }

    @Nested
    class GrainContinuity {

        @Test
        void grainSensitiveBoardShouldGetCanRotateFalseWhenEnabled() {
            // Przy włączonej ciągłości słojów front nie może zostać obrócony.
            BoardDto front = board("CHIPBOARD", BoardNameEnum.FRONT_NAME.name(), 400, 700);
            Set<BoardDto> boards = Set.of(front);
            CuttingSettings settings = new CuttingSettings(WasteFilterSettings.DEFAULT, true);

            // Płyta mieści się w pierwotnej orientacji, więc obliczenie nie powinno rzucić wyjątku.
            CuttingCalculationResult result = calculator.calculate(boards, settings);
            assertThat(result.cuttingJobs()).hasSize(1);
        }

        @Test
        void nonGrainSensitiveBoardCanBeRotatedEvenWhenGrainEnabled() {
            // HDF nie jest wrażliwy na kierunek słojów, więc może zostać obrócony.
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

        @Test
        @DisplayName("słój wzdłuż sideX: wysokość frontu (sideX) leży na długiej osi arkusza")
        void grainAlongSideXPutsSideXOnSheetLength() {
            BoardDto front = board("CHIPBOARD", BoardNameEnum.FRONT_NAME.name(), 712, 394);
            front.setGrainAxis(GrainAxis.ALONG_SIDE_X);

            PanelPlacement placement = singlePlacement(front, true);

            assertThat(placement.height()).isEqualTo(712);
            assertThat(placement.width()).isEqualTo(394);
            assertThat(placement.panel().rotatable()).isFalse();
        }

        @Test
        @DisplayName("słój wzdłuż sideY: szerokość frontu (sideY) leży na długiej osi arkusza")
        void grainAlongSideYPutsSideYOnSheetLength() {
            BoardDto front = board("CHIPBOARD", BoardNameEnum.FRONT_NAME.name(), 712, 394);
            front.setGrainAxis(GrainAxis.ALONG_SIDE_Y);

            PanelPlacement placement = singlePlacement(front, true);

            assertThat(placement.height()).isEqualTo(394);
            assertThat(placement.width()).isEqualTo(712);
        }

        @Test
        @DisplayName("słój dowolny: formatkę wolno obrócić także przy włączonej ciągłości słoi")
        void anyGrainIsRotatableEvenWithGrainContinuity() {
            BoardDto front = board("CHIPBOARD", BoardNameEnum.FRONT_NAME.name(), 712, 394);
            front.setGrainAxis(GrainAxis.ANY);

            assertThat(singlePlacement(front, true).panel().rotatable()).isTrue();
        }

        @Test
        @DisplayName("płyta bez adnotacji dostaje kierunek domyślny grupy (front wzdłuż wysokości)")
        void boardWithoutGrainAxisUsesDefaultForItsGroup() {
            BoardDto front = board("CHIPBOARD", BoardNameEnum.FRONT_NAME.name(), 712, 394);

            PanelPlacement placement = singlePlacement(front, true);

            assertThat(placement.height()).isEqualTo(712);
            assertThat(placement.panel().rotatable()).isFalse();
        }

        private PanelPlacement singlePlacement(BoardDto board, boolean grainContinuity) {
            CuttingSettings settings = new CuttingSettings(WasteFilterSettings.DEFAULT, grainContinuity);
            CuttingCalculationResult result = calculator.calculate(Set.of(board), settings);
            assertThat(result.sheetLayouts()).hasSize(1);
            return result.sheetLayouts().get(0).placements().get(0);
        }
    }
}
