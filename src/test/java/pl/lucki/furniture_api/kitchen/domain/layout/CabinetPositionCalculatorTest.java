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
        return ProjectCabinetRequest.builder()
                .cabinetId("upper-1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .height(height)
                .width(600)
                .depth(320)
                .positioningMode(mode)
                .gapFromCountertopMm(gap)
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
