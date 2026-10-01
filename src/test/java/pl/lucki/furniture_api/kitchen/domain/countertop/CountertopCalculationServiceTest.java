package pl.lucki.furniture_api.kitchen.domain.countertop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@DisplayName("CountertopCalculationService Tests")
class CountertopCalculationServiceTest {

    private CountertopCalculationService service;

    @BeforeEach
    void setUp() {
        service = new CountertopCalculationService();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    /**
     * Domyślny request blatu (Laminat, 38mm, bez nadpisywania głębokości/długości).
     */
    private CountertopRequest defaultRequest() {
        return CountertopRequest.builder()
                .enabled(true)
                .materialType(CountertopMaterialType.LAMINATE)
                .thicknessMm(38)
                .build();
    }

    /**
     * Buduje szafkę BASE_ONE_DOOR o podanej szerokości i głębokości, zaczynając od posX.
     */
    private ProjectCabinetRequest buildBaseCabinet(String id, int posX, int widthMm, int depthMm) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(720)
                .width(widthMm)
                .depth(depthMm)
                .positionX(posX)
                .positionY(0)
                .shelfQuantity(1)
                .build();
    }

    /**
     * Buduje N szafek BASE_ONE_DOOR o jednakowej szerokości i głębokości.
     */
    private List<ProjectCabinetRequest> buildCabinets(int count, int widthMm, int depthMm) {
        List<ProjectCabinetRequest> cabs = new ArrayList<>();
        int posX = 0;
        for (int i = 0; i < count; i++) {
            cabs.add(buildBaseCabinet("cab-" + (i + 1), posX, widthMm, depthMm));
            posX += widthMm;
        }
        return cabs;
    }

