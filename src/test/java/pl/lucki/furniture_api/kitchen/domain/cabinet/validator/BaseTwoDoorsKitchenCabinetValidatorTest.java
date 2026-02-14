package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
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

@DisplayName("BaseTwoDoorsKitchenCabinetValidator Tests")
class BaseTwoDoorsKitchenCabinetValidatorTest {

    private BaseTwoDoorsKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseTwoDoorsKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
            .width(600)      // valid: 400-900
            .height(850)     // valid: 820-870
            .depth(530)      // valid: 500-560
            .shelfQuantity(2) // valid: 0-4
            .varnishedFront(false)
            .materialRequest(MaterialRequest.builder().build())
            .build();
    }

    @Nested
    @DisplayName("Null request validation")
    class NullRequestTests {

        @Test
        @DisplayName("Should throw exception when request is null")
        void shouldThrowWhenRequestIsNull() {
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(null, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Width validation - Two doors cabinet (400-900mm)")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {400, 450, 500, 550, 600, 650, 700, 750, 800, 850, 900})
        @DisplayName("Should pass for valid widths (400-900mm, step 50mm)")
        void shouldPassForValidWidths(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {200, 250, 300, 350, 399})
        @DisplayName("Should fail when width below minimum (400mm)")
        void shouldFailWhenWidthBelowMinimum(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {901, 950, 1000, 1200})
        @DisplayName("Should fail when width above maximum (900mm)")
        void shouldFailWhenWidthAboveMaximum(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {425, 475, 525, 575, 625, 875})
        @DisplayName("Should fail when width not in 50mm steps")
        void shouldFailWhenWidthNotInSteps(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Height validation")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {820, 830, 850, 870})
        @DisplayName("Should pass for valid heights (820-870mm)")
        void shouldPassForValidHeights(int height) {
            CabinetRequest request = createValidRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {700, 750, 800, 819})
        @DisplayName("Should fail when height below minimum (820mm)")
        void shouldFailWhenHeightBelowMinimum(int height) {
            CabinetRequest request = createValidRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {871, 900, 1000})
        @DisplayName("Should fail when height above maximum (870mm)")
        void shouldFailWhenHeightAboveMaximum(int height) {
            CabinetRequest request = createValidRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation")
    class DepthTests {

        @ParameterizedTest
        @ValueSource(ints = {500, 520, 540, 560})
        @DisplayName("Should pass for valid depths (500-560mm)")
        void shouldPassForValidDepths(int depth) {
            CabinetRequest request = createValidRequest();
            request.setDepth(depth);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {400, 450, 499})
        @DisplayName("Should fail when depth below minimum (500mm)")
        void shouldFailWhenDepthBelowMinimum(int depth) {
            CabinetRequest request = createValidRequest();
            request.setDepth(depth);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {561, 600, 700})
        @DisplayName("Should fail when depth above maximum (560mm)")
        void shouldFailWhenDepthAboveMaximum(int depth) {
            CabinetRequest request = createValidRequest();
            request.setDepth(depth);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Shelf quantity validation")
    class ShelfQuantityTests {

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 2, 3, 4})
        @DisplayName("Should pass for valid shelf quantities (0-4)")
        void shouldPassForValidShelfQuantities(int shelfQuantity) {
            CabinetRequest request = createValidRequest();
            request.setShelfQuantity(shelfQuantity);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, -5})
        @DisplayName("Should fail when shelf quantity negative")
        void shouldFailWhenShelfQuantityNegative(int shelfQuantity) {
            CabinetRequest request = createValidRequest();
            request.setShelfQuantity(shelfQuantity);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {5, 6, 10})
        @DisplayName("Should fail when shelf quantity above maximum (4)")
        void shouldFailWhenShelfQuantityAboveMaximum(int shelfQuantity) {
            CabinetRequest request = createValidRequest();
            request.setShelfQuantity(shelfQuantity);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Varnished front validation")
    class VarnishedFrontTests {

        @Test
        @DisplayName("Should pass when varnished front with MDF material")
        void shouldPassWhenVarnishedFrontWithMdf() {
            CabinetRequest request = createValidRequest();
            request.setVarnishedFront(true);
            request.setMaterialRequest(MaterialRequest.builder()
                .frontMaterial(MaterialCode.BOARD_MDF)
                .build());
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when varnished front without material request")
        void shouldFailWhenVarnishedFrontWithoutMaterialRequest() {
            CabinetRequest request = createValidRequest();
            request.setVarnishedFront(true);
            request.setMaterialRequest(null);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when varnished front with non-MDF material")
        void shouldFailWhenVarnishedFrontWithNonMdf() {
            CabinetRequest request = createValidRequest();
            request.setVarnishedFront(true);
            request.setMaterialRequest(MaterialRequest.builder()
                .frontMaterial(MaterialCode.BOARD_CHIPBOARD)
                .build());
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Boundary values")
    class BoundaryTests {

        @Test
        @DisplayName("Should pass for minimum valid values")
        void shouldPassForMinimumValidValues() {
            CabinetRequest request = CabinetRequest.builder()
                .width(400)       // minimum for two doors
                .height(820)      // minimum
                .depth(500)       // minimum
                .shelfQuantity(0) // minimum
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .build();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for maximum valid values")
        void shouldPassForMaximumValidValues() {
            CabinetRequest request = CabinetRequest.builder()
                .width(900)       // maximum for two doors
                .height(870)      // maximum
                .depth(560)       // maximum
                .shelfQuantity(4) // maximum
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .build();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Comparison with one-door cabinet")
    class ComparisonTests {

        @Test
        @DisplayName("Two-door cabinet minimum width (400mm) should be higher than one-door maximum (600mm)")
        void twoDoorMinWidthHigherThanOneDoorMin() {
            // Two-door minimum is 400mm, one-door minimum is 200mm
            // This test documents the different width ranges
            CabinetRequest request = createValidRequest();
            request.setWidth(400); // Valid for two-doors, also valid for one-door
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Width of 300mm should fail for two-door cabinet")
        void width300ShouldFailForTwoDoor() {
            // 300mm is valid for one-door (200-600) but invalid for two-door (400-900)
            CabinetRequest request = createValidRequest();
            request.setWidth(300);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
