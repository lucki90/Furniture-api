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

@DisplayName("UpperHoodKitchenCabinetValidator Tests")
class UpperHoodKitchenCabinetValidatorTest {

    private UpperHoodKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UpperHoodKitchenCabinetValidator();
    }

    private CabinetRequest buildRequest(int width, int height, int depth) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .hoodScreenEnabled(false)
                .hoodScreenHeightMm(0)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest buildRequestWithScreen(int width, int height, int depth, int screenHeight) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .hoodScreenEnabled(true)
                .hoodScreenHeightMm(screenHeight)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Null request validation")
    class NullRequestTests {

        @Test
        @DisplayName("Should throw exception when request is null")
        void shouldThrowWhenRequestIsNull() {
            assertThatThrownBy(() -> validator.validate(null, new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Width validation (450–1200mm, step 50mm)")
    class WidthTests {

        @ParameterizedTest(name = "valid width {0}mm")
        @ValueSource(ints = {450, 500, 550, 600, 700, 800, 900, 1000, 1100, 1200})
        @DisplayName("Should accept widths in 50mm steps from 450 to 1200mm")
        void shouldAcceptValidWidths(int width) {
            assertThatCode(() -> validator.validate(buildRequest(width, 500, 350), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid width {0}mm — out of range")
        @ValueSource(ints = {300, 400, 449, 1201, 1300})
        @DisplayName("Should reject widths outside 450–1200mm range")
        void shouldRejectWidthsOutOfRange(int width) {
            assertThatThrownBy(() -> validator.validate(buildRequest(width, 500, 350), new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest(name = "invalid width {0}mm — not a multiple of 50")
        @ValueSource(ints = {451, 475, 610, 730, 999})
        @DisplayName("Should reject widths not in 50mm steps")
        void shouldRejectWidthsNotInStep(int width) {
            assertThatThrownBy(() -> validator.validate(buildRequest(width, 500, 350), new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Height validation (300–720mm)")
    class HeightTests {

        @ParameterizedTest(name = "valid height {0}mm")
        @ValueSource(ints = {300, 400, 500, 600, 720})
        @DisplayName("Should accept heights in range 300–720mm")
        void shouldAcceptValidHeights(int height) {
            assertThatCode(() -> validator.validate(buildRequest(600, height, 350), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid height {0}mm")
        @ValueSource(ints = {100, 299, 721, 900})
        @DisplayName("Should reject heights outside 300–720mm range")
        void shouldRejectHeightsOutOfRange(int height) {
            assertThatThrownBy(() -> validator.validate(buildRequest(600, height, 350), new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation (280–400mm)")
    class DepthTests {

        @ParameterizedTest(name = "valid depth {0}mm")
        @ValueSource(ints = {280, 300, 350, 400})
        @DisplayName("Should accept depths in range 280–400mm")
        void shouldAcceptValidDepths(int depth) {
            assertThatCode(() -> validator.validate(buildRequest(600, 500, depth), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid depth {0}mm")
        @ValueSource(ints = {100, 279, 401, 560})
        @DisplayName("Should reject depths outside 280–400mm range")
        void shouldRejectDepthsOutOfRange(int depth) {
            assertThatThrownBy(() -> validator.validate(buildRequest(600, 500, depth), new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Hood screen height validation (50–200mm, only when enabled)")
    class HoodScreenTests {

        @ParameterizedTest(name = "valid screen height {0}mm")
        @ValueSource(ints = {50, 100, 150, 200})
        @DisplayName("Should accept hood screen heights in range 50–200mm")
        void shouldAcceptValidScreenHeights(int screenHeight) {
            assertThatCode(() -> validator.validate(buildRequestWithScreen(600, 500, 350, screenHeight), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid screen height {0}mm")
        @ValueSource(ints = {0, 49, 201, 300})
        @DisplayName("Should reject hood screen heights outside 50–200mm range")
        void shouldRejectInvalidScreenHeights(int screenHeight) {
            assertThatThrownBy(() -> validator.validate(buildRequestWithScreen(600, 500, 350, screenHeight), new ArrayList<>()))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should skip hood screen validation when screen is disabled")
        void shouldSkipScreenValidationWhenDisabled() {
            // screenHeight=0 but hoodScreenEnabled=false → no error
            CabinetRequest request = CabinetRequest.builder()
                    .width(600).height(500).depth(350)
                    .hoodScreenEnabled(false)
                    .hoodScreenHeightMm(0)
                    .materialRequest(MaterialRequest.builder().build())
                    .build();
            assertThatCode(() -> validator.validate(request, new ArrayList<>()))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Valid full request")
    class FullRequestTests {

        @Test
        @DisplayName("Should accept minimal valid hood cabinet (no screen)")
        void shouldAcceptMinimalHoodCabinet() {
            assertThatCode(() -> validator.validate(buildRequest(450, 300, 280), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should accept maximal valid hood cabinet (no screen)")
        void shouldAcceptMaximalHoodCabinet() {
            assertThatCode(() -> validator.validate(buildRequest(1200, 720, 400), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should accept typical 600mm hood cabinet with screen")
        void shouldAcceptTypicalHoodCabinetWithScreen() {
            assertThatCode(() -> validator.validate(buildRequestWithScreen(600, 500, 350, 100), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }
    }
}
