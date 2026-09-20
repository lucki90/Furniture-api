package pl.lucki.furniture_api.domain.job.cutting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.job.cutting.model.CutAxis;
import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;
import pl.lucki.furniture_api.domain.job.cutting.model.CutSegment;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelPlacement;
import pl.lucki.furniture_api.domain.job.cutting.model.PanelSpec;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetOrigin;
import pl.lucki.furniture_api.domain.job.cutting.model.StockSheetSpec;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

@ExtendWith(MockitoExtension.class)
class CuttingLayoutServiceTest {

    @Mock
    private OptimalCuttingCalculator cuttingCalculator;

    @Mock
    private UserSettingsService userSettingsService;

    private CuttingLayoutService service;

    @BeforeEach
    void setUp() {
        service = new CuttingLayoutService(cuttingCalculator, userSettingsService);
    }

    @Test
    void shouldUseCurrentSettingsAndMapCompleteLayout() {
        BoardDto board = BoardDto.builder()
                .boardName("SIDE_NAME")
                .boardNameLabel("Bok")
                .sideX(400)
                .sideY(500)
                .quantity(1)
                .boardThickness(18)
                .color("WHITE")
                .material("CHIPBOARD")
                .build();
        when(userSettingsService.getSettings()).thenReturn(userSettings());
        SheetLayout layout = layout();
        when(cuttingCalculator.calculate(any(), any(CuttingSettings.class)))
                .thenReturn(new CuttingCalculationResult(List.of(), List.of(), List.of(layout)));

        CuttingLayoutResponse response = service.calculate(List.of(board));

        ArgumentCaptor<CuttingSettings> settingsCaptor = ArgumentCaptor.forClass(CuttingSettings.class);
        verify(cuttingCalculator).calculate(eq(Set.of(board)), settingsCaptor.capture());
        CuttingSettings settings = settingsCaptor.getValue();
        assertThat(settings.wasteFilter()).isEqualTo(new WasteFilterSettings(true, false, true));
        assertThat(settings.grainContinuityEnabled()).isTrue();
        assertThat(settings.sheetSizeMode()).isEqualTo(WasteSheetSizeMode.QUARTER);
        assertThat(settings.kerfMm()).isEqualTo(5);
        assertThat(settings.optimizationPriority()).isEqualTo(OptimizationPriority.FEWEST_CUTS);

        assertThat(response.sheetCount()).isEqualTo(1);
        assertThat(response.totalCutLengthMm()).isEqualTo(2000);
        assertThat(response.totalCutCount()).isEqualTo(1);
        assertThat(response.totalSheetAreaMm2()).isEqualTo(2_000_000);
        assertThat(response.totalUsedAreaMm2()).isEqualTo(200_000);
        assertThat(response.totalWasteAreaMm2()).isEqualTo(1_210_000);
        assertThat(response.totalKerfAreaMm2()).isEqualTo(6_000);
        assertThat(response.utilization()).isEqualTo(0.1);
        assertThat(response.sheets()).singleElement().satisfies(sheet -> {
            assertThat(sheet.index()).isEqualTo(1);
            assertThat(sheet.width()).isEqualTo(1000);
            assertThat(sheet.height()).isEqualTo(2000);
            assertThat(sheet.material()).isEqualTo("CHIPBOARD");
            assertThat(sheet.placements()).singleElement()
                    .extracting(placement -> placement.boardRef(), placement -> placement.label())
                    .containsExactly("SIDE_NAME", "Bok");
            assertThat(sheet.cuts()).singleElement()
                    .extracting(cut -> cut.axis(), cut -> cut.length())
                    .containsExactly("SPLIT_X", 2000);
            assertThat(sheet.offcuts()).extracting(CuttingLayoutResponse.OffcutDto::useful)
                    .containsExactly(true, false);
        });
    }

    @Test
    void shouldReturnZeroSumsForEmptyCalculation() {
        when(userSettingsService.getSettings()).thenReturn(userSettings());
        when(cuttingCalculator.calculate(any(), any(CuttingSettings.class)))
                .thenReturn(CuttingCalculationResult.empty());

        CuttingLayoutResponse response = service.calculate(List.of());

        assertThat(response.sheets()).isEmpty();
        assertThat(response.sheetCount()).isZero();
        assertThat(response.totalSheetAreaMm2()).isZero();
        assertThat(response.utilization()).isZero();
    }

    private UserSettingsResponse userSettings() {
        return UserSettingsResponse.builder()
                .wasteChipboardEnabled(true)
                .wasteHdfEnabled(false)
                .wasteMdfEnabled(true)
                .grainContinuityEnabled(true)
                .defaultSheetSizeMode("QUARTER")
                .cuttingKerfMm(5)
                .cuttingOptimizationPriority("FEWEST_CUTS")
                .build();
    }

    private SheetLayout layout() {
        StockSheetSpec stock = new StockSheetSpec(
                1000, 2000, "CHIPBOARD", "WHITE", 18, 1, SheetOrigin.NEW_SHEET);
        PanelSpec panel = new PanelSpec(400, 500, true, "SIDE_NAME", "Bok");
        PanelPlacement placement = new PanelPlacement(panel, 0, 0, false);
        CutSegment cut = new CutSegment(CutAxis.SPLIT_X, 400, 0, 2000, 0);
        CutNode useful = freeNode(400, 0, 600, 2000);
        CutNode waste = freeNode(0, 500, 100, 100);

        SheetLayout layout = mock(SheetLayout.class);
        when(layout.stockSpec()).thenReturn(stock);
        when(layout.kerfMm()).thenReturn(3);
        when(layout.placements()).thenReturn(List.of(placement));
        when(layout.cuts()).thenReturn(List.of(cut));
        when(layout.freeRectangles()).thenReturn(List.of(useful, waste));
        when(layout.sheetArea()).thenReturn(2_000_000L);
        when(layout.usedArea()).thenReturn(200_000L);
        when(layout.freeArea()).thenReturn(1_210_000L);
        when(layout.kerfArea()).thenReturn(6_000L);
        when(layout.cutLength()).thenReturn(2_000L);
        when(layout.cutCount()).thenReturn(1);
        when(layout.utilization()).thenReturn(0.1);
        return layout;
    }

    private CutNode freeNode(int x, int y, int width, int height) {
        CutNode node = mock(CutNode.class);
        when(node.x()).thenReturn(x);
        when(node.y()).thenReturn(y);
        when(node.width()).thenReturn(width);
        when(node.height()).thenReturn(height);
        when(node.area()).thenReturn((long) width * height);
        return node;
    }
}
