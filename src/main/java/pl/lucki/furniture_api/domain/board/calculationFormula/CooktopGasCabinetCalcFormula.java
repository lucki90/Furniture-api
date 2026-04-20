package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for gas cooktop base cabinets (BASE_COOKTOP with cooktopType=GAS).
 *
 * <p>Extends the Standard formula with one key difference:</p>
 * <ul>
 *   <li><b>HDF back panel height</b>: 0mm — no solid back panel is produced.
 *       Gas regulations (PN-83/B-03430) require ventilation openings behind gas appliances.
 *       The carpenter must ensure adequate airflow (a ventilation grille or gap).</li>
 * </ul>
 *
 * <p>All other dimensions (sides, wreaths, shelves, fronts) are inherited from
 * {@link StandardCabinetTypeCalcFormula}.</p>
 */
@NoArgsConstructor
public class CooktopGasCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    /**
     * No HDF back panel for gas cooktop cabinets — ventilation is required by regulations.
     *
     * @param request the cabinet request (not used — height is always 0 for gas)
     * @return 0 mm (no back panel in BOM)
     */
    @Override
    public int backHeightHDF(CabinetRequest request) {
        return 0;
    }
}
