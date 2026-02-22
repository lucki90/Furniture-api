package pl.lucki.furniture_api.domain.board.front.strategy;

import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Front calculation strategy for cabinets with a single door. Uses single front width calculation.
 */
public class OneInternalFrontCalcStrategy extends AbstractFrontCalcStrategy {

    @Override
    protected int calculateFrontWidth(BoardCalculationContext context, int veneerQuantity) {
        return context.boardCalculator().singleFrontWidth(context.cabinetRequest(), veneerQuantity);
    }
}
