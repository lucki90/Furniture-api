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

@DisplayName("BaseOneDoorKitchenCabinetValidator Tests")
class BaseOneDoorKitchenCabinetValidatorTest {

    private BaseOneDoorKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseOneDoorKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .width(400)      // valid: 200-600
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
    @DisplayName("Width validation")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {200, 250, 300, 350, 400, 450, 500, 550, 600})
        @DisplayName("Should pass for valid widths (200-600mm, step 50mm)")
        void shouldPassForValidWidths(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {100, 150, 199, 601, 650, 700, 1000, 215, 225, 275, 333, 425, 575})
        @DisplayName("Should fail for invalid widths (below min, above max or not in 50mm steps)")
        void shouldFailForInvalidWidths(int width) {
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
        @ValueSource(ints = {700, 750, 800, 819, 871, 900, 1000})
        @DisplayName("Should fail for invalid heights (below min or above max)")
        void shouldFailForInvalidHeights(int height) {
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
        @ValueSource(ints = {400, 450, 499, 561, 600, 700})
        @DisplayName("Should fail for invalid depths (below min or above max)")
        void shouldFailForInvalidDepths(int depth) {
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
        @ValueSource(ints = {-1, -5, 5, 6, 10})
        @DisplayName("Should fail for invalid shelf quantities (negative or above max)")
        void shouldFailForInvalidShelfQuantities(int shelfQuantity) {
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
        @DisplayName("Should fail when varnished front with null front material")
        void shouldFailWhenVarnishedFrontWithNullFrontMaterial() {
            CabinetRequest request = createValidRequest();
            request.setVarnishedFront(true);
            request.setMaterialRequest(MaterialRequest.builder()
                    .frontMaterial(null)
                    .build());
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

        @Test
        @DisplayName("Should pass when not varnished front with any material")
        void shouldPassWhenNotVarnishedFrontWithAnyMaterial() {
            CabinetRequest request = createValidRequest();
            request.setVarnishedFront(false);
            request.setMaterialRequest(MaterialRequest.builder()
                    .frontMaterial(MaterialCode.BOARD_CHIPBOARD)
                    .build());
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Multiple validation errors")
    class MultipleErrorsTests {

        @Test
        @DisplayName("Should collect multiple errors when multiple validations fail")
        void shouldCollectMultipleErrors() {
            CabinetRequest request = CabinetRequest.builder()
                    .width(100)       // invalid: below minimum
                    .height(700)      // invalid: below minimum
                    .depth(400)       // invalid: below minimum
                    .shelfQuantity(10) // invalid: above maximum
                    .varnishedFront(false)
                    .materialRequest(MaterialRequest.builder().build())
                    .build();
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);

            // Errors should be collected (though exception thrown after all validations)
        }
    }

    @Nested
    @DisplayName("Boundary values")
    class BoundaryTests {

        @Test
        @DisplayName("Should pass for minimum valid values")
        void shouldPassForMinimumValidValues() {
            CabinetRequest request = CabinetRequest.builder()
                    .width(200)       // minimum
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
                    .width(600)       // maximum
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
}
