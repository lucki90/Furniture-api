package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BIFOLD_INNER_FRONT;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Front strategy for L-shaped corner cabinet (Type A) with BIFOLD (harmonijka) door opening.
 *
 * <p>Creates two front panels on one arm of the L-shaped cabinet:</p>
 * <ol>
 *   <li><b>Outer panel</b> — mounted on 2 standard hinge cups (FRONT_NAME)</li>
 *   <li><b>Inner panel</b> — connected to outer via 2 bifold hinges (FRONT_NAME)</li>
 * </ol>
 *
 * <p>Each panel width = singleFrontWidth / 2 (half of the total arm opening).
 * Height = standard frontHeight.</p>
 *
 * <p>Hardware required (not calculated here, handled by component system):</p>
 * <ul>
 *   <li>2× standard hinge cups (e.g. Blum 110°) — for outer panel mounting</li>
 *   <li>2× bifold hinges — connecting outer to inner panel</li>
 * </ul>
 */
public class CornerBifoldFrontCalcStrategy implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest request = context.cabinetRequest();
        int veneer = request.isVarnishedFront() ? 0 : 2;

        int frontH = context.boardCalculator().frontHeight(request, veneer);
        int fullWidth = context.boardCalculator().singleFrontWidth(request, veneer);
        int panelW = fullWidth / 2;

        List<BoardDto> result = new ArrayList<>();
        // Outer panel (on standard 110° hinges — mounted to cabinet)
        addFrontToList(FRONT_NAME, request, result, frontH, panelW, null);
        // Inner panel (on bifold 170° hinges — connected to outer panel)
        addFrontToList(BIFOLD_INNER_FRONT, request, result, frontH, panelW, null);

        context.addAllBoards(result);
        return result;
    }
}
