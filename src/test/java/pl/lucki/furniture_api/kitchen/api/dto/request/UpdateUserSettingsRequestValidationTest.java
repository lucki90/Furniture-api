package pl.lucki.furniture_api.kitchen.api.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("UpdateUserSettingsRequest — walidacja defaultSheetSizeMode")
class UpdateUserSettingsRequestValidationTest {

    private static final String FIELD = "defaultSheetSizeMode";

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    private static UpdateUserSettingsRequest requestWithSheetSizeMode(String mode) {
        return UpdateUserSettingsRequest.builder()
                .defaultPlinthHeightMm(100).defaultCountertopThicknessMm(38).defaultUpperFillerHeightMm(100)
                .defaultDistanceFromWallMm(560).defaultPlinthSetbackMm(60).defaultFillerWidthMm(50)
                .defaultFrontGapMm(2).defaultSupportHeightReductionMm(30)
                .hdfThicknessMm(3).hdfGrooveDistanceMm(20).hdfGrooveDepthMm(10).hdfBorderDistanceMm(5)
                .frontShiftMm(2).extendedFrontMm(23).veneerMm(1)
                .spaceBetweenSideAndFrontMm(2).spaceBetweenWreathAndFrontMm(3)
                .verticallySpaceBetweenTwoFrontsMm(4).horizontallySpaceBetweenTwoFrontsMm(3)
                .shelfCutoutWidthMm(1).shelfCutoutDepthMm(2)
                .ballSlideSevrollDrawerThicknessMm(18)
                .wasteChipboardEnabled(true).wasteHdfEnabled(false).wasteMdfEnabled(false)
                .grainContinuityEnabled(false)
                .markupMaterialsPct(BigDecimal.ZERO).markupComponentsPct(BigDecimal.ZERO)
                .markupJobsPct(BigDecimal.ZERO).defaultDiscountPct(BigDecimal.ZERO)
                .offerValidityDays(14)
                .defaultBoxMaterial("CHIPBOARD").defaultBoxBoardThickness(18).defaultBoxColor("WHITE")
                .defaultFrontMaterial("CHIPBOARD").defaultFrontBoardThickness(18).defaultFrontColor("WHITE")
                .defaultBackMaterial("HDF").defaultBackBoardThickness(3)
                .defaultSheetSizeMode(mode)
                .cuttingKerfMm(3).cuttingOptimizationPriority("LEAST_WASTE")
                .build();
    }

    private static Set<ConstraintViolation<UpdateUserSettingsRequest>> sheetSizeModeViolations(String mode) {
        return validator.validateProperty(requestWithSheetSizeMode(mode), FIELD);
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" jest akceptowane")
    @ValueSource(strings = {"FULL", "HALF", "QUARTER"})
    @DisplayName("Akceptuje dokładnie FULL, HALF i QUARTER")
    void shouldAcceptSupportedModes(String mode) {
        assertThat(sheetSizeModeViolations(mode)).isEmpty();
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" jest odrzucane")
    @NullSource
    @ValueSource(strings = {
            "HALFF", "UNKNOWN", "half", "Full", "quarter", " HALF ", "HALF ", " FULL", "", "   ",
            "QUARTERQUARTERQUARTER", "FULL\n"
    })
    @DisplayName("Odrzuca nieznane, niedokładne, puste, null i zbyt długie wartości")
    void shouldRejectUnsupportedModes(String mode) {
        assertThat(sheetSizeModeViolations(mode)).isNotEmpty();
    }

    @Test
    @DisplayName("Poprawne żądanie z wartością FULL nie ma żadnych naruszeń")
    void shouldHaveNoViolationsForFullyValidRequest() {
        assertThat(validator.validate(requestWithSheetSizeMode("FULL"))).isEmpty();
    }
}
