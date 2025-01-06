package pl.lucki.furniture_api.domain.gasLift;

import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GasLiftCalculatorTest {

    @Test
    void getGTVColumn() {
        int h = 400;
        int w = 400;

        LiftComponent old = GasLiftCalculator.calcGTV(h, w);

        assertEquals("50N", old.getForce());

    }
}