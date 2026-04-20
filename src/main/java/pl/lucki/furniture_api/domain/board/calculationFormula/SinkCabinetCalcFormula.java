package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for sink base cabinets (BASE_SINK without bottom wreath on floor).
 *
 * <p>Extends the Standard formula with one key difference:</p>
 * <ul>
 *   <li><b>HDF back panel height</b>: only 100mm (a strip at the bottom) instead of the full height,
 *       leaving room for plumbing pipes.</li>
 * </ul>
 *
 * <p>All other dimensions (sides, wreaths, shelves, fronts) are inherited from
 * {@link StandardCabinetTypeCalcFormula}.</p>
 */
@NoArgsConstructor
public class SinkCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    /**
     * HDF back panel height for sink cabinets — only a bottom strip for pipe clearance.
     */
    private static final int SINK_HDF_HEIGHT_MM = 100;

    /**
     * Returns a fixed 100mm height for the HDF back panel. This leaves the upper portion of the cabinet open for
     * plumbing.
     *
     * @param request the cabinet request (not used — height is constant)
     * @return 100 mm
     */
    @Override
    public int backHeightHDF(CabinetRequest request) {
        return SINK_HDF_HEIGHT_MM;
    }
}
