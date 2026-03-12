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
 * Calculator for cabinet wreath boards (top and bottom horizontal boards). Handles both standard wreaths and top
 * wreaths for cabinets covered with countertop.
 */
@Component
public class WreathCalculator implements StructurePartCalculator {

    private static final int TOP_WREATH_SIDE_X_MM = 80;

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();
        if (!calculator.includeWreaths()) {
            return;
        }

        CabinetRequest cabinetRequest = context.cabinetRequest();

        if (cabinetRequest.isCoveredWithCounterTop()) {
            addBottomWreath(context, calculator);
            addTopWreaths(context, calculator);
        } else {
            addBottomWreath(context, calculator);
            addTopWreath(context, calculator);
        }
    }

    /**
     * Adds the bottom wreath board. Uses formula-specific width and veneerX:
     * - Standard formula: wreathWidth() = W - 2×T, veneerX=0
     * - BottomOnFloor formula: bottomWreathWidth() = W - 2×VENEER, veneerX=2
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
     * Adds the top wreath board (standard width: W - 2×T, fits between side panels).
     * Used when cabinet is NOT covered with countertop.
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

    private void addTopWreaths(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(2)
                .veneerY(2)
                .veneerX(0)
                .sideY(calculator.wreathWidth(cabinetRequest))
                .sideX(TOP_WREATH_SIDE_X_MM)
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(TOP_WREATH_NAME.name())
                .build());
    }
}
