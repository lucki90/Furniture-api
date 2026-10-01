package pl.lucki.furniture_api.kitchen.domain.layout;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Unit tests for CabinetPositionCalculator — obliczanie pozycji Y szafek na ścianie.
 */
@DisplayName("CabinetPositionCalculator")
class CabinetPositionCalculatorTest {

    private CabinetPositionCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new CabinetPositionCalculator();
    }

    // ─── helpers ────────────────────────────────────────────────────────────

    private ProjectCabinetRequest baseCabinet(int height, int width) {
        return ProjectCabinetRequest.builder()
                .cabinetId("base-1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(height)
                .width(width)
                .depth(560)
                .build();
    }

    private ProjectCabinetRequest tallCabinet() {
        return ProjectCabinetRequest.builder()
                .cabinetId("tall-1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                .openingType(OpeningModelEnum.HANDLE)
                .height(2400)
                .width(600)
                .depth(560)
                .build();
    }

    private ProjectCabinetRequest upperCabinet(int height, PositioningMode mode, Integer gap) {
        return upperCabinet(height, 600, 0, mode, gap, null);
    }

    private ProjectCabinetRequest upperCabinet(int height, int width, int posX,
            PositioningMode mode, Integer gapFromCountertop, Integer gapFromAnchor) {
        return ProjectCabinetRequest.builder()
                .cabinetId("upper-1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(height)
                .width(width)
                .depth(320)
                .positionX(posX)
                .positioningMode(mode)
                .gapFromCountertopMm(gapFromCountertop)
                .gapFromAnchorMm(gapFromAnchor)
                .build();
    }

    private ProjectCabinetRequest tallCabinetAt(String id, int height, int width, int posX) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(KitchenCabinetTypeEnum.TALL_CABINET)
                .openingType(OpeningModelEnum.HANDLE)
                .height(height)
                .width(width)
                .depth(560)
                .positionX(posX)
                .build();
    }

    private ProjectCabinetRequest fridgeCabinetAt(String id, int height, int width, int posX) {
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_FRIDGE)
                .openingType(OpeningModelEnum.HANDLE)
                .height(height)
                .width(width)
                .depth(560)
                .positionX(posX)
                .build();
    }

    // ── calculatePositionY — BASE cabinet ───────────────────────────────────

    @Nested
    @DisplayName("calculatePositionY() — szafki dolne")
    class BaseCabinetPositionTests {

        @Test
        @DisplayName("BASE_ONE_DOOR — positionY = plinthHeightMm")
        void baseCabinet_returnsPlintheHeight() {
            ProjectCabinetRequest cabinet = baseCabinet(720, 600);
            int result = calculator.calculatePositionY(cabinet, 2400, 100, 38, 100, 720);
            assertThat(result).isEqualTo(100);
        }

        @Test
        @DisplayName("BASE_ONE_DOOR bez cokołu (plinth=0) — positionY = 0")
        void baseCabinet_noPlinthe_returns0() {
            ProjectCabinetRequest cabinet = baseCabinet(720, 600);
            int result = calculator.calculatePositionY(cabinet, 2400, 0, 38, 100, 720);
            assertThat(result).isZero();
        }
    }

    // ── calculatePositionY — TALL cabinet ───────────────────────────────────

    @Nested
    @DisplayName("calculatePositionY() — słupki")
    class TallCabinetPositionTests {

        @Test
        @DisplayName("TALL_CABINET — positionY = plinthHeightMm")
        void tallCabinet_returnsPlinthHeight() {
            ProjectCabinetRequest cabinet = tallCabinet();
            int result = calculator.calculatePositionY(cabinet, 2400, 100, 38, 100, 720);
            assertThat(result).isEqualTo(100);
        }
    }

    // ── calculatePositionY — CORNER cabinet ─────────────────────────────────

    @Nested
    @DisplayName("calculatePositionY() — szafka narożna")
    class CornerCabinetPositionTests {

        private ProjectCabinetRequest cornerCabinet(boolean upperCabinet, int height) {
            return ProjectCabinetRequest.builder()
                    .cabinetId("corner-1")
                    .kitchenCabinetType(KitchenCabinetTypeEnum.CORNER_CABINET)
                    .cornerRequest(CornerCabinetRequest.builder()
                            .widthA(800)
                            .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                            .upperCabinet(upperCabinet)
                            .build())
                    .openingType(OpeningModelEnum.HANDLE)
                    .height(height)
                    .width(800)
                    .depth(upperCabinet ? 320 : 510)
                    .build();
        }

        @Test
        @DisplayName("dolna szafka narożna — positionY = plinthHeightMm")
        void baseCorner_returnsPlinthHeight() {
            int result = calculator.calculatePositionY(cornerCabinet(false, 720), 2400, 100, 38, 100, 720);
            assertThat(result).isEqualTo(100);
        }

        @Test
        @DisplayName("górna szafka narożna — pozycja jak szafki wiszącej: wallH − blenda − wysokość")
        void upperCorner_returnsCeilingPosition() {
            int result = calculator.calculatePositionY(cornerCabinet(true, 400), 2400, 100, 38, 100, 720);
            assertThat(result).isEqualTo(1900);
        }

        @Test
        @DisplayName("górna szafka narożna nie wpływa na wysokość blatu")
        void upperCorner_ignoredByMaxBaseCorpusHeight() {
            List<ProjectCabinetRequest> cabinets = List.of(baseCabinet(720, 600), cornerCabinet(true, 900));
            assertThat(calculator.findMaxBaseCorpusHeight(cabinets)).isEqualTo(720);
        }
    }

    // ── calculatePositionY — UPPER cabinet CEILING mode ─────────────────────

    @Nested
    @DisplayName("calculatePositionY() — szafki wiszące RELATIVE_TO_CEILING")
    class UpperCeilingModeTests {

        @Test
        @DisplayName("CEILING: wallH=2400, filler=100, cabinetH=720 → positionY=1580")
        void ceilingMode_calculatesCorrectly() {
            ProjectCabinetRequest cabinet = upperCabinet(720, PositioningMode.RELATIVE_TO_CEILING, null);
            // 2400 - 100 - 720 = 1580
            int result = calculator.calculatePositionY(cabinet, 2400, 100, 38, 100, 720);
            assertThat(result).isEqualTo(1580);
        }

        @Test
        @DisplayName("CEILING: wynik ujemny → zwraca 0 (nie może być poniżej podłogi)")
        void ceilingMode_negativeResult_returnsZero() {
            // wallH=500, filler=100, cabinetH=720 → 500-100-720 = -320 → max(0, -320) = 0
            ProjectCabinetRequest cabinet = upperCabinet(720, PositioningMode.RELATIVE_TO_CEILING, null);
            int result = calculator.calculatePositionY(cabinet, 500, 100, 38, 100, 720);
            assertThat(result).isZero();
        }

        @Test
        @DisplayName("null positioningMode → domyślnie CEILING")
        void nullPositioningMode_defaultsToCeiling() {
            ProjectCabinetRequest cabinet = upperCabinet(720, null, null);
            // bez trybu: powinien liczyć jak CEILING: 2400-100-720=1580
            int result = calculator.calculatePositionY(cabinet, 2400, 100, 38, 100, 720);
            assertThat(result).isEqualTo(1580);
        }
    }

    // ── calculatePositionY — UPPER cabinet COUNTERTOP mode ──────────────────

    @Nested
    @DisplayName("calculatePositionY() — szafki wiszące RELATIVE_TO_COUNTERTOP")
    class UpperCountertopModeTests {

        @Test
        @DisplayName("COUNTERTOP: plinth=100, maxBaseH=720, countertop=38, gap=500 → positionY=1358")
        void countertopMode_calculatesCorrectly() {
            ProjectCabinetRequest cabinet = upperCabinet(720, PositioningMode.RELATIVE_TO_COUNTERTOP, 500);
            // countertopHeight = 100 + 720 + 38 = 858; positionY = 858 + 500 = 1358
            int result = calculator.calculatePositionY(cabinet, 2400, 100, 38, 100, 720);
            assertThat(result).isEqualTo(1358);
        }

        @Test
        @DisplayName("COUNTERTOP: null gap → domyślnie 500mm")
        void countertopMode_nullGap_defaults500() {
            ProjectCabinetRequest cabinet = upperCabinet(720, PositioningMode.RELATIVE_TO_COUNTERTOP, null);
            // countertopHeight = 100+720+38=858; gap=500 default → 1358
            int result = calculator.calculatePositionY(cabinet, 2400, 100, 38, 100, 720);
            assertThat(result).isEqualTo(1358);
        }
    }

    // ── findMaxBaseCorpusHeight ──────────────────────────────────────────────

    @Nested
    @DisplayName("findMaxBaseCorpusHeight()")
    class FindMaxBaseCorpusHeightTests {

        @Test
        @DisplayName("Lista szafek z blatem — zwraca maksymalną wysokość")
        void baseCabinets_returnsMaxHeight() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    baseCabinet(720, 600),
                    baseCabinet(800, 800)  // wyższy
            );
            assertThat(calculator.findMaxBaseCorpusHeight(cabinets)).isEqualTo(800);
        }

        @Test
        @DisplayName("Pusta lista — zwraca domyślnie 720mm")
        void emptyList_returnsDefault720() {
            assertThat(calculator.findMaxBaseCorpusHeight(List.of())).isEqualTo(720);
        }

        @Test
        @DisplayName("Tylko wiszące (requiresCountertop=false) — zwraca domyślnie 720mm")
        void onlyUpperCabinets_returnsDefault() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    upperCabinet(720, PositioningMode.RELATIVE_TO_CEILING, null)
            );
            assertThat(calculator.findMaxBaseCorpusHeight(cabinets)).isEqualTo(720);
        }

        @Test
        @DisplayName("Mix: dolne + wiszące — liczy tylko dolne")
        void mixedCabinets_countsOnlyBase() {
            List<ProjectCabinetRequest> cabinets = List.of(
                    baseCabinet(720, 600),
                    upperCabinet(900, PositioningMode.RELATIVE_TO_CEILING, null)  // wyższe, ale wiszące
            );
            // Upper cabinet ma height=900 ale requiresCountertop=false, więc max z dolnych = 720
            assertThat(calculator.findMaxBaseCorpusHeight(cabinets)).isEqualTo(720);
        }
    }

    // ── calculatePositionY — UPPER (CEILING mode) + TALL/BASE_FRIDGE obecne na ścianie ──────────

    @Nested
    @DisplayName("calculatePositionY() — CEILING mode, TALL/BASE_FRIDGE nie wpływa na pozycję")
    class UpperCeilingModeWithAnchorsTests {
        // Uwaga: gapFromAnchorMm NIE wpływa na obliczoną pozycję — służy wyłącznie do walidacji.
        // CEILING mode zawsze: wallH - fillerH - cabinetH.

        @Test
        @DisplayName("CEILING: wallH=2600, filler=100, upperH=400 → positionY=2100 (słupek w zasięgu X nie zmienia pozycji)")
        void upperAboveSingleTall_usesCeilingFormula() {
            // tallTop = 100 + 2000 = 2100; ceiling formula = 2600-100-400 = 2100 (tożsame w tym przypadku)
            ProjectCabinetRequest tall = tallCabinetAt("tall-1", 2000, 600, 0);
            ProjectCabinetRequest upper = upperCabinet(400, 600, 0, PositioningMode.RELATIVE_TO_CEILING, null, null);

            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(tall));

            assertThat(result).isEqualTo(2100);  // 2600 - 100 - 400 = 2100
        }

        @Test
        @DisplayName("CEILING: 2 słupki różnych wysokości w X-range → pozycja od sufitu, nie od najwyższego słupka")
        void upperAboveMultipleTalls_usesCeilingNotMaxTall() {
            // tall1: top=2100; tall2: top=2300 → STARY kod dawałby 2300, NOWY: 2600-100-300=2200
            ProjectCabinetRequest tall1 = tallCabinetAt("tall-1", 2000, 600, 0);
            ProjectCabinetRequest tall2 = tallCabinetAt("tall-2", 2200, 600, 600);
            ProjectCabinetRequest upper = upperCabinet(300, 1200, 0, PositioningMode.RELATIVE_TO_CEILING, null, null);

            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(tall1, tall2));

            assertThat(result).isEqualTo(2200);  // 2600 - 100 - 300 = 2200 (nie 2300!)
        }

        @Test
        @DisplayName("CEILING: gapFromAnchorMm=20 nie wpływa na positionY (gap to tylko walidacja)")
        void upperWithGapFromAnchor_doesNotAffectPosition() {
            // gapFromAnchorMm=20 → wyłącznie walidacja; pozycja: 2600-100-400=2100
            ProjectCabinetRequest tall = tallCabinetAt("tall-1", 2000, 600, 0);
            ProjectCabinetRequest upper = upperCabinet(400, 600, 0, PositioningMode.RELATIVE_TO_CEILING, null, 20);

            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(tall));

            assertThat(result).isEqualTo(2100);  // 2600 - 100 - 400 = 2100 (nie 2120!)
        }

        @Test
        @DisplayName("CEILING + gapFromAnchorMm=null → standardowa formuła sufitowa")
        void upperWithNullGapFromAnchor_usesCeilingFormula() {
            ProjectCabinetRequest tall = tallCabinetAt("tall-1", 2000, 600, 0);
            ProjectCabinetRequest upper = upperCabinet(400, 600, 0, PositioningMode.RELATIVE_TO_CEILING, null, null);

            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(tall));

            assertThat(result).isEqualTo(2100);  // 2600 - 100 - 400
        }

        @Test
        @DisplayName("CEILING: brak słupka w X-range → ta sama formuła sufitowa (brak kotwicy bez zmian)")
        void upperWithoutTallUnderneath_usesCeilingFormula() {
            ProjectCabinetRequest tall = tallCabinetAt("tall-1", 2000, 600, 1200);
            ProjectCabinetRequest upper = upperCabinet(400, 600, 0, PositioningMode.RELATIVE_TO_CEILING, null, null);

            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(tall));

            assertThat(result).isEqualTo(2100);  // 2600 - 100 - 400
        }

        @Test
        @DisplayName("CEILING: słupek częściowo w X-range → pozycja od sufitu (kotwica nie wpływa)")
        void upperPartiallyOverlappingTall_usesCeilingFormula() {
            ProjectCabinetRequest tall = tallCabinetAt("tall-1", 2000, 600, 800);
            ProjectCabinetRequest upper = upperCabinet(400, 1200, 0, PositioningMode.RELATIVE_TO_CEILING, null, null);

            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(tall));

            assertThat(result).isEqualTo(2100);  // 2600 - 100 - 400
        }

        @Test
        @DisplayName("RELATIVE_TO_COUNTERTOP + słupek w X-range → nie używa TALL, używa blatu")
        void upperWithCountertopMode_ignoresTall() {
            ProjectCabinetRequest tall = tallCabinetAt("tall-1", 2000, 600, 0);
            ProjectCabinetRequest upper = upperCabinet(400, 600, 0, PositioningMode.RELATIVE_TO_COUNTERTOP, 500, null);

            // COUNTERTOP: plinth=100 + maxBase=720 + countertop=38 + gap=500 = 1358
            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(tall));

            assertThat(result).isEqualTo(1358);
        }

        @Test
        @DisplayName("findMaxTallTopInXRange — krawędzie dotykające się = brak overlapa")
        void findMaxTallTopInXRange_touchingEdges_noOverlap() {
            ProjectCabinetRequest tall = tallCabinetAt("tall-1", 2000, 600, 0);
            List<ProjectCabinetRequest> talls = List.of(tall);

            var result = calculator.findMaxTallTopInXRange(talls, 600, 1200, 100);

            assertThat(result.isEmpty()).isTrue();
        }

        @Test
        @DisplayName("findMaxTallTopInXRange — brak słupków → empty")
        void findMaxTallTopInXRange_noTalls_empty() {
            var result = calculator.findMaxTallTopInXRange(List.of(), 0, 600, 100);
            assertThat(result.isEmpty()).isTrue();
        }

        @Test
        @DisplayName("CEILING + BASE_FRIDGE w X-range → pozycja od sufitu (lodówka nie wpływa na positionY)")
        void upperAboveFridge_usesCeilingFormula() {
            ProjectCabinetRequest fridge = fridgeCabinetAt("fridge-1", 2000, 600, 0);
            ProjectCabinetRequest upper = upperCabinet(400, 600, 0, PositioningMode.RELATIVE_TO_CEILING, null, null);

            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(fridge));

            assertThat(result).isEqualTo(2100);  // 2600 - 100 - 400
        }

        @Test
        @DisplayName("CEILING + TALL + BASE_FRIDGE w X-range → pozycja od sufitu (nie od wyższej kotwicy)")
        void upperAboveTallAndFridge_usesCeilingFormula() {
            // TALL: top=2100; FRIDGE: top=2300; CEILING: 2600-100-200=2300 (tożsame, ale z innego powodu)
            ProjectCabinetRequest tall = tallCabinetAt("tall-1", 2000, 600, 0);
            ProjectCabinetRequest fridge = fridgeCabinetAt("fridge-1", 2200, 600, 600);
            ProjectCabinetRequest upper = upperCabinet(200, 1200, 0, PositioningMode.RELATIVE_TO_CEILING, null, null);

            int result = calculator.calculatePositionY(upper, 2600, 100, 38, 100, 720, List.of(tall, fridge));

            assertThat(result).isEqualTo(2300);  // 2600 - 100 - 200 = 2300
        }
    }

    // ── validateWorkspaceGap ─────────────────────────────────────────────────

    @Nested
    @DisplayName("validateWorkspaceGap()")
    class ValidateWorkspaceGapTests {

        @Test
        @DisplayName("Gap >= 450mm — brak wyjątku")
        void sufficientGap_noException() {
            ProjectCabinetRequest upper = upperCabinet(720, PositioningMode.RELATIVE_TO_CEILING, null);
            upper.setPositionY(1400);  // gap = 1400 - 858 = 542 >= 450

            assertThatNoException()
                    .isThrownBy(() -> calculator.validateWorkspaceGap(List.of(upper), 858));
        }

        @Test
        @DisplayName("Gap < 450mm — KitchenServiceValidationException")
        void insufficientGap_throwsException() {
            ProjectCabinetRequest upper = upperCabinet(720, PositioningMode.RELATIVE_TO_CEILING, null);
            upper.setPositionY(1000);  // gap = 1000 - 858 = 142 < 450
            List<ProjectCabinetRequest> upperCabinets = List.of(upper);

            KitchenServiceValidationException exception = assertThrows(KitchenServiceValidationException.class,
                    () -> calculator.validateWorkspaceGap(upperCabinets, 858));

            assertThat(exception.getCode()).isEqualTo("ex.workspace.gap.too.small");
            assertEquals("Szafka wisząca 'upper-1': minimalna odległość od blatu wynosi 450mm, aktualna: 142mm",
                    exception.getLogMessage());
        }

        @Test
        @DisplayName("Szafka dolna — ignorowana (dotyczy tylko wiszących)")
        void baseCabinet_ignored() {
            ProjectCabinetRequest base = baseCabinet(720, 600);
            base.setPositionY(100);  // dolna, gap ignorowany

            assertThatNoException()
                    .isThrownBy(() -> calculator.validateWorkspaceGap(List.of(base), 858));
        }
    }
}
