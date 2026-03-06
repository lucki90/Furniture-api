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
 * Front strategy for sink cabinet (BASE_SINK) with ONE door and apron enabled.
 *
 * <p>Creates two front boards:</p>
 * <ol>
 *   <li><b>SINK_APRON</b> — the masking apron (false front) at the top, height = sinkApronHeightMm</li>
 *   <li><b>FRONT</b> — the door below the apron,
 *       height = frontHeight() - apronHeight - {@link StandardDimensionsEnum#HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS}</li>
 * </ol>
 *
 * <p>Layout (e.g. H=720mm, apron=150mm, gap=3mm):</p>
 * <pre>
 *   gap(3) | apron(150) | gap(3) | door(559) | gap(3) = 718 = frontHeight(720, veneer=2) ✓
 * </pre>
 */
public class SinkOneDoorFrontStrategy implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest request = context.cabinetRequest();
        int veneer = request.isVarnishedFront() ? 0 : 2;

        int frontH = context.boardCalculator().frontHeight(request, veneer);
        int frontW = context.boardCalculator().singleFrontWidth(request, veneer);
        int apronH = request.getSinkApronHeightMm();
        int doorH = frontH - apronH - HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS.getDistance();

        List<BoardDto> result = new ArrayList<>();
        addFrontToList(SINK_APRON, request, result, apronH, frontW, null);
        addFrontToList(FRONT_NAME, request, result, doorH, frontW, null);

        context.addAllBoards(result);
        return result;
    }
}
