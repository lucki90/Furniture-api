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

        // TODO: verify that changing back panel from HDF to CHIPBOARD (via defaultBackMaterial in UserSettings)
        //  works correctly across all cabinet types and formulas. Currently material is hardcoded to BOARD_HDF.
        //  When implementing: read material from cabinetRequest.getMaterialRequest().getBackMaterial() and map to MaterialCode.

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
