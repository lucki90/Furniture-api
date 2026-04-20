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
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("UpperTwoDoorsKitchenCabinetValidator Tests")
class UpperTwoDoorsKitchenCabinetValidatorTest {

    private UpperTwoDoorsKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UpperTwoDoorsKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .height(720)   // valid: 300-900
                .width(600)    // valid: 400-900 (min 400 for two doors)
                .depth(300)    // valid: 250-400
                .shelfQuantity(1) // valid: 0-4
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private ArrayList<String> emptyErrors() {
        return new ArrayList<>();
    }

    @Nested
    @DisplayName("Valid request")
    class ValidRequestTests {

        @Test
        @DisplayName("Should pass for valid request")
        void shouldPassForValidRequest() {
            CabinetRequest request = createValidRequest();
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Width validation (400-900mm, min 400 for two doors)")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {400, 500, 600, 700, 800, 900})
        @DisplayName("Should pass for valid widths")
        void shouldPassForValidWidths(int width) {
            CabinetRequest req = createValidRequest();
            req.setWidth(width);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {399, 901, 200})
        @DisplayName("Should fail for invalid widths")
        void shouldFailForInvalidWidths(int width) {
            CabinetRequest req = createValidRequest();
            req.setWidth(width);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Height validation (300-900mm)")
    class HeightTests {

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
        @DisplayName("Should fail for height above 900")
        void shouldFailForHeightAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setHeight(901);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
