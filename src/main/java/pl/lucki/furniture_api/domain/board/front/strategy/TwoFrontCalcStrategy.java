package pl.lucki.furniture_api.domain.board.front.strategy;

import java.util.List;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;

/**
 * Front calculation strategy for cabinets with two doors. Uses double front width calculation and creates two front
 * boards.
 */
public class TwoFrontCalcStrategy extends AbstractFrontCalcStrategy {

    @Override
    protected int calculateFrontWidth(BoardCalculationContext context, int veneerQuantity) {
        return context.boardCalculator().doubleFrontWidth(context.cabinetRequest(), veneerQuantity);
    }

    @Override
    protected List<Integer> calculateFrontWidths(BoardCalculationContext context, int veneerQuantity) {
        return context.boardCalculator().doubleFrontWidths(context.cabinetRequest(), veneerQuantity);
    }
}
