package pl.lucki.furniture_api.domain.cabinet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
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
import pl.lucki.furniture_api.domain.job.cutting.CuttingDto;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.job.cutting.SheetWasteDto;
import pl.lucki.furniture_api.domain.job.milling.MillingDto;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.support.TestMaterialRequestFactory;
import org.mockito.ArgumentCaptor;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.SideGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;

@ExtendWith(MockitoExtension.class)
@DisplayName("AloneStandingCabinetService")
class AloneStandingCabinetServiceTest {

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

    private CabinetRequest basicRequest() {
        return CabinetRequest.builder()
                .width(600)
                .height(720)
                .depth(560)
                .materialRequest(TestMaterialRequestFactory.defaults())
                .build();
    }

    private UserSettingsResponse defaultUserSettings() {
        return UserSettingsResponse.builder()
                .wasteChipboardEnabled(true)
                .wasteHdfEnabled(false)
                .wasteMdfEnabled(false)
                .grainContinuityEnabled(false)
                .defaultSheetSizeMode("FULL")
                .build();
    }

    private BoardDto boardWithPrice(String boardName, int sideX, int sideY, BigDecimal totalPrice) {
        BoardDto board = BoardDto.builder()
                .material("CHIPBOARD")
                .color("WHITE")
                .boardThickness(18)
                .boardName(boardName)
                .sideX(sideX)
                .sideY(sideY)
                .quantity(1)
                .build();
        board.setTotalPrice(totalPrice);
        return board;
    }

    private StandardComponentDto componentWithPrice(String model, BigDecimal totalPrice) {
        StandardComponentDto component = StandardComponentDto.builder()
                .category("HINGE")
                .model(model)
                .build();
        component.setTotalPrice(totalPrice);
        return component;
    }

    private SheetWasteDto wasteWithPrice(String model, BigDecimal totalPrice) {
        SheetWasteDto waste = SheetWasteDto.builder()
                .category("WASTE")
                .model(model)
                .build();
        waste.setTotalPrice(totalPrice);
        return waste;
    }

    private MillingDto jobWithPrice(String type, BigDecimal totalPrice) {
        MillingDto job = MillingDto.builder()
                .category("JOB")
                .type(type)
                .build();
        job.setTotalPrice(totalPrice);
        return job;
    }

    private CuttingDto cuttingJobWithPrice(String type, BigDecimal totalPrice) {
        CuttingDto cuttingJob = CuttingDto.builder()
                .category("JOB")
                .type(type)
                .material("CHIPBOARD")
                .color("WHITE")
                .thickness(18)
                .build();
        cuttingJob.setTotalPrice(totalPrice);
        return cuttingJob;
    }

    private Set<BoardDto> mergeBoards(Set<BoardDto> newBoards, Set<BoardDto> existingBoards) {
        Set<BoardDto> merged = new TreeSet<>(existingBoards);
        merged.addAll(newBoards);
        return merged;
    }

    private Set<ComponentDto> mergeComponents(Set<ComponentDto> newComponents, Set<ComponentDto> existingComponents) {
        Set<ComponentDto> merged = new TreeSet<>(existingComponents);
        merged.addAll(newComponents);
        return merged;
    }

    private Set<JobDto> mergeJobs(Set<JobDto> newJobs, Set<JobDto> existingJobs) {
        Set<JobDto> merged = new TreeSet<>(existingJobs);
        merged.addAll(newJobs);
        return merged;
    }

    @Nested
    @DisplayName("calculate(CabinetRequest)")
    class SingleCalculateTests {

        @BeforeEach
        void setUpSingleMocks() {
            Set<BoardDto> boards = new TreeSet<>(Set.of(boardWithPrice("BOARD", 500, 700, new BigDecimal("100.00"))));
            Set<ComponentDto> components = new TreeSet<>();
            components.add(componentWithPrice("HINGE_A", new BigDecimal("30.00")));
            components.add(wasteWithPrice("LOCAL_WASTE", new BigDecimal("10.00")));
            Set<JobDto> jobs = new TreeSet<>(Set.of(jobWithPrice("MILLING_A", new BigDecimal("20.00"))));

            when(boardService.getAllBoards(any(), any(), any())).thenReturn(boards);
            when(componentService.getAllComponents(any(), any(), any(), any())).thenReturn(components);
            when(jobService.getAllJobs(any(), any(), any(), any(), any(), any())).thenReturn(jobs);
            when(userSettingsService.getSettings()).thenReturn(defaultUserSettings());
        }

