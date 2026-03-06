package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.SINK_APRON;
import static pl.lucki.furniture_api.domain.board.util.StandardDimensionsEnum.HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Front strategy for sink cabinet (BASE_SINK) with TWO doors and apron enabled.
 *
 * <p>Creates three front boards:</p>
 * <ol>
 *   <li><b>SINK_APRON</b> — one masking apron spanning the full width</li>
 *   <li><b>FRONT</b> × 2 — two doors below the apron, each using double-front width calculation</li>
 * </ol>
 *
 * <p>Layout (e.g. H=720mm, apron=150mm, gap=3mm):</p>
 * <pre>
 *   gap(3) | apron(150) | gap(3) | door(559) | gap(3) = 718 = frontHeight(720, veneer=2) ✓
 *   Each door width = doubleFrontWidth() (half the cabinet minus gaps and veneer)
 * </pre>
 */
public class SinkTwoDoorsStrategy implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest request = context.cabinetRequest();
        int veneer = request.isVarnishedFront() ? 0 : 2;

        int frontH = context.boardCalculator().frontHeight(request, veneer);
        int apronW = context.boardCalculator().singleFrontWidth(request, veneer);  // apron spans full width
        int doorW = context.boardCalculator().doubleFrontWidth(request, veneer);   // each door = half width
        int apronH = request.getSinkApronHeightMm();
        int doorH = frontH - apronH - HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS.getDistance();

        List<BoardDto> result = new ArrayList<>();
        addFrontToList(SINK_APRON, request, result, apronH, apronW, null);
        addFrontToList(FRONT_NAME, request, result, doorH, doorW, null);
        addFrontToList(FRONT_NAME, request, result, doorH, doorW, null);

        context.addAllBoards(result);
        return result;
    }
}
