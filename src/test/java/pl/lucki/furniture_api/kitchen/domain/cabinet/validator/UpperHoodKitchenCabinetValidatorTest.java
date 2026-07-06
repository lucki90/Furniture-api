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

    private CabinetRequest buildRequestWithScreen(int screenHeight) {
        return CabinetRequest.builder()
                .width(600)
                .height(500)
                .depth(350)
                .hoodScreenEnabled(true)
                .hoodScreenHeightMm(screenHeight)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private ArrayList<String> emptyErrors() {
        return new ArrayList<>();
    }

    private CabinetRequest buildVarnishedRequest(String frontMaterial) {
        return CabinetRequest.builder()
                .width(600)
                .height(500)
                .depth(350)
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
    @DisplayName("Width validation (450–1200mm, step 50mm)")
    class WidthTests {

        @ParameterizedTest(name = "valid width {0}mm")
        @ValueSource(ints = {450, 500, 550, 600, 700, 800, 900, 1000, 1100, 1200})
        @DisplayName("Should accept widths in 50mm steps from 450 to 1200mm")
        void shouldAcceptValidWidths(int width) {
            CabinetRequest request = buildRequest(width, 500, 350);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid width {0}mm — out of range")
        @ValueSource(ints = {300, 400, 449, 1201, 1300})
        @DisplayName("Should reject widths outside 450–1200mm range")
        void shouldRejectWidthsOutOfRange(int width) {
            CabinetRequest request = buildRequest(width, 500, 350);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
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
            CabinetRequest request = buildRequest(600, height, 350);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid height {0}mm")
        @ValueSource(ints = {100, 299, 721, 900})
        @DisplayName("Should reject heights outside 300–720mm range")
        void shouldRejectHeightsOutOfRange(int height) {
            CabinetRequest request = buildRequest(600, height, 350);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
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
            CabinetRequest request = buildRequest(600, 500, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid depth {0}mm")
        @ValueSource(ints = {100, 279, 401, 560})
        @DisplayName("Should reject depths outside 280–400mm range")
        void shouldRejectDepthsOutOfRange(int depth) {
            CabinetRequest request = buildRequest(600, 500, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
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
            CabinetRequest request = buildRequestWithScreen(screenHeight);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid screen height {0}mm")
        @ValueSource(ints = {0, 49, 201, 300})
        @DisplayName("Should reject hood screen heights outside 50–200mm range")
        void shouldRejectInvalidScreenHeights(int screenHeight) {
            CabinetRequest request = buildRequestWithScreen(screenHeight);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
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
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Valid full request")
    class FullRequestTests {

        @Test
        @DisplayName("Should accept minimal valid hood cabinet (no screen)")
        void shouldAcceptMinimalHoodCabinet() {
            CabinetRequest request = buildRequest(450, 300, 280);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should accept maximal valid hood cabinet (no screen)")
        void shouldAcceptMaximalHoodCabinet() {
            CabinetRequest request = buildRequest(1200, 720, 400);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should accept typical 600mm hood cabinet with screen")
        void shouldAcceptTypicalHoodCabinetWithScreen() {
            CabinetRequest request = buildRequestWithScreen(100);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Varnished front material validation")
    class VarnishedFrontTests {

        @Test
        @DisplayName("Should pass when varnished hood front uses MDF")
        void shouldPassWhenVarnishedFrontUsesMdf() {
            CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_MDF);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when varnished hood front does not use MDF")
        void shouldFailWhenVarnishedFrontDoesNotUseMdf() {
            CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_CHIPBOARD);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
