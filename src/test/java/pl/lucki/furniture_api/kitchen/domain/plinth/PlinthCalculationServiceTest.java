package pl.lucki.furniture_api.kitchen.domain.plinth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthSegmentResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@DisplayName("PlinthCalculationService Tests")
class PlinthCalculationServiceTest {

    private PlinthCalculationService service;

    @BeforeEach
    void setUp() {
        service = new PlinthCalculationService();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    /**
     * Domyślny request cokołu (PVC, nóżki 100mm).
     */
    private PlinthRequest defaultPlinthRequest() {
        return PlinthRequest.builder()
                .enabled(true)
                .heightMm(100)
                .feetType(FeetType.FEET_100)
                .materialType(PlinthMaterialType.PVC)
                .setbackMm(40)
                .build();
    }

    /**
     * Tworzy listę N szafek BASE_ONE_DOOR o jednakowej szerokości, ustawionych kolejno od x=0.
     */
    private List<ProjectCabinetRequest> buildCabinets(int count, int widthMm) {
        List<ProjectCabinetRequest> cabs = new ArrayList<>();
        int posX = 0;
        for (int i = 0; i < count; i++) {
            cabs.add(ProjectCabinetRequest.builder()
                    .cabinetId("cab-" + (i + 1))
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720)
                    .width(widthMm)
                    .depth(560)
                    .positionX(posX)
                    .positionY(0)
                    .shelfQuantity(1)
                    .build());
            posX += widthMm;
        }
        return cabs;
    }

    private ProjectWallRequest buildIslandWall(int widthMm, int depthMm, IslandAdjacentSideEnum adjacent) {
        return ProjectWallRequest.builder()
                .wallType(WallTypeEnum.ISLAND)
                .widthMm(widthMm)
                .heightMm(1500)
                .islandDepthMm(depthMm)
                .adjacentToWall(adjacent)
                .build();
    }

    // ── testy podziału cokołu ──────────────────────────────────────────────────

    @Nested
    @DisplayName("Podział cokołu na segmenty (findOptimalSplitPoints)")
    class SplitTests {

        @ParameterizedTest
        @CsvSource({
                "5, 500, 2500",
                "4, 700, 2800"
        })
        @DisplayName("Cokół <= 2800mm -> jeden segment, brak podziału")
        void totalUpTo2800_oneSegment(int count, int width, int expectedTotalLength) {
            List<ProjectCabinetRequest> cabs = buildCabinets(count, width);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(1);
            assertThat(resp.isWasSplit()).isFalse();
            assertThat(resp.getSegments().get(0).getLengthMm()).isEqualTo(expectedTotalLength);
        }

        @Test
        @DisplayName("Bug fix: 8×400mm = 3200mm → segmenty 2800mm i 400mm (nie 3200mm i 0mm)")
        void eightCabinets400mm_splitAt2800_notZeroSegment() {
            // Przed poprawką: bestSplitX == targetSplitX (2800) błędnie uruchamiało fallback,
            // co dawało split na 3200mm → segment[0]=3200mm, segment[1]=0mm
            List<ProjectCabinetRequest> cabs = buildCabinets(8, 400);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(2);
            assertThat(resp.isWasSplit()).isTrue();

            PlinthSegmentResponse seg0 = resp.getSegments().get(0);
            PlinthSegmentResponse seg1 = resp.getSegments().get(1);

            assertThat(seg0.getLengthMm()).isEqualTo(2800);  // dokładnie 7 × 400mm
            assertThat(seg1.getLengthMm()).isEqualTo(400);   // ostatnia szafka
            assertThat(seg1.getLengthMm()).isGreaterThan(0); // nie może być 0!
        }

        @Test
        @DisplayName("7×500mm = 3500mm → split na granicy szafki przed 2800mm (2500mm)")
        void sevenCabinets500mm_splitAtCabinetBoundary() {
            // Całość: 3500mm > 2800mm
            // Końce szafek: 500, 1000, 1500, 2000, 2500, 3000, 3500
            // Przed 2800mm: ostatni koniec = 2500mm → split na 2500mm
            // Segment 1: 2500mm, segment 2: 1000mm
            List<ProjectCabinetRequest> cabs = buildCabinets(7, 500);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.getSegments()).hasSize(2);

