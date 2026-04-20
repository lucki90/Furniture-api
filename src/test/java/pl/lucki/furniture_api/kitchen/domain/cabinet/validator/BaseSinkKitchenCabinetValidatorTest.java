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

@DisplayName("BaseSinkKitchenCabinetValidator Tests")
class BaseSinkKitchenCabinetValidatorTest {

    private BaseSinkKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseSinkKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .height(720)   // valid: 600-900
                .width(600)    // valid: 400-1200
                .depth(530)    // valid: 400-700
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private ArrayList<String> emptyErrors() {
        return new ArrayList<>();
    }

    @Nested
    @DisplayName("Null request")
    class NullRequestTests {

        @Test
        @DisplayName("Should throw when request is null")
        void shouldThrowWhenRequestIsNull() {
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(null, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Valid request passes")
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
    @DisplayName("Height validation (600-900mm)")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {600, 700, 720, 800, 900})
        @DisplayName("Should pass for valid heights")
        void shouldPassForValidHeights(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {100, 400, 599})
        @DisplayName("Should fail for heights below minimum")
        void shouldFailForHeightsBelowMin(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for height above maximum (901)")
        void shouldFailForHeightAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setHeight(901);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Width validation (400-1200mm)")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {400, 600, 800, 1000, 1200})
        @DisplayName("Should pass for valid widths")
        void shouldPassForValidWidths(int width) {
            CabinetRequest req = createValidRequest();
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for width below minimum (399)")
        void shouldFailForWidthBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setWidth(399);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for width above maximum (1201)")
        void shouldFailForWidthAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setWidth(1201);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation (400-700mm)")
    class DepthTests {

        @ParameterizedTest
        @ValueSource(ints = {400, 530, 560, 700})
        @DisplayName("Should pass for valid depths")
        void shouldPassForValidDepths(int depth) {
            CabinetRequest req = createValidRequest();
            req.setDepth(depth);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for depth below minimum (399)")
        void shouldFailForDepthBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setDepth(399);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for depth above maximum (701)")
        void shouldFailForDepthAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setDepth(701);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Apron height validation (80-200mm)")
    class ApronHeightTests {

        @Test
        @DisplayName("Should skip apron validation when apron disabled")
        void shouldSkipWhenApronDisabled() {
            CabinetRequest req = createValidRequest();
            req.setSinkApronEnabled(false);
            req.setSinkApronHeightMm(50); // invalid but ignored when disabled

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for valid apron height 150mm")
        void shouldPassForValidApronHeight() {
            CabinetRequest req = createValidRequest();
            req.setSinkApronEnabled(true);
            req.setSinkApronHeightMm(150);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail for apron height below 80mm")
        void shouldFailForApronHeightBelowMin() {
            CabinetRequest req = createValidRequest();
            req.setSinkApronEnabled(true);
            req.setSinkApronHeightMm(50);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail for apron height above 200mm")
        void shouldFailForApronHeightAboveMax() {
            CabinetRequest req = createValidRequest();
            req.setSinkApronEnabled(true);
            req.setSinkApronHeightMm(201);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Varnished front validation")
    class VarnishedFrontTests {

        @Test
        @DisplayName("Should pass when varnished front with MDF material")
        void shouldPassVarnishedFrontWithMdf() {
            CabinetRequest req = createValidRequest();
            req.setVarnishedFront(true);
            req.getMaterialRequest().setFrontMaterial(MaterialCode.BOARD_MDF);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when varnished front with non-MDF material")
        void shouldFailVarnishedFrontWithNonMdf() {
            CabinetRequest req = createValidRequest();
            req.setVarnishedFront(true);
            req.getMaterialRequest().setFrontMaterial(MaterialCode.BOARD_CHIPBOARD);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when varnished front with null material")
        void shouldFailVarnishedFrontWithNullMaterial() {
            CabinetRequest req = createValidRequest();
            req.setVarnishedFront(true);
            req.getMaterialRequest().setFrontMaterial(null);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
