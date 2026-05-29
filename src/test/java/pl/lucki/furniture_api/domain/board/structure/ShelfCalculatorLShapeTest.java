package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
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
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.component.shelf.ShelfSupportComponent;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;

/**
 * Codex review fix 2026-05-28 (P2 testy):
 * Testy {@link ShelfCalculator} dla branchowania SPLIT_RECTANGLES vs L_SHAPE_CNC w półkach narożnika (Iter.4 [A2 C]).
 *
 * <p>Pokrywa branch w {@code addCornerLShapedShelfBoards()} z linii 106.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ShelfCalculator — L-shape SPLIT vs CNC branching (Iter.4 [A2 C])")
class ShelfCalculatorLShapeTest {

    @Mock private BoardCalculationContext context;
    @Mock private ComponentCatalogService componentCatalogService;

    private ShelfCalculator calculator;
    private final CornerCabinetTypeCalcFormula formula = new CornerCabinetTypeCalcFormula();
    private List<BoardDto> capturedBoards;

    @BeforeEach
    void setUp() {
        calculator = new ShelfCalculator(componentCatalogService);
        capturedBoards = new ArrayList<>();
        lenient().when(context.boardCalculator()).thenReturn(formula);
        lenient().when(componentCatalogService.getVariant(any(String.class), any(String.class)))
                .thenReturn(Optional.empty());
        lenient().doAnswer(inv -> {
            capturedBoards.add(inv.getArgument(0));
            return null;
        }).when(context).addBoard(any(BoardDto.class));
        lenient().doAnswer(inv -> null).when(context).addComponent(any(ShelfSupportComponent.class));
    }

    private CabinetRequest buildRequestWithShelves(CornerWreathConstructionTypeEnum mode, int shelfQuantity) {
        return CabinetRequest.builder()
                .width(878)
                .depth(510)
                .height(720)
                .needBacks(true)
                .isCoveredWithCounterTop(true)
                .shelfQuantity(shelfQuantity)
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

    @Test
    @DisplayName("SPLIT_RECTANGLES: 2 prostokątne płyty SHELF_NAME per półka (4 wpisy dla 2 półek)")
    void shouldCreateSplitShelfBoards() {
        CabinetRequest req = buildRequestWithShelves(CornerWreathConstructionTypeEnum.SPLIT_RECTANGLES, 2);
        when(context.cabinetRequest()).thenReturn(req);

        calculator.calculate(context);

        long shelfCount = capturedBoards.stream()
                .filter(b -> BoardNameEnum.SHELF_NAME.name().equals(b.getBoardName()))
                .count();
        assertThat(shelfCount).isEqualTo(4); // 2 półki × (Part A + Part B)

        long lShapeCount = capturedBoards.stream()
                .filter(b -> BoardNameEnum.SHELF_L_SHAPE.name().equals(b.getBoardName()))
                .count();
        assertThat(lShapeCount).isZero();
    }

    @Test
    @DisplayName("L_SHAPE_CNC: 1 płyta SHELF_L_SHAPE per półka (2 wpisy dla 2 półek) z wymiarami książki")
    void shouldCreateLShapeCncShelfBoards() {
        CabinetRequest req = buildRequestWithShelves(CornerWreathConstructionTypeEnum.L_SHAPE_CNC, 2);
        when(context.cabinetRequest()).thenReturn(req);

        calculator.calculate(context);

        long lShapeCount = capturedBoards.stream()
                .filter(b -> BoardNameEnum.SHELF_L_SHAPE.name().equals(b.getBoardName()))
                .count();
        assertThat(lShapeCount).isEqualTo(2); // 2 półki × 1 płyta L-shape

        // Wymiary z książki str. 173 (widthA=878, widthB=730, depth=510, T=18)
        capturedBoards.stream()
                .filter(b -> BoardNameEnum.SHELF_L_SHAPE.name().equals(b.getBoardName()))
                .forEach(b -> {
                    assertThat(b.getSideX()).isEqualTo(842);  // A = widthA - 2T
                    assertThat(b.getSideY()).isEqualTo(712);  // B = widthB - T
                    assertThat(b.getLShapeCutoutLengthAMm()).isEqualTo(350);  // A2
                    assertThat(b.getLShapeCutoutLengthBMm()).isEqualTo(202);  // B2
                });

        // Stare SHELF_NAME nie powinno być utworzone w trybie L-CNC
        long oldShelfCount = capturedBoards.stream()
                .filter(b -> BoardNameEnum.SHELF_NAME.name().equals(b.getBoardName()))
                .count();
        assertThat(oldShelfCount).isZero();
    }

    @Test
    @DisplayName("Zero półek → brak żadnych boardów niezależnie od trybu")
    void shouldCreateNoBoardsWhenZeroShelves() {
        CabinetRequest req = buildRequestWithShelves(CornerWreathConstructionTypeEnum.L_SHAPE_CNC, 0);
        when(context.cabinetRequest()).thenReturn(req);

        calculator.calculate(context);

        assertThat(capturedBoards).isEmpty();
    }
}
