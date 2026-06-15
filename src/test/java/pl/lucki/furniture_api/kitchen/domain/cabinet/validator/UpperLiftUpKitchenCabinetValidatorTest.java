package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("UpperLiftUpKitchenCabinetValidator Tests")
class UpperLiftUpKitchenCabinetValidatorTest {

    private UpperLiftUpKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UpperLiftUpKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .height(400)
                .width(600)
                .depth(340)
                .shelfQuantity(1)
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private ArrayList<String> emptyErrors() {
        return new ArrayList<>();
    }

    @Test
    @DisplayName("Should pass for valid request")
    void shouldPassForValidRequest() {
        CabinetRequest request = createValidRequest();
        ArrayList<String> errors = emptyErrors();
        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should fail for shelf quantity above 4")
    void shouldFailForShelfQuantityAboveMax() {
        CabinetRequest req = createValidRequest();
        req.setShelfQuantity(5);
        ArrayList<String> errors = emptyErrors();
        assertThatThrownBy(() -> validator.validate(req, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    @DisplayName("Should pass for varnished front with MDF")
    void shouldPassVarnishedWithMdf() {
        CabinetRequest req = createValidRequest();
        req.setVarnishedFront(true);
        req.getMaterialRequest().setFrontMaterial(MaterialCode.BOARD_MDF);
        ArrayList<String> errors = emptyErrors();
        assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
    }

    @Nested
    @DisplayName("Width validation (300-900mm)")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {300, 600, 900})
        @DisplayName("Should pass for valid widths")
        void shouldPassForValidWidths(int width) {
            CabinetRequest req = createValidRequest();
            req.setWidth(width);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for width below 300")
        void shouldFailForWidthBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setWidth(299);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for width above 900")
        void shouldFailForWidthAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setWidth(901);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Height validation (180-1200mm — suma zakresów mechanizmów Aventos)")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {180, 400, 600, 900, 1200})
        @DisplayName("Should pass for valid heights")
        void shouldPassForValidHeights(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for height below 180")
        void shouldFailForHeightBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setHeight(179);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for height above 1200")
        void shouldFailForHeightAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setHeight(1201);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Fronty asymetryczne HF (hfUpperFrontHeightMm, doc §10.4)")
    class HfAsymmetryTests {

        /**
         * Korpus 700 mm — typowy zakres HF top; górny front 550 mm mieści się w (0, height).
         */
        private CabinetRequest asymmetricRequest(LiftMechanismTypeEnum mechanism, Integer hfUpperMm) {
            CabinetRequest req = createValidRequest();
            req.setHeight(700);
            req.setLiftMechanismType(mechanism);
            req.setHfUpperFrontHeightMm(hfUpperMm);
            return req;
        }

        @Test
        @DisplayName("AVENTOS_HF_TOP + górny=550 (korpus 700) → poprawne")
        void shouldPassAsymmetryForHfTop() {
            CabinetRequest req = asymmetricRequest(LiftMechanismTypeEnum.AVENTOS_HF_TOP, 550);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("null = front symetryczny → poprawne niezależnie od mechanizmu")
        void nullUpperFrontHeightShouldBeSymmetricAndValid() {
            CabinetRequest req = asymmetricRequest(LiftMechanismTypeEnum.GAS_GTV, null);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("asymetria z GAS_GTV → błąd „allowed only for AVENTOS_HF_TOP\"")
        void shouldRejectAsymmetryForNonHfMechanism() {
            CabinetRequest req = asymmetricRequest(LiftMechanismTypeEnum.GAS_GTV, 550);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
            assertThat(errors).anyMatch(e -> e.contains("allowed only for AVENTOS_HF_TOP")
                    && e.contains("GAS_GTV"));
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -50, 700, 1300})
        @DisplayName("górny ≤0 lub ≥ wysokość korpusu → błąd zakresu")
        void shouldRejectUpperFrontHeightOutOfRange(int hfUpperMm) {
            CabinetRequest req = asymmetricRequest(LiftMechanismTypeEnum.AVENTOS_HF_TOP, hfUpperMm);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
            assertThat(errors).anyMatch(e ->
                    e.contains("Upper front height must be positive and lower than cabinet height"));
        }

        @Test
        @DisplayName("górny = wysokość−1 (graniczny) → poprawne")
        void shouldAcceptUpperFrontHeightJustBelowCabinetHeight() {
            CabinetRequest req = asymmetricRequest(LiftMechanismTypeEnum.AVENTOS_HF_TOP, 699);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }
    }
}
