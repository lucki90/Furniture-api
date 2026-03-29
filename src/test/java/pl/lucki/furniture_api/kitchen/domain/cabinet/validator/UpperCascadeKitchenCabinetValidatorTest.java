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

@DisplayName("UpperCascadeKitchenCabinetValidator Tests")
class UpperCascadeKitchenCabinetValidatorTest {

    private UpperCascadeKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UpperCascadeKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .height(700)   // valid: 200-1800
                .width(600)    // valid: 200-900
                .depth(350)    // valid: 300-560 (upper/deeper segment)
                .shelfQuantity(2) // valid: 0-6
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Null request")
    class NullRequestTests {

        @Test
        @DisplayName("Should throw when request is null")
        void shouldThrowWhenRequestIsNull() {
            assertThatThrownBy(() -> validator.validate(null, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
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
    @DisplayName("Height validation (200-1800mm)")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {200, 400, 700, 1000, 1800})
        @DisplayName("Should pass for valid heights")
        void shouldPassForValidHeights(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for height below 200")
        void shouldFailForHeightBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setHeight(199);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for height above 1800")
        void shouldFailForHeightAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setHeight(1801);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Width validation (200-900mm)")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {200, 400, 600, 800, 900})
        @DisplayName("Should pass for valid widths")
        void shouldPassForValidWidths(int width) {
            CabinetRequest req = createValidRequest();
            req.setWidth(width);
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for width below 200")
        void shouldFailForWidthBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setWidth(199);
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
    }

    @Nested
    @DisplayName("Depth validation (300-560mm, upper segment)")
    class DepthTests {

        @ParameterizedTest
        @ValueSource(ints = {300, 350, 400, 500, 560})
        @DisplayName("Should pass for valid depths")
        void shouldPassForValidDepths(int depth) {
            CabinetRequest req = createValidRequest();
            req.setDepth(depth);
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for depth below 300")
        void shouldFailForDepthBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setDepth(299);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for depth above 560")
        void shouldFailForDepthAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setDepth(561);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Shelf quantity validation (0-6)")
    class ShelfTests {

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 3, 6})
        @DisplayName("Should pass for valid shelf quantities")
        void shouldPassForValidShelfQty(int qty) {
            CabinetRequest req = createValidRequest();
            req.setShelfQuantity(qty);
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for shelf quantity above 6")
        void shouldFailForShelfQtyAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setShelfQuantity(7);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Varnished front validation")
    class VarnishedFrontTests {

        @Test
        @DisplayName("Should pass for varnished front with MDF")
        void shouldPassVarnishedWithMdf() {
            CabinetRequest req = createValidRequest();
            req.setVarnishedFront(true);
            req.getMaterialRequest().setFrontMaterial(MaterialCode.BOARD_MDF);
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for varnished front with non-MDF material")
        void shouldFailVarnishedWithNonMdf() {
            CabinetRequest req = createValidRequest();
            req.setVarnishedFront(true);
            req.getMaterialRequest().setFrontMaterial(MaterialCode.BOARD_CHIPBOARD);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
