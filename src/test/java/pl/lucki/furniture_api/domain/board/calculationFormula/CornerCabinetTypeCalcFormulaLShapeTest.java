package pl.lucki.furniture_api.domain.board.calculationFormula;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;

/**
 * Iter.4 [A2 opcja C] — testy formuł L-shape CNC dla wieńca/półek szafki narożnej Type A.
 *
 * <p>Wzory z książki Wasiak v.2.3 str. 173 (sekcja 7):</p>
 * <pre>
 *   A  = widthA - 2T
 *   B  = widthB - T
 *   A2 = A - (depth - T)
 *   B2 = B - depth
 * </pre>
 *
 * <p>Przykład książki: widthA=878, widthB=730, depth=510, T=18:</p>
 * <ul>
 *   <li>A = 878 - 36 = 842</li>
 *   <li>B = 730 - 18 = 712</li>
 *   <li>A2 = 842 - (510-18) = 842 - 492 = 350</li>
 *   <li>B2 = 712 - 510 = 202</li>
 * </ul>
 */
@DisplayName("CornerCabinetTypeCalcFormula L-shape (Iter.4 [A2 C])")
class CornerCabinetTypeCalcFormulaLShapeTest {

    private final CornerCabinetTypeCalcFormula formula = new CornerCabinetTypeCalcFormula();

    private CabinetRequest buildRequest(int widthA, int widthB, int depth, int t) {
        return CabinetRequest.builder()
                .width(widthA)
                .depth(depth)
                .height(720)
                .needBacks(true)
                .cornerRequest(CornerCabinetRequest.builder()
                        .widthA(widthA)
                        .widthB(widthB)
                        .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                        .build())
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(t)
                        .frontBoardThickness(18)
                        .build())
                .build();
    }

    @Nested
    @DisplayName("Książkowy przykład — widthA=878, widthB=730, depth=510, T=18")
    class BookExampleTests {

        private final CabinetRequest req = buildRequest(878, 730, 510, 18);

        @Test
        @DisplayName("lShapeWreathLengthA = 842 mm (A = widthA - 2T)")
        void shouldComputeA() {
            assertThat(formula.lShapeWreathLengthA(req)).isEqualTo(842);
        }

        @Test
        @DisplayName("lShapeWreathLengthB = 712 mm (B = widthB - T)")
        void shouldComputeB() {
            assertThat(formula.lShapeWreathLengthB(req)).isEqualTo(712);
        }

        @Test
        @DisplayName("lShapeCutoutLengthA = 350 mm (A2 = A - (depth - T))")
        void shouldComputeA2() {
            assertThat(formula.lShapeCutoutLengthA(req)).isEqualTo(350);
        }

        @Test
        @DisplayName("lShapeCutoutLengthB = 202 mm (B2 = B - depth)")
        void shouldComputeB2() {
            assertThat(formula.lShapeCutoutLengthB(req)).isEqualTo(202);
        }
    }

    @Nested
    @DisplayName("Symetryczna 860×860 (sekcja 11 książki)")
    class SymmetricTests {

        private final CabinetRequest req = buildRequest(860, 860, 510, 18);

        @Test
        @DisplayName("A = B − T (asymetria w formule: A liczone z -2T, B z -T)")
        void shouldDifferAByOneTForSymmetric() {
            int a = formula.lShapeWreathLengthA(req);
            int b = formula.lShapeWreathLengthB(req);
            assertThat(a).isEqualTo(824);     // 860 - 36
            assertThat(b).isEqualTo(842);     // 860 - 18
            assertThat(b - a).isEqualTo(18);  // = T
        }

        @Test
        @DisplayName("Cutout: A2 = A - 492 = 332, B2 = B - 510 = 332 (przypadkowo równe dla 860×860)")
        void shouldComputeCutoutsForSymmetric() {
            assertThat(formula.lShapeCutoutLengthA(req)).isEqualTo(332);
            assertThat(formula.lShapeCutoutLengthB(req)).isEqualTo(332);
        }
    }

    @Nested
    @DisplayName("Default 0 dla nie-L-shape formuł")
    class DefaultZeroTests {

        @Test
        @DisplayName("Interfejs zwraca 0 dla default (sprawdzamy że default w interface działa)")
        void shouldReturnZeroByDefault() {
            CabinetTypeCalcFormulaInterface defaultFormula = new StandardCabinetTypeCalcFormula();
            CabinetRequest req = buildRequest(800, 800, 510, 18);
            assertThat(defaultFormula.lShapeWreathLengthA(req)).isZero();
            assertThat(defaultFormula.lShapeWreathLengthB(req)).isZero();
            assertThat(defaultFormula.lShapeCutoutLengthA(req)).isZero();
            assertThat(defaultFormula.lShapeCutoutLengthB(req)).isZero();
        }
    }
}
