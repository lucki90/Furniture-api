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
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.EnclosureConfig;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@DisplayName("EnclosureCalculationService Tests")
class EnclosureCalculationServiceTest {

    private EnclosureCalculationService service;

    @BeforeEach
    void setUp() {
        service = new EnclosureCalculationService();
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    /**
     * Domyślne ustawienia globalne (plinth=100, dist=560, fillerW=50, suppH=30, suppW=50).
     */
    private UserSettingsResponse defaultSettings() {
        return UserSettingsResponse.builder()
                .defaultPlinthHeightMm(100)
                .defaultCountertopThicknessMm(38)
                .defaultUpperFillerHeightMm(100)
                .defaultDistanceFromWallMm(560)
                .defaultPlinthSetbackMm(60)
                .defaultFillerWidthMm(50)
                .defaultFrontGapMm(2)
                .defaultSupportHeightReductionMm(30)
                .defaultSupportWidthReductionMm(50)
                .build();
    }

    /**
     * Buduje minimalny ProjectCabinetRequest (dolna szafka) z podanymi wartościami.
     */
    private ProjectCabinetRequest buildCabinet(
            String id,
            int height,
            EnclosureConfig left,
            EnclosureConfig right,
            Integer distOverride) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(height)
                .width(600)
                .depth(560)
                .leftEnclosure(left)
                .rightEnclosure(right)
                .distanceFromWallMm(distOverride)
                .build();
    }

    /**
     * Buduje minimalny ProjectCabinetRequest (szafka wisząca).
     */
    private ProjectCabinetRequest buildUpperCabinet(EnclosureConfig left) {
        return ProjectCabinetRequest.builder()
                .cabinetId("cab1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(720)
                .width(600)
                .depth(300)
                .leftEnclosure(left)
                .rightEnclosure(null)
                .distanceFromWallMm(null)
                .build();
    }

    /**
     * Buduje minimalny ProjectCabinetRequest (słupek TALL_CABINET).
     */
    private ProjectCabinetRequest buildTallCabinet(EnclosureConfig left) {
        return ProjectCabinetRequest.builder()
                .cabinetId("cab1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                .openingType(OpeningModelEnum.HANDLE)
                .height(2100)
                .width(600)
                .depth(560)
                .leftEnclosure(left)
                .rightEnclosure(null)
                .distanceFromWallMm(null)
                .build();
    }

    private EnclosureConfig enclosure(EnclosureType type, boolean support) {
        return EnclosureConfig.builder().type(type).supportPlate(support).build();
    }

    private ProjectWallRequest islandWall(
            Boolean leftPanel,
            Boolean rightPanel,
            Boolean backBlenda,
            IslandAdjacentSideEnum adjacent) {
        return ProjectWallRequest.builder()
                .wallType(WallTypeEnum.ISLAND)
                .widthMm(2400)
                .heightMm(1500)
                .islandDepthMm(900)
                .leftSidePanelEnabled(leftPanel)
                .rightSidePanelEnabled(rightPanel)
                .backBlendaEnabled(backBlenda)
                .adjacentToWall(adjacent)
                .build();
    }

    private ProjectWallRequest linearWallWithPlinth(int plinthHeightMm) {
        return ProjectWallRequest.builder()
                .wallType(WallTypeEnum.MAIN)
                .widthMm(2400)
                .heightMm(2600)
                .plinth(PlinthRequest.builder()
                        .enabled(true)
                        .heightMm(plinthHeightMm)
                        .build())
                .build();
    }

    // ── NONE / empty input ────────────────────────────────────────────────────

    @Nested
    @DisplayName("NONE type / empty cabinets")
    class NoneTypeTests {

        @Test
        @DisplayName("Should return empty list when cabinet list is null")
        void shouldReturnEmptyForNullList() {
            List<EnclosureResponse> result = service.calculateEnclosures(null, defaultSettings());
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when cabinet list is empty")
        void shouldReturnEmptyForEmptyList() {
            List<EnclosureResponse> result = service.calculateEnclosures(List.of(), defaultSettings());
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when enclosure type is NONE on both sides")
        void shouldReturnEmptyForNoneType() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.NONE, false),
                    enclosure(EnclosureType.NONE, false),
                    null);

            List<EnclosureResponse> result = service.calculateEnclosures(List.of(cabinet), defaultSettings());
            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("Should return empty list when enclosure configs are null")
        void shouldReturnEmptyForNullEnclosureConfigs() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720, null, null, null);

            List<EnclosureResponse> result = service.calculateEnclosures(List.of(cabinet), defaultSettings());
            assertThat(result).isEmpty();
        }
    }

