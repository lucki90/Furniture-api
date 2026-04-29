package pl.lucki.furniture_api.domain.board.structure;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.CARGO_STRIP;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;

/**
 * Creates front and back cargo strips replacing the upper wreath in BASE_CARGO.
 */
@Component
public class CargoStripCalculator implements StructurePartCalculator {

    private static final int CARGO_STRIP_HEIGHT_MM = 100;

    @Override
    public void calculate(BoardCalculationContext context) {
        CabinetRequest req = context.cabinetRequest();
        if (req.getCabinetType() != CabinetTypeEnum.CARGO) {
            return;
        }

        CabinetTypeCalcFormulaInterface formula = context.boardCalculator();
        MaterialRequest material = req.getMaterialRequest();
        int innerWidth = formula.wreathWidth(req);

        context.addBoard(buildStrip(material, innerWidth, true));
        context.addBoard(buildStrip(material, innerWidth, false));
    }

    private BoardDto buildStrip(MaterialRequest material, int innerWidth, boolean frontVisible) {
        return BoardDto.builder()
                .quantity(1)
                .sideX(CARGO_STRIP_HEIGHT_MM)
                .sideY(innerWidth)
                .veneerX(0)
                .veneerY(frontVisible ? 1 : 0)
                .boardThickness(material.getBoxBoardThickness())
                .color(material.getBoxColor())
                .veneerColor(material.getBoxVeneerColor())
                .material(material.getBoxMaterial())
                .boardName(CARGO_STRIP.name())
                .build();
    }
}
