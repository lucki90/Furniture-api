package pl.lucki.furniture_api.domain.cabinet;

import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.InternalCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.StandardCabinetTypeCalcFormula;

public enum CabinetTypeEnum {
    STANDARD(StandardCabinetTypeCalcFormula.class),
    INTERNAL(InternalCabinetTypeCalcFormula.class),
    CORNER(CornerCabinetTypeCalcFormula.class);

    private final Class<? extends CabinetTypeCalcFormulaInterface> boardCalculatorClass;

    CabinetTypeEnum(Class<? extends CabinetTypeCalcFormulaInterface> boardCalculatorClass) {
        this.boardCalculatorClass = boardCalculatorClass;
    }

    public CabinetTypeCalcFormulaInterface createCalculator() {
        try {
            return boardCalculatorClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create cabinet type calculator for " + name(), e);
        }
    }
}
