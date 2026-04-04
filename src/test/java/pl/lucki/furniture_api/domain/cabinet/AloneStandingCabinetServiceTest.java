package pl.lucki.furniture_api.domain.cabinet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.BoardService;
import pl.lucki.furniture_api.domain.board.merge.BoardMergeService;
import pl.lucki.furniture_api.domain.board.pricing.BoardPricingService;
import pl.lucki.furniture_api.domain.board.validation.CabinetRequestValidator;
import pl.lucki.furniture_api.domain.component.ComponentService;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.model.StandardComponentDto;
import pl.lucki.furniture_api.domain.job.JobService;
import pl.lucki.furniture_api.domain.job.cutting.CuttingCalculationResult;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.job.cutting.SheetWasteDto;
import pl.lucki.furniture_api.domain.job.milling.MillingDto;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.support.TestMaterialRequestFactory;

/**
 * Unit tests for AloneStandingCabinetService — agregacja kosztów szafek, separacja odpadu blachy, fallback ustawień
 * cięcia.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AloneStandingCabinetService")
class AloneStandingCabinetServiceTest {

    @Mock
    private PriceCatalogFacade priceCatalogFacade;
    @Mock
    private BoardService boardService;
    @Mock
    private BoardMergeService boardMergeService;
    @Mock
    private BoardPricingService boardPricingService;
    @Mock
    private ComponentService componentService;
    @Mock
    private JobService jobService;
    @Mock
    private OptimalCuttingCalculator optimalCuttingCalculator;
    @Mock
    private CabinetRequestValidator cabinetRequestValidator;
    @Mock
    private UserSettingsService userSettingsService;

    @InjectMocks
    private AloneStandingCabinetService service;

    // ─── helpers ─────────────────────────────────────────────────────────────

    private CabinetRequest basicRequest() {
        return CabinetRequest.builder()
                .width(600).height(720).depth(560)
                .materialRequest(TestMaterialRequestFactory.defaults())
                .build();
    }

    private UserSettingsResponse defaultUserSettings() {
        return UserSettingsResponse.builder()
                .wasteChipboardEnabled(true)
                .wasteHdfEnabled(false)
                .wasteMdfEnabled(false)
                .grainContinuityEnabled(false)
                .build();
    }

    private BoardDto boardWithPrice(BigDecimal totalPrice) {
        BoardDto b = BoardDto.builder()
                .material("CHIPBOARD")
                .color("WHITE")
                .boardThickness(18)
                .sideX(500)
                .sideY(700)
                .quantity(1)
                .build();
        b.setTotalPrice(totalPrice);
        return b;
    }

    private StandardComponentDto componentWithPrice(String category, BigDecimal totalPrice) {
        StandardComponentDto c = StandardComponentDto.builder()
                .category(category)
                .model("model-" + category)
                .build();
        c.setTotalPrice(totalPrice);
        return c;
    }

    private SheetWasteDto wasteWithPrice(BigDecimal totalPrice) {
        SheetWasteDto w = SheetWasteDto.builder()
                .category("WASTE")
                .model("CHIPBOARD_WASTE")
                .build();
        w.setTotalPrice(totalPrice);
        return w;
    }

    private MillingDto jobWithPrice(BigDecimal totalPrice) {
        MillingDto j = MillingDto.builder()
                .category("JOB")
                .type("MILLING")
                .build();
        j.setTotalPrice(totalPrice);
        return j;
    }

    // ── calculate(single) ────────────────────────────────────────────────────

    @Nested
    @DisplayName("calculate(CabinetRequest) — pojedyncza szafka")
    class SingleCalculateTests {

        private Set<BoardDto> boardSet;
        private Set<ComponentDto> componentSet;
        private Set<JobDto> jobSet;

        @BeforeEach
        void setUpSingleMocks() {
            BoardDto board = boardWithPrice(new BigDecimal("100.00"));
            boardSet = new TreeSet<>(Set.of(board));

            StandardComponentDto component = componentWithPrice("HINGE", new BigDecimal("30.00"));
            SheetWasteDto waste = wasteWithPrice(new BigDecimal("10.00"));
            componentSet = new TreeSet<>();
            componentSet.add(component);
            componentSet.add(waste);

            MillingDto job = jobWithPrice(new BigDecimal("20.00"));
            jobSet = new TreeSet<>(Set.of(job));

            when(boardService.getAllBoards(any(), any(), any())).thenReturn(boardSet);
            when(componentService.getAllComponents(any(), any(), any(), any())).thenReturn(componentSet);
            when(jobService.getAllJobs(any(), any(), any(), any(), any(), any())).thenReturn(jobSet);
            when(userSettingsService.getSettings()).thenReturn(defaultUserSettings());
        }

        @Test
        @DisplayName("boardTotalCost = suma totalPrice wszystkich płyt")
        void boardTotalCost_equalsSumOfBoardPrices() {
            CabinetResponse result = service.calculate(basicRequest());
            assertThat(result.getBoardTotalCost()).isEqualByComparingTo("100.00");
        }

        @Test
        @DisplayName("componentTotalCost = suma komponentów (bez SheetWasteDto)")
        void componentTotalCost_excludesSheetWaste() {
            CabinetResponse result = service.calculate(basicRequest());
            assertThat(result.getComponentTotalCost()).isEqualByComparingTo("30.00");
        }

        @Test
        @DisplayName("wasteTotalCost = suma SheetWasteDto (odpad arkusza)")
        void wasteTotalCost_containsOnlySheetWaste() {
            CabinetResponse result = service.calculate(basicRequest());
            assertThat(result.getWasteTotalCost()).isEqualByComparingTo("10.00");
        }

        @Test
        @DisplayName("jobTotalCost = suma wszystkich jobów")
        void jobTotalCost_equalsSumOfJobPrices() {
            CabinetResponse result = service.calculate(basicRequest());
            assertThat(result.getJobTotalCost()).isEqualByComparingTo("20.00");
        }

        @Test
        @DisplayName("summaryCosts = boardTotal + componentTotal + wasteTotal + jobTotal")
        void summaryCosts_isSumOfAllCosts() {
            // 100 + 30 + 10 + 20 = 160.00
            CabinetResponse result = service.calculate(basicRequest());
            assertThat(result.getSummaryCosts()).isEqualByComparingTo("160.00");
        }

        @Test
        @DisplayName("Walidator jest wywoływany na początku")
        void validatorIsCalled() {
            service.calculate(basicRequest());
            verify(cabinetRequestValidator).validate(any(CabinetRequest.class));
        }

        @Test
        @DisplayName("SheetWasteDto jest w zbiorze komponentów odpowiedzi")
        void sheetWasteAppearsInComponentsSet() {
            CabinetResponse result = service.calculate(basicRequest());
            boolean hasWaste = result.getComponents().stream()
                    .anyMatch(SheetWasteDto.class::isInstance);
            assertThat(hasWaste).isTrue();
        }
    }

    // ── calculate(List) — pusta lista ───────────────────────────────────────

    @Nested
    @DisplayName("calculate(List<CabinetRequest>) — lista szafek")
    @MockitoSettings(strictness = Strictness.LENIENT)
    class ListCalculateTests {

        @BeforeEach
        void setUpListMocks() {
            when(userSettingsService.getSettings()).thenReturn(defaultUserSettings());
            when(optimalCuttingCalculator.calculate(any(), any())).thenReturn(CuttingCalculationResult.empty());
            when(boardMergeService.sumDuplicates(any(), any())).thenAnswer(inv -> inv.getArgument(1));
            when(componentService.sumDuplicates(any(), any())).thenAnswer(inv -> inv.getArgument(1));
            when(jobService.sumDuplicates(any(), any())).thenAnswer(inv -> inv.getArgument(1));
        }

        @Test
        @DisplayName("Pusta lista — wszystkie koszty = 0.00")
        void emptyList_allCostsZero() {
            CabinetResponse result = service.calculate(List.of());

            assertThat(result.getBoardTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getComponentTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getWasteTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getJobTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getSummaryCosts()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Pusta lista — globalny kalkulator cięcia wywoływany z pustym zestawem płyt")
        void emptyList_globalCuttingCalculatorCalled() {
            service.calculate(List.of());
            verify(optimalCuttingCalculator).calculate(any(), any());
        }

        @Test
        @DisplayName("Pusta lista — assignPrices wywoływane (z pustym zestawem)")
        void emptyList_assignPricesCalled() {
            service.calculate(List.of());
            verify(boardPricingService).assignPrices(any(), any());
        }
    }

    // ── buildCuttingSettings — fallback ─────────────────────────────────────

    @Nested
    @DisplayName("buildCuttingSettings() — fallback przy braku ustawień użytkownika")
    @MockitoSettings(strictness = Strictness.LENIENT)
    class CuttingSettingsFallbackTests {

        @BeforeEach
        void setUpFallbackMocks() {
            // Wszystkie dependency na calculate(single) muszą być skonfigurowane
            when(boardService.getAllBoards(any(), any(), any())).thenReturn(new TreeSet<>());
            when(componentService.getAllComponents(any(), any(), any(), any())).thenReturn(new TreeSet<>());
            when(jobService.getAllJobs(any(), any(), any(), any(), any(), any())).thenReturn(new TreeSet<>());
        }

        @Test
        @DisplayName("UserSettingsService rzuca wyjątek — używa CuttingSettings.DEFAULT bez propagacji wyjątku")
        void settingsException_fallsBackToDefault_noExceptionPropagated() {
            when(userSettingsService.getSettings()).thenThrow(new RuntimeException("DB unavailable"));

            // Nie powinno rzucić wyjątku — fallback do DEFAULT
            org.assertj.core.api.Assertions.assertThatNoException()
                    .isThrownBy(() -> service.calculate(basicRequest()));
        }

        @Test
        @DisplayName("Normalne działanie — UserSettingsService wywoływany")
        void normalOperation_userSettingsServiceCalled() {
            when(userSettingsService.getSettings()).thenReturn(defaultUserSettings());

            service.calculate(basicRequest());

            verify(userSettingsService).getSettings();
        }
    }
}