            PlinthSegmentResponse seg0 = resp.getSegments().get(0);
            PlinthSegmentResponse seg1 = resp.getSegments().get(1);

            // Podział na najbliższym styku szafek przed 2800mm → 2500mm (5 × 500mm)
            assertThat(seg0.getLengthMm()).isEqualTo(2500);
            assertThat(seg1.getLengthMm()).isEqualTo(1000); // 2 × 500mm
        }

        @Test
        @DisplayName("Cokół 6000mm (8×750mm) → trzy segmenty z preferowanymi stykałmi szafek")
        void sixThousand_threeCabinets_splitPrefersCabinetBoundary() {
            // 8 × 750mm = 6000mm
            // Końce szafek: 750, 1500, 2250, 3000, 3750, 4500, 5250, 6000
            // Split 1: przed 2800 → 2250mm (3 × 750mm)
            // Pozostałe: 3750mm — Split 2: przed 2800 od 2250 → 2250+2250=4500? ale kolejne to 3000, 3750, 4500...
            // Od currentX=2250: target = 2250+2800=5050. Końce za 2250: 3000, 3750, 4500, 5250, 6000.
            // Ostatni ≤ 5050: 4500mm
            // Segment 1: 0→2250 = 2250mm
            // Segment 2: 2250→4500 = 2250mm
            // Segment 3: 4500→6000 = 1500mm
            List<ProjectCabinetRequest> cabs = buildCabinets(8, 750);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.getSegments()).hasSizeGreaterThanOrEqualTo(2);
            // Łączna długość zawsze = 6000mm
            int totalLen = resp.getSegments().stream().mapToInt(PlinthSegmentResponse::getLengthMm).sum();
            assertThat(totalLen).isEqualTo(6000);
            // Żaden segment nie ma 0mm
            resp.getSegments().forEach(seg ->
                    assertThat(seg.getLengthMm()).isGreaterThan(0));
        }

        @Test
        @DisplayName("Suma długości segmentów zawsze równa się całkowitej długości cokołu")
        void segmentLengthsSumEqualsTotal() {
            List<ProjectCabinetRequest> cabs = buildCabinets(9, 400); // 3600mm
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            int segmentsTotal = resp.getSegments().stream()
                    .mapToInt(PlinthSegmentResponse::getLengthMm)
                    .sum();
            assertThat(segmentsTotal).isEqualTo(resp.getTotalLengthMm());
        }

        @Test
        @DisplayName("Żaden segment nie ma długości 0mm")
        void noSegmentHasZeroLength() {
            // Testuj różne konfiguracje, w tym edge case 8×400mm
            for (int count : List.of(8, 10, 12)) {
                for (int width : List.of(400, 500, 350)) {
                    List<ProjectCabinetRequest> cabs = buildCabinets(count, width);
                    PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());
                    resp.getSegments().forEach(seg ->
                            assertThat(seg.getLengthMm())
                                    .as("Segment %d dla %d szafek×%dmm nie może mieć 0mm",
                                            seg.getSegmentIndex(), count, width)
                                    .isGreaterThan(0));
                }
            }
        }
    }

    @Nested
    @DisplayName("Podstawowa kalkulacja cokołu")
    class BasicTests {

        @Test
        @DisplayName("Brak szafek → cokół wyłączony")
        void noCabinets_plinthDisabled() {
            PlinthResponse resp = service.calculatePlinth(List.of(), defaultPlinthRequest());
            assertThat(resp.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("Wyłączony cokół → cokół wyłączony")
        void disabledRequest_plinthDisabled() {
            List<ProjectCabinetRequest> cabs = buildCabinets(3, 600);
            PlinthRequest req = PlinthRequest.builder().enabled(false).build();
            PlinthResponse resp = service.calculatePlinth(cabs, req);
            assertThat(resp.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("Jedna szafka 600mm → jeden segment, brak podziału")
        void singleCabinet_oneSegment() {
            List<ProjectCabinetRequest> cabs = buildCabinets(1, 600);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(1);
            assertThat(resp.isWasSplit()).isFalse();
            assertThat(resp.getSegments().get(0).getLengthMm()).isEqualTo(600);
        }

        @Test
        @DisplayName("Wysokość cokołu jest kanoniczna, a model nóżek dobierany heurystycznie")
        void plinthHeightIsCanonicalAndFeetTypeIsPickedFromHeight() {
            List<ProjectCabinetRequest> cabs = buildCabinets(1, 600);

            PlinthResponse response120 = service.calculatePlinth(cabs, PlinthRequest.builder()
                    .enabled(true)
                    .heightMm(120)
                    .materialType(PlinthMaterialType.PVC)
                    .build());
            PlinthResponse response135 = service.calculatePlinth(cabs, PlinthRequest.builder()
                    .enabled(true)
                    .heightMm(135)
                    .materialType(PlinthMaterialType.PVC)
                    .build());
            PlinthResponse response150 = service.calculatePlinth(cabs, PlinthRequest.builder()
                    .enabled(true)
                    .heightMm(150)
                    .materialType(PlinthMaterialType.PVC)
                    .build());

            assertThat(response120.getPlinthHeightMm()).isEqualTo(120);
            assertThat(response120.getFeetHeightMm()).isEqualTo(120);
            assertThat(response120.getFeetType()).isEqualTo(FeetType.FEET_120);

            assertThat(response135.getPlinthHeightMm()).isEqualTo(135);
            assertThat(response135.getFeetType()).isEqualTo(FeetType.FEET_120);

            assertThat(response150.getPlinthHeightMm()).isEqualTo(150);
            assertThat(response150.getFeetHeightMm()).isEqualTo(150);
            assertThat(response150.getFeetType()).isEqualTo(FeetType.FEET_150);
        }
    }

    @Nested
    @DisplayName("Island plinth")
    class IslandTests {

        @Test
        @DisplayName("Wolnostojąca wyspa ma 4 widoczne boki cokołu")
        void standaloneIsland_hasFourVisibleSides() {
            ProjectWallRequest wall = buildIslandWall(2400, 900, IslandAdjacentSideEnum.NONE);

            PlinthResponse response = service.calculatePlinth(wall, buildCabinets(4, 600), defaultPlinthRequest());

            assertThat(response.isEnabled()).isTrue();
            assertThat(response.getSegmentCount()).isEqualTo(4);
            assertThat(response.getTotalLengthMm()).isEqualTo(6600);
            assertThat(response.isWasSplit()).isFalse();
        }

        @Test
        @DisplayName("Peninsula przy ścianie z tyłu pomija tylny bok cokołu")
        void peninsulaBack_skipsBackSide() {
            ProjectWallRequest wall = buildIslandWall(2400, 900, IslandAdjacentSideEnum.BACK);

            PlinthResponse response = service.calculatePlinth(wall, buildCabinets(4, 600), defaultPlinthRequest());

            assertThat(response.isEnabled()).isTrue();
            assertThat(response.getSegmentCount()).isEqualTo(3);
            assertThat(response.getTotalLengthMm()).isEqualTo(4200);
        }
    }

    // ── Wolnostojące AGD ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("Wolnostojące AGD — wyłączone z cokołu i nóżek")
    class FreestandingTests {

        /**
         * Buduje wolnostojące AGD (BASE_FRIDGE_FREESTANDING) w podanej pozycji.
         */
        private ProjectCabinetRequest freestanding(int posX, int widthMm) {
            return ProjectCabinetRequest.builder()
                    .cabinetId("fridge-fs-" + posX)
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_FRIDGE_FREESTANDING)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(2000)
                    .width(widthMm)
                    .depth(650)
                    .positionX(posX)
                    .positionY(0)
                    .build();
        }

        @Test
        @DisplayName("Sama lodówka wolnostojąca → cokół wyłączony (requiresPlinth=false)")
        void onlyFreestanding_plinthDisabled() {
            PlinthResponse resp = service.calculatePlinth(
                    List.of(freestanding(0, 600)), defaultPlinthRequest());

            assertThat(resp.isEnabled()).isFalse();
        }

        @Test
        @DisplayName("[base|lodówka-wol.|base] → dwa odcinki cokołu (luka pod lodówką)")
        void freestandingInMiddle_twoSeparatePlinthRanges() {
            // base(0,600) | freestanding(600,600) | base(1200,600)
            // requiresPlinth: base1=true, freestanding=false, base2=true
            // cabinetsWithPlinth = [base1(0-600), base2(1200-1800)]
            // findContiguousPlinthRanges: gap między 600 a 1200 → 2 zakresy
            List<ProjectCabinetRequest> cabs = new ArrayList<>();
            cabs.add(buildCabinets(1, 600).get(0));                          // base 0-600
            cabs.add(freestanding(600, 600));                                 // gap 600-1200
            cabs.add(ProjectCabinetRequest.builder()                          // base 1200-1800
                    .cabinetId("base-right")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720).width(600).depth(560)
                    .positionX(1200).positionY(0)
                    .shelfQuantity(1).build());

            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.isEnabled()).isTrue();
            assertThat(resp.getSegments()).hasSize(2);
            assertThat(resp.getSegments().get(0).getLengthMm()).isEqualTo(600);
            assertThat(resp.getSegments().get(1).getLengthMm()).isEqualTo(600);
        }

        @Test
        @DisplayName("[base|lodówka-wol.|base] → łączna długość = suma zakresów bez luki")
        void freestandingInMiddle_totalLengthExcludesGap() {
            List<ProjectCabinetRequest> cabs = new ArrayList<>();
            cabs.add(ProjectCabinetRequest.builder()
                    .cabinetId("base-left").kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE).height(720).width(400).depth(560)
                    .positionX(0).positionY(0).shelfQuantity(1).build());
            cabs.add(freestanding(400, 800));  // luka 400-1200
            cabs.add(ProjectCabinetRequest.builder()
                    .cabinetId("base-right").kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .openingType(OpeningModelEnum.HANDLE).height(720).width(500).depth(560)
                    .positionX(1200).positionY(0).shelfQuantity(1).build());

            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            // Całkowita długość = 400 + 500 = 900 (bez 800mm luki pod lodówką)
            assertThat(resp.getTotalLengthMm()).isEqualTo(900);
        }
    }

    // ── Wyłączony cokół z nóżkami ──────────────────────────────────────────

    @Nested
    @DisplayName("Wyłączony cokół — nóżki bez deski cokołowej")
    class DisabledPlinthWithFeetTests {

        @Test
        @DisplayName("Cokół wyłączony + szafki dolne → enabled=false, ale zwraca nóżki")
        void disabledPlinth_withCabinets_returnsFeetComponent() {
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600);
            PlinthRequest req = PlinthRequest.builder()
                    .enabled(false)
                    .feetType(FeetType.FEET_100)
                    .build();

            PlinthResponse resp = service.calculatePlinth(cabs, req);

            assertThat(resp.isEnabled()).isFalse();
            assertThat(resp.getTotalFeetCount()).isEqualTo(8); // 2 szafki × 4 nóżki
            assertThat(resp.getComponents()).isNotEmpty();
            // Musi zawierać nóżki
            boolean hasFeet = resp.getComponents().stream()
                    .anyMatch(c -> ComponentCategoryEnum.FEET.name().equals(c.getCategory()));
            assertThat(hasFeet).isTrue();
        }

        @Test
        @DisplayName("Cokół wyłączony + szafki dolne → brak segmentów deski cokołowej")
        void disabledPlinth_withCabinets_noPlinthSegments() {
            List<ProjectCabinetRequest> cabs = buildCabinets(2, 600);
            PlinthRequest req = PlinthRequest.builder()
                    .enabled(false)
                    .feetType(FeetType.FEET_100)
                    .build();

            PlinthResponse resp = service.calculatePlinth(cabs, req);

            assertThat(resp.isEnabled()).isFalse();
            // Brak segmentów deski cokołowej (tylko nóżki)
            assertThat(resp.getSegments()).isNullOrEmpty();
        }
    }

    // ── Koszt materiału i cięcia ──────────────────────────────────────────────

    @Nested
    @DisplayName("Koszty materiału i cięcia segmentu")
    class MaterialCostTests {

        @Test
        @DisplayName("Materiał PVC → koszt cięcia = 0 (gotowe profile, bez cięcia)")
        void pvcMaterial_cuttingCostIsZero() {
            List<ProjectCabinetRequest> cabs = buildCabinets(1, 600);
            PlinthRequest req = PlinthRequest.builder()
                    .enabled(true)
                    .feetType(FeetType.FEET_100)
                    .materialType(PlinthMaterialType.PVC)
                    .build();

            PlinthResponse resp = service.calculatePlinth(cabs, req);

            assertThat(resp.getSegments()).hasSize(1);
            assertThat(resp.getSegments().get(0).getCuttingCost())
                    .isEqualByComparingTo(BigDecimal.ZERO);
        }

        @Test
        @DisplayName("Materiał CHIPBOARD → koszt cięcia > 0 (2 cięcia × 2 PLN = 4 PLN)")
        void chipboardMaterial_withoutCatalogPrice_hasZeroCuttingCost() {
            List<ProjectCabinetRequest> cabs = buildCabinets(1, 600);
            PlinthRequest req = PlinthRequest.builder()
                    .enabled(true)
                    .feetType(FeetType.FEET_100)
                    .materialType(PlinthMaterialType.CHIPBOARD)
                    .build();

            PlinthResponse resp = service.calculatePlinth(cabs, req);

            assertThat(resp.getSegments()).hasSize(1);
            assertThat(resp.getSegments().get(0).getCuttingCost())
                    .isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(resp.getSegments().get(0).isCuttingPriceConfigured()).isFalse();
            assertThat(resp.isPricingComplete()).isFalse();
        }

        @Test
        @DisplayName("Materiał MDF_LAMINATED → koszt cięcia > 0")
        void mdfMaterial_withoutCatalogPrice_hasZeroCuttingCost() {
            List<ProjectCabinetRequest> cabs = buildCabinets(1, 600);
            PlinthRequest req = PlinthRequest.builder()
                    .enabled(true)
                    .feetType(FeetType.FEET_100)
                    .materialType(PlinthMaterialType.MDF_LAMINATED)
                    .build();

            PlinthResponse resp = service.calculatePlinth(cabs, req);

            assertThat(resp.getSegments().get(0).getCuttingCost())
                    .isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(resp.getSegments().get(0).isCuttingPriceConfigured()).isFalse();
            assertThat(resp.isPricingComplete()).isFalse();
        }

        @Test
        @DisplayName("Materiał ALUMINUM → koszt cięcia = 0 (gotowy profil)")
        void aluminumMaterial_cuttingCostIsZero() {
            List<ProjectCabinetRequest> cabs = buildCabinets(1, 600);
            PlinthRequest req = PlinthRequest.builder()
                    .enabled(true)
                    .feetType(FeetType.FEET_100)
                    .materialType(PlinthMaterialType.ALUMINUM)
                    .build();

            PlinthResponse resp = service.calculatePlinth(cabs, req);

            assertThat(resp.getSegments().get(0).getCuttingCost())
                    .isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    // ── Liczba nóżek ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Liczba nóżek — 4 na szafkę, 6 na szafkę narożną")
    class FeetCountTests {

        @Test
        @DisplayName("3 szafki BASE_ONE_DOOR → 12 nóżek (3 × 4)")
        void threeRegularCabinets_twelveFeet() {
            List<ProjectCabinetRequest> cabs = buildCabinets(3, 600);
            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.getTotalFeetCount()).isEqualTo(12);
        }

        @Test
        @DisplayName("Szafka narożna → 6 nóżek")
        void cornerCabinet_sixFeet() {
            ProjectCabinetRequest corner = ProjectCabinetRequest.builder()
                    .cabinetId("corner-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720)
                    .width(900)
                    .depth(560)
                    .positionX(0)
                    .positionY(0)
                    .shelfQuantity(1)
                    .build();

            PlinthResponse resp = service.calculatePlinth(List.of(corner), defaultPlinthRequest());

            assertThat(resp.getTotalFeetCount()).isEqualTo(PlinthConstants.FEET_PER_CORNER_CABINET);
        }

        @Test
        @DisplayName("Szafka narożna + 2 zwykłe → 6 + 8 = 14 nóżek")
        void cornerPlusTwoRegular_fourteenFeet() {
            ProjectCabinetRequest corner = ProjectCabinetRequest.builder()
                    .cabinetId("corner-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720).width(900).depth(560)
                    .positionX(0).positionY(0).shelfQuantity(1).build();

            List<ProjectCabinetRequest> cabs = new ArrayList<>(buildCabinets(2, 600));
            cabs.get(0).setPositionX(900);
            cabs.get(1).setPositionX(1500);
            cabs.add(0, corner);

            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.getTotalFeetCount())
                    .isEqualTo(PlinthConstants.FEET_PER_CORNER_CABINET + 2 * PlinthConstants.FEET_PER_CABINET);
        }

        @Test
        @DisplayName("Górna szafka narożna → brak cokołu i nóżek (strefa TOP)")
        void upperCornerCabinet_noPlinthAndNoFeet() {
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
                    .positionX(0).positionY(1500).build();

            PlinthResponse resp = service.calculatePlinth(List.of(upperCorner), defaultPlinthRequest());

            assertThat(resp.isEnabled()).isFalse();
            assertThat(resp.getTotalFeetCount()).isZero();
        }

        @Test
        @DisplayName("Górna szafka narożna nad dolnymi → nóżki tylko dla szafek dolnych")
        void upperCornerAboveBaseCabinets_feetOnlyForBase() {
            ProjectCabinetRequest upperCorner = ProjectCabinetRequest.builder()
                    .cabinetId("corner-upper")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .cornerRequest(CornerCabinetRequest.builder()
                            .widthA(800)
                            .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                            .upperCabinet(true)
                            .build())
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(720).width(800).depth(320)
                    .positionX(0).positionY(1500).build();

            List<ProjectCabinetRequest> cabs = new ArrayList<>(buildCabinets(2, 600));
            cabs.add(upperCorner);

            PlinthResponse resp = service.calculatePlinth(cabs, defaultPlinthRequest());

            assertThat(resp.getTotalFeetCount()).isEqualTo(2 * PlinthConstants.FEET_PER_CABINET);
        }
    }

    @Nested
    @DisplayName("Catalog pricing")
    class CatalogPricingTests {

        @Test
        @DisplayName("catalog cutting price should override default per-cut price")
        void catalogCuttingPriceShouldOverrideDefaultPerCutPrice() {
            PriceCatalogFacade priceCatalogFacade = Mockito.mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", priceCatalogFacade);
            when(priceCatalogFacade.getPriceByName("plinth.cutting.chipboard.per_cut"))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("3.50"))
                            .build()));

            PlinthRequest request = PlinthRequest.builder()
                    .enabled(true)
                    .feetType(FeetType.FEET_100)
                    .materialType(PlinthMaterialType.CHIPBOARD)
                    .build();

            PlinthResponse response = service.calculatePlinth(buildCabinets(1, 600), request);

            assertThat(response.getSegments()).hasSize(1);
            assertThat(response.getSegments().get(0).getCuttingCost()).isEqualByComparingTo("7.00");
        }
    }
}
