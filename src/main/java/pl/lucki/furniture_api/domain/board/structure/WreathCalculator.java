package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.TOP_WREATH_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.WREATH_NAME;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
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
 *   <li>Standard with countertop: 1 bottom wreath + 2 top strips (width from topStripWidthMm: 80mm or 100mm)</li>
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
     * <p>Bottom: 2 rectangular plates — Part A (widthA-T) and Part B (widthB-depth).</p>
     * <p>Top when covered with countertop: 4 strips × 80mm — 2 per arm.</p>
     * <p>Top when not covered (upper cabinet): 2 full wreaths — one per arm.</p>
     */
    private void addCornerLShapedWreaths(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();

        int partAWidth = calculator.wreathWidthPartA(cabinetRequest);
        int partBWidth = calculator.wreathWidthPartB(cabinetRequest);

        // Bottom: 2-part L-shaped wreath
        addSingleWreathBoard(context, calculator, partAWidth, WREATH_NAME.name());
        addSingleWreathBoard(context, calculator, partBWidth, WREATH_NAME.name());

        // Top: strips when covered, full wreaths when not covered
        if (cabinetRequest.isCoveredWithCounterTop()) {
            // 4 top strips: 2 for arm A + 2 for arm B
            addTopStrips(context, calculator, partAWidth, 2);
            addTopStrips(context, calculator, partBWidth, 2);
        } else {
            // 2 full top wreaths (one per arm) — for upper corner cabinets
            addSingleWreathBoard(context, calculator, partAWidth, WREATH_NAME.name());
            addSingleWreathBoard(context, calculator, partBWidth, WREATH_NAME.name());
        }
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
     * calculator.topStripWidthMm() — 80mm for standard, 100mm for blind corner. Quantity = 2 (front and back strip).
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
