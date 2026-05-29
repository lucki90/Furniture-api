package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.TOP_WREATH_L_SHAPE;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.TOP_WREATH_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.WREATH_L_SHAPE;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.WREATH_NAME;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerWreathConstructionTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Calculator for cabinet wreath boards (top and bottom horizontal boards). Handles standard wreaths and special
 * variants for corner cabinets.
 *
 * <p>Routing logic:</p>
 * <ul>
 *   <li>L-shaped corner (isCornerLShaped): 2-part bottom wreath + 4 top strips or 2 top wreaths per arm</li>
 *   <li>Standard with countertop: 1 bottom wreath + 2 top strips (width from topStripWidthMm: 100mm per book spec)</li>
 *   <li>Standard without countertop: 1 bottom wreath + 1 top wreath</li>
 * </ul>
 */
@Component
public class WreathCalculator implements StructurePartCalculator {

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();
        if (!calculator.includeWreaths()) {
            return;
        }

        CabinetRequest cabinetRequest = context.cabinetRequest();

        if (calculator.isCornerLShaped()) {
            addCornerLShapedWreaths(context, calculator);
        } else if (cabinetRequest.isCoveredWithCounterTop()) {
            if (calculator.includeBottomWreath()) {
                addBottomWreath(context, calculator);
            }
            if (calculator.includeTopWreath()) {
                addTopWreathStrips(context, calculator);
            }
        } else {
            if (calculator.includeBottomWreath()) {
                addBottomWreath(context, calculator);
            }
            if (calculator.includeTopWreath()) {
                addTopWreath(context, calculator);
            }
        }
    }

    // ==================== CORNER L-SHAPED ====================

    /**
     * Adds all wreaths for an L-shaped corner cabinet (Type A).
     *
     * <p>Routing według {@code wreathConstructionType} z {@link CornerCabinetRequest}:</p>
     * <ul>
     *   <li>{@link CornerWreathConstructionTypeEnum#SPLIT_RECTANGLES} (default, kompatybilność wsteczna) —
     *       2 prostokątne płyty per wieniec: Part A (widthA-T) + Part B (widthB-depth)</li>
     *   <li>{@link CornerWreathConstructionTypeEnum#L_SHAPE_CNC} — Iter.4 [A2 opcja C], książka str. 173 (sekcja 7):
     *       1 płyta L-shape (A × B) z wycięciem CNC w rogu (A2 × B2) per wieniec</li>
     * </ul>
     *
     * <p>Top wreath gdy z blatem: 4 paski 100mm (zawsze — niezależnie od trybu).</p>
     * <p>Top wreath gdy bez blatu (upper): 2 wieńce — SPLIT (2 prostokąty per ramię) lub L-CNC (1 L-shape).</p>
     */
    private void addCornerLShapedWreaths(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CornerWreathConstructionTypeEnum mode = resolveWreathConstructionType(cabinetRequest);

        if (mode == CornerWreathConstructionTypeEnum.L_SHAPE_CNC) {
            // L-shape z CNC — 1 płyta per wieniec/wieniec górny
            addCornerLShapeCncWreath(context, calculator, WREATH_L_SHAPE.name()); // bottom

            if (cabinetRequest.isCoveredWithCounterTop()) {
                // Top: 4 paski jak w SPLIT (paski są zawsze prostokątne, niezależnie od trybu wieńca)
                int partAWidth = calculator.wreathWidthPartA(cabinetRequest);
                int partBWidth = calculator.wreathWidthPartB(cabinetRequest);
                addTopStrips(context, calculator, partAWidth, 2);
                addTopStrips(context, calculator, partBWidth, 2);
            } else {
                // Górny wieniec L-CNC (upper bez blatu)
                addCornerLShapeCncWreath(context, calculator, TOP_WREATH_L_SHAPE.name());
            }
        } else {
            // SPLIT_RECTANGLES (default)
            int partAWidth = calculator.wreathWidthPartA(cabinetRequest);
            int partBWidth = calculator.wreathWidthPartB(cabinetRequest);

            addSingleWreathBoard(context, calculator, partAWidth, WREATH_NAME.name());
            addSingleWreathBoard(context, calculator, partBWidth, WREATH_NAME.name());

            if (cabinetRequest.isCoveredWithCounterTop()) {
                addTopStrips(context, calculator, partAWidth, 2);
                addTopStrips(context, calculator, partBWidth, 2);
            } else {
                addSingleWreathBoard(context, calculator, partAWidth, WREATH_NAME.name());
                addSingleWreathBoard(context, calculator, partBWidth, WREATH_NAME.name());
            }
        }
    }

    /**
     * Resolves wreath construction type from corner request — null → SPLIT_RECTANGLES (default, backward compat).
     */
    private CornerWreathConstructionTypeEnum resolveWreathConstructionType(CabinetRequest cabinetRequest) {
        CornerCabinetRequest corner = cabinetRequest.getCornerRequest();
        if (corner == null || corner.getWreathConstructionType() == null) {
            return CornerWreathConstructionTypeEnum.SPLIT_RECTANGLES;
        }
        return corner.getWreathConstructionType();
    }

    /**
     * Iter.4 [A2 opcja C]: Dodaje 1 płytę L-shape z CNC (zamiast 2 prostokątów). Książka str. 173.
     * Wymiary z {@link CabinetTypeCalcFormulaInterface#lShapeWreathLengthA/B} + wycięcie {@code lShapeCutoutLengthA/B}.
     */
    private void addCornerLShapeCncWreath(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator, String boardName) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        int sideX = calculator.lShapeWreathLengthA(cabinetRequest);
        int sideY = calculator.lShapeWreathLengthB(cabinetRequest);
        Integer cutoutA = calculator.lShapeCutoutLengthA(cabinetRequest);
        Integer cutoutB = calculator.lShapeCutoutLengthB(cabinetRequest);

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(0)
                .sideX(sideX)
                .sideY(sideY)
                .lShapeCutoutLengthAMm(cutoutA > 0 ? cutoutA : null)
                .lShapeCutoutLengthBMm(cutoutB > 0 ? cutoutB : null)
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(boardName)
                .build());
    }

    /**
     * Adds a single wreath board with the given width.
     */
    private void addSingleWreathBoard(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator, int wreathWidth, String boardName) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(0)
                .sideY(wreathWidth)
                .sideX(calculator.wreathDepth(cabinetRequest))
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(boardName)
                .build());
    }

    /**
     * Adds top wreath strips for one arm of an L-shaped corner cabinet.
     *
     * @param armWidth the width of the arm (wreathWidthPartA or wreathWidthPartB)
     * @param quantity number of strips (always 2: front + back)
     */
    private void addTopStrips(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator, int armWidth, int quantity) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(quantity)
                .veneerY(2)
                .veneerX(0)
                .sideY(armWidth)
                .sideX(calculator.topStripWidthMm())
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(TOP_WREATH_NAME.name())
                .build());
    }

    // ==================== STANDARD WREATHS ====================

    /**
     * Adds the bottom wreath board. Uses formula-specific width and veneerX: - Standard formula: wreathWidth() = W -
     * 2×T, veneerX=0 - BottomOnFloor formula: bottomWreathWidth() = W - 2×VENEER, veneerX=2 - Blind corner:
     * wreathWidth() = W - 2×T (same as standard), veneerX=0
     */
    private void addBottomWreath(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(calculator.bottomWreathVeneerX())
                .sideY(calculator.bottomWreathWidth(cabinetRequest))
                .sideX(calculator.wreathDepth(cabinetRequest))
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(WREATH_NAME.name())
                .build());
    }

    /**
     * Adds the top wreath board (full depth, fits between side panels). Used when cabinet is NOT covered with
     * countertop.
     */
    private void addTopWreath(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .veneerY(1)
                .veneerX(0)
                .sideY(calculator.wreathWidth(cabinetRequest))
                .sideX(calculator.wreathDepth(cabinetRequest))
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(WREATH_NAME.name())
                .build());
    }

    /**
     * Adds top wreath strips when cabinet IS covered with countertop (standard path). Strip width (sideX) =
     * calculator.topStripWidthMm() — 100mm (standard per book spec). Quantity = 2 (front and back strip).
     */
    private void addTopWreathStrips(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(2)
                .veneerY(2)
                .veneerX(0)
                .sideY(calculator.wreathWidth(cabinetRequest))
                .sideX(calculator.topStripWidthMm())
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(TOP_WREATH_NAME.name())
                .build());
    }
}
