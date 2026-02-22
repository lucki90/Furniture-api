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
        CabinetRequest cabinetRequest = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();

        if (cabinetRequest.isCoveredWithCounterTop()) {
            addStandardWreath(context, calculator, 1);
            addTopWreaths(context, calculator);
        } else {
            addStandardWreath(context, calculator, 2);
        }
    }

    private void addStandardWreath(BoardCalculationContext context,
            CabinetTypeCalcFormulaInterface calculator,
            int quantity) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest m = cabinetRequest.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(quantity)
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
