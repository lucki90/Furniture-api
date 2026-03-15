package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.CORNER_PANEL;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Calculator for the corner structural panel (ścianka narożna) inside L-shaped corner cabinets (Type A).
 *
 * <p>The corner panel is a vertical board placed at the inner corner of the L-shaped cabinet
 * for structural rigidity. It is visible from the front (one edge veneer applied).</p>
 *
 * <p>Dimensions:</p>
 * <ul>
 *   <li>Height (sideX): sideHeight of the cabinet</li>
 *   <li>Width (sideY): cornerPanelWidthMm() — fixed at 100mm for Type A</li>
 *   <li>Thickness: boxBoardThickness (18mm)</li>
 * </ul>
 *
 * <p>Only added when cornerPanelWidthMm() > 0 (i.e. for L-shaped corner cabinets).</p>
 */
@Component
public class CornerPanelCalculator implements StructurePartCalculator {

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetTypeCalcFormulaInterface calculator = context.boardCalculator();

        int cornerPanelWidth = calculator.cornerPanelWidthMm();
        if (cornerPanelWidth <= 0) {
            return;
        }

        CabinetRequest request = context.cabinetRequest();
        MaterialRequest m = request.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .veneerX(0)
                .veneerY(1)   // front edge visible
                .sideX(calculator.sideHeight(request))
                .sideY(cornerPanelWidth)
                .boardThickness(m.getBoxBoardThickness())
                .color(m.getBoxColor())
                .veneerColor(m.getBoxVeneerColor())
                .material(m.getBoxMaterial())
                .boardName(CORNER_PANEL.name())
                .build());
    }
}
