package pl.lucki.furniture_api.kitchen.domain.filler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

@DisplayName("UpperFillerCalculationService Tests")
class UpperFillerCalculationServiceTest {

    private UpperFillerCalculationService service;

    @BeforeEach
    void setUp() {
        service = new UpperFillerCalculationService();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    /**
     * Tworzy szafkę wiszącą z podaną pozycją X i szerokością.
     */
    private ProjectCabinetRequest upperCabinet(int positionX, int width) {
        return ProjectCabinetRequest.builder()
                .cabinetId("upper-" + positionX)
                .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(720)
                .width(width)
                .depth(300)
                .positionX(positionX)
                .positionY(1400)
                .build();
    }

    /**
     * Tworzy szafkę dolną z podaną pozycją X i szerokością.
     */
    private ProjectCabinetRequest bottomCabinet(int positionX, int width) {
        return ProjectCabinetRequest.builder()
                .cabinetId("bottom-" + positionX)
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(720)
                .width(width)
                .depth(560)
                .positionX(positionX)
                .positionY(0)
                .build();
    }

    // ── disabled scenarios ────────────────────────────────────────────────────

    @Nested
    @DisplayName("disabled scenarios")
    class DisabledScenarios {

        @Test
        @DisplayName("height=0 returns disabled response")
        void heightZero_returnsDisabled() {
            List<ProjectCabinetRequest> cabinets = List.of(upperCabinet(0, 600));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 0);

            assertThat(result.isEnabled()).isFalse();
            assertThat(result.getTotalLengthMm()).isZero();
            assertThat(result.getSegmentCount()).isZero();
            assertThat(result.getSegments()).isEmpty();
        }

        @Test
        @DisplayName("negative height returns disabled response")
        void negativeHeight_returnsDisabled() {
            List<ProjectCabinetRequest> cabinets = List.of(upperCabinet(0, 600));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, -50);

            assertThat(result.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("no upper cabinets returns disabled response")
        void noUpperCabinets_returnsDisabled() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    bottomCabinet(0, 600),
                    bottomCabinet(600, 800));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            assertThat(result.isEnabled()).isFalse();
            assertThat(result.getTotalLengthMm()).isZero();
        }