    // ── SIDE_PLATE_WITH_PLINTH ────────────────────────────────────────────────

    @Nested
    @DisplayName("SIDE_PLATE_WITH_PLINTH")
    class SidePlateWithPlinthTests {

        @Test
        @DisplayName("Should generate 2 boards: side plate + perpendicular plinth")
        void shouldGenerateTwoBoardsForLeftSide() {
            int cabinetHeight = 720;
            ProjectCabinetRequest cabinet = buildCabinet("cab1", cabinetHeight,
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false),
                    null,
                    null);

            List<EnclosureResponse> result = service.calculateEnclosures(List.of(cabinet), defaultSettings());

            assertThat(result).hasSize(1);
            EnclosureResponse enc = result.get(0);
            assertThat(enc.getCabinetId()).isEqualTo("cab1");
            assertThat(enc.isLeftSide()).isTrue();
            assertThat(enc.getEnclosureType()).isEqualTo(EnclosureType.SIDE_PLATE_WITH_PLINTH);
            assertThat(enc.getBoards()).hasSize(2);
        }

        @Test
        @DisplayName("Side plate height should equal corpus height")
        void sidePlateHeightEqualsCorpusH() {
            int cabinetHeight = 720;
            UserSettingsResponse settings = defaultSettings();

            ProjectCabinetRequest cabinet = buildCabinet("cab1", cabinetHeight,
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), settings).get(0);

