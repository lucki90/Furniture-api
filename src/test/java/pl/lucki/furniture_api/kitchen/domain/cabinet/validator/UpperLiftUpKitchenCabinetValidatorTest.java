package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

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
    @DisplayName("Height validation (300-600mm)")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {300, 400, 600})
        @DisplayName("Should pass for valid heights")
        void shouldPassForValidHeights(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for height below 300")
        void shouldFailForHeightBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setHeight(299);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for height above 600")
        void shouldFailForHeightAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setHeight(601);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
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
}