        @Test
        @DisplayName("empty cabinet list returns disabled response")
        void emptyCabinetList_returnsDisabled() {
            UpperFillerResponse result = service.calculateUpperFiller(List.of(), 100);

            assertThat(result.isEnabled()).isFalse();
        }
    }

    // ── single segment scenarios ──────────────────────────────────────────────

    @Nested
    @DisplayName("single segment (totalLength ≤ 2800mm)")
    class SingleSegmentScenarios {

        @Test
        @DisplayName("single cabinet 600mm → 1 segment")
        void singleCabinet_600mm_oneSegment() {
            List<ProjectCabinetRequest> cabinets = List.of(upperCabinet(0, 600));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            assertThat(result.isEnabled()).isTrue();
            assertThat(result.getTotalLengthMm()).isEqualTo(600);
            assertThat(result.getHeightMm()).isEqualTo(100);
            assertThat(result.getSegmentCount()).isEqualTo(1);
            assertThat(result.isWasSplit()).isFalse();
            assertThat(result.getSegments()).hasSize(1);

            UpperFillerSegmentDto seg = result.getSegments().get(0);
            assertThat(seg.getSegmentIndex()).isZero();
            assertThat(seg.getPositionX()).isZero();
            assertThat(seg.getLengthMm()).isEqualTo(600);
            assertThat(seg.getHeightMm()).isEqualTo(100);
            assertThat(seg.isRequiresJoint()).isFalse();
        }

        @Test
        @DisplayName("two cabinets 2400mm total → 1 segment")
        void twoCabinets_2400mm_oneSegment() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    upperCabinet(0, 1200),
                    upperCabinet(1200, 1200));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            assertThat(result.isEnabled()).isTrue();
            assertThat(result.getTotalLengthMm()).isEqualTo(2400);
            assertThat(result.getSegmentCount()).isEqualTo(1);
            assertThat(result.isWasSplit()).isFalse();
        }

        @Test
        @DisplayName("exactly 2800mm total → still 1 segment (boundary)")
        void exactly2800mm_oneSegment() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    upperCabinet(0, 1400),
                    upperCabinet(1400, 1400));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            assertThat(result.getTotalLengthMm()).isEqualTo(2800);
            assertThat(result.getSegmentCount()).isEqualTo(1);
            assertThat(result.isWasSplit()).isFalse();
        }

        @Test
        @DisplayName("mixed cabinets (bottom + upper) — only upper counts")
        void mixedCabinets_onlyUpperCounts() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    bottomCabinet(0, 1000),
                    upperCabinet(0, 600),
                    upperCabinet(600, 600),
                    bottomCabinet(1000, 800));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            // Upper cabinets span from x=0 to x=1200 → total 1200mm
            assertThat(result.isEnabled()).isTrue();
            assertThat(result.getTotalLengthMm()).isEqualTo(1200);
            assertThat(result.getSegmentCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("górna szafka narożna jest szafką wiszącą — blenda obejmuje także narożnik")
        void upperCornerCabinet_countsAsUpper() {
            ProjectCabinetRequest upperCorner = ProjectCabinetRequest.builder()
                    .cabinetId("corner-upper")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .cornerRequest(CornerCabinetRequest.builder()
                            .widthA(800)
                            .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                            .upperCabinet(true)
                            .build())
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720).width(800).depth(320)
                    .positionX(0).positionY(1400)
                    .build();
            List<ProjectCabinetRequest> cabinets = List.of(upperCorner, upperCabinet(800, 600));

            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            assertThat(result.isEnabled()).isTrue();
            assertThat(result.getTotalLengthMm()).isEqualTo(1400);
        }
    }

    // ── multi segment scenarios ───────────────────────────────────────────────

    @Nested
    @DisplayName("multi-segment (totalLength > 2800mm)")
    class MultiSegmentScenarios {

        @Test
        @DisplayName("3000mm total → 2 segments: 2800 + 200")
        void total3000mm_twoSegments() {
            // 3 cabinets: 1000+1000+1000 = 3000mm
            List<ProjectCabinetRequest> cabinets = List.of(
                    upperCabinet(0, 1000),
                    upperCabinet(1000, 1000),
                    upperCabinet(2000, 1000));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            assertThat(result.isEnabled()).isTrue();
            assertThat(result.getTotalLengthMm()).isEqualTo(3000);
            assertThat(result.getSegmentCount()).isEqualTo(2);
            assertThat(result.isWasSplit()).isTrue();
            assertThat(result.getSegments()).hasSize(2);

            UpperFillerSegmentDto seg0 = result.getSegments().get(0);
            assertThat(seg0.getSegmentIndex()).isZero();
            assertThat(seg0.getPositionX()).isZero();
            assertThat(seg0.getLengthMm()).isEqualTo(2800);
            assertThat(seg0.isRequiresJoint()).isFalse();

            UpperFillerSegmentDto seg1 = result.getSegments().get(1);
            assertThat(seg1.getSegmentIndex()).isEqualTo(1);
            assertThat(seg1.getPositionX()).isEqualTo(2800);
            assertThat(seg1.getLengthMm()).isEqualTo(200);
            assertThat(seg1.isRequiresJoint()).isTrue();
        }

        @Test
        @DisplayName("6000mm total → 3 segments: 2800+2800+400")
        void total6000mm_threeSegments() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    upperCabinet(0, 2000),
                    upperCabinet(2000, 2000),
                    upperCabinet(4000, 2000));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            assertThat(result.getTotalLengthMm()).isEqualTo(6000);
            assertThat(result.getSegmentCount()).isEqualTo(3);
            assertThat(result.isWasSplit()).isTrue();

            assertThat(result.getSegments().get(0).getLengthMm()).isEqualTo(2800);
            assertThat(result.getSegments().get(0).getPositionX()).isZero();
            assertThat(result.getSegments().get(1).getLengthMm()).isEqualTo(2800);
            assertThat(result.getSegments().get(1).getPositionX()).isEqualTo(2800);
            assertThat(result.getSegments().get(2).getLengthMm()).isEqualTo(400);
            assertThat(result.getSegments().get(2).getPositionX()).isEqualTo(5600);
        }

        @Test
        @DisplayName("startX offset preserved in segment positions")
        void startXOffset_preservedInSegments() {
            // Cabinets start at x=200 (left enclosure offset)
            List<ProjectCabinetRequest> cabinets = List.of(
                    upperCabinet(200, 1500),
                    upperCabinet(1700, 1600));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            // total: startX=200, endX=3300, length=3100mm → 2 segments
            assertThat(result.getTotalLengthMm()).isEqualTo(3100);
            assertThat(result.getSegments()).hasSize(2);

            // First segment starts at x=200
            assertThat(result.getSegments().get(0).getPositionX()).isEqualTo(200);
            assertThat(result.getSegments().get(0).getLengthMm()).isEqualTo(2800);

            // Second segment starts at x=200+2800=3000
            assertThat(result.getSegments().get(1).getPositionX()).isEqualTo(3000);
            assertThat(result.getSegments().get(1).getLengthMm()).isEqualTo(300);
        }

        @Test
        @DisplayName("Bez cen w katalogu koszty są zerowe i response sygnalizuje brak pricingu")
        void costs_areZeroWithoutCatalogPrices() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    upperCabinet(0, 1500),
                    upperCabinet(1500, 1600));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            assertThat(result.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(result.isPricingComplete()).isFalse();
            for (UpperFillerSegmentDto seg : result.getSegments()) {
                assertThat(seg.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
                assertThat(seg.getCuttingCost()).isEqualByComparingTo(BigDecimal.ZERO);
                assertThat(seg.getTotalCost()).isEqualByComparingTo(BigDecimal.ZERO);
                assertThat(seg.isMaterialPriceConfigured()).isFalse();
                assertThat(seg.isCuttingPriceConfigured()).isFalse();
            }
        }

        @Test
        @DisplayName("total cost equals sum of segment costs")
        void totalCost_equalsSumOfSegmentCosts() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    upperCabinet(0, 1500),
                    upperCabinet(1500, 1600));
            UpperFillerResponse result = service.calculateUpperFiller(cabinets, 100);

            var expectedTotal = result.getSegments().stream()
                    .map(UpperFillerSegmentDto::getTotalCost)
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

            assertThat(result.getTotalCost()).isEqualByComparingTo(expectedTotal);
        }

        @Test
        @DisplayName("catalog prices should override default material and cutting costs")
        void catalogPricesShouldOverrideDefaultCosts() {
            PriceCatalogFacade priceCatalogFacade = Mockito.mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", priceCatalogFacade);
            when(priceCatalogFacade.getPriceByName("upper.filler.board.m2"))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("120.00"))
                            .build()));
            when(priceCatalogFacade.getPriceByName("upper.filler.cutting.m"))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("3.00"))
                            .build()));

            UpperFillerResponse result = service.calculateUpperFiller(List.of(upperCabinet(0, 600)), 100);

            assertThat(result.getSegments()).hasSize(1);
            assertThat(result.getSegments().get(0).getMaterialCost()).isEqualByComparingTo("7.20");
            assertThat(result.getSegments().get(0).getCuttingCost()).isEqualByComparingTo("4.20");
            assertThat(result.getTotalCost()).isEqualByComparingTo("11.40");
        }
    }
}
