package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HDF_NAME;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HDF_THICKNESS;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Calculator for cabinet HDF back panel. Creates a single HDF board for the cabinet back.
 */
@Component
public class BackPanelCalculator implements StructurePartCalculator {

    private static final String DEFAULT_HDF_COLOR = "WHITE";

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();

        if (!cabinetRequest.isNeedBacks()) {
            return;
        }

        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();

        int hdfHeight = calculator.backHeightHDF(cabinetRequest);
        if (hdfHeight <= 0) {
            // Formula returns 0 → no back panel (e.g. gas cooktop requires ventilation opening)
            return;
        }

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .sideX(hdfHeight)
                .sideY(calculator.backWidthHDF(cabinetRequest))
                .boardThickness(HDF_THICKNESS.getDistance())
                .color(DEFAULT_HDF_COLOR)
                .material(MaterialCode.BOARD_HDF)
                .boardName(HDF_NAME.name())
                .build());
    }
}
