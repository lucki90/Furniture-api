package pl.lucki.furniture_api.domain.board.front.strategy;

import java.util.List;
import java.util.Objects;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.drawer.calculator.AbstractDrawerCalc;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcFactory;
import pl.lucki.furniture_api.domain.board.drawer.calculator.DrawerCalcInterface;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;

/**
 * Cargo drawer front strategy.
 *
 * <p>Creates a single full-height outer front like ONE_DOOR and then calculates the internal drawer
 * boards/components using virtual per-drawer front heights.</p>
 */
public class CargoDrawersFrontCalcStrategy extends DrawerXFrontsStrategy {

    private final OneInternalFrontCalcStrategy outerFrontStrategy = new OneInternalFrontCalcStrategy();

    @Override
    public List<BoardDto> calcFronts(BoardCalculationContext context) {
        List<BoardDto> outerFront = outerFrontStrategy.calcFronts(context);
        List<Integer> drawerFrontHeights = resolveFrontHeights(context);
        calculateInternalDrawers(context, drawerFrontHeights);
        return outerFront;
    }

    private void calculateInternalDrawers(BoardCalculationContext context, List<Integer> drawerFrontHeights) {
        DrawerRequest drawerRequest = context.cabinetRequest().getDrawerRequest();
        if (drawerRequest == null || drawerRequest.getDrawerModel() == null) {
            throw new BoardServiceException(
                    "ex.drawer.request.required",
                    "DrawerRequest with drawerModel is required for CARGO_DRAWERS front type");
        }

        DrawerCalcFactory factory = context.drawerCalcFactory();
        if (factory == null) {
            throw new BoardServiceException(
                    "ex.board.calculation.error",
                    "DrawerCalcFactory is required in context for CARGO_DRAWERS");
        }

        DrawerCalcInterface calculator = factory.createCalculator(drawerRequest.getDrawerModel());
        if (!(calculator instanceof AbstractDrawerCalc abstractDrawerCalc)) {
            throw new BoardServiceException(
                    "ex.board.calculation.error",
                    "Unsupported drawer calculator for CARGO_DRAWERS: " + calculator.getClass().getSimpleName());
        }

        abstractDrawerCalc.calcInternalDrawersForFrontHeights(context, Objects.requireNonNull(drawerFrontHeights));
    }
}
