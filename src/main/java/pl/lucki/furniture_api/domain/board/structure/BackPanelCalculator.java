package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HDF_NAME;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.material.MaterialCode;

/**
 * Calculator for cabinet HDF back panel(s).
 *
 * <p>Standard cabinets: creates one HDF panel (back wall A).</p>
 * <p>L-shaped corner cabinets (isCornerLShaped=true): creates two HDF panels
 * — one for wall A and one for wall B.</p>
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

        // Back panels are currently modeled explicitly as HDF boards. If the project later introduces a dedicated
        // back-material field in MaterialRequest/UserSettings, this calculator can be extended together with formulas
        // and regression tests.

        // HDF panel for wall A (all cabinets with backs)
        context.addBoard(BoardDto.builder()
                .quantity(1)
                .sideX(hdfHeight)
                .sideY(calculator.backWidthHDF(cabinetRequest))
                .boardThickness(calculator.hdfThickness())
                .color(DEFAULT_HDF_COLOR)
                .material(MaterialCode.BOARD_HDF)
                .boardName(HDF_NAME.name())
                .build());

        // HDF panel for wall B — L-shaped corner cabinets only
        if (calculator.isCornerLShaped()) {
            int wallBWidth = calculator.backWidthHDFWallB(cabinetRequest);
            if (wallBWidth > 0) {
                context.addBoard(BoardDto.builder()
                        .quantity(1)
                        .sideX(hdfHeight)
                        .sideY(wallBWidth)
                        .boardThickness(calculator.hdfThickness())
                        .color(DEFAULT_HDF_COLOR)
                        .material(MaterialCode.BOARD_HDF)
                        .boardName(HDF_NAME.name())
                        .build());
            }
        }
    }
}
