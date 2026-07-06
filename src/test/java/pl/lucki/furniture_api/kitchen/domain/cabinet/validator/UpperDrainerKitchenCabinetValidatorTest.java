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
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("UpperDrainerKitchenCabinetValidator Tests")
class UpperDrainerKitchenCabinetValidatorTest {

    private UpperDrainerKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UpperDrainerKitchenCabinetValidator();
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
                .depth(300)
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
    @DisplayName("Width validation (fixed set: 400, 500, 600, 800, 900 mm)")
    class WidthTests {

        @ParameterizedTest(name = "valid width {0}mm")
        @ValueSource(ints = {400, 500, 600, 800, 900})
        @DisplayName("Should accept widths from the allowed set: 400, 500, 600, 800, 900mm")
        void shouldAcceptValidWidths(int width) {
            CabinetRequest request = buildRequest(width, 500, 300);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid width {0}mm — not in allowed set")
        @ValueSource(ints = {300, 350, 399, 401, 450, 550, 650, 700, 750, 799, 801, 850, 901, 1000})
        @DisplayName("Should reject widths not in the allowed set (including 700mm which is specifically excluded)")
        void shouldRejectWidthsNotInAllowedSet(int width) {
            CabinetRequest request = buildRequest(width, 500, 300);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Height validation (300–900mm)")
    class HeightTests {

        @ParameterizedTest(name = "valid height {0}mm")
        @ValueSource(ints = {300, 500, 720, 900})
        @DisplayName("Should accept heights in range 300–900mm")
        void shouldAcceptValidHeights(int height) {
            CabinetRequest request = buildRequest(600, height, 300);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid height {0}mm")
        @ValueSource(ints = {100, 299, 901, 1000})
        @DisplayName("Should reject heights outside 300–900mm range")
        void shouldRejectHeightsOutOfRange(int height) {
            CabinetRequest request = buildRequest(600, height, 300);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation (280–320mm)")
    class DepthTests {

        @ParameterizedTest(name = "valid depth {0}mm")
        @ValueSource(ints = {280, 300, 320})
        @DisplayName("Should accept depths in range 280–320mm")
        void shouldAcceptValidDepths(int depth) {
            CabinetRequest request = buildRequest(600, 500, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid depth {0}mm")
        @ValueSource(ints = {100, 279, 321, 400})
        @DisplayName("Should reject depths outside 280–320mm range")
        void shouldRejectDepthsOutOfRange(int depth) {
            CabinetRequest request = buildRequest(600, 500, depth);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Valid full request")
    class FullRequestTests {

        @Test
        @DisplayName("Should accept minimal valid drainer cabinet (400mm wide, 300mm high, 280mm deep)")
        void shouldAcceptMinimalDrainerCabinet() {
            CabinetRequest request = buildRequest(400, 300, 280);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should accept maximal valid drainer cabinet (900mm wide, 900mm high, 320mm deep)")
        void shouldAcceptMaximalDrainerCabinet() {
            CabinetRequest request = buildRequest(900, 900, 320);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should accept typical 600mm drainer cabinet with standard dimensions")
        void shouldAcceptTypicalDrainerCabinet() {
            CabinetRequest request = buildRequest(600, 720, 300);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Varnished front material validation")
    class VarnishedFrontTests {

        @Test
        @DisplayName("Should pass when varnished drainer front uses MDF")
        void shouldPassWhenVarnishedFrontUsesMdf() {
            CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_MDF);
            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when varnished drainer front does not use MDF")
        void shouldFailWhenVarnishedFrontDoesNotUseMdf() {
            CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_CHIPBOARD);
            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class)
                    .satisfies(ex -> assertThat(((KitchenServiceValidationException) ex).getLogMessage())
                            .contains("ex.front.material.mdf.required", "frontMaterial=CHIPBOARD"));
        }
    }
}
