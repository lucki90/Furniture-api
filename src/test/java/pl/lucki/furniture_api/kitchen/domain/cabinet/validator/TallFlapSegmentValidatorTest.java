package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;
import pl.lucki.furniture_api.support.TallScenario;

/**
 * Klapa do góry w słupku — tylko w najwyższym segmencie (otwierana w górę zahaczyłaby o front powyżej) i tylko
 * z podnośnikiem dla pojedynczej klapy (przypadki T9, T10 planu {@code _docs/plan-slupek.md}).
 */
@DisplayName("TallCabinetKitchenCabinetValidator — klapa do góry w segmencie")
class TallFlapSegmentValidatorTest {

    private final TallCabinetKitchenCabinetValidator validator = new TallCabinetKitchenCabinetValidator();

    private List<String> validate(TallScenario scenario) {
        List<String> errors = new ArrayList<>();
        catchThrowableOfType(() -> validator.validate(scenario.request(), errors),
                KitchenServiceValidationException.class);
        return errors;
    }

    @Test
    @DisplayName("T9: klapa GTV w najwyższym segmencie przechodzi; szerokość klapy nie podlega limitowi drzwi")
    void t9FlapUpOnTop() {
        assertThat(validate(TallScenario.t9FlapUpOnTop())).isEmpty();
        assertThat(validate(TallScenario.tall(900, 2000, 560)
                .flapUp(500, LiftMechanismTypeEnum.AVENTOS_HK_TOP, 0)
                .door(1500, FrontTypeEnum.TWO_DOORS, 3))).isEmpty();
    }

    @Test
    @DisplayName("T10: klapa do góry w środkowym segmencie — błąd")
    void t10FlapUpInMiddle() {
        assertThat(validate(TallScenario.t10FlapUpInMiddle()))
                .containsExactly("ex.segment.lift.not.top|segmentNumber=2");
    }

    @Test
    @DisplayName("T13: klapa w dół w dowolnym segmencie, także w słupku 900; tylko siłowniki GTV")
    void t13FlapDownAnywhere() {
        assertThat(validate(TallScenario.t13FlapDownInMiddle())).isEmpty();
        assertThat(validate(TallScenario.tall(900, 2200, 560)
                .door(800, FrontTypeEnum.TWO_DOORS, 1)
                .flapDown(600, LiftMechanismTypeEnum.GAS_GTV, 1)
                .door(800, FrontTypeEnum.TWO_DOORS, 1))).isEmpty();
        assertThat(validate(TallScenario.tall(600, 2200, 560)
                .door(800, FrontTypeEnum.ONE_DOOR, 1)
                .flapDown(600, LiftMechanismTypeEnum.AVENTOS_HK_TOP, 1)
                .drawers(800, 3)))
                .containsExactly("ex.segment.lift.mechanism.unsupported|segmentNumber=2"
                        + "|liftMechanismType=AVENTOS_HK_TOP");
    }

    @Test
    @DisplayName("front składany HF top nie jest dostępny w segmencie słupka")
    void foldingFrontNotSupported() {
        assertThat(validate(TallScenario.tall(600, 2000, 560)
                .flapUp(700, LiftMechanismTypeEnum.AVENTOS_HF_TOP, 1)
                .door(1300, FrontTypeEnum.ONE_DOOR, 3)))
                .containsExactly("ex.segment.lift.mechanism.unsupported|segmentNumber=1"
                        + "|liftMechanismType=AVENTOS_HF_TOP");
    }
}
