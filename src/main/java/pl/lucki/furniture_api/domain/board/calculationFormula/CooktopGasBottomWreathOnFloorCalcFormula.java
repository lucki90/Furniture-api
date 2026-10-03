package pl.lucki.furniture_api.domain.board.calculationFormula;

import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/** Floor wreath construction with the existing gas cooktop ventilation opening. */
public class CooktopGasBottomWreathOnFloorCalcFormula extends BottomWreathOnFloorCalcFormula {
    @Override
    public int backHeightHDF(CabinetRequest request) {
        return 0;
    }
}
