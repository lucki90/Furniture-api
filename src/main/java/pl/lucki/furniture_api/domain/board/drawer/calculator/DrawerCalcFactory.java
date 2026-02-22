package pl.lucki.furniture_api.domain.board.drawer.calculator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.drawer.calculator.impl.AntaroBlumDrawerCalc;
import pl.lucki.furniture_api.domain.board.drawer.calculator.impl.BallSlideSevrollDrawerCalc;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;

/**
 * Factory for creating drawer calculators with proper dependency injection.
 *
 * <p>This factory replaces the reflection-based instantiation in {@link DrawerModelEnum}
 * to support calculators that require configuration from the database.</p>
 */
@Component
@RequiredArgsConstructor
public class DrawerCalcFactory {

    private final DomainConfigService domainConfigService;

    /**
     * Creates a drawer calculator for the specified drawer model.
     *
     * @param drawerModel the drawer model enum
     * @return the appropriate drawer calculator
     * @throws IllegalArgumentException if the drawer model is not supported
     */
    public DrawerCalcInterface createCalculator(DrawerModelEnum drawerModel) {
        return switch (drawerModel) {
            case ANTARO_TANDEMBOX -> new AntaroBlumDrawerCalc(domainConfigService);
            case SEVROLL_BALL -> new BallSlideSevrollDrawerCalc(domainConfigService);
        };
    }
}
