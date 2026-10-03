package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.ArrayList;
import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Front calculation strategy for built-in refrigerator cabinet with two sections (BASE_FRIDGE, TWO_DOORS).
 *
 * <p>Creates two front panels based on the documentation formula:</p>
 * <pre>
 *   WFg (górny front — lodówka)    = Wb - WFd - 3mm (gap) - 3mm (top offset)
 *   WFd (dolny front — zamrażarka) = lowerFrontHeightMm (z requesta, z karty technicznej producenta)
 *   SF  (szerokość frontu)         = externalW - 4mm  (via singleFrontWidth)
 *   Wb  (wysokość szafki)          = externalH (standingOnFeet=false)
 * </pre>
 *
 * <p>Formula source: "Jak zrobić meble kuchenne na wymiar", str. 175–176.</p>
 *
 * @see FrontCalcInterface#addFrontToList
 */
public class FridgeTwoDoorsStrategy implements FrontCalcInterface {

    /**
     * Gap between the top wreath and the upper front panel (3mm = SPACE_BETWEEN_WREATH_AND_FRONT). From documentation:
     * "obniżenie frontu górnego względem korpusu".
     */
    private static final int FRIDGE_TOP_OFFSET_MM = 3;

    /**
     * Gap between the bottom wreath and the lower front panel (3mm = SPACE_BETWEEN_WREATH_AND_FRONT). Symmetric to
     * FRIDGE_TOP_OFFSET_MM.
     */
    private static final int FRIDGE_BOTTOM_OFFSET_MM = 3;

    /**
     * Gap between the upper and lower front panels (4mm = HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS). From documentation:
     * "odstęp pomiędzy frontami".
     */
    private static final int FRIDGE_FRONT_GAP_MM = 4;

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest req = context.cabinetRequest();
        CabinetTypeCalcFormulaInterface formula = context.boardCalculator();

        int lowerFrontNominal = req.getLowerFrontHeightMm();
        if (lowerFrontNominal <= 0) {
            throw new BoardServiceException(
                    "ex.validation.failed",
                    "lowerFrontHeightMm must be positive for FRIDGE_TWO_DOORS, was: " + lowerFrontNominal);
        }

        // veneerQ = 2 edges × 1mm = 2mm total per board (0 for varnished fronts)
        int veneerQ = req.isVarnishedFront() ? 0 : 2;
        int frontW = formula.singleFrontWidth(req, veneerQ);

        // lowerFrontHeightMm is the NOMINAL/visual height (board + 2× edge veneer).
        // Board height = nominal - veneerQ (e.g. 713 nominal → 711 board for non-varnished).
        int lowerBoardH = lowerFrontNominal - veneerQ;

        // Total cabinet height = topOffset + (upperBoard + veneerQ) + gap + (lowerBoard + veneerQ) + bottomOffset
        // Solving for upperBoard:
        // upperBoard = H - topOffset - veneerQ - gap - lowerBoard - veneerQ - bottomOffset
        int upperBoardH = upperFrontNominalHeight(req.getHeight(), lowerFrontNominal) - veneerQ;

        if (upperBoardH <= 0) {
            throw new BoardServiceException(
                    "ex.validation.failed",
                    "Calculated upper front board height is not positive (" + upperBoardH + "mm). "
                            + "Lower front nominal height (" + lowerFrontNominal
                            + "mm) is too large for cabinet height ("
                            + req.getHeight() + "mm).");
        }

        List<BoardDto> fronts = new ArrayList<>();
        // Upper front — fridge compartment (lodówka)
        addFrontToList(FRONT_NAME, req, fronts, upperBoardH, frontW, null);
        // Lower front — freezer compartment (zamrażarka)
        addFrontToList(FRONT_NAME, req, fronts, lowerBoardH, frontW, null);

        context.addAllBoards(fronts);
        return fronts;
    }

    /** Visual front height including edge veneer, using the same offsets as the board calculation. */
    public static int upperFrontNominalHeight(int fridgeSectionHeight, int lowerFrontNominalHeight) {
        return fridgeSectionHeight - lowerFrontNominalHeight
                - FRIDGE_TOP_OFFSET_MM - FRIDGE_FRONT_GAP_MM - FRIDGE_BOTTOM_OFFSET_MM;
    }
}