    /**
     * Buduje słupek (TALL_CABINET) o podanej szerokości i pozycji.
     */
    private ProjectCabinetRequest buildTallCabinet(String id) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                .openingType(OpeningModelEnum.HANDLE)
                .height(2160)
                .width(600)
                .depth(560)
                .positionX(600)
                .positionY(0)
                .shelfQuantity(2)
                .build();
    }

    // ── głębokość blatu ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Głębokość blatu (calculateDepthMm)")
    class DepthTests {

        @Test
        @DisplayName("Szafki 560mm, brak manualDepth → głębokość 600mm (nie 590mm)")
        void standardCabinets560_noManualDepth_returns600() {
            // Szafki 560mm + frontOverhang(30) dawało 590mm — po zmianie powinno być 600mm
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600, 560);
            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 1200);

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getDepthMm()).isEqualTo(600);
        }

        @Test
        @DisplayName("Szafki głębsze niż 600mm (np. wyspa 650mm) → głębokość = głębokość szafki")
        void deepCabinets650_noManualDepth_returns650() {
            // max(600, 650) = 650
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 700, 650);
            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 1400);

            assertThat(resp.getDepthMm()).isEqualTo(650);
        }

        @Test
        @DisplayName("Szafki 600mm (dokładnie default) → głębokość 600mm")
        void cabinets600_exactDefault_returns600() {
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600, 600);
            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 1200);

            assertThat(resp.getDepthMm()).isEqualTo(600);
        }

        @Test
        @DisplayName("ManualDepthMm=700 → głębokość 700mm (ręczne nadpisanie)")
        void manualDepth700_returns700() {
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600, 560);
            CountertopRequest req = CountertopRequest.builder()
                    .enabled(true)
                    .manualDepthMm(700)
                    .build();
            CountertopResponse resp = service.calculateCountertop(cabs, req, 1200);

            assertThat(resp.getDepthMm()).isEqualTo(700);
        }

        @Test
        @DisplayName("ManualDepthMm=400 (mniejsze niż szafki 560mm) → blat 400mm (brak blokowania)")
        void manualDepthBelowCabinetDepth_noBlock_returnsManual() {
            // Walidacja jest po stronie frontendu (ostrzeżenie), nie blokujemy w backendzie
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600, 560);
            CountertopRequest req = CountertopRequest.builder()
                    .enabled(true)
                    .manualDepthMm(400)
                    .build();
            CountertopResponse resp = service.calculateCountertop(cabs, req, 1200);

            assertThat(resp.getDepthMm()).isEqualTo(400);
        }

        @Test
        @DisplayName("Wszystkie segmenty mają tę samą głębokość")
        void multipleSegments_allHaveSameDepth() {
            // Blat długi → więcej niż 1 segment, ale głębokość jest wspólna
            List<ProjectCabinetRequest> cabs = buildCabinets(8, 600, 560); // 4800mm > 4100mm → 2 segmenty
            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 4800);

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getDepthMm()).isEqualTo(600);
            // Każdy segment ma tę samą głębokość
            resp.getSegments().forEach(seg ->
                    assertThat(seg.getDepthMm()).isEqualTo(600));
        }
    }

    // ── podział na segmenty ────────────────────────────────────────────────────

    @Nested
    @DisplayName("Wysokość blatu w response")
    class ComputedHeightTests {

        @Test
        @DisplayName("Should expose max corpus height and computed countertop height for base cabinets")
        void shouldExposeComputedCountertopHeight() {
            CountertopResponse response = service.calculateCountertop(buildCabinets(2, 600, 560), defaultRequest(),
                    1200);

            assertThat(response.getMaxBaseCorpusHeightMm()).isEqualTo(720);
            assertThat(response.getComputedCountertopHeightMm()).isEqualTo(858);
        }

        @Test
        @DisplayName("Should expose computed countertop height for island countertops too")
        void shouldExposeComputedCountertopHeightForIsland() {
            ProjectWallRequest wall = ProjectWallRequest.builder()
                    .wallType(WallTypeEnum.ISLAND)
                    .widthMm(2400)
                    .heightMm(2500)
                    .islandDepthMm(900)
                    .adjacentToWall(IslandAdjacentSideEnum.NONE)
                    .build();

            CountertopResponse response = service.calculateIslandCountertop(
                    wall,
                    buildCabinets(2, 600, 560),
                    defaultRequest());

            assertThat(response.getMaxBaseCorpusHeightMm()).isEqualTo(720);
            assertThat(response.getComputedCountertopHeightMm()).isEqualTo(858);
        }

        @Test
        @DisplayName("Should respect custom plinth height instead of hardcoded 100mm")
        void shouldRespectCustomPlinthHeight() {
            CountertopResponse response = service.calculateCountertop(
                    buildCabinets(2, 600, 560),
                    defaultRequest(),
                    1200,
                    120);

            assertThat(response.getMaxBaseCorpusHeightMm()).isEqualTo(720);
            assertThat(response.getComputedCountertopHeightMm()).isEqualTo(878);
        }
    }

    @Nested
    @DisplayName("Podział blatu na segmenty")
    class SegmentTests {

        @Test
        @DisplayName("Blat ≤ 4100mm → jeden segment, brak podziału")
        void totalUnder4100_oneSegment() {
            List<ProjectCabinetRequest> cabs = buildCabinets(4, 800, 560); // 3200mm
            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 3200);

            assertThat(resp.getSegments()).hasSize(1);
            assertThat(resp.isWasSplit()).isFalse();
        }

        @Test
        @DisplayName("Blat > 4100mm → dwa segmenty")
        void totalOver4100_twoSegments() {
            List<ProjectCabinetRequest> cabs = buildCabinets(8, 600, 560); // 4800mm > 4100mm
            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 4800);

            assertThat(resp.getSegments()).hasSizeGreaterThanOrEqualTo(2);
            assertThat(resp.isWasSplit()).isTrue();
            // Żaden segment nie ma 0mm
            resp.getSegments().forEach(seg ->
                    assertThat(seg.getLengthMm()).isGreaterThan(0));
        }

        @Test
        @DisplayName("Słupek w środku → blat podzielony na 2 segmenty po bokach słupka")
        void tallCabinetInMiddle_splitByTallCabinet() {
            // Układ: [600mm szafka] [600mm słupek] [600mm szafka]
            List<ProjectCabinetRequest> cabs = new ArrayList<>();
            cabs.add(buildBaseCabinet("base-left", 0, 600, 560));
            cabs.add(buildTallCabinet("tall-middle"));
            cabs.add(buildBaseCabinet("base-right", 1200, 600, 560));

            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 1800);

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(2);
            assertThat(resp.isWasSplit()).isTrue();
            // Segment lewy: 600mm, segment prawy: 600mm
            assertThat(resp.getSegments().get(0).getLengthMm()).isEqualTo(600);
            assertThat(resp.getSegments().get(1).getLengthMm()).isEqualTo(600);
        }

        @Test
        @DisplayName("Brak szafek dolnych → blat wyłączony")
        void noBaseCabinets_countertopDisabled() {
            // Tylko szafki wiszące
            ProjectCabinetRequest upper = ProjectCabinetRequest.builder()
                    .cabinetId("upper-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720)
                    .width(600)
                    .depth(300)
                    .positionX(0)
                    .positionY(1500)
                    .build();

            CountertopResponse resp = service.calculateCountertop(
                    List.of(upper), defaultRequest(), 600);

            assertThat(resp.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("Tylko górna szafka narożna → blat wyłączony (strefa TOP, nie BASE)")
        void onlyUpperCornerCabinet_countertopDisabled() {
            ProjectCabinetRequest upperCorner = ProjectCabinetRequest.builder()
                    .cabinetId("corner-upper")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .cornerRequest(CornerCabinetRequest.builder()
                            .widthA(800)
                            .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                            .upperCabinet(true)
                            .build())
                    .height(720)
                    .width(800)
                    .depth(320)
                    .positionX(0)
                    .positionY(1500)
                    .build();

            CountertopResponse resp = service.calculateCountertop(
                    List.of(upperCorner), defaultRequest(), 600);

            assertThat(resp.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("Suma długości segmentów = całkowita długość blatu")
        void segmentLengthsSumEqualsTotal() {
            List<ProjectCabinetRequest> cabs = buildCabinets(7, 600, 560); // 4200mm > 4100mm → 2 segmenty
            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 4200);

            int segmentsTotal = resp.getSegments().stream()
                    .mapToInt(CountertopSegmentResponse::getLengthMm)
                    .sum();
            assertThat(segmentsTotal).isEqualTo(resp.getTotalLengthMm());
        }

        @Test
        @DisplayName("BASE_FRIDGE w środku → blat podzielony na 2 segmenty (interruptsCountertop)")
        void baseFridgeInMiddle_splitsCountertop() {
            // Układ: [600mm szafka] [600mm lodówka-zabudowana] [600mm szafka]
            // BASE_FRIDGE.interruptsCountertop()=true → podział blatu jak przy TALL_CABINET
            List<ProjectCabinetRequest> cabs = new ArrayList<>();
            cabs.add(buildBaseCabinet("base-left", 0, 600, 560));
            cabs.add(ProjectCabinetRequest.builder()
                    .cabinetId("fridge-builtin")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_FRIDGE)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(2160).width(600).depth(560)
                    .positionX(600).positionY(0).shelfQuantity(0).build());
            cabs.add(buildBaseCabinet("base-right", 1200, 600, 560));

            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 1800);

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(2);
            assertThat(resp.isWasSplit()).isTrue();
            assertThat(resp.getSegments().get(0).getLengthMm()).isEqualTo(600);
            assertThat(resp.getSegments().get(1).getLengthMm()).isEqualTo(600);
        }
    }

    // ── enabled=false ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("enabled=false — blat wyłączony")
    class DisabledTests {

        @Test
        @DisplayName("Request enabled=false → zwraca disabled response")
        void disabledRequest_returnsDisabledResponse() {
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600, 560);
            CountertopRequest req = CountertopRequest.builder()
                    .enabled(false)
                    .build();

            CountertopResponse resp = service.calculateCountertop(cabs, req, 1200);

            assertThat(resp.isEnabled()).isFalse();
            assertThat(resp.getSegments()).isNullOrEmpty();
        }
    }

    // ── wysunięcia (overhangs) ─────────────────────────────────────────────────

    @Nested
    @DisplayName("Wysunięcia blatu (leftOverhangMm / rightOverhangMm)")
    class OverhangTests {

        static Stream<Arguments> leftOverhangParameters() {
            return Stream.of(
                    // cabinetStartPosX, cabinetWidthMm, leftOverhangMm, expectedTotalLength
                    // Scenariusz 1: szafka od posX=0 → startX=max(0, 0-50)=0 → nie powiększa
                    Arguments.of(0, 600, 50, 600),
                    // Scenariusz 2: szafka od posX=100 → startX=max(0, 100-50)=50 → powiększa o 50
                    Arguments.of(100, 600, 50, 650),
                    // Scenariusz 3: szafka od posX=200 → startX=max(0, 200-80)=120 → powiększa o 80
                    Arguments.of(200, 600, 80, 680),
                    // Scenariusz 4: startX=max(0, 150-100)=50, a koniec blatu to 150+800=950, więc totalLength=900
                    Arguments.of(150, 800, 100, 900)
            );
        }

        static Stream<Arguments> rightOverhangParameters() {
            return Stream.of(
                    // cabinetWidthMm, rightOverhangMm, expectedTotalLength
                    // Scenariusz 1: normalne wysunięcie (50mm)
                    Arguments.of(600, 50, 650),
                    // Scenariusz 2: większe wysunięcie (80mm)
                    Arguments.of(600, 80, 680),
                    // Scenariusz 3: szafka szersza (800mm) + wysunięcie
                    Arguments.of(800, 50, 850)
            );
        }

        @ParameterizedTest
        @MethodSource("leftOverhangParameters")
        @DisplayName("leftOverhangMm powiększa totalLength gdy szafka nie zaczyna od pozycji 0")
        void leftOverhang_increasesTotalLength(int cabinetStartPosX, int cabinetWidthMm, int leftOverhangMm,
                int expectedTotalLength) {
            List<ProjectCabinetRequest> cabs = new ArrayList<>();
            cabs.add(buildBaseCabinet("cab1", cabinetStartPosX, cabinetWidthMm, 560));

            CountertopRequest req = CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(38)
                    .leftOverhangMm(leftOverhangMm)
                    .build();

            int totalRequestedLength = cabinetStartPosX + cabinetWidthMm + leftOverhangMm;
            CountertopResponse resp = service.calculateCountertop(cabs, req, totalRequestedLength);

            assertThat(resp.getTotalLengthMm()).isEqualTo(expectedTotalLength);
        }

        @ParameterizedTest
        @MethodSource("rightOverhangParameters")
        @DisplayName("rightOverhangMm powiększa totalLength")
        void rightOverhang_increasesTotalLength(int cabinetWidthMm, int rightOverhangMm, int expectedTotalLength) {
            List<ProjectCabinetRequest> cabs = buildCabinets(1, cabinetWidthMm, 560);

            CountertopRequest req = CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(38)
                    .rightOverhangMm(rightOverhangMm)
                    .build();

            int totalRequestedLength = cabinetWidthMm + rightOverhangMm;
            CountertopResponse resp = service.calculateCountertop(cabs, req, totalRequestedLength);

            assertThat(resp.getTotalLengthMm()).isEqualTo(expectedTotalLength);
        }
    }

    // ── typy łączeń ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Typy łączeń segmentów")
    class JointTypeTests {

        @Test
        @DisplayName("Jeden segment → lewy i prawy złącz = NONE (krawędzie zewnętrzne)")
        void singleSegment_bothJointsNone() {
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600, 560); // 1200mm → 1 segment
            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 1200);

            assertThat(resp.getSegments()).hasSize(1);
            CountertopSegmentResponse seg = resp.getSegments().get(0);
            assertThat(seg.getLeftJointType()).isEqualTo(CountertopJointType.NONE);
            assertThat(seg.getRightJointType()).isEqualTo(CountertopJointType.NONE);
        }

        @Test
        @DisplayName("Dwa segmenty → pierwszy ma prawy złącz != NONE, drugi ma lewy złącz != NONE")
        void twoSegments_internalJointsAreNotNone() {
            // Słupek w środku → 2 segmenty
            List<ProjectCabinetRequest> cabs = new ArrayList<>();
            cabs.add(buildBaseCabinet("base-left", 0, 600, 560));
            cabs.add(buildTallCabinet("tall-mid"));
            cabs.add(buildBaseCabinet("base-right", 1200, 600, 560));

            CountertopResponse resp = service.calculateCountertop(cabs, defaultRequest(), 1800);

            assertThat(resp.getSegments()).hasSize(2);
            // Pierwszy segment: prawa krawędź to złącze wewnętrzne → nie NONE
            assertThat(resp.getSegments().get(0).getRightJointType())
                    .isNotEqualTo(CountertopJointType.NONE);
            // Drugi segment: lewa krawędź to złącze wewnętrzne → nie NONE
            assertThat(resp.getSegments().get(1).getLeftJointType())
                    .isNotEqualTo(CountertopJointType.NONE);
        }
    }

    // ── grubość blatu a koszt cięcia ─────────────────────────────────────────

    @Nested
    @DisplayName("Grubość blatu a koszt cięcia")
    class ThicknessTests {

        @Test
        @DisplayName("Blat gruby (>20mm) → o 50% wyższy koszt cięcia niż cienki (≤20mm)")
        void thickCountertop_higherCuttingCost_thanThin() {
            PriceCatalogFacade priceCatalogFacade = Mockito.mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", priceCatalogFacade);
            when(priceCatalogFacade.getPriceByName("countertop.cutting.laminate.m"))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("4.00"))
                            .build()));

            // Próg grubości = 20mm. Blat 15mm = cienki (thickCut=false), 25mm = gruby (thickCut=true)
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600, 560);

            CountertopRequest thinReq = CountertopRequest.builder()
                    .enabled(true).materialType(CountertopMaterialType.LAMINATE).thicknessMm(15).build();
            CountertopRequest thickReq = CountertopRequest.builder()
                    .enabled(true).materialType(CountertopMaterialType.LAMINATE).thicknessMm(25).build();

            CountertopResponse thinResp = service.calculateCountertop(cabs, thinReq, 1200);
            CountertopResponse thickResp = service.calculateCountertop(cabs, thickReq, 1200);

            assertThat(thickResp.getTotalCuttingCost())
                    .isGreaterThan(thinResp.getTotalCuttingCost());
        }

        @Test
        @DisplayName("Bez ceny cięcia w katalogu koszt cięcia jest zerowy i response sygnalizuje brak pricingu")
        void missingCuttingPrice_returnsZeroAndIncompletePricing() {
            CountertopRequest request = CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(15)
                    .build();

            CountertopResponse response = service.calculateCountertop(buildCabinets(2, 600, 560), request, 1200);

            assertThat(response.getTotalCuttingCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(response.isPricingComplete()).isFalse();
            assertThat(response.getMissingPriceEntries()).contains("countertop.cutting.laminate.m");
            assertThat(response.getSegments())
                    .allSatisfy(segment -> assertThat(segment.isCuttingPriceConfigured()).isFalse());
        }

        @Test
        @DisplayName("catalog cutting price should override default cutting price")
        void catalogCuttingPriceShouldOverrideDefaultCuttingPrice() {
            PriceCatalogFacade priceCatalogFacade = Mockito.mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", priceCatalogFacade);
            when(priceCatalogFacade.getPriceByName("countertop.cutting.laminate.m"))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("4.00"))
                            .build()));

            CountertopRequest request = CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(15)
                    .build();

            CountertopResponse response = service.calculateCountertop(buildCabinets(2, 600, 560), request, 1200);

            assertThat(response.getTotalCuttingCost()).isEqualByComparingTo("14.40");
        }
    }

    // ── blat wyspy (calculateIslandCountertop) ─────────────────────────────────

    @Nested
    @DisplayName("Blat wyspy (calculateIslandCountertop)")
    class IslandCountertopTests {

        private ProjectWallRequest buildIslandWall(int widthMm, int islandDepthMm, IslandAdjacentSideEnum adjacent) {
            return ProjectWallRequest.builder()
                    .wallType(WallTypeEnum.ISLAND)
                    .widthMm(widthMm)
                    .heightMm(2500)
                    .islandDepthMm(islandDepthMm)
                    .adjacentToWall(adjacent)
                    .build();
        }

        @Test
        @DisplayName("Wyspa 2400×900 bez peninsula → blat 4-stronnie rozszerzony o overhangi")
        void standaloneIsland_appliesAllFourOverhangs() {
            ProjectWallRequest wall = buildIslandWall(2400, 900, IslandAdjacentSideEnum.NONE);
            List<ProjectCabinetRequest> cabs = buildCabinets(4, 600, 560);
            CountertopRequest req = CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(38)
                    .frontOverhangMm(30)
                    .backOverhangMm(30)
                    .leftOverhangMm(20)
                    .rightOverhangMm(20)
                    .build();

            CountertopResponse resp = service.calculateIslandCountertop(wall, cabs, req);

            assertThat(resp.isEnabled()).isTrue();
            // length = 2400 + 20 + 20 = 2440
            assertThat(resp.getTotalLengthMm()).isEqualTo(2440);
            // depth = 900 + 30 + 30 = 960
            assertThat(resp.getDepthMm()).isEqualTo(960);
        }

        @Test
        @DisplayName("Peninsula adjacent=BACK → backOverhang=0 (blat przy ścianie)")
        void peninsulaBack_zeroBackOverhang() {
            ProjectWallRequest wall = buildIslandWall(2400, 900, IslandAdjacentSideEnum.BACK);
            List<ProjectCabinetRequest> cabs = buildCabinets(4, 600, 560);
            CountertopRequest req = CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(38)
                    .frontOverhangMm(30)
                    .backOverhangMm(30)
                    .build();

            CountertopResponse resp = service.calculateIslandCountertop(wall, cabs, req);

            // depth = 900 + 30 (front) + 0 (back, adjacent) = 930
            assertThat(resp.getDepthMm()).isEqualTo(930);
            // back edge hidden under wall
            assertThat(resp.getSegments().get(0).getBackEdgeType()).isEqualTo(CountertopEdgeType.NONE);
        }

        @Test
        @DisplayName("Peninsula adjacent=LEFT → leftOverhang=0 i leftEdge=NONE na pierwszym segmencie")
        void peninsulaLeft_zeroLeftOverhangAndHiddenEdge() {
            ProjectWallRequest wall = buildIslandWall(2400, 900, IslandAdjacentSideEnum.LEFT);
            List<ProjectCabinetRequest> cabs = buildCabinets(4, 600, 560);
            CountertopRequest req = CountertopRequest.builder()
                    .enabled(true)
                    .materialType(CountertopMaterialType.LAMINATE)
                    .thicknessMm(38)
                    .leftOverhangMm(50)
                    .rightOverhangMm(50)
                    .leftEdgeType(CountertopEdgeType.ABS_EDGE)
                    .rightEdgeType(CountertopEdgeType.ABS_EDGE)
                    .build();

            CountertopResponse resp = service.calculateIslandCountertop(wall, cabs, req);

            // length = 2400 + 0 (left, adjacent) + 50 (right) = 2450
            assertThat(resp.getTotalLengthMm()).isEqualTo(2450);
            assertThat(resp.getSegments().get(0).getLeftEdgeType()).isEqualTo(CountertopEdgeType.NONE);
            assertThat(resp.getSegments().get(resp.getSegments().size() - 1).getRightEdgeType())
                    .isEqualTo(CountertopEdgeType.ABS_EDGE);
        }

        @Test
        @DisplayName("Wyspa bez szafek bazowych → disabled")
        void emptyIsland_returnsDisabled() {
            ProjectWallRequest wall = buildIslandWall(2400, 900, IslandAdjacentSideEnum.NONE);
            CountertopResponse resp = service.calculateIslandCountertop(wall, List.of(), defaultRequest());

            assertThat(resp.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("Wyspa > 4100mm → podział na segmenty")
        void longIsland_splitsIntoSegments() {
            ProjectWallRequest wall = buildIslandWall(5000, 900, IslandAdjacentSideEnum.NONE);
            List<ProjectCabinetRequest> cabs = buildCabinets(5, 1000, 560);
            CountertopRequest req = defaultRequest();

            CountertopResponse resp = service.calculateIslandCountertop(wall, cabs, req);

            // length = 5000 + 0 + 0 = 5000 > 4100 → split
            assertThat(resp.getSegments()).hasSizeGreaterThan(1);
            assertThat(resp.isWasSplit()).isTrue();
        }
    }
}

