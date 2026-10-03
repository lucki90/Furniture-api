package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.MicrowaveTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;
import pl.lucki.furniture_api.support.TallScenario;

/**
 * Wnęki AGD w słupku sprawdzane światłem segmentu ({@code SegmentLayout}), nie jego wysokością — przypadki T2–T5 i T8
 * planu {@code _docs/plan-slupek.md}. Płyta korpusu słupka 18 mm.
 */
@DisplayName("TallCabinetKitchenCabinetValidator — wnęki AGD i szerokość słupka")
class TallApplianceSegmentValidatorTest {

    private final TallCabinetKitchenCabinetValidator validator = new TallCabinetKitchenCabinetValidator();
    private List<String> errors;

    @BeforeEach
    void setUp() {
        errors = new ArrayList<>();
    }

    private List<String> validate(TallScenario scenario) {
        catchThrowableOfType(() -> validator.validate(scenario.request(), errors),
                KitchenServiceValidationException.class);
        return errors;
    }

    @Test
    @DisplayName("T2: piekarnik standard w segmencie 618 (światło 600) przechodzi")
    void t2OvenFits() {
        assertThat(validate(TallScenario.t2Oven())).isEmpty();
    }

    @Test
    @DisplayName("T3: segment piekarnika 600 w środku słupka — światło 582 < 600")
    void t3OvenNicheTooLow() {
        assertThat(validate(TallScenario.t3OvenSegmentTooLow())).containsExactly(
                "ex.segment.appliance.niche.too.low|segmentNumber=2|segmentType=OVEN|applianceType=STANDARD"
                        + "|openingHeight=582|minHeight=600");
    }

    @Test
    @DisplayName("T4: piekarnik w słupku 450 — szerokość w świetle 414 < 560")
    void t4OvenNicheTooNarrow() {
        assertThat(validate(TallScenario.t4NarrowOven())).containsExactly(
                "ex.segment.appliance.niche.too.narrow|segmentNumber=2|segmentType=OVEN|applianceType=STANDARD"
                        + "|openingWidth=414|minWidth=560");
    }

    @Test
    @DisplayName("T5: mikrofala 38 i 45 nad piekarnikiem przechodzi; mikrofala 45 w świetle 452 — za nisko")
    void t5MicrowaveTypes() {
        assertThat(validate(TallScenario.t5MicrowaveAndOven())).isEmpty();
        assertThat(validate(TallScenario.tall(600, 2200, 560).door(600, FrontTypeEnum.ONE_DOOR, 1)
                .microwave(473, MicrowaveTypeEnum.M45)
                .oven(618, OvenHeightTypeEnum.STANDARD)
                .drawers(509, 2))).isEmpty();

        errors.clear();
        assertThat(validate(TallScenario.tall(600, 2200, 560).door(603, FrontTypeEnum.ONE_DOOR, 1)
                .microwave(470, MicrowaveTypeEnum.M45)
                .oven(618, OvenHeightTypeEnum.STANDARD)
                .drawers(509, 2))).containsExactly(
                "ex.segment.appliance.niche.too.low|segmentNumber=2|segmentType=MICROWAVE|applianceType=M45"
                        + "|openingHeight=452|minHeight=455");
    }

    @Test
    @DisplayName("piekarnik bez typu wnęki traktowany jak standard (stare projekty)")
    void ovenWithoutTypeIsStandard() {
        assertThat(validate(TallScenario.tall(600, 2100, 560).door(800, FrontTypeEnum.ONE_DOOR, 1)
                .oven(500, null)
                .drawers(800, 3))).containsExactly(
                "ex.segment.appliance.niche.too.low|segmentNumber=2|segmentType=OVEN|applianceType=STANDARD"
                        + "|openingHeight=482|minHeight=600");
    }

    @Test
    @DisplayName("piekarnik kompaktowy: światło 455 przechodzi, 454 — za nisko")
    void compactOven() {
        assertThat(validate(TallScenario.tall(600, 2000, 560).door(800, FrontTypeEnum.ONE_DOOR, 1)
                .oven(473, OvenHeightTypeEnum.COMPACT)
                .drawers(727, 3))).isEmpty();
        assertThat(validate(TallScenario.tall(600, 2000, 560).door(801, FrontTypeEnum.ONE_DOOR, 1)
                .oven(472, OvenHeightTypeEnum.COMPACT)
                .drawers(727, 3))).containsExactly(
                "ex.segment.appliance.niche.too.low|segmentNumber=2|segmentType=OVEN|applianceType=COMPACT"
                        + "|openingHeight=454|minHeight=455");
    }

    @Test
    @DisplayName("T8: słupek do 900 mm; drzwi pojedyncze tylko do 600 mm, szerzej — dwoje drzwi")
    void t8WideTallCabinet() {
        assertThat(validate(TallScenario.tall(900, 2000, 560).door(1400, FrontTypeEnum.TWO_DOORS, 2)
                .drawers(600, 3))).isEmpty();
        assertThat(validate(TallScenario.tall(900, 2000, 560).door(1400, FrontTypeEnum.ONE_DOOR, 2)
                .drawers(600, 3))).containsExactly("ex.segment.door.too.wide|segmentNumber=1|width=900|maxWidth=600");

        errors.clear();
        assertThat(validate(TallScenario.tall(901, 2000, 560).door(1400, FrontTypeEnum.TWO_DOORS, 2)
                .drawers(600, 3))).containsExactly("ex.tall.width.range|min=300|max=900|width=901");
    }
}
