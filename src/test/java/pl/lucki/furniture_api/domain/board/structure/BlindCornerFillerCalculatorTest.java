package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandleTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;

/**
 * Testy {@link BlindCornerFillerCalculator} — blendy narożnikowe dla szafki ślepej (Type B).
 *
 * <p>Książka Wasiak v.2.3 str. 169 (sekcja 6):</p>
 * <ul>
 *   <li>Blenda wewnętrzna (W × X) — materiał korpusu, niewidoczna</li>
 *   <li>Blenda zewnętrzna (W × (X-2)) — materiał frontu, widoczna</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BlindCornerFillerCalculator Tests")
class BlindCornerFillerCalculatorTest {

    @Mock
    private CabinetTypeCalcFormulaInterface boardCalculator;

    @Mock
    private BoardCalculationContext context;

    private final BlindCornerFillerCalculator calculator = new BlindCornerFillerCalculator();
    private List<BoardDto> capturedBoards;

    @BeforeEach
    void setUp() {
        capturedBoards = new ArrayList<>();
        // Wszystkie stubowania jako lenient — nie wszystkie testy używają tych samych ścieżek
        lenient().when(context.boardCalculator()).thenReturn(boardCalculator);
        lenient().doAnswer(inv -> {
            capturedBoards.add(inv.getArgument(0));
            return null;
        }).when(context).addBoard(any(BoardDto.class));
    }

    private CabinetRequest createBlindCornerRequest(CornerHandleTypeEnum handleType) {
        CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                .widthA(1000)
                .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                .frontUchylnyWidthMm(500)
                .cornerHandleType(handleType)
                .build();

        MaterialRequest material = MaterialRequest.builder()
                .boxBoardThickness(18)
                .boxColor("WHITE")
                .boxVeneerColor("WHITE")
                .boxMaterial("CHIPBOARD")
                .frontBoardThickness(18)
                .frontColor("RAL9016")
                .frontVeneerColor("RAL9016")
                .frontMaterial("MDF")
                .build();

        return CabinetRequest.builder()
                .height(720)
                .cornerRequest(cornerRequest)
                .materialRequest(material)
                .build();
    }

    @Nested
    @DisplayName("Skip conditions")
    class SkipTests {

        @Test
        @DisplayName("Should skip when cabinet is not Type B (isCornerBlind=false)")
        void shouldSkipNonBlindCabinet() {
            when(boardCalculator.isCornerBlind()).thenReturn(false);

            calculator.calculate(context);

            verify(context, never()).addBoard(any(BoardDto.class));
        }

        @Test
        @DisplayName("Should skip when cornerRequest is null")
        void shouldSkipWhenCornerRequestNull() {
            when(boardCalculator.isCornerBlind()).thenReturn(true);
            when(context.cabinetRequest()).thenReturn(
                    CabinetRequest.builder().height(720).cornerRequest(null).build()
            );

            calculator.calculate(context);

            verify(context, never()).addBoard(any(BoardDto.class));
        }
    }

    @Nested
    @DisplayName("Handle type: SCREWED (X=50)")
    class ScrewedTests {

        @Test
        @DisplayName("Should add 2 fillers: inner 50mm (box material) + outer 48mm (front material)")
        void shouldCreateBothFillersForScrewedHandle() {
            CabinetRequest req = createBlindCornerRequest(CornerHandleTypeEnum.SCREWED);
            when(boardCalculator.isCornerBlind()).thenReturn(true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            assertThat(capturedBoards).hasSize(2);

            BoardDto inner = capturedBoards.get(0);
            assertThat(inner.getBoardName()).isEqualTo(BoardNameEnum.BLIND_FILLER_INNER.name());
            assertThat(inner.getSideX()).isEqualTo(720);
            assertThat(inner.getSideY()).isEqualTo(50);
            assertThat(inner.getMaterial()).isEqualTo("CHIPBOARD");
            assertThat(inner.getVeneerX()).isEqualTo(0);
            assertThat(inner.getVeneerY()).isEqualTo(0);

            BoardDto outer = capturedBoards.get(1);
            assertThat(outer.getBoardName()).isEqualTo(BoardNameEnum.BLIND_FILLER_OUTER.name());
            assertThat(outer.getSideX()).isEqualTo(720);
            assertThat(outer.getSideY()).isEqualTo(48); // 50 - 2
            assertThat(outer.getMaterial()).isEqualTo("MDF");
            assertThat(outer.getVeneerY()).isEqualTo(1); // widoczna krawędź czołowa
        }
    }

    @Nested
    @DisplayName("Handle type: MILLED (X=15)")
    class MilledTests {

        @Test
        @DisplayName("Should add 2 fillers: inner 15mm + outer 13mm")
        void shouldCreateBothFillersForMilledHandle() {
            CabinetRequest req = createBlindCornerRequest(CornerHandleTypeEnum.MILLED);
            when(boardCalculator.isCornerBlind()).thenReturn(true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            assertThat(capturedBoards).hasSize(2);
            assertThat(capturedBoards.get(0).getSideY()).isEqualTo(15);
            assertThat(capturedBoards.get(1).getSideY()).isEqualTo(13); // 15 - 2
        }
    }

    @Nested
    @DisplayName("Handle type: PUSH_TO_OPEN (X=0)")
    class PushToOpenTests {

        @Test
        @DisplayName("Should NOT add any fillers when X=0 (PUSH_TO_OPEN)")
        void shouldSkipAllFillersForPushToOpen() {
            CabinetRequest req = createBlindCornerRequest(CornerHandleTypeEnum.PUSH_TO_OPEN);
            when(boardCalculator.isCornerBlind()).thenReturn(true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            assertThat(capturedBoards).isEmpty();
        }
    }

    @Nested
    @DisplayName("Default handle type (null = SCREWED, backward compat)")
    class DefaultHandleTests {

        @Test
        @DisplayName("Should default to SCREWED (X=50) when cornerHandleType is null")
        void shouldDefaultToScrewedWhenNull() {
            CabinetRequest req = createBlindCornerRequest(null);
            when(boardCalculator.isCornerBlind()).thenReturn(true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            assertThat(capturedBoards).hasSize(2);
            assertThat(capturedBoards.get(0).getSideY()).isEqualTo(50); // default SCREWED
            assertThat(capturedBoards.get(1).getSideY()).isEqualTo(48);
        }
    }

    /**
     * B5 (2026-05-29): Explicit coverage for Magic Corner and Le Mans mechanisms.
     *
     * <p>Calculator branches on {@code isCornerBlind()} — true for all Type B mechanisms —
     * so the logic is mechanism-agnostic. These parametrized tests confirm that
     * MAGIC_CORNER_* and LE_MANS_* produce identical filler output to BLIND_CORNER
     * (same wreath/board logic, same handle-type routing).</p>
     */
    @Nested
    @DisplayName("All Type B mechanisms produce identical filler output")
    class AllTypeBMechanismsTests {

        @ParameterizedTest(name = "mechanism={0}, SCREWED handle → inner 50mm + outer 48mm")
        @ValueSource(strings = {"BLIND_CORNER", "MAGIC_CORNER_COMFORT", "MAGIC_CORNER_STANDARD", "LE_MANS_I", "LE_MANS_II"})
        @DisplayName("SCREWED handle (X=50): inner 50mm + outer 48mm for every Type B mechanism")
        void screwedHandle_shouldCreateBothFillers_forAllTypeBMechanisms(String mechanismName) {
            CornerMechanismTypeEnum mechanism = CornerMechanismTypeEnum.valueOf(mechanismName);
            CabinetRequest req = createRequestForMechanism(mechanism, CornerHandleTypeEnum.SCREWED);
            when(boardCalculator.isCornerBlind()).thenReturn(true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            assertThat(capturedBoards).hasSize(2);
            BoardDto inner = capturedBoards.get(0);
            assertThat(inner.getBoardName()).isEqualTo(BoardNameEnum.BLIND_FILLER_INNER.name());
            assertThat(inner.getSideX()).isEqualTo(720);
            assertThat(inner.getSideY()).isEqualTo(50);
            assertThat(inner.getMaterial()).isEqualTo("CHIPBOARD");
            assertThat(inner.getVeneerX()).isEqualTo(0);
            assertThat(inner.getVeneerY()).isEqualTo(0);

            BoardDto outer = capturedBoards.get(1);
            assertThat(outer.getBoardName()).isEqualTo(BoardNameEnum.BLIND_FILLER_OUTER.name());
            assertThat(outer.getSideX()).isEqualTo(720);
            assertThat(outer.getSideY()).isEqualTo(48); // 50 - 2
            assertThat(outer.getMaterial()).isEqualTo("MDF");
            assertThat(outer.getVeneerY()).isEqualTo(1); // visible front edge
        }

        @ParameterizedTest(name = "mechanism={0}, PUSH_TO_OPEN handle → no fillers")
        @ValueSource(strings = {"BLIND_CORNER", "MAGIC_CORNER_COMFORT", "MAGIC_CORNER_STANDARD", "LE_MANS_I", "LE_MANS_II"})
        @DisplayName("PUSH_TO_OPEN handle (X=0): no fillers generated for every Type B mechanism")
        void pushToOpenHandle_shouldSkipFillers_forAllTypeBMechanisms(String mechanismName) {
            CornerMechanismTypeEnum mechanism = CornerMechanismTypeEnum.valueOf(mechanismName);
            CabinetRequest req = createRequestForMechanism(mechanism, CornerHandleTypeEnum.PUSH_TO_OPEN);
            when(boardCalculator.isCornerBlind()).thenReturn(true);
            when(context.cabinetRequest()).thenReturn(req);

            calculator.calculate(context);

            assertThat(capturedBoards).isEmpty();
        }

        private CabinetRequest createRequestForMechanism(CornerMechanismTypeEnum mechanism,
                CornerHandleTypeEnum handleType) {
            CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                    .widthA(1000)
                    .mechanism(mechanism)
                    .frontUchylnyWidthMm(500)
                    .cornerHandleType(handleType)
                    .build();

            MaterialRequest material = MaterialRequest.builder()
                    .boxBoardThickness(18)
                    .boxColor("WHITE")
                    .boxVeneerColor("WHITE")
                    .boxMaterial("CHIPBOARD")
                    .frontBoardThickness(18)
                    .frontColor("RAL9016")
                    .frontVeneerColor("RAL9016")
                    .frontMaterial("MDF")
                    .build();

            return CabinetRequest.builder()
                    .height(720)
                    .cornerRequest(cornerRequest)
                    .materialRequest(material)
                    .build();
        }
    }
}
