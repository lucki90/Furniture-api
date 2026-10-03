package pl.lucki.furniture_api.kitchen.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.cabinet.AloneCabinetFacade;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.validation.DimensionValidator;
import pl.lucki.furniture_api.kitchen.api.dto.request.CascadeSegmentRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenLayoutRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenLayoutResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.layout.KitchenLayoutCalculator;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenCabinetPlacement;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenLayout;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenWall;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;
import pl.lucki.furniture_api.support.TestMaterialRequestFactory;

/**
 * Unit tests for KitchenService — walidacja, preparacja i delegowanie kalkulacji szafek.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenService")
class KitchenServiceTest {

    @Mock
    private AloneCabinetFacade aloneCabinetFacade;
    @Mock
    private KitchenLayoutCalculator kitchenLayoutCalculator;
    @Mock
    private DimensionValidator dimensionValidator;

    @InjectMocks
    private KitchenService kitchenService;

    private CabinetResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleResponse = CabinetResponse.builder()
                .summaryCosts(new BigDecimal("450.00"))
                .boardTotalCost(new BigDecimal("350.00"))
                .componentTotalCost(new BigDecimal("80.00"))
                .jobTotalCost(new BigDecimal("20.00"))
                .boards(new TreeSet<>())
                .components(new TreeSet<>())
                .jobs(new TreeSet<>())
                .build();
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private CabinetRequest.CabinetRequestBuilder validOneDoorRequest() {
        return CabinetRequest.builder()
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .width(600)
                .height(720)
                .depth(560)
                .materialRequest(TestMaterialRequestFactory.defaults());
    }

    // ── calculate — walidacja ────────────────────────────────────────────────

    @Nested
    @DisplayName("calculate() — walidacja")
    class ValidationTests {

        @Test
        @DisplayName("null kitchenCabinetType — KitchenServiceValidationException")
        void nullKitchenCabinetType_throwsException() {
            CabinetRequest req = CabinetRequest.builder()
                    .kitchenCabinetType(null)
                    .width(600).height(720).depth(560)
                    .build();

            assertThatThrownBy(() -> kitchenService.calculate(req))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .extracting(
                            ex -> ((KitchenServiceValidationException) ex).getCode(),
                            ex -> ((KitchenServiceValidationException) ex).getLogMessage()
                    )
                    .containsExactly("ex.cabinet.kitchenCabinetType.required", "Kitchen cabinet type is missing");
        }

        @Test
        @DisplayName("Walidacja wymiarów szafki jest wywoływana")
        void dimensionValidation_isCalled() {
            when(aloneCabinetFacade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse);

            kitchenService.calculate(validOneDoorRequest().build());

            verify(dimensionValidator).validateCabinetDimensions(600, 720, 560);
        }
    }

    // ── calculate — poprawna szafka ──────────────────────────────────────────

    @Nested
    @DisplayName("calculate() — poprawne żądania")
    class CalculateValidTests {

        @Test
        @DisplayName("BASE_ONE_DOOR — deleguje do AloneCabinetFacade i zwraca wynik")
        void baseOneDoor_delegatesToFacade() {
            when(aloneCabinetFacade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse);

            CabinetResponse result = kitchenService.calculate(validOneDoorRequest().build());

            verify(aloneCabinetFacade).calculate(any(CabinetRequest.class));
            assertThat(result.getSummaryCosts()).isEqualByComparingTo(new BigDecimal("450.00"));
        }

        @Test
        @DisplayName("BASE_ONE_DOOR — wynik zawiera koszty składowe")
        void baseOneDoor_resultContainsCosts() {
            when(aloneCabinetFacade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse);

            CabinetResponse result = kitchenService.calculate(validOneDoorRequest().build());

            assertThat(result.getBoardTotalCost()).isEqualByComparingTo(new BigDecimal("350.00"));
            assertThat(result.getComponentTotalCost()).isEqualByComparingTo(new BigDecimal("80.00"));
            assertThat(result.getJobTotalCost()).isEqualByComparingTo(new BigDecimal("20.00"));
        }
    }

    // ── calculate — UPPER_CASCADE z segmentami ───────────────────────────────

    @Nested
    @DisplayName("calculate() — UPPER_CASCADE z segmentami")
    class CascadeCalculateTests {

        @Test
        @DisplayName("UPPER_CASCADE z segmentami — deleguje do facade.calculate(List)")
        void upperCascadeWithSegments_delegatesListToFacade() {
            when(aloneCabinetFacade.calculate(anyList())).thenReturn(sampleResponse);

            CabinetRequest req = CabinetRequest.builder()
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_CASCADE)
                    .openingType(OpeningModelEnum.HANDLE)
                    .width(600)
                    .height(720)
                    .depth(320)
                    .materialRequest(TestMaterialRequestFactory.defaults())
                    .cascadeSegments(List.of(
                            CascadeSegmentRequest.builder()
                                    .orderIndex(0).height(360).depth(280).shelfQuantity(0).build(),
                            CascadeSegmentRequest.builder()
                                    .orderIndex(1).height(360).depth(320).shelfQuantity(0).build()
                    ))
                    .build();

            CabinetResponse result = kitchenService.calculate(req);

            verify(aloneCabinetFacade).calculate(anyList());
            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("UPPER_ONE_DOOR (nie kaskada) — używa calculate(single), nie calculate(list)")
        void nonCascade_usesSingleCalculate() {
            when(aloneCabinetFacade.calculate(any(CabinetRequest.class))).thenReturn(sampleResponse);

            CabinetRequest req = CabinetRequest.builder()
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE)
                    .width(600).height(720).depth(320)
                    .materialRequest(TestMaterialRequestFactory.defaults())
                    .build();

            kitchenService.calculate(req);

            verify(aloneCabinetFacade).calculate(any(CabinetRequest.class));
        }
    }

    // ── calculateLayout ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("calculateLayout() — layout ściany kuchennej")
    class CalculateLayoutTests {

        private KitchenLayout mockLayout(int usedWidth, boolean fits) {
            KitchenWall wall = new KitchenWall();
            wall.setLength(3000);
            wall.setHeight(2600);

            KitchenLayout layout = new KitchenLayout();
            layout.setWall(wall);
            layout.setCabinets(new ArrayList<>());
            layout.setUsedWidth(usedWidth);
            layout.setRemainingWidth(3000 - usedWidth);
            layout.setFits(fits);
            return layout;
        }

        private KitchenCabinetRequest cabinetReq(String id) {
            KitchenCabinetRequest r = new KitchenCabinetRequest();
            r.setCabinetId(id);
            r.setKitchenCabinetType("BASE_ONE_DOOR");
            r.setWidth(600);
            r.setHeight(720);
            return r;
        }

        private KitchenLayoutRequest layoutRequest(int wallLength, KitchenCabinetRequest... cabinets) {
            KitchenWall wall = new KitchenWall();
            wall.setLength(wallLength);
            wall.setHeight(2600);

            KitchenLayoutRequest req = new KitchenLayoutRequest();
            req.setWall(wall);
            req.setCabinets(List.of(cabinets));
            return req;
        }

        @Test
        @DisplayName("Deleguje do KitchenLayoutCalculator i mapuje wynik")
        void delegatesToCalculatorAndMapsResult() {
            when(kitchenLayoutCalculator.calculate(any(), anyList()))
                    .thenReturn(mockLayout(1200, true));

            KitchenLayoutRequest req = layoutRequest(3000, cabinetReq("A"), cabinetReq("B"));
            KitchenLayoutResponse response = kitchenService.calculateLayout(req);

            verify(kitchenLayoutCalculator).calculate(any(), anyList());
            assertThat(response.getWallLength()).isEqualTo(3000);
            assertThat(response.getUsedWidth()).isEqualTo(1200);
            assertThat(response.getRemainingWidth()).isEqualTo(1800);
            assertThat(response.isFits()).isTrue();
        }

        @Test
        @DisplayName("fits=false — przenosi do odpowiedzi")
        void fitsFalse_propagatesToResponse() {
            when(kitchenLayoutCalculator.calculate(any(), anyList()))
                    .thenReturn(mockLayout(3500, false));

            KitchenLayoutResponse response = kitchenService.calculateLayout(layoutRequest(3000));
            assertThat(response.isFits()).isFalse();
            assertThat(response.getRemainingWidth()).isEqualTo(-500);
        }

        @Test
        @DisplayName("Pusta lista szafek — deleguje z pustą listą placements")
        void emptyCabinets_calculatorCalledWithEmptyPlacements() {
            when(kitchenLayoutCalculator.calculate(any(), anyList()))
                    .thenReturn(mockLayout(0, true));

            KitchenLayoutResponse response = kitchenService.calculateLayout(layoutRequest(3000));

            verify(kitchenLayoutCalculator).calculate(any(), anyList());
            assertThat(response.getCabinets()).isEmpty();
        }

        @Test
        @DisplayName("Mapowanie szafek: width i height przenoszone do KitchenCabinetPlacement")
        void cabinetMappingPreservesWidthAndHeight() {
            // Capture what was passed to the calculator
            KitchenLayout layoutWithCabinet = new KitchenLayout();
            KitchenWall wall = new KitchenWall();
            wall.setLength(3000);
            layoutWithCabinet.setWall(wall);
            KitchenCabinetPlacement p = new KitchenCabinetPlacement();
            p.setCabinetId("A");
            p.setWidth(600);
            p.setHeight(720);
            p.setX(0);
            p.setY(0);
            layoutWithCabinet.setCabinets(List.of(p));
            layoutWithCabinet.setUsedWidth(600);
            layoutWithCabinet.setRemainingWidth(2400);
            layoutWithCabinet.setFits(true);

            when(kitchenLayoutCalculator.calculate(any(), anyList()))
                    .thenReturn(layoutWithCabinet);

            KitchenLayoutResponse response = kitchenService.calculateLayout(
                    layoutRequest(3000, cabinetReq("A")));

            assertThat(response.getCabinets()).hasSize(1);
            assertThat(response.getCabinets().get(0).getCabinetId()).isEqualTo("A");
            assertThat(response.getCabinets().get(0).getWidth()).isEqualTo(600);
            assertThat(response.getCabinets().get(0).getHeight()).isEqualTo(720);
        }
    }
}
