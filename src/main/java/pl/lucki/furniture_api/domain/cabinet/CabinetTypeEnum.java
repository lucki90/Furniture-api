package pl.lucki.furniture_api.domain.cabinet;

import pl.lucki.furniture_api.domain.board.calculationFormula.BottomWreathOnFloorCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.calculationFormula.CornerCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.InternalCabinetTypeCalcFormula;
import pl.lucki.furniture_api.domain.board.calculationFormula.StandardCabinetTypeCalcFormula;

public enum CabinetTypeEnum {
    STANDARD(StandardCabinetTypeCalcFormula.class),
    INTERNAL(InternalCabinetTypeCalcFormula.class),
    CORNER(CornerCabinetTypeCalcFormula.class),
    /**
     * Bottom wreath on floor: the bottom wreath spans the full external width,
     * and the side panels rest on top of it. Applies to BASE cabinet types only.
     */
    BOTTOM_ON_FLOOR(BottomWreathOnFloorCalcFormula.class);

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