        @Test
        @DisplayName("Should calculate totals for a single cabinet")
        void shouldCalculateTotalsForSingleCabinet() {
            CabinetResponse result = service.calculate(basicRequest());

            assertThat(result.getBoardTotalCost()).isEqualByComparingTo("100.00");
            assertThat(result.getComponentTotalCost()).isEqualByComparingTo("30.00");
            assertThat(result.getWasteTotalCost()).isEqualByComparingTo("10.00");
            assertThat(result.getJobTotalCost()).isEqualByComparingTo("20.00");
            assertThat(result.getSummaryCosts()).isEqualByComparingTo("160.00");
        }

        @Test
        @DisplayName("Should validate request before calculation")
        void shouldValidateRequestBeforeCalculation() {
            service.calculate(basicRequest());

            verify(cabinetRequestValidator).validate(any(CabinetRequest.class));
        }

        @Test
        @DisplayName("kierunek słoja: nadpisanie projektu, potem ustawienia użytkownika, potem domyślne")
        void shouldResolveGrainDirectionsBeforeBoardCalculation() {
            UserSettingsResponse settings = defaultUserSettings();
            settings.setFrontGrainDirection(FrontGrainDirectionEnum.ALONG_HEIGHT);
            settings.setSideGrainDirection(SideGrainDirectionEnum.ANY);
            when(userSettingsService.getSettings()).thenReturn(settings);
            CabinetRequest request = basicRequest();
            request.setGrainDirections(new GrainDirections(FrontGrainDirectionEnum.ALONG_WIDTH, null, null));

            service.calculate(request);

            ArgumentCaptor<CabinetRequest> captor = ArgumentCaptor.forClass(CabinetRequest.class);
            verify(boardService).getAllBoards(captor.capture(), any(), any());
            assertThat(captor.getValue().getGrainDirections()).isEqualTo(new GrainDirections(
                    FrontGrainDirectionEnum.ALONG_WIDTH,
                    SideGrainDirectionEnum.ANY,
                    PanelGrainDirectionEnum.ALONG_WIDTH));
        }
    }

    @Nested
    @DisplayName("calculate(List<CabinetRequest>)")
    @MockitoSettings(strictness = Strictness.LENIENT)
    class ListCalculateTests {

        @BeforeEach
        void setUpListMocks() {
            when(userSettingsService.getSettings()).thenReturn(defaultUserSettings());
            when(optimalCuttingCalculator.calculate(any(), any())).thenReturn(CuttingCalculationResult.empty());
            when(boardMergeService.sumDuplicates(any(), any())).thenAnswer(invocation ->
                    mergeBoards(invocation.getArgument(0), invocation.getArgument(1)));
            when(componentService.sumDuplicates(any(), any())).thenAnswer(invocation ->
                    mergeComponents(invocation.getArgument(0), invocation.getArgument(1)));
            when(jobService.sumDuplicates(any(), any())).thenAnswer(invocation ->
                    mergeJobs(invocation.getArgument(0), invocation.getArgument(1)));
        }

