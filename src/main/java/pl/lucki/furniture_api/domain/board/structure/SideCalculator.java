package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SIDE_NAME;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Calculator for cabinet side boards. Creates two side boards with appropriate dimensions and veneer configuration.
 */
@Component
public class SideCalculator implements StructurePartCalculator {

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();
        if (!calculator.includeSides()) {
            return;
        }

        CabinetRequest cabinetRequest = context.cabinetRequest();
        MaterialRequest material = cabinetRequest.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(2)
                .veneerX(1)
                .veneerY(calculator.sideVeneerY())
                .sideX(calculator.sideHeight(cabinetRequest))
                .sideY(calculator.sideDepth(cabinetRequest))
                .boardName(SIDE_NAME.name())
                .boardThickness(material.getBoxBoardThickness())
                .color(material.getBoxColor())
                .veneerColor(material.getBoxVeneerColor())
                .material(material.getBoxMaterial())
                .build());
    }
}
