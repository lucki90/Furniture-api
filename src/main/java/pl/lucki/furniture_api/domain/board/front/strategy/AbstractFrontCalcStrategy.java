package pl.lucki.furniture_api.domain.board.front.strategy;

import static pl.lucki.furniture_api.domain.board.util.BoardNameEnum.FRONT_NAME;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Abstract base class for front calculation strategies using a Template Method pattern. Provides common functionality
 * for building front boards with customizable dimensions.
 *
 * <p>The Template Method pattern is used here to define the skeleton of the front calculation
 * algorithm, while allowing subclasses to customize specific steps:</p>
 * <ul>
 *   <li>{@link #calculateFrontWidth} - must be implemented to define single or double front width</li>
 *   <li>{@link #calculateFrontHeight} - can be overridden to customize height calculation</li>
 *   <li>{@link #createFrontsList} - can be overridden to return multiple fronts</li>
 * </ul>
 *
 * <p>Example implementations:</p>
 * <ul>
 *   <li>{@link UpwardsFrontStrategy} - for single-door upward-opening cabinets</li>
 *   <li>{@link TwoFrontCalcStrategy} - for two-door cabinets</li>
 * </ul>
 *
 * @see FrontCalcInterface
 * @see BoardCalculationContext
 */
public abstract class AbstractFrontCalcStrategy implements FrontCalcInterface {

    /**
     * Calculates front boards for a cabinet using the Template Method pattern. This method is final to ensure the
     * algorithm structure is preserved.
     *
     * <p>The algorithm performs the following steps:</p>
     * <ol>
     *   <li>Determines veneer quantity based on whether the front is varnished</li>
     *   <li>Calculates front height and width using hook methods</li>
     *   <li>Builds the front board with calculated dimensions</li>
     *   <li>Creates the fronts list (single or multiple boards)</li>
     *   <li>Adds all fronts to the result board list</li>
     * </ol>
     *
     * @param context the board calculation context containing cabinet request and board calculator
     * @return list of calculated front boards
     */
    @Override
    public final List<BoardDto> calcFronts(BoardCalculationContext context) {
        CabinetRequest cabinetRequest = context.cabinetRequest();
        int veneerQuantity = cabinetRequest.isVarnishedFront() ? 0 : 2;

        int frontHeight = calculateFrontHeight(context, veneerQuantity);
        int frontWidth = calculateFrontWidth(context, veneerQuantity);

        BoardDto frontBoard = buildFrontBoard(cabinetRequest, frontHeight, frontWidth, veneerQuantity);

        List<BoardDto> fronts = createFrontsList(frontBoard);
        context.addAllBoards(fronts);

        return fronts;
    }

    /**
     * Calculates the front height in millimeters. Subclasses can override this method to provide custom height
     * calculation logic.
     *
     * <p>The default implementation uses the board calculator's frontHeight method.</p>
     *
     * @param context        the board calculation context
     * @param veneerQuantity the veneer quantity (0 for varnished fronts, 2 otherwise) This affects the calculation as
     *                       the veneer adds thickness to the board edges.
     * @return the calculated front height in mm
     */
    protected int calculateFrontHeight(BoardCalculationContext context, int veneerQuantity) {
        return context.boardCalculator().frontHeight(context.cabinetRequest(), veneerQuantity);
    }

    /**
     * Calculates the front width in millimeters. Subclasses must implement this method to define whether to use single
     * or double front width.
     *
     * <p>This is the key differentiation point between strategies:</p>
     * <ul>
     *   <li>Single-door strategies should use {@code boardCalculator.singleFrontWidth()}</li>
     *   <li>Two-door strategies should use {@code boardCalculator.doubleFrontWidth()}</li>
     * </ul>
     *
     * @param context        the board calculation context
     * @param veneerQuantity the veneer quantity (0 for varnished fronts, 2 otherwise) This affects the calculation as
     *                       veneer adds thickness to the board edges.
     * @return the calculated front width in mm
     */
    protected abstract int calculateFrontWidth(BoardCalculationContext context, int veneerQuantity);

    /**
     * Creates the list of front boards from a single front board template. Override this method to return multiple
     * fronts (e.g., for two-door cabinets).
     *
     * <p>The default implementation returns a list containing only the provided board.
     * Two-door strategies should override this to return two copies of the board.</p>
     *
     * @param frontBoard the template front board with calculated dimensions
     * @return list of front boards to add to the cabinet
     */
    protected List<BoardDto> createFrontsList(BoardDto frontBoard) {
        List<BoardDto> fronts = new ArrayList<>();
        fronts.add(frontBoard);
        return fronts;
    }

    /**
     * Builds a front board with the given dimensions and material properties.
     *
     * <p>The board is created with:</p>
     * <ul>
     *   <li>Quantity of 1 (individual boards are created for each front)</li>
     *   <li>Veneer on both X and Y edges (unless varnished)</li>
     *   <li>Material and color from the cabinet's front material request</li>
     *   <li>Board name set to FRONT_NAME</li>
     * </ul>
     *
     * @param cabinetRequest the cabinet configuration containing material properties
     * @param height         the front height in mm
     * @param width          the front width in mm
     * @param veneerQuantity the veneer quantity per edge (0 for varnished, 2 for non-varnished)
     * @return a configured BoardDto for the front
     */
    protected BoardDto buildFrontBoard(CabinetRequest cabinetRequest, int height, int width, int veneerQuantity) {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");

        MaterialRequest material = cabinetRequest.getMaterialRequest();
        if (material == null) {
            throw new BoardServiceException(
                    "ex.cabinet.materialRequest.required",
                    "MaterialRequest is required for front calculation");
        }
        if (material.getFrontMaterial() == null) {
            throw new BoardServiceException(
                    "ex.material.frontMaterial.required",
                    "Front material is required for front calculation");
        }

        String veneerColor = veneerQuantity == 0 ? null : material.getFrontVeneerColor();

        return BoardDto.builder()
                .quantity(1)
                .veneerX(veneerQuantity)
                .veneerY(veneerQuantity)
                .boardThickness(material.getFrontBoardThickness())
                .sideX(height)
                .sideY(width)
                .color(material.getFrontColor())
                .veneerColor(veneerColor)
                .material(material.getFrontMaterial())
                .varnished(cabinetRequest.isVarnishedFront())
                .boardName(FRONT_NAME.name())
                .build();
    }
}
