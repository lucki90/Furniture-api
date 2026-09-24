package pl.lucki.furniture_api.domain.job.cutting;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.PlacementDto;
import pl.lucki.furniture_api.api.cutting.dto.CuttingLayoutResponse.SheetDto;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.job.cutting.model.CutNode;
import pl.lucki.furniture_api.domain.job.cutting.model.SheetLayout;
import pl.lucki.furniture_api.domain.job.cutting.supplier.ConfigStockSheetSupplier;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;
import pl.lucki.furniture_api.infrastructure.service.job.JobCatalogService;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

/** Regresyjny kontrakt geometrii i metryk layoutu, niezależny od wybranej heurystyki. */
@ExtendWith(MockitoExtension.class)
class CuttingLayoutKerfPropertiesTest {

    private static final int SHEET_WIDTH = 2070;
    private static final int SHEET_HEIGHT = 2800;

    @Mock
    private SheetConfigProvider sheetConfigProvider;

    @Mock
    private JobCatalogService jobCatalogService;

    @Mock
    private UserSettingsService userSettingsService;

    private OptimalCuttingCalculator calculator;
    private CuttingLayoutService service;

    @BeforeEach
    void setUp() {
        when(sheetConfigProvider.getMmInMeter()).thenReturn(1000);
        when(sheetConfigProvider.getCuttingLengthFactor()).thenReturn(1.0);
        when(sheetConfigProvider.getCuttingThicknessThreshold()).thenReturn(20);
        when(sheetConfigProvider.getAvailableSheetSizes(WasteSheetSizeMode.FULL))
                .thenReturn(new int[][]{{SHEET_WIDTH, SHEET_HEIGHT}});

        calculator = spy(new OptimalCuttingCalculator(
                sheetConfigProvider,
                jobCatalogService,
                new ConfigStockSheetSupplier(sheetConfigProvider)));
        service = new CuttingLayoutService(calculator, userSettingsService);
    }

    @ParameterizedTest(name = "rzaz {0} mm")
    @ValueSource(ints = {3, 5})
    void shouldPreserveLayoutPropertiesAndApiBalancesForEachKerf(int kerfMm) {
        List<BoardDto> boards = controlledFixture();
        when(userSettingsService.getSettings()).thenReturn(settings(kerfMm));
        AtomicReference<CuttingCalculationResult> capturedCalculation = new AtomicReference<>();
        doAnswer(invocation -> {
            CuttingCalculationResult result = (CuttingCalculationResult) invocation.callRealMethod();
            capturedCalculation.set(result);
            return result;
        }).when(calculator).calculate(any(), any(CuttingSettings.class));

        CuttingLayoutResponse response = service.calculate(boards);

        assertExactRequestedQuantities(boards, response);
        assertApiGeometryAndBalances(response, kerfMm);
        assertTreeAreaBalances(capturedCalculation.get().sheetLayouts(), kerfMm);
    }

    private List<BoardDto> controlledFixture() {
        return List.of(
                board("SIDE_NAME", 718, 476, 6),
                board("FRONT_NAME", 712, 394, 3),
                board("SHELF_NAME", 474, 363, 3),
                board("TOP_WREATH_NAME", 100, 390, 6));
    }

    private BoardDto board(String name, int sideX, int sideY, int quantity) {
        return BoardDto.builder()
                .boardName(name)
                .boardNameLabel(name)
                .sideX(sideX)
                .sideY(sideY)
                .quantity(quantity)
                .boardThickness(18)
                .color("WHITE")
                .material("CHIPBOARD")
                .build();
    }

    private UserSettingsResponse settings(int kerfMm) {
        return UserSettingsResponse.builder()
                .wasteChipboardEnabled(true)
                .wasteHdfEnabled(true)
                .wasteMdfEnabled(true)
                .grainContinuityEnabled(true)
                .defaultSheetSizeMode(WasteSheetSizeMode.FULL.name())
                .cuttingKerfMm(kerfMm)
                .cuttingOptimizationPriority(OptimizationPriority.LEAST_WASTE.name())
                .build();
    }

    private void assertExactRequestedQuantities(List<BoardDto> boards, CuttingLayoutResponse response) {
        Map<String, Long> expected = boards.stream().collect(toMap(
                BoardDto::getBoardName,
                board -> (long) board.getQuantity(),
                Long::sum,
                LinkedHashMap::new));
        Map<String, Long> actual = response.sheets().stream()
                .flatMap(sheet -> sheet.placements().stream())
                .map(PlacementDto::boardRef)
                .collect(groupingBy(identity(), LinkedHashMap::new, counting()));

        assertThat(actual).containsExactlyInAnyOrderEntriesOf(expected);
    }

    private void assertApiGeometryAndBalances(CuttingLayoutResponse response, int kerfMm) {
        assertThat(response.sheets()).isNotEmpty();
        response.sheets().forEach(sheet -> {
            assertThat(sheet.kerfMm()).isEqualTo(kerfMm);
            assertThat(sheet.kerfAreaMm2()).isEqualTo(
                    sheet.cuts().stream().mapToLong(cut -> (long) cut.length() * kerfMm).sum());
            assertThat(sheet.wasteAreaMm2()).isEqualTo(
                    sheet.offcuts().stream().mapToLong(CuttingLayoutResponse.OffcutDto::areaMm2).sum());
            assertThat(sheet.utilization()).isCloseTo(
                    (double) sheet.usedAreaMm2() / ((long) sheet.width() * sheet.height()), within(1.0e-12));
            assertPlacementsInsideSheetAndDisjoint(sheet);
        });

        assertThat(response.sheetCount()).isEqualTo(response.sheets().size());
        assertThat(response.totalCutLengthMm())
                .isEqualTo(response.sheets().stream().mapToLong(SheetDto::cutLengthMm).sum());
        assertThat(response.totalCutCount())
                .isEqualTo(response.sheets().stream().mapToInt(SheetDto::cutCount).sum());
        assertThat(response.totalSheetAreaMm2())
                .isEqualTo(response.sheets().stream().mapToLong(
                        sheet -> (long) sheet.width() * sheet.height()).sum());
        assertThat(response.totalUsedAreaMm2())
                .isEqualTo(response.sheets().stream().mapToLong(SheetDto::usedAreaMm2).sum());
        assertThat(response.totalWasteAreaMm2())
                .isEqualTo(response.sheets().stream().mapToLong(SheetDto::wasteAreaMm2).sum());
        assertThat(response.totalKerfAreaMm2())
                .isEqualTo(response.sheets().stream().mapToLong(SheetDto::kerfAreaMm2).sum());
        assertThat(response.utilization()).isCloseTo(
                (double) response.totalUsedAreaMm2() / response.totalSheetAreaMm2(), within(1.0e-12));
    }

    private void assertPlacementsInsideSheetAndDisjoint(SheetDto sheet) {
        assertThat(sheet.placements()).allSatisfy(placement -> {
            assertThat(placement.x()).isGreaterThanOrEqualTo(0);
            assertThat(placement.y()).isGreaterThanOrEqualTo(0);
            assertThat(placement.x() + placement.width()).isLessThanOrEqualTo(sheet.width());
            assertThat(placement.y() + placement.height()).isLessThanOrEqualTo(sheet.height());
        });
        for (int leftIndex = 0; leftIndex < sheet.placements().size(); leftIndex++) {
            PlacementDto left = sheet.placements().get(leftIndex);
            for (int rightIndex = leftIndex + 1; rightIndex < sheet.placements().size(); rightIndex++) {
                PlacementDto right = sheet.placements().get(rightIndex);
                boolean separated = left.x() + left.width() <= right.x()
                        || right.x() + right.width() <= left.x()
                        || left.y() + left.height() <= right.y()
                        || right.y() + right.height() <= left.y();
                assertThat(separated).isTrue();
            }
        }
    }

    private void assertTreeAreaBalances(List<SheetLayout> layouts, int kerfMm) {
        layouts.forEach(layout -> {
            List<CutNode> leaves = new ArrayList<>();
            layout.root().collectLeaves(leaves);
            long freeLeafArea = leaves.stream()
                    .filter(CutNode::isFree)
                    .mapToLong(CutNode::area)
                    .sum();
            long occupiedLeafArea = leaves.stream()
                    .filter(leaf -> !leaf.isFree())
                    .mapToLong(CutNode::area)
                    .sum();
            long occupiedLeafSlack = occupiedLeafArea - layout.usedArea();

            assertThat(layout.kerfMm()).isEqualTo(kerfMm);
            assertThat(layout.kerfArea()).isEqualTo(
                    layout.cuts().stream().mapToLong(cut -> (long) cut.length() * kerfMm).sum());
            assertThat(freeLeafArea).isEqualTo(layout.freeArea());
            assertThat(occupiedLeafSlack).isGreaterThanOrEqualTo(0);
            assertThat(layout.usedArea() + occupiedLeafSlack + freeLeafArea + layout.kerfArea())
                    .isEqualTo(layout.sheetArea());
        });
    }
}
