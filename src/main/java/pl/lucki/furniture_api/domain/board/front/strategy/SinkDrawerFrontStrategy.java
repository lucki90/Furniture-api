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
 * Front strategy for sink cabinet (BASE_SINK) with a DRAWER front and apron enabled.
 *
 * <p>Creates two front boards (same as {@link SinkOneDoorFrontStrategy} but for a drawer front):</p>
 * <ol>
 *   <li><b>SINK_APRON</b> — the masking apron at the top, height = sinkApronHeightMm</li>
 *   <li><b>FRONT</b> — the drawer front (full width), height = frontHeight() - apronHeight - gap</li>
 * </ol>
 *
 * <p>The actual drawer components (slides, box) are calculated independently
 * by the component service based on the {@link pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest}.</p>
 *
 * <p>Antaro/Tandembox systems are recommended for sink drawer applications.</p>
 */
public class SinkDrawerFrontStrategy implements FrontCalcInterface {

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
