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
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.FridgeSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("BaseFridgeKitchenCabinetValidator Tests")
class BaseFridgeKitchenCabinetValidatorTest {

    private BaseFridgeKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseFridgeKitchenCabinetValidator();
    }

    private CabinetRequest buildRequest(int width, int height, int depth) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .fridgeSectionType(FridgeSectionTypeEnum.ONE_DOOR)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest buildTwoDoorsRequest(int width, int height, int depth, int lowerFrontH) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .fridgeSectionType(FridgeSectionTypeEnum.TWO_DOORS)
                .lowerFrontHeightMm(lowerFrontH)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private ArrayList<String> emptyErrors() {
        return new ArrayList<>();
    }

    private CabinetRequest buildVarnishedRequest(String frontMaterial) {
        return CabinetRequest.builder()
                .width(600)
                .height(2000)
                .depth(560)
                .fridgeSectionType(FridgeSectionTypeEnum.ONE_DOOR)
                .varnishedFront(true)
                .materialRequest(MaterialRequest.builder().frontMaterial(frontMaterial).build())
                .build();
    }

    @Nested
    @DisplayName("Null request validation")
    class NullRequestTests {

        @Test
        @DisplayName("Should throw KitchenServiceValidationException when request is null")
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
        @ValueSource(ints = {450, 600, 700, 800, 900})
        @DisplayName("Should pass for valid widths (450-900mm)")
        void shouldPassForValidWidths(int width) {
            CabinetRequest request = buildRequest(width, 2000, 560);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {449, 901})
        @DisplayName("Should fail for out-of-range widths")
        void shouldFailForOutOfRangeWidths(int width) {
            CabinetRequest request = buildRequest(width, 2000, 560);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Height validation")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {1600, 1800, 2000, 2200, 2600})
        @DisplayName("Should pass for valid heights (1600-2600mm)")
        void shouldPassForValidHeights(int height) {
            CabinetRequest request = buildRequest(600, height, 560);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {1599, 2601})
        @DisplayName("Should fail for out-of-range heights")
        void shouldFailForOutOfRangeHeights(int height) {
            CabinetRequest request = buildRequest(600, height, 560);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation")
    class DepthTests {

        @ParameterizedTest
        @ValueSource(ints = {450, 560, 600, 650, 700})
        @DisplayName("Should pass for valid depths (450-700mm)")
        void shouldPassForValidDepths(int depth) {
            CabinetRequest request = buildRequest(600, 2000, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {449, 701})
        @DisplayName("Should fail for out-of-range depths")
        void shouldFailForOutOfRangeDepths(int depth) {
            CabinetRequest request = buildRequest(600, 2000, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("ONE_DOOR section type")
    class OneDoorTests {

        @Test
        @DisplayName("Should pass for ONE_DOOR without lower front validation")
        void shouldPassForOneDoorWithoutLowerFront() {
            // ONE_DOOR: lowerFrontHeightMm is irrelevant — should not be validated
            CabinetRequest request = buildRequest(600, 2000, 560);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for ONE_DOOR even when lowerFrontHeight is zero")
        void shouldPassForOneDoorWithZeroLowerFront() {
            CabinetRequest request = CabinetRequest.builder()
                    .width(600).height(2000).depth(560)
                    .fridgeSectionType(FridgeSectionTypeEnum.ONE_DOOR)
                    .lowerFrontHeightMm(0) // irrelevant for ONE_DOOR
                    .materialRequest(MaterialRequest.builder().build())
                    .build();
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("TWO_DOORS — lower front height validation")
    class TwoDoorsLowerFrontTests {

        @ParameterizedTest
        @ValueSource(ints = {500, 600, 713, 800, 900})
        @DisplayName("Should pass for valid lower front heights (500-900mm) with TWO_DOORS")
        void shouldPassForValidLowerFrontHeights(int lowerFrontH) {
            CabinetRequest request = buildTwoDoorsRequest(600, 2200, 560, lowerFrontH);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {499, 901})
        @DisplayName("Should fail for out-of-range lower front heights with TWO_DOORS")
        void shouldFailForOutOfRangeLowerFrontHeights(int lowerFrontH) {
            CabinetRequest request = buildTwoDoorsRequest(600, 2200, 560, lowerFrontH);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should pass for typical two-door fridge setup (height=2000, lowerFront=713)")
        void shouldPassForTypicalTwoDoorsFridge() {
            CabinetRequest request = buildTwoDoorsRequest(600, 2000, 560, 713);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for tall fridge with max lower front (height=2600, lowerFront=900)")
        void shouldPassForTallFridgeMaxLowerFront() {
            CabinetRequest request = buildTwoDoorsRequest(600, 2600, 560, 900);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should not validate lower front when section type is null")
        void shouldNotValidateLowerFrontWhenSectionTypeNull() {
            // null section type → no lower front validation
            CabinetRequest request = CabinetRequest.builder()
                    .width(600).height(2000).depth(560)
                    .fridgeSectionType(null)
                    .lowerFrontHeightMm(0)
                    .materialRequest(MaterialRequest.builder().build())
                    .build();
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Error accumulation")
    class ErrorAccumulationTests {

        @Test
        @DisplayName("Should throw and accumulate all dimension errors at once")
        void shouldAccumulateAllErrors() {
            // width=100 (too small), height=500 (too small), depth=200 (too small)
            CabinetRequest request = buildRequest(100, 500, 200);
            var errors = new ArrayList<String>();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
            assertThat(errors).hasSize(3);
        }

        @Test
        @DisplayName("Should not throw and return empty error list for valid request")
        void shouldReturnEmptyErrorsForValidRequest() {
            CabinetRequest request = buildRequest(600, 2000, 560);
            var errors = new ArrayList<String>();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
            assertThat(errors).isEmpty();
        }
    }

    @Nested
    @DisplayName("Varnished front material validation")
    class VarnishedFrontTests {

        @Test
        @DisplayName("Should pass when varnished fridge front uses MDF")
        void shouldPassWhenVarnishedFrontUsesMdf() {
            CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_MDF);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when varnished fridge front does not use MDF")
        void shouldFailWhenVarnishedFrontDoesNotUseMdf() {
            CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_CHIPBOARD);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
