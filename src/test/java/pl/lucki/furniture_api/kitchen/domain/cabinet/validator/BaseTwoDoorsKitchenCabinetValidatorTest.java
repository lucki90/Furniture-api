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
                .width(800)      // valid: 600-1200
                .height(720)     // valid: 680-760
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
    @DisplayName("Width validation - Two doors cabinet (600-1200mm, book Wasiak str. 40)")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {600, 650, 700, 800, 900, 1000, 1100, 1200})
        @DisplayName("Should pass for valid widths (600-1200mm)")
        void shouldPassForValidWidths(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {200, 300, 400, 500, 599, 1201, 1300, 1500})
        @DisplayName("Should fail for invalid widths (below min or above max)")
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
        @ValueSource(ints = {680, 700, 720, 760})
        @DisplayName("Should pass for valid heights (680-760mm)")
        void shouldPassForValidHeights(int height) {
            CabinetRequest request = createValidRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {500, 600, 650, 679, 761, 800, 900})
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
                    .width(600)       // minimum for two doors (book Wasiak str. 40)
                    .height(680)      // minimum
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
                    .width(1200)      // maximum for two doors (book Wasiak str. 40)
                    .height(760)      // maximum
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
        @DisplayName("Two-door cabinet minimum width (600mm) is same as one-door maximum (600mm)")
        void twoDoorMinWidthMatchesOneDoorMax() {
            // Book Wasiak v.2.3 str. 40: 1-front 300–600, 2-fronty 600–1200 — przedział sąsiadujący
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // Valid for two-doors (min), also valid for one-door (max)
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Width of 500mm should fail for two-door cabinet")
        void width500ShouldFailForTwoDoor() {
            // 500mm is valid for one-door (300-600) but invalid for two-door (600-1200)
            CabinetRequest request = createValidRequest();
            request.setWidth(500);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
