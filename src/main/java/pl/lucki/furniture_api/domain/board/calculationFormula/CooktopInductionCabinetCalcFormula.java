package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for induction cooktop base cabinets (BASE_COOKTOP with cooktopType=INDUCTION).
 *
 * <p>Extends the Standard formula with one key difference:</p>
 * <ul>
 *   <li><b>HDF back panel height</b>: reduced by {@value #VENTILATION_REDUCTION_MM}mm.
 *       Induction hobs generate heat in the electronics and control unit mounted underneath.
 *       The reduced back panel leaves a ventilation opening at the bottom,
 *       allowing heat to dissipate and preventing overheating of the appliance.</li>
 * </ul>
 *
 * <p>All other dimensions (sides, wreaths, shelves, fronts) are inherited from
 * {@link StandardCabinetTypeCalcFormula}.</p>
 */
@NoArgsConstructor
public class CooktopInductionCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    /**
     * Ventilation reduction applied to the HDF back panel height (mm).
     */
    public static final int VENTILATION_REDUCTION_MM = 100;

    /**
     * Returns HDF back panel height reduced by {@value #VENTILATION_REDUCTION_MM}mm to allow heat dissipation behind
     * the induction hob.
     *
     * @param request the cabinet request
     * @return standard backHeightHDF minus 100mm (minimum 0)
     */
    @Override
    public int backHeightHDF(CabinetRequest request) {
        return Math.max(0, super.backHeightHDF(request) - VENTILATION_REDUCTION_MM);
    }
}
