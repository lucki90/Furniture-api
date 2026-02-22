package pl.lucki.furniture_api.domain.board.front.strategy;

import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Front calculation strategy for cabinets with upward-opening fronts (lifts). Uses single front width calculation, same
 * as one-door cabinets.
 */
public class UpwardsFrontStrategy extends AbstractFrontCalcStrategy {

    @Override
    protected int calculateFrontWidth(BoardCalculationContext context, int veneerQuantity) {
        return context.boardCalculator().singleFrontWidth(context.cabinetRequest(), veneerQuantity);
    }
}
