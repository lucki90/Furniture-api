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

@DisplayName("UpperOpenShelfKitchenCabinetValidator Tests")
class UpperOpenShelfKitchenCabinetValidatorTest {

    private UpperOpenShelfKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UpperOpenShelfKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .height(720)   // valid: 300-900
                .width(600)    // valid: 150-900
                .depth(300)    // valid: 250-400
                .shelfQuantity(2) // valid: 1-8 (minimum 1 for open shelf)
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
    @DisplayName("Shelf quantity validation (min 1 — at least one shelf required)")
    class ShelfQuantityTests {

        @ParameterizedTest
        @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8})
        @DisplayName("Should pass for valid shelf quantities (1-8)")
        void shouldPassForValidShelfQty(int qty) {
            CabinetRequest req = createValidRequest();
            req.setShelfQuantity(qty);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for shelfQuantity=0 (open shelf requires at least 1)")
        void shouldFailForZeroShelves() {
            CabinetRequest req = createValidRequest();
            req.setShelfQuantity(0);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for shelf quantity above 8")
        void shouldFailForShelfQtyAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setShelfQuantity(9);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Width validation (150-900mm)")
    class WidthTests {

        @Test
        @DisplayName("Should pass for width 150mm (min)")
        void shouldPassForMinWidth() {
            CabinetRequest req = createValidRequest();
            req.setWidth(150);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for width below 150")
        void shouldFailForWidthBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setWidth(149);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should pass for width 900mm (max)")
        void shouldPassForMaxWidth() {
            CabinetRequest req = createValidRequest();
            req.setWidth(900);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors)).doesNotThrowAnyException();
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
}
