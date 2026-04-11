package pl.lucki.furniture_api.domain.board.drawer;

import java.util.List;
import java.util.Objects;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontCalcInterface;

/**
 * Strategy chooser for drawer calculations. Delegates to the appropriate drawer calculator based on the drawer model.
 *
 * <p>This strategy is used when FrontTypeEnum is DRAWER, which means the cabinet
 * has drawer fronts instead of hinged doors. It requires a valid DrawerRequest with a specified drawer model.</p>
 */
public class DrawerFrontAndBoardsStrategyChooser implements FrontCalcInterface {

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        Objects.requireNonNull(context, "BoardCalculationContext cannot be null");

        DrawerRequest drawerRequest = context.cabinetRequest().getDrawerRequest();
        if (drawerRequest == null) {
            throw new BoardServiceException(
                    "ex.drawer.request.required",
                    "DrawerRequest is required for DRAWER front type, cabinetType: "
                            + context.cabinetRequest().getCabinetType());
        }

        DrawerModelEnum drawerModel = drawerRequest.getDrawerModel();
        if (drawerModel == null) {
            throw new BoardServiceException(
                    "ex.drawer.model.required",
                    "DrawerModel is required in DrawerRequest, cabinetType: "
                            + context.cabinetRequest().getCabinetType());
        }

        DrawerCalcFactory drawerCalcFactory = context.drawerCalcFactory();
        if (drawerCalcFactory == null) {
            throw new BoardServiceException(
                    "ex.board.calculation.error",
                    "DrawerCalcFactory is required in context for DRAWER front type, cabinetType: "
                            + context.cabinetRequest().getCabinetType());
        }

        DrawerCalcInterface drawerCalculator = drawerCalcFactory.createCalculator(drawerModel);
        drawerCalculator.calcDrawers(context);

        return context.resultBoardList();
    }
}
