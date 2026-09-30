package pl.lucki.furniture_api.domain.board.calculationFormula;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for UPPER_DRAINER (dish drainer cabinet).
 *
 * <p>Identical to standard formula except no bottom wreath board —
 * the bottom of the cabinet is open to allow water to drip through to the sink below. The drainer system (rack + tray +
 * rails) is mounted directly between the side panels.</p>
 */
public class DrainerCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    /**
     * Drainer cabinet has NO bottom wreath — water must drip freely to the sink. The side panels have veneer on all 4
     * edges (bottom edge is visible).
     */
    @Override
    public boolean includeBottomWreath() {
        return false;
    }

    @Override
    public int insetFrontOpeningHeight(CabinetRequest request) {
        int boardThickness = request.getMaterialRequest().getBoxBoardThickness();
        return request.getHeight() - boardThickness;
    }
}
