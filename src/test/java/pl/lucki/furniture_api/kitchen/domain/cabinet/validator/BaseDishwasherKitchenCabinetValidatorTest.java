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

@DisplayName("BaseDishwasherKitchenCabinetValidator Tests")
class BaseDishwasherKitchenCabinetValidatorTest {

    private BaseDishwasherKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseDishwasherKitchenCabinetValidator();
    }

    private CabinetRequest buildRequest(int width, int height, int depth) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private ArrayList<String> emptyErrors() {
        return new ArrayList<>();
    }

    private CabinetRequest buildVarnishedRequest(String frontMaterial) {
        return CabinetRequest.builder()
                .width(600)
                .height(720)
                .depth(570)
                .varnishedFront(true)
                .materialRequest(MaterialRequest.builder().frontMaterial(frontMaterial).build())
                .build();
    }

    @Nested
    @DisplayName("Null request validation")
    class NullRequestTests {

        @Test
        @DisplayName("Should throw exception when request is null")
        void shouldThrowWhenRequestIsNull() {
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(null, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Width validation")
    class WidthTests {

        @ParameterizedTest
        @ValueSource(ints = {450, 600})
        @DisplayName("Should pass for allowed widths: 450mm and 600mm")
        void shouldPassForAllowedWidths(int width) {
            CabinetRequest request = buildRequest(width, 720, 570);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {400, 500, 550, 700, 900})
        @DisplayName("Should fail for widths other than 450 or 600mm")
        void shouldFailForInvalidWidths(int width) {
            CabinetRequest request = buildRequest(width, 720, 570);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Height validation")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {600, 720, 820, 900})
        @DisplayName("Should pass for valid heights (600-900mm)")
        void shouldPassForValidHeights(int height) {
            CabinetRequest request = buildRequest(600, height, 570);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {599, 901})
        @DisplayName("Should fail for out-of-range heights")
        void shouldFailForInvalidHeights(int height) {
            CabinetRequest request = buildRequest(600, height, 570);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation")
    class DepthTests {

        @ParameterizedTest
        @ValueSource(ints = {400, 500, 570, 700})
        @DisplayName("Should pass for valid depths (400-700mm)")
        void shouldPassForValidDepths(int depth) {
            CabinetRequest request = buildRequest(600, 720, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {399, 701})
        @DisplayName("Should fail for out-of-range depths")
        void shouldFailForInvalidDepths(int depth) {
            CabinetRequest request = buildRequest(600, 720, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Varnished front material validation")
    class VarnishedFrontTests {

        @Test
        @DisplayName("Should pass when varnished dishwasher front uses MDF")
        void shouldPassWhenVarnishedFrontUsesMdf() {
            CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_MDF);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when varnished dishwasher front does not use MDF")
        void shouldFailWhenVarnishedFrontDoesNotUseMdf() {
            CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_CHIPBOARD);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
