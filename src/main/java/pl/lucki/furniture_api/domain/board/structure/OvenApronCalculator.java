package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.OVEN_APRON;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Calculator for the optional oven apron panel (blenda piekarnika).
 *
 * <p>The apron is a decorative filler strip above the oven slot (between the oven and the
 * upper wreath), useful when the oven height type leaves a visible gap.</p>
 *
 * <p>Board dimensions:</p>
 * <ul>
 *   <li><b>sideX</b> = {@code ovenApronHeightMm} — height of the strip</li>
 *   <li><b>sideY</b> = {@code shelfWidth()} — full internal width (same as a shelf)</li>
 *   <li><b>thickness</b> = box board thickness (18mm)</li>
 *   <li><b>veneerY = 1</b> — front edge visible (oklejona)</li>
 * </ul>
 */
@Component
public class OvenApronCalculator implements StructurePartCalculator {

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest req = context.cabinetRequest();

        if (!req.isOvenApronEnabled()) {
            return;
        }

        int apronH = req.getOvenApronHeightMm();
        if (apronH <= 0) {
            return;
        }

        CabinetTypeCalcFormulaInterface formula = context.boardCalculator();
        MaterialRequest mat = req.getMaterialRequest();

        context.addBoard(BoardDto.builder()
                .quantity(1)
                .sideX(apronH)                         // height (depth into corpus)
                .sideY(formula.shelfWidth(req))         // full internal width
                .veneerX(0)
                .veneerY(1)                             // front edge oklejona
                .boardThickness(mat.getBoxBoardThickness())
                .color(mat.getBoxColor())
                .veneerColor(mat.getBoxVeneerColor())
                .material(mat.getBoxMaterial())
                .boardName(OVEN_APRON.name())
                .build());
    }
}
