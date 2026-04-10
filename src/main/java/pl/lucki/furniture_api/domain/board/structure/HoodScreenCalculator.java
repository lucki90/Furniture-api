package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.HOOD_SCREEN;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Calculator for the internal hood screen panel (blenda okapu / panel maskujący).
 *
 * <p>The hood screen is a horizontal board fixed at the front-bottom of the corpus interior
 * in an {@code UPPER_HOOD} cabinet. It masks the hood mechanism (fan, controls, filters) from view when the cabinet
 * front is open or absent.</p>
 *
 * <p>Board dimensions:</p>
 * <ul>
 *   <li><b>sideY</b> (length, grain direction) = shelf width — same formula as a shelf</li>
 *   <li><b>sideX</b> (width) = {@code hoodScreenHeightMm} — how deep the panel extends into
 *       the cabinet (configurable 50–200mm, typically 100mm)</li>
 *   <li><b>thickness</b> = box board thickness (18mm standard)</li>
 *   <li><b>veneerY = 1</b> — front edge oklejona (visible from front)</li>
 * </ul>
 */
@Component
public class HoodScreenCalculator implements StructurePartCalculator {

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest req = context.cabinetRequest();

        if (!req.isHoodScreenEnabled()) {
            return;
        }

        int screenHeight = req.getHoodScreenHeightMm();
        if (screenHeight <= 0) {
            return;
        }

        CabinetTypeCalcFormulaInterface formula = context.boardCalculator();
        MaterialRequest mat = req.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .sideX(screenHeight)                    // depth into cabinet (user-configured)
                .sideY(formula.shelfWidth(req))          // full internal width (same as shelf)
                .veneerY(1)                              // front edge visible → oklejona
                .veneerX(0)
                .boardThickness(mat.getBoxBoardThickness())
                .color(mat.getBoxColor())
                .veneerColor(mat.getBoxVeneerColor())
                .material(mat.getBoxMaterial())
                .boardName(HOOD_SCREEN.name())
                .build());
    }
}
