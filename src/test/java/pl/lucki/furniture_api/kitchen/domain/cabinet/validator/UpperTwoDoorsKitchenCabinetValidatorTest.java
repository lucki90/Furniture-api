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

    @Nested
    @DisplayName("Valid request")
    class ValidRequestTests {

        @Test
        @DisplayName("Should pass for valid request")
        void shouldPassForValidRequest() {
            assertThatCode(() -> validator.validate(createValidRequest(), new ArrayList<>()))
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
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for width below 400 (two doors require min 400mm)")
        void shouldFailForWidthBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setWidth(399);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for width above 900")
        void shouldFailForWidthAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setWidth(901);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should reject width 200 (valid for one-door, invalid for two-door)")
        void shouldRejectWidthValidForOneDoorOnly() {
            CabinetRequest req = createValidRequest();
            req.setWidth(200);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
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
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for height above 900")
        void shouldFailForHeightAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setHeight(901);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
