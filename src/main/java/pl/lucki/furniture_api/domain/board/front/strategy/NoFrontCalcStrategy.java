package pl.lucki.furniture_api.domain.board.front.strategy;

import java.util.Collections;
import java.util.List;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Front calculation strategy for open cabinets without doors or fronts.
 *
 * <p>This strategy is used when {@link pl.lucki.furniture_api.domain.board.front.FrontTypeEnum#OPEN}
 * is selected for the cabinet. Open cabinets are typically used for shelving units where no doors or drawer fronts are
 * needed.</p>
 *
 * <p>The {@link #calcFronts} method returns an empty list since there are no front
 * boards to calculate for open cabinets.</p>
 *
 * @see FrontCalcInterface
 * @see pl.lucki.furniture_api.domain.board.front.FrontTypeEnum#OPEN
 */
public class NoFrontCalcStrategy implements FrontCalcInterface {

    /**
     * Returns an empty list as open cabinets have no front boards.
     *
     * @param context the board calculation context (not used for open cabinets)
     * @return an empty immutable list
     */
    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        return Collections.emptyList();
    }
}
