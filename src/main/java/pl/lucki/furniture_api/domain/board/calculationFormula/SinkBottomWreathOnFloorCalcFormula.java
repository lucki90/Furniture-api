package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for sink base cabinets where the bottom wreath rests on the floor (BASE_SINK with
 * bottomWreathOnFloor=true).
 *
 * <p>Combines two overrides:</p>
 * <ul>
 *   <li><b>From {@link BottomWreathOnFloorCalcFormula}</b>: bottom wreath spans full external width,
 *       sides are shorter by board thickness, sideVeneerY=1.</li>
 *   <li><b>From this class</b>: HDF back panel height is only 100mm (a bottom strip for pipe clearance).</li>
 * </ul>
 */
@NoArgsConstructor
public class SinkBottomWreathOnFloorCalcFormula extends BottomWreathOnFloorCalcFormula {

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