        @Test
        @DisplayName("Should return zero totals for empty list")
        void shouldReturnZeroTotalsForEmptyList() {
            CabinetResponse result = service.calculate(List.of());

            assertThat(result.getBoardTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getComponentTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getWasteTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getJobTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.getSummaryCosts()).isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Should replace local waste and cutting with global cutting result")
        void shouldReplaceLocalWasteAndCuttingWithGlobalCuttingResult() {
            BoardDto firstBoard = boardWithPrice("BOARD_A", 500, 700, new BigDecimal("100.00"));
            BoardDto secondBoard = boardWithPrice("BOARD_B", 600, 800, new BigDecimal("150.00"));

            StandardComponentDto firstComponent = componentWithPrice("HINGE_A", new BigDecimal("30.00"));
            StandardComponentDto secondComponent = componentWithPrice("HINGE_B", new BigDecimal("40.00"));
            SheetWasteDto firstWaste = wasteWithPrice("LOCAL_WASTE_A", new BigDecimal("10.00"));
            SheetWasteDto secondWaste = wasteWithPrice("LOCAL_WASTE_B", new BigDecimal("12.00"));

            MillingDto firstJob = jobWithPrice("MILLING_A", new BigDecimal("20.00"));
            MillingDto secondJob = jobWithPrice("MILLING_B", new BigDecimal("25.00"));
            CuttingDto firstCutting = cuttingJobWithPrice("LOCAL_CUTTING_A", new BigDecimal("8.00"));
            CuttingDto secondCutting = cuttingJobWithPrice("LOCAL_CUTTING_B", new BigDecimal("9.00"));

            SheetWasteDto globalWaste = wasteWithPrice("GLOBAL_WASTE", new BigDecimal("5.00"));
            CuttingDto globalCutting = cuttingJobWithPrice("GLOBAL_CUTTING", new BigDecimal("7.00"));

            when(boardService.getAllBoards(any(), any(), any()))
                    .thenReturn(new TreeSet<>(Set.of(firstBoard)), new TreeSet<>(Set.of(secondBoard)));
            when(componentService.getAllComponents(any(), any(), any(), any()))
                    .thenReturn(new TreeSet<>(Set.of(firstComponent, firstWaste)),
                            new TreeSet<>(Set.of(secondComponent, secondWaste)));
            when(jobService.getAllJobs(any(), any(), any(), any(), any(), any()))
                    .thenReturn(new TreeSet<>(Set.of(firstJob, firstCutting)),
                            new TreeSet<>(Set.of(secondJob, secondCutting)));
            when(optimalCuttingCalculator.calculate(any(), any()))
                    .thenReturn(new CuttingCalculationResult(List.of(globalCutting), List.of(globalWaste), List.of()));

            CabinetResponse result = service.calculate(List.of(basicRequest(), basicRequest()));

            assertThat(result.getBoardTotalCost()).isEqualByComparingTo("250.00");
            assertThat(result.getComponentTotalCost()).isEqualByComparingTo("70.00");
            assertThat(result.getWasteTotalCost()).isEqualByComparingTo("5.00");
            assertThat(result.getJobTotalCost()).isEqualByComparingTo("52.00");
            assertThat(result.getSummaryCosts()).isEqualByComparingTo("377.00");
            assertThat(result.getComponents())
                    .extracting(ComponentDto::getModel)
                    .contains("HINGE_A", "HINGE_B", "GLOBAL_WASTE")
                    .doesNotContain("LOCAL_WASTE_A", "LOCAL_WASTE_B");
            assertThat(result.getJobs())
                    .extracting(JobDto::getType)
                    .contains("MILLING_A", "MILLING_B", "GLOBAL_CUTTING")
                    .doesNotContain("LOCAL_CUTTING_A", "LOCAL_CUTTING_B");
        }
    }

    @Nested
    @DisplayName("buildCuttingSettings fallback")
    @MockitoSettings(strictness = Strictness.LENIENT)
    class CuttingSettingsFallbackTests {

        @BeforeEach
        void setUpFallbackMocks() {
            when(boardService.getAllBoards(any(), any(), any())).thenReturn(new TreeSet<>());
            when(componentService.getAllComponents(any(), any(), any(), any())).thenReturn(new TreeSet<>());
            when(jobService.getAllJobs(any(), any(), any(), any(), any(), any())).thenReturn(new TreeSet<>());
        }

        @Test
        @DisplayName("Should fall back to defaults when settings service throws")
        void shouldFallBackToDefaultsWhenSettingsServiceThrows() {
            when(userSettingsService.getSettings()).thenThrow(new RuntimeException("DB unavailable"));

            assertThatNoException().isThrownBy(() -> service.calculate(basicRequest()));
        }

        @Test
        @DisplayName("Should fall back to defaults when settings response is null")
        void shouldFallBackToDefaultsWhenSettingsResponseIsNull() {
            when(userSettingsService.getSettings()).thenReturn(null);

            assertThatNoException().isThrownBy(() -> service.calculate(basicRequest()));
        }
    }

    @Nested
    @DisplayName("Null input validation")
    class NullInputValidationTests {

        @Test
        @DisplayName("Should throw for null cabinet request")
        void shouldThrowForNullCabinetRequest() {
            assertThatNullPointerException().isThrownBy(() -> service.calculate((CabinetRequest) null));
        }

        @Test
        @DisplayName("Should throw for null cabinet request list")
        void shouldThrowForNullCabinetRequestList() {
            assertThatNullPointerException().isThrownBy(() -> service.calculate((List<CabinetRequest>) null));
        }
    }
}
