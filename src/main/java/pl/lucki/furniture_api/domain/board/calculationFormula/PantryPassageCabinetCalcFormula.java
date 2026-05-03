package pl.lucki.furniture_api.domain.board.calculationFormula;

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Frame-only formula for pantry passage: fixed 120mm frame depth, no bottom wreath and no back panel.
 *
 * <p>The depth overrides are intentional. {@link StandardCabinetTypeCalcFormula} subtracts front shift, veneer and
 * optional back/HDF allowances from side/wreath/shelf depth, while PANTRY_PASSAGE models a shallow frame whose boards
 * should keep the full declared 120 mm depth.</p>
 */
@NoArgsConstructor
public class PantryPassageCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    @Override
    public int sideDepth(CabinetRequest request) {
        return request.getDepth();
    }

    @Override
    public int wreathDepth(CabinetRequest request) {
        return request.getDepth();
    }

    @Override
    public int shelfDepth(CabinetRequest request) {
        return request.getDepth();
    }

    @Override
    public boolean includeBottomWreath() {
        return false;
    }
}
