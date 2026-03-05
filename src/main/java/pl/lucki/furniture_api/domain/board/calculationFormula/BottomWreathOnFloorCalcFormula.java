package pl.lucki.furniture_api.domain.board.calculationFormula;

import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.VENEER;

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for base cabinets where the bottom wreath spans the full external width
 * and the side panels rest ON TOP of it (instead of fitting between the sides as in Standard formula).
 *
 * <p>Key differences from Standard formula:</p>
 * <ul>
 *   <li><b>Side height</b>: reduced by one board thickness (H - T - 2×VENEER instead of H - 2×VENEER)</li>
 *   <li><b>Side veneerY</b>: 1 (only top edge) — bottom edge is hidden under the bottom wreath</li>
 *   <li><b>Bottom wreath width</b>: full external width minus veneer on both short ends (W - 2×VENEER)</li>
 *   <li><b>Bottom wreath veneerX</b>: 2 — both depth ends are visible (sides rest on top, not alongside)</li>
 *   <li><b>Top wreath</b>: unchanged — still fits between the sides (W - 2×T)</li>
 *   <li><b>Shelves</b>: unchanged — still fit between the sides</li>
 * </ul>
 *
 * <p>Example for 600×720mm cabinet (T=18mm):</p>
 * <ul>
 *   <li>Side: 700mm high (was 718mm in Standard), veneerY=1</li>
 *   <li>Bottom wreath: 598mm wide (was 564mm in Standard), veneerX=2</li>
 *   <li>Top wreath: 564mm wide (unchanged)</li>
 * </ul>
 */
@NoArgsConstructor
public class BottomWreathOnFloorCalcFormula extends StandardCabinetTypeCalcFormula {

    /**
     * Sides are shorter by one board thickness because they rest ON the bottom wreath.
     * Formula: (H - 2×VENEER) - T = super.sideHeight() - boardThickness
     */
    @Override
    public int sideHeight(CabinetRequest request) {
        int thickness = request.getMaterialRequest().getBoxBoardThickness();
        return super.sideHeight(request) - thickness;
    }

    /**
     * The bottom edge of the side panel is hidden by the bottom wreath — only top edge needs veneer.
     *
     * @return 1 (only top edge)
     */
    @Override
    public int sideVeneerY() {
        return 1;
    }

    /**
     * Bottom wreath spans the full external width — only veneer deduction on both short ends.
     * Formula: W - 2×VENEER
     */
    @Override
    public int bottomWreathWidth(CabinetRequest request) {
        return request.getWidth() - (2 * VENEER.getDistance());
    }

    /**
     * Both short ends (depth direction) of the bottom wreath are visible — sides rest on top, not alongside.
     *
     * @return 2 (both depth ends get veneer)
     */
    @Override
    public int bottomWreathVeneerX() {
        return 2;
    }
}