            // Pierwsza płyta: płyta boczna H = corpusH
            assertThat(enc.getBoards().get(0).getHeightMm()).isEqualTo(cabinetHeight);
            // Druga płyta: cokół prostopadły H = plinthH
            assertThat(enc.getBoards().get(1).getHeightMm()).isEqualTo(settings.getDefaultPlinthHeightMm());
        }

        @Test
        @DisplayName("Should use wall plinth height override for perpendicular plinth board")
        void shouldUseWallPlinthHeightOverrideForPerpendicularPlinthBoard() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(
                    linearWallWithPlinth(130),
                    List.of(cabinet),
                    defaultSettings()).get(0);

            assertThat(enc.getBoards().get(1).getHeightMm()).isEqualTo(130);
        }

        @Test
        @DisplayName("Board width should equal distanceFromWall (global default)")
        void boardWidthEqualsDistFromWall() {
            int cabinetHeight = 720;
            UserSettingsResponse settings = defaultSettings(); // dist=560

            ProjectCabinetRequest cabinet = buildCabinet("cab1", cabinetHeight,
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), settings).get(0);

            assertThat(enc.getBoards().get(0).getWidthMm()).isEqualTo(560);
            assertThat(enc.getBoards().get(1).getWidthMm()).isEqualTo(560);
        }

        @Test
        @DisplayName("Should mark right side correctly when rightEnclosure is set")
        void shouldMarkRightSideFlag() {
            ProjectCabinetRequest cabinet = buildCabinet("cab2", 720,
                    null,
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false),
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            assertThat(enc.isLeftSide()).isFalse();
        }
    }

    // ── SIDE_PLATE_TO_FLOOR ───────────────────────────────────────────────────

    @Nested
    @DisplayName("SIDE_PLATE_TO_FLOOR")
    class SidePlateToFloorTests {

        @Test
        @DisplayName("Should generate single board with height = corpusH + plinthH")
        void shouldGenerateOneBoardWithFullHeight() {
            int cabinetHeight = 720;
            UserSettingsResponse settings = defaultSettings(); // plinthH = 100

            ProjectCabinetRequest cabinet = buildCabinet("cab1", cabinetHeight,
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    null,
                    null);

            List<EnclosureResponse> result = service.calculateEnclosures(List.of(cabinet), settings);

            assertThat(result).hasSize(1);
            EnclosureResponse enc = result.get(0);
            assertThat(enc.getBoards()).hasSize(1);
            assertThat(enc.getBoards().get(0).getHeightMm()).isEqualTo(cabinetHeight + 100);
        }

        @Test
        @DisplayName("Should use wall plinth height override for side plate to floor")
        void shouldUseWallPlinthHeightOverrideForSidePlateToFloor() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(
                    linearWallWithPlinth(130),
                    List.of(cabinet),
                    defaultSettings()).get(0);

            assertThat(enc.getBoards().get(0).getHeightMm()).isEqualTo(850);
        }

        @Test
        @DisplayName("Board width should equal distanceFromWall")
        void boardWidthEqualsDistFromWall() {
            UserSettingsResponse settings = defaultSettings(); // dist = 560

            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), settings).get(0);
            assertThat(enc.getBoards().get(0).getWidthMm()).isEqualTo(560);
        }
    }

    // ── PARALLEL_FILLER_STRIP ─────────────────────────────────────────────────

    @Nested
    @DisplayName("PARALLEL_FILLER_STRIP")
    class ParallelFillerStripTests {

        @Test
        @DisplayName("Without support plate: should generate 2 boards (blenda boczna + blenda prostopadła)")
        void withoutSupportPlateShouldGenerateTwoBoards() {
            int cabinetHeight = 720;

            ProjectCabinetRequest cabinet = buildCabinet("cab1", cabinetHeight,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            // blenda boczna + blenda prostopadła (1 szt. dla szafki dolnej)
            assertThat(enc.getBoards()).hasSize(2);
        }

        @Test
        @DisplayName("Without support plate: filler width should equal defaultFillerWidthMm")
        void fillerWidthEqualsDefaultFillerWidthMm() {
            UserSettingsResponse settings = defaultSettings(); // fillerW = 50

            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), settings).get(0);
            // width=50 (globalDefault), height=720-2*2=716 (frontGap=2 × 2 strony)
            assertThat(enc.getBoards().get(0).getWidthMm()).isEqualTo(50);
            assertThat(enc.getBoards().get(0).getHeightMm()).isEqualTo(716);
        }

        @Test
        @DisplayName("With support plate: should generate 3 boards (blenda boczna + podpora + blenda prostopadła)")
        void withSupportPlateShouldGenerateThreeBoards() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, true),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);
            assertThat(enc.getBoards()).hasSize(3);
        }

        @Test
        @DisplayName("With support plate: support width = fillerWidthMm, height = corpusH - suppH")
        void supportPlateDimensionsCorrect() {
            // Bug-fix 2026-06-08: podpora ma szerokość = szerokość blendy (NIE fillerWidthMm - suppWReduction).
            // fillerWidth=100 → supportW = 100; corpusH=720, suppH=30 → supportH = 690.
            UserSettingsResponse settings = UserSettingsResponse.builder()
                    .defaultPlinthHeightMm(100)
                    .defaultCountertopThicknessMm(38)
                    .defaultUpperFillerHeightMm(100)
                    .defaultDistanceFromWallMm(560)
                    .defaultPlinthSetbackMm(60)
                    .defaultFillerWidthMm(100)
                    .defaultFrontGapMm(2)
                    .defaultSupportHeightReductionMm(30)
                    .defaultSupportWidthReductionMm(50)
                    .build();

            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, true),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), settings).get(0);
            assertThat(enc.getBoards().get(1).getWidthMm()).isEqualTo(100);  // = szerokość blendy
            assertThat(enc.getBoards().get(1).getHeightMm()).isEqualTo(690); // 720-30
        }

        @Test
        @DisplayName("Bug-fix: with default settings (fillerW=50, suppWReduction=50) support is 50mm wide, NOT 1mm")
        void supportPlateNotCollapsedToOneMm_withDefaultSettings() {
            // Regresja błędu zgłoszonego 2026-06-08: domyślny fillerWidthMm(50) - supportWidthReductionMm(50) = 0
            // → poprzednio clamp do 1mm ("podpora 1mm grubości"). Teraz podpora = szerokość blendy (50mm).
            UserSettingsResponse settings = defaultSettings(); // fillerW=50, suppWReduction=50

            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, true),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), settings).get(0);

            var support = enc.getBoards().stream()
                    .filter(b -> b.getLabel().equals("Podpora blendy"))
                    .findFirst()
                    .orElseThrow();
            assertThat(support.getWidthMm()).isEqualTo(50);   // = fillerWidthMm, nie 1mm
            assertThat(support.getHeightMm()).isEqualTo(690); // 720-30
        }

        @Test
        @DisplayName("Bug-fix: support width follows fillerWidthOverrideMm when set")
        void supportPlateWidthFollowsOverride() {
            EnclosureConfig config = EnclosureConfig.builder()
                    .type(EnclosureType.PARALLEL_FILLER_STRIP)
                    .supportPlate(true)
                    .fillerWidthOverrideMm(80)
                    .build();

            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720, config, null, null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            var support = enc.getBoards().stream()
                    .filter(b -> b.getLabel().equals("Podpora blendy"))
                    .findFirst()
                    .orElseThrow();
            assertThat(support.getWidthMm()).isEqualTo(80); // = fillerWidthOverrideMm
        }

        @Test
        @DisplayName("With fillerWidthOverrideMm: should use override width instead of global setting")
        void withFillerWidthOverrideMm_usesOverrideInsteadOfGlobal() {
            // Global fillerWidth = 50mm, override = 80mm
            EnclosureConfig config = EnclosureConfig.builder()
                    .type(EnclosureType.PARALLEL_FILLER_STRIP)
                    .supportPlate(false)
                    .fillerWidthOverrideMm(80)
                    .build();

            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720, config, null, null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            // Should use 80mm (override), not 50mm (global default)
            // 2 boards: blenda boczna + blenda prostopadła
            assertThat(enc.getBoards()).hasSize(2);
            assertThat(enc.getBoards().get(0).getLabel()).isEqualTo("Blenda boczna");
            assertThat(enc.getBoards().get(0).getWidthMm()).isEqualTo(80);
        }

        @Test
        @DisplayName("Base cabinet: should add 1 perpendicular closing board")
        void baseCabinet_onePerpBoard() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            long perpCount = enc.getBoards().stream()
                    .filter(b -> b.getLabel().equals("Blenda prostopadła"))
                    .count();
            assertThat(perpCount).isEqualTo(1);
        }

        @Test
        @DisplayName("Upper cabinet: should add 1 perpendicular closing board")
        void upperCabinet_onePerpBoard() {
            ProjectCabinetRequest cabinet = buildUpperCabinet(
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, false));

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            long perpCount = enc.getBoards().stream()
                    .filter(b -> b.getLabel().equals("Blenda prostopadła"))
                    .count();
            assertThat(perpCount).isEqualTo(1);
        }

        @Test
        @DisplayName("Tall cabinet: should add 2 perpendicular closing boards")
        void tallCabinet_twoPerpBoards() {
            ProjectCabinetRequest cabinet = buildTallCabinet(
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, false));

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            long perpCount = enc.getBoards().stream()
                    .filter(b -> b.getLabel().equals("Blenda prostopadła"))
                    .count();
            assertThat(perpCount).isEqualTo(2);
        }

        @Test
        @DisplayName("Perpendicular board dimensions: W=fillerWidthMm, H=distanceFromWallMm")
        void perpBoardDimensions() {
            // fillerW = 50mm (global), dist = 560mm (global)
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            var perpBoard = enc.getBoards().stream()
                    .filter(b -> b.getLabel().equals("Blenda prostopadła"))
                    .findFirst()
                    .orElseThrow();
            assertThat(perpBoard.getWidthMm()).isEqualTo(50);  // fillerWidthMm
            assertThat(perpBoard.getHeightMm()).isEqualTo(560); // distanceFromWallMm
        }
    }

    // ── Per-cabinet distanceFromWall override ─────────────────────────────────

    @Nested
    @DisplayName("Per-cabinet distanceFromWall override")
    class DistanceOverrideTests {

        @Test
        @DisplayName("Should use per-cabinet distanceFromWallMm when set, not global default")
        void shouldUsePerCabinetDistanceOverride() {
            // Global: 560, per-cabinet override: 620
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false),
                    null,
                    620);

            UserSettingsResponse settings = defaultSettings(); // dist=560 (should be ignored)

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), settings).get(0);

            // Board width should be 620 (override), not 560 (global)
            assertThat(enc.getBoards().get(0).getWidthMm()).isEqualTo(620);
        }

        @Test
        @DisplayName("Should use global distanceFromWallMm when per-cabinet value is null")
        void shouldUseGlobalDistanceWhenNoOverride() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    null,
                    null);

            UserSettingsResponse settings = defaultSettings(); // dist=560

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), settings).get(0);
            assertThat(enc.getBoards().get(0).getWidthMm()).isEqualTo(560);
        }
    }

    // ── Szafki wiszące — inne typy obudów ─────────────────────────────────────

    @Nested
    @DisplayName("Upper cabinet enclosures (different semantics)")
    class UpperCabinetEnclosureTests {

        @Test
        @DisplayName("SIDE_PLATE_WITH_PLINTH for upper: 1 board only (no plinth), H = corpusH - frontGap")
        void sideWithPlinth_upperCabinet_oneBoardNoPlinth() {
            // corpusH=720, frontGap=2 → H = 720 - 2 = 718
            // Wzór: frontHeight + SPACE_BETWEEN_WREATH_AND_FRONT = (corpusH-2*gap) + gap = corpusH - gap
            ProjectCabinetRequest cabinet = buildUpperCabinet(
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false));

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            // Tylko 1 płyta (bez cokołu prostopadłego)
            assertThat(enc.getBoards()).hasSize(1);
            assertThat(enc.getBoards().get(0).getLabel()).isEqualTo("Płyta boczna");
            assertThat(enc.getBoards().get(0).getHeightMm()).isEqualTo(718); // 720 - 2 (corpusH - frontGapMm)
        }

        @Test
        @DisplayName("SIDE_PLATE_WITH_PLINTH for base cabinet: still 2 boards (regression)")
        void sideWithPlinth_baseCabinet_stillTwoBoards() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            assertThat(enc.getBoards()).hasSize(2); // płyta boczna + cokół prostopadły
            assertThat(enc.getBoards().get(0).getHeightMm()).isEqualTo(720); // corpusH bez zmian
        }

        @Test
        @DisplayName("SIDE_PLATE_TO_FLOOR for upper: 1 board 'Płyta boczna do sufitu', H = corpusH - frontGap + upperFillerH")
        void sideToFloor_upperCabinet_toCeiling() {
            // corpusH=720, frontGap=2, upperFillerH=100 → H = 720 - 2 + 100 = 818
            ProjectCabinetRequest cabinet = buildUpperCabinet(
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false));

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            assertThat(enc.getBoards()).hasSize(1);
            assertThat(enc.getBoards().get(0).getLabel()).isEqualTo("Płyta boczna do sufitu");
            assertThat(enc.getBoards().get(0).getHeightMm()).isEqualTo(818); // 720 - 2 + 100
        }

        @Test
        @DisplayName("SIDE_PLATE_TO_FLOOR for base cabinet: still 'Płyta boczna do podłogi' H=corpusH+plinthH (regression)")
        void sideToFloor_baseCabinet_unchanged() {
            // corpusH=720, plinthH=100 → H = 820
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            assertThat(enc.getBoards()).hasSize(1);
            assertThat(enc.getBoards().get(0).getLabel()).isEqualTo("Płyta boczna do podłogi");
            assertThat(enc.getBoards().get(0).getHeightMm()).isEqualTo(820); // 720 + 100
        }
    }

    // ── Obie strony jednocześnie ───────────────────────────────────────────────

    @Nested
    @DisplayName("Obie strony jednocześnie — lewa i prawa obudowa")
    class BothSidesTests {

        @Test
        @DisplayName("Lewa SIDE_PLATE_TO_FLOOR + prawa SIDE_PLATE_WITH_PLINTH → 2 odpowiedzi EnclosureResponse")
        void bothSidesDifferentTypes_returnsTwoResponses() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false),
                    null);

            List<EnclosureResponse> result = service.calculateEnclosures(List.of(cabinet), defaultSettings());

            assertThat(result).hasSize(2);
            // Jedna po lewej, jedna po prawej
            long leftCount = result.stream().filter(EnclosureResponse::isLeftSide).count();
            long rightCount = result.stream().filter(r -> !r.isLeftSide()).count();
            assertThat(leftCount).isEqualTo(1);
            assertThat(rightCount).isEqualTo(1);
        }

        @Test
        @DisplayName("Lewa PARALLEL_FILLER_STRIP + prawa SIDE_PLATE_TO_FLOOR → poprawne typy w obu odpowiedziach")
        void bothSidesSameEnclosureType_correctTypesInResponse() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, false),
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    null);

            List<EnclosureResponse> result = service.calculateEnclosures(List.of(cabinet), defaultSettings());

            assertThat(result).hasSize(2);

            EnclosureResponse left = result.stream().filter(EnclosureResponse::isLeftSide).findFirst().orElseThrow();
            EnclosureResponse right = result.stream().filter(r -> !r.isLeftSide()).findFirst().orElseThrow();

            assertThat(left.getEnclosureType()).isEqualTo(EnclosureType.PARALLEL_FILLER_STRIP);
            assertThat(right.getEnclosureType()).isEqualTo(EnclosureType.SIDE_PLATE_TO_FLOOR);
        }

        @Test
        @DisplayName("Dwie szafki, każda z jedną obudową → 2 odpowiedzi (po jednej na szafkę)")
        void twoCabinetsOneEnclosureEach_twoResponses() {
            ProjectCabinetRequest cab1 = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false), null, null);
            ProjectCabinetRequest cab2 = buildCabinet("cab2", 720,
                    null, enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false), null);

            List<EnclosureResponse> result = service.calculateEnclosures(
                    List.of(cab1, cab2), defaultSettings());

            assertThat(result).hasSize(2);
            assertThat(result.stream().map(EnclosureResponse::getCabinetId).toList())
                    .containsExactlyInAnyOrder("cab1", "cab2");
        }
    }

    @Nested
    @DisplayName("calculateOuterWidthMm")
    class OuterWidthTests {

        @Test
        @DisplayName("NONE returns 0")
        void noneReturnsZero() {
            assertThat(service.calculateOuterWidthMm(enclosure(EnclosureType.NONE, false), 50)).isZero();
            assertThat(service.calculateOuterWidthMm(null, 50)).isZero();
        }

        @Test
        @DisplayName("SIDE_PLATE returns board thickness 18mm")
        void sidePlateReturnsBoardThickness() {
            assertThat(service.calculateOuterWidthMm(enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false), 50))
                    .isEqualTo(18);
            assertThat(service.calculateOuterWidthMm(enclosure(EnclosureType.SIDE_PLATE_WITH_PLINTH, false), 50))
                    .isEqualTo(18);
        }

        @Test
        @DisplayName("PARALLEL_FILLER_STRIP without override returns global filler width")
        void parallelFillerWithoutOverrideReturnsGlobalWidth() {
            assertThat(service.calculateOuterWidthMm(enclosure(EnclosureType.PARALLEL_FILLER_STRIP, false), 50))
                    .isEqualTo(50);
        }

        @Test
        @DisplayName("PARALLEL_FILLER_STRIP with override returns override width")
        void parallelFillerWithOverrideReturnsOverrideWidth() {
            EnclosureConfig config = EnclosureConfig.builder()
                    .type(EnclosureType.PARALLEL_FILLER_STRIP)
                    .fillerWidthOverrideMm(80)
                    .build();

            assertThat(service.calculateOuterWidthMm(config, 50)).isEqualTo(80);
        }
    }

    @Nested
    @DisplayName("Island wall-level enclosure panels")
    class IslandPanelsTests {

        @Test
        @DisplayName("Island with both side panels adds left/right wall-level enclosures")
        void islandWithSidePanels_generatesLeftAndRightPanels() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720, null, null, null);
            List<EnclosureResponse> result = service.calculateEnclosures(
                    islandWall(true, true, false, IslandAdjacentSideEnum.NONE),
                    List.of(cabinet),
                    defaultSettings());

            assertThat(result).filteredOn(r -> r.getCabinetId().startsWith("ISLAND_")).hasSize(2);
            assertThat(result).anySatisfy(r -> {
                assertThat(r.getCabinetId()).isEqualTo("ISLAND_LEFT_PANEL");
                assertThat(r.getBoards()).singleElement().satisfies(board -> {
                    assertThat(board.getLabel()).isEqualTo("Panel boczny wyspy");
                    assertThat(board.getWidthMm()).isEqualTo(900);
                    assertThat(board.getHeightMm()).isEqualTo(820);
                });
            });
            assertThat(result).anySatisfy(r -> assertThat(r.getCabinetId()).isEqualTo("ISLAND_RIGHT_PANEL"));
        }

        @Test
        @DisplayName("Adjacent LEFT silently suppresses left panel even when checkbox is true")
        void islandAdjacentLeft_suppressesLeftPanel() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720, null, null, null);
            List<EnclosureResponse> result = service.calculateEnclosures(
                    islandWall(true, true, false, IslandAdjacentSideEnum.LEFT),
                    List.of(cabinet),
                    defaultSettings());

            assertThat(result).noneMatch(r -> "ISLAND_LEFT_PANEL".equals(r.getCabinetId()));
            assertThat(result).anyMatch(r -> "ISLAND_RIGHT_PANEL".equals(r.getCabinetId()));
        }

        @Test
        @DisplayName("Back blenda is generated only for one-sided island without BACK cabinets")
        void islandBackBlenda_onlyForOneSidedIsland() {
            ProjectCabinetRequest frontCabinet = buildCabinet("cab1", 720, null, null, null);
            ProjectCabinetRequest backCabinet = buildCabinet("cab2", 720, null, null, null);
            backCabinet.setCabinetSide(CabinetSideEnum.BACK);

            List<EnclosureResponse> oneSided = service.calculateEnclosures(
                    islandWall(false, false, true, IslandAdjacentSideEnum.NONE),
                    List.of(frontCabinet),
                    defaultSettings());
            List<EnclosureResponse> twoSided = service.calculateEnclosures(
                    islandWall(false, false, true, IslandAdjacentSideEnum.NONE),
                    List.of(frontCabinet, backCabinet),
                    defaultSettings());

            assertThat(oneSided).anySatisfy(r -> {
                assertThat(r.getCabinetId()).isEqualTo("ISLAND_BACK_BLENDA");
                assertThat(r.getBoards()).singleElement().satisfies(board -> {
                    assertThat(board.getLabel()).isEqualTo("Tylna blenda dekoracyjna wyspy");
                    assertThat(board.getWidthMm()).isEqualTo(2400);
                });
            });
            assertThat(twoSided).noneMatch(r -> "ISLAND_BACK_BLENDA".equals(r.getCabinetId()));
        }
    }

    // ── Cost calculation ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("Cost calculation")
    class CostTests {

        @Test
        @DisplayName("Total cost should be sum of materialCost and cuttingCost")
        void totalCostShouldBeMaterialPlusCutting() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            assertThat(enc.getTotalCost())
                    .isEqualByComparingTo(enc.getMaterialCost().add(enc.getCuttingCost()));
        }

        @Test
        @DisplayName("Without catalog prices material and cutting cost should be zero and pricing should be incomplete")
        void materialCostShouldBeZeroWithoutCatalogPrices() {
            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.PARALLEL_FILLER_STRIP, true),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            assertThat(enc.getMaterialCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(enc.getCuttingCost()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(enc).extracting(
                            EnclosureResponse::isMaterialPriceConfigured,
                            EnclosureResponse::isCuttingPriceConfigured,
                            EnclosureResponse::isPricingComplete)
                    .containsExactly(false, false, false);
            assertThat(enc.getMissingPriceEntries()).contains("enclosure.board.m2", "enclosure.cutting.m");
        }

        @Test
        @DisplayName("Should use catalog prices for enclosure board and cutting when available")
        void shouldUseCatalogPricesWhenAvailable() {
            PriceCatalogFacade priceCatalogFacade = Mockito.mock(PriceCatalogFacade.class);
            ReflectionTestUtils.setField(service, "priceCatalogFacade", priceCatalogFacade);
            when(priceCatalogFacade.getPriceByName("enclosure.board.m2"))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("100.00"))
                            .build()));
            when(priceCatalogFacade.getPriceByName("enclosure.cutting.m"))
                    .thenReturn(java.util.Optional.of(PriceEntryDto.builder()
                            .price(new BigDecimal("4.00"))
                            .build()));

            ProjectCabinetRequest cabinet = buildCabinet("cab1", 720,
                    enclosure(EnclosureType.SIDE_PLATE_TO_FLOOR, false),
                    null,
                    null);

            EnclosureResponse enc = service.calculateEnclosures(List.of(cabinet), defaultSettings()).get(0);

            assertThat(enc.getMaterialCost()).isEqualByComparingTo("45.92");
            assertThat(enc.getCuttingCost()).isEqualByComparingTo("11.04");
            assertThat(enc.getTotalCost()).isEqualByComparingTo("56.96");
        }
    }
}
