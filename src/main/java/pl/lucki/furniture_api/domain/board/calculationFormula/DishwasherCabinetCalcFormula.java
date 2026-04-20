package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;

/**
 * Calculation formula for dishwasher module cabinets (BASE_DISHWASHER, BASE_DISHWASHER_FREESTANDING).
 *
 * <p>A dishwasher module has no corpus — no side panels, no wreath boards, no shelves,
 * no HDF back. Only a front board is calculated (handled by the front strategy).</p>
 *
 * <p>Inherits all dimension formulas from Standard; skips sides and wreaths via
 * {@link #includeSides()} and {@link #includeWreaths()} returning {@code false}.</p>
 */
@NoArgsConstructor
public class DishwasherCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    @Override
    public boolean includeSides() {
        return false;
    }

    @Override
    public boolean includeWreaths() {
        return false;
    }
}
