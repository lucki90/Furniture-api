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

@DisplayName("UpperOneDoorKitchenCabinetValidator Tests")
class UpperOneDoorKitchenCabinetValidatorTest {

    private UpperOneDoorKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UpperOneDoorKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .height(720)   // valid: 300-900
                .width(400)    // valid: 200-600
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
    @DisplayName("Height validation (300-900mm)")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {300, 400, 600, 720, 900})
        @DisplayName("Should pass for valid heights")
        void shouldPassForValidHeights(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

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

    @Nested
    @DisplayName("Width validation (200-600mm for single door)")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {200, 300, 400, 500, 600})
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
        @DisplayName("Should fail for width above 600 (single door max)")
        void shouldFailForWidthAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setWidth(601);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation (250-400mm)")
    class DepthTests {

        @ParameterizedTest
        @ValueSource(ints = {250, 300, 350, 400})
        @DisplayName("Should pass for valid depths")
        void shouldPassForValidDepths(int depth) {
            CabinetRequest req = createValidRequest();
            req.setDepth(depth);
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for depth below 250")
        void shouldFailForDepthBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setDepth(249);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for depth above 400")
        void shouldFailForDepthAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setDepth(401);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Shelf quantity validation (0-4)")
    class ShelfTests {

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 2, 3, 4})
        @DisplayName("Should pass for valid shelf quantities")
        void shouldPassForValidShelfQty(int qty) {
            CabinetRequest req = createValidRequest();
            req.setShelfQuantity(qty);
            assertThatCode(() -> validator.validate(req, new ArrayList<>())).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for shelf quantity above 4")
        void shouldFailForShelfQtyAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setShelfQuantity(5);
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
        @DisplayName("Should fail for varnished front with non-MDF")
        void shouldFailVarnishedWithNonMdf() {
            CabinetRequest req = createValidRequest();
            req.setVarnishedFront(true);
            req.getMaterialRequest().setFrontMaterial(MaterialCode.BOARD_CHIPBOARD);
            assertThatThrownBy(() -> validator.validate(req, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
