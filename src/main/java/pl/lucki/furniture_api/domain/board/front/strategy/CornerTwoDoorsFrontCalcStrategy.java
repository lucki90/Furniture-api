package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Iter.5a [A6] (2026-05-28) — naprawa formuły szerokości frontów dla L-shape Type A z TWO_DOORS.
 *
 * <p>Tworzy 2 RÓŻNE fronty per ramię L-shape narożnika (zamiast 2 identycznych z legacy
 * {@code TwoFrontCalcStrategy}). Szerokości obliczone wg książki Wasiak v.2.3 str. 171-173 (sekcja 7):</p>
 *
 * <pre>
 *   F1 = widthA - depth - 1 (szczelina) - frontT (+1 zapas) - 2 (tolerancja)
 *   F2 = widthB - depth - szczeliny - frontT - tolerancja
 * </pre>
 *
 * <p>Przykład książki: widthA=878, widthB=730, depth=510, frontT=18:</p>
 * <ul>
 *   <li>F1 = 878 - 510 - 1 - 19 - 2 = <b>346 mm</b></li>
 *   <li>F2 = 730 - 510 - 1 - 19 - 2 = <b>198 mm</b></li>
 * </ul>
 *
 * <p>Tworzy 2 boardy {@code FRONT_NAME}:</p>
 * <ol>
 *   <li>Front dla ramienia A — szerokość {@code cornerFrontWidthArmA(req, veneer)}</li>
 *   <li>Front dla ramienia B — szerokość {@code cornerFrontWidthArmB(req, veneer)}</li>
 * </ol>
 *
 * <p>Wysokość frontów identyczna dla obu ramion ({@code frontHeight(req, veneer)}).</p>
 *
 * <p>Routing: {@code FrontTypeEnum.CORNER_TWO_DOORS} → ta strategia, używana dla CORNER L-shape (Type A)
 * z {@code CornerOpeningTypeEnum.TWO_DOORS} (default). BIFOLD i BLIND użytą inne strategie.</p>
 */
public class CornerTwoDoorsFrontCalcStrategy implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest request = context.cabinetRequest();
        int veneer = request.isVarnishedFront() ? 0 : 2;

        int frontH = context.boardCalculator().frontHeight(request, veneer);
        int armAWidth = context.boardCalculator().cornerFrontWidthArmA(request, veneer);
        int armBWidth = context.boardCalculator().cornerFrontWidthArmB(request, veneer);

        List<BoardDto> result = new ArrayList<>();
        // Front ramienia A (np. 346mm dla przykładu książki)
        addFrontToList(FRONT_NAME, request, result, frontH, armAWidth, null);
        // Front ramienia B (np. 198mm — RÓŻNY od F1, bo szafka asymetryczna)
        addFrontToList(FRONT_NAME, request, result, frontH, armBWidth, null);

        context.addAllBoards(result);
        return result;
    }
}
