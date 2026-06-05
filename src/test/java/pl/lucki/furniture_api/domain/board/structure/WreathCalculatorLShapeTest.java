package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerWreathConstructionTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerBlindCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;

/**
 * Codex review fix 2026-05-28 (P2 testy):
 * Testy {@link WreathCalculator} dla branchowania SPLIT_RECTANGLES vs L_SHAPE_CNC (Iter.4 [A2 opcja C]).
 *
 * <p>Pokrywa kluczową logikę {@code addCornerLShapedWreaths()} z linii 78 — gdzie dotychczas brakowało UT.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WreathCalculator — L-shape SPLIT vs CNC branching (Iter.4 [A2 C])")
class WreathCalculatorLShapeTest {

    @Mock private BoardCalculationContext context;

    private final WreathCalculator calculator = new WreathCalculator();
    private final CornerCabinetTypeCalcFormula formula = new CornerCabinetTypeCalcFormula();
    private List<BoardDto> capturedBoards;

    @BeforeEach
    void setUp() {
        capturedBoards = new ArrayList<>();
        lenient().when(context.boardCalculator()).thenReturn(formula);
        lenient().doAnswer(inv -> {
            capturedBoards.add(inv.getArgument(0));
            return null;
        }).when(context).addBoard(any(BoardDto.class));
    }

    private CabinetRequest buildCornerRequest(CornerWreathConstructionTypeEnum mode, boolean coveredWithCounterTop) {
        return CabinetRequest.builder()
                .width(878)
                .depth(510)
                .height(720)
                .needBacks(true)
                .isCoveredWithCounterTop(coveredWithCounterTop)
                .cornerRequest(CornerCabinetRequest.builder()
                        .widthA(878)
                        .widthB(730)
                        .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                        .wreathConstructionType(mode)
                        .build())
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .boxColor("WHITE").boxVeneerColor("WHITE").boxMaterial("CHIPBOARD")
                        .frontBoardThickness(18)
                        .build())
                .build();
    }

    @Nested
    @DisplayName("SPLIT_RECTANGLES (default) — base z blatem")
    class SplitRectanglesBaseTests {

        @Test
        @DisplayName("Powinien utworzyć 2 prostokątne wieńce WREATH_NAME + 4 paski TOP_WREATH_NAME")
        void shouldCreateSplitRectanglesWithCountertop() {
            CabinetRequest req = buildCornerRequest(CornerWreathConstructionTypeEnum.SPLIT_RECTANGLES, true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            // 2 wieńce + 2 paski (Part A) + 2 paski (Part B) = 6 boardów; ale paski są dodane jako 2 wpisy z qty=2
            // → łącznie 4 wpisy w capturedBoards (2 wieńce + 2 wpisy pasków)
            assertThat(capturedBoards).hasSize(4);
            long wreathCount = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.WREATH_NAME.name().equals(b.getBoardName()))
                    .count();
            long topWreathCount = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.TOP_WREATH_NAME.name().equals(b.getBoardName()))
                    .count();
            assertThat(wreathCount).isEqualTo(2);     // 2 prostokątne wieńce dolne
            assertThat(topWreathCount).isEqualTo(2);  // 2 wpisy pasków (Part A + Part B), każdy qty=2

            // Żaden board nie powinien mieć lShapeCutout (SPLIT mode)
            assertThat(capturedBoards).allSatisfy(b -> {
                assertThat(b.getLShapeCutoutLengthAMm()).isNull();
                assertThat(b.getLShapeCutoutLengthBMm()).isNull();
            });
        }

        @Test
        @DisplayName("null wreathConstructionType → traktowane jako SPLIT_RECTANGLES (kompat. wsteczna)")
        void shouldDefaultToSplitWhenNull() {
            CabinetRequest req = buildCornerRequest(null, true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            assertThat(capturedBoards).hasSize(4);
            assertThat(capturedBoards).noneMatch(b -> BoardNameEnum.WREATH_L_SHAPE.name().equals(b.getBoardName()));
        }
    }

    @Nested
    @DisplayName("L_SHAPE_CNC — base z blatem")
    class LShapeCncBaseTests {

        @Test
        @DisplayName("Powinien utworzyć 1 WREATH_L_SHAPE (z cutout) + 4 paski TOP_WREATH_NAME")
        void shouldCreateLShapeCncWithCountertop() {
            CabinetRequest req = buildCornerRequest(CornerWreathConstructionTypeEnum.L_SHAPE_CNC, true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            // 1 płyta L-shape (zamiast 2 prostokątów) + 2 wpisy pasków = 3 wpisy
            assertThat(capturedBoards).hasSize(3);
            long lShapeCount = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.WREATH_L_SHAPE.name().equals(b.getBoardName()))
                    .count();
            assertThat(lShapeCount).isEqualTo(1);

            BoardDto lShape = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.WREATH_L_SHAPE.name().equals(b.getBoardName()))
                    .findFirst().orElseThrow();

            // Książkowy przykład str. 173: widthA=878, widthB=730, depth=510, T=18
            //   A = 842, B = 712, A2 = 350, B2 = 202
            assertThat(lShape.getSideX()).isEqualTo(842);
            assertThat(lShape.getSideY()).isEqualTo(712);
            assertThat(lShape.getLShapeCutoutLengthAMm()).isEqualTo(350);
            assertThat(lShape.getLShapeCutoutLengthBMm()).isEqualTo(202);

            // Paski TOP_WREATH_NAME wciąż prostokątne (bez cutout)
            long stripsCount = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.TOP_WREATH_NAME.name().equals(b.getBoardName()))
                    .count();
            assertThat(stripsCount).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("L_SHAPE_CNC — upper bez blatu (TOP_WREATH_L_SHAPE)")
    class LShapeCncUpperTests {

        @Test
        @DisplayName("Powinien utworzyć 1 WREATH_L_SHAPE + 1 TOP_WREATH_L_SHAPE (bez pasków)")
        void shouldCreateBothLShapeWreathsWhenUpperCabinet() {
            CabinetRequest req = buildCornerRequest(CornerWreathConstructionTypeEnum.L_SHAPE_CNC, false);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            // Bez blatu → 1 bottom L-shape + 1 top L-shape = 2 wpisy
            assertThat(capturedBoards).hasSize(2);
            assertThat(capturedBoards).anyMatch(b -> BoardNameEnum.WREATH_L_SHAPE.name().equals(b.getBoardName()));
            assertThat(capturedBoards).anyMatch(b -> BoardNameEnum.TOP_WREATH_L_SHAPE.name().equals(b.getBoardName()));
        }
    }

    /**
     * Decyzja 6 (książka Wasiak v.2.3): wiszący ślepy narożnik (upper BLIND_CORNER) ma mieć PEŁNY wieniec
     * górny ×2 (bottom + top jako WREATH_NAME na całą głębokość), a NIE 2 paski 100mm TOP_WREATH_NAME.
     *
     * <p>Ślepy narożnik nie jest L-shaped ({@code isCornerLShaped()==false}), więc routing
     * {@link WreathCalculator} idzie standardową ścieżką: wiszący (bez blatu) → {@code addBottomWreath} +
     * {@code addTopWreath} (pełny wieniec ×2); dolny (z blatem) → {@code addBottomWreath} + paski 100mm.</p>
     *
     * <p>Brak zmian w kodzie produkcyjnym — decyzja 6 już spełniona; test pełni rolę regresyjną.</p>
     */
    @Nested
    @DisplayName("Ślepy narożnik (BLIND_CORNER) — wieniec górny wg książki (decyzja 6)")
    class BlindCornerWreathTests {

        private final CornerBlindCabinetCalcFormula blindFormula = new CornerBlindCabinetCalcFormula();

        private CabinetRequest buildBlindRequest(boolean coveredWithCounterTop, int width, int depth) {
            return CabinetRequest.builder()
                    .width(width)
                    .depth(depth)
                    .height(720)
                    .needBacks(true)
                    .isCoveredWithCounterTop(coveredWithCounterTop)
                    .cornerRequest(CornerCabinetRequest.builder()
                            .widthA(width)
                            .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                            .frontUchylnyWidthMm(500)
                            .build())
                    .materialRequest(MaterialRequest.builder()
                            .boxBoardThickness(18)
                            .boxColor("WHITE").boxVeneerColor("WHITE").boxMaterial("CHIPBOARD")
                            .frontBoardThickness(18)
                            .build())
                    .build();
        }

        @Test
        @DisplayName("Wiszący (upper, bez blatu, depth 320) → 2× WREATH_NAME (pełny wieniec ×2), 0 pasków 100mm")
        void shouldUseFullTopWreathForUpperHangingBlind() {
            CabinetRequest req = buildBlindRequest(false, 800, 320);
            lenient().when(context.boardCalculator()).thenReturn(blindFormula);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            long wreathCount = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.WREATH_NAME.name().equals(b.getBoardName()))
                    .count();
            long topStripCount = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.TOP_WREATH_NAME.name().equals(b.getBoardName()))
                    .count();
            assertThat(wreathCount).isEqualTo(2);   // dolny + górny pełny wieniec
            assertThat(topStripCount).isZero();      // brak pasków 100mm
            assertThat(capturedBoards).allSatisfy(b ->
                    assertThat(b.getSideX()).isEqualTo(blindFormula.wreathDepth(req)));
        }

        @Test
        @DisplayName("Dolny (z blatem, depth 510) → 1× WREATH_NAME + paski TOP_WREATH_NAME 100mm (bez zmian)")
        void shouldUseTopStripsForBottomBlind() {
            CabinetRequest req = buildBlindRequest(true, 1000, 510);
            lenient().when(context.boardCalculator()).thenReturn(blindFormula);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            long wreathCount = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.WREATH_NAME.name().equals(b.getBoardName()))
                    .count();
            BoardDto strip = capturedBoards.stream()
                    .filter(b -> BoardNameEnum.TOP_WREATH_NAME.name().equals(b.getBoardName()))
                    .findFirst().orElseThrow();
            assertThat(wreathCount).isEqualTo(1);           // tylko dolny wieniec
            assertThat(strip.getSideX()).isEqualTo(100);     // pasek 100mm
            assertThat(strip.getQuantity()).isEqualTo(2);
        }
    }
}
