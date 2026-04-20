package pl.lucki.furniture_api.domain.board.calculationFormula; 

import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

/**
 * Calculation formula for built-in refrigerator cabinet (BASE_FRIDGE).
 *
 * <p>Standard corpus: 2 sides, 2 wreaths. No HDF back in the basic variant (BRAK PLECÓW).
 * Optional HDF back when {@code needBacks=true} (variant with shelf).</p>
 *
 * <p>Key differences from standard:</p>
 * <ul>
 *   <li>{@code backHeightHDF}: returns 0 when {@code needBacks=false} (basic no-shelf variant);
 *       otherwise delegates to the standard formula (used when shelf is present).</li>
 *   <li>All other dimensions (sides, wreaths, shelves) follow standard formula.</li>
 * </ul>
 *
 * <p>Front calculation is handled by separate strategies:
 * {@link pl.lucki.furniture_api.domain.board.front.strategy.FridgeTwoDoorsStrategy} (for TWO_DOORS)
 * or standard {@link OneInternalFrontCalcStrategy} (for ONE_DOOR).</p>
 */
@NoArgsConstructor
public class FridgeCabinetCalcFormula extends StandardCabinetTypeCalcFormula {

    /**
     * Returns 0 for the basic variant (BRAK PLECÓW — no back panel). Returns standard HDF height for the shelf variant
     * (shelf requires a back panel).
     */
    @Override
    public int backHeightHDF(CabinetRequest request) {
        if (!request.isNeedBacks()) {
            return 0; // basic fridge cabinet — no HDF back (BRAK PLECÓW)
        }
        return super.backHeightHDF(request); // shelf variant — standard HDF back
    }
}
