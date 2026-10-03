package pl.lucki.furniture_api.domain.board.calculationFormula;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/** Floor wreath construction with the existing 100 mm induction ventilation reduction. */
public class CooktopInductionBottomWreathOnFloorCalcFormula extends BottomWreathOnFloorCalcFormula {
    @Override
    public int backHeightHDF(CabinetRequest request) {
        return Math.max(0, super.backHeightHDF(request) - CooktopInductionCabinetCalcFormula.VENTILATION_REDUCTION_MM);
    }
}
