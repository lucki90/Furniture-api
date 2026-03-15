package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.BLIND_PANEL;
import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Front strategy for Type B (rectangular/blind) corner cabinet.
 *
 * <p>Creates two front boards:</p>
 * <ol>
 *   <li><b>Active front (front uchylny)</b> — hinged door opening to reveal inner mechanism (FRONT_NAME).
 *       Width = singleFrontWidth(request) = frontUchylnyWidthMm - 2×gaps - veneer.</li>
 *   <li><b>Blind panel (front ślepy)</b> — fixed, fills remaining width (BLIND_PANEL).
 *       Width = blindPanelWidth(request) = (widthA - frontUchylnyWidthMm) - 2×gaps - VSBF - veneer.</li>
 * </ol>
 *
 * <p>Used for BLIND_CORNER, MAGIC_CORNER, and LE_MANS mechanisms.</p>
 */
public class CornerBlindPanelFrontCalcStrategy implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest request = context.cabinetRequest();
        int veneer = request.isVarnishedFront() ? 0 : 2;

        int frontH = context.boardCalculator().frontHeight(request, veneer);
        int activeW = context.boardCalculator().singleFrontWidth(request, veneer);
        int blindW = context.boardCalculator().blindPanelWidth(request, veneer);

        List<BoardDto> result = new ArrayList<>();
        // Active front (front uchylny) — hinged door
        addFrontToList(FRONT_NAME, request, result, frontH, activeW, null);
        // Blind panel (front ślepy) — fixed, no hinges
        addFrontToList(BLIND_PANEL, request, result, frontH, blindW, null);

        context.addAllBoards(result);
        return result;
    }
}
