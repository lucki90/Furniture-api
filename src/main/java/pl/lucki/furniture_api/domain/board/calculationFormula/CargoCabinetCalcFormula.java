package pl.lucki.furniture_api.domain.board.calculationFormula;

/**
 * Calculation formula for BASE_CARGO cabinet.
 *
 * <p>Uses the same basic corpus geometry as a standard base cabinet, but without a top wreath /
 * top strips. The upper closure is replaced by two dedicated cargo strips calculated separately.</p>
 */
public class CargoCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    @Override
    public boolean includeTopWreath() {
        return false;
    }
}
