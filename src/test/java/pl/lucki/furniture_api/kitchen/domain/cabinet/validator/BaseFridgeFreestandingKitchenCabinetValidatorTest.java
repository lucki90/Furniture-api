package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThat;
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

@DisplayName("BaseFridgeFreestandingKitchenCabinetValidator Tests")
class BaseFridgeFreestandingKitchenCabinetValidatorTest {

    private BaseFridgeFreestandingKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseFridgeFreestandingKitchenCabinetValidator();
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
        @ValueSource(ints = {200, 500, 600, 900, 1200, 1600})
        @DisplayName("Should pass for valid widths (200-1600mm)")
        void shouldPassForValidWidths(int width) {
            CabinetRequest request = buildRequest(width, 1800, 600);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {199, 1601})
        @DisplayName("Should fail for out-of-range widths")
        void shouldFailForOutOfRangeWidths(int width) {
            CabinetRequest request = buildRequest(width, 1800, 600);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Height validation")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {200, 500, 1800, 2200, 2600})
        @DisplayName("Should pass for valid heights (200-2600mm)")
        void shouldPassForValidHeights(int height) {
            CabinetRequest request = buildRequest(600, height, 600);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {199, 2601})
        @DisplayName("Should fail for out-of-range heights")
        void shouldFailForOutOfRangeHeights(int height) {
            CabinetRequest request = buildRequest(600, height, 600);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation")
    class DepthTests {

        @ParameterizedTest
        @ValueSource(ints = {200, 400, 600, 800, 1000})
        @DisplayName("Should pass for valid depths (200-1000mm)")
        void shouldPassForValidDepths(int depth) {
            CabinetRequest request = buildRequest(600, 1800, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {199, 1001})
        @DisplayName("Should fail for out-of-range depths")
        void shouldFailForOutOfRangeDepths(int depth) {
            CabinetRequest request = buildRequest(600, 1800, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Error accumulation")
    class ErrorAccumulationTests {

        @Test
        @DisplayName("Should throw and accumulate all dimension errors")
        void shouldAccumulateAllErrors() {
            // width=100 (too small), height=100 (too small), depth=100 (too small)
            CabinetRequest request = buildRequest(100, 100, 100);
            var errors = new ArrayList<String>();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
            assertThat(errors).hasSize(3);
        }

        @Test
        @DisplayName("Should not throw and return empty error list for valid request")
        void shouldReturnEmptyErrorsForValidRequest() {
            CabinetRequest request = buildRequest(600, 1800, 600);
            var errors = new ArrayList<String>();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
            assertThat(errors).isEmpty();
        }
    }
}
