package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("BaseCooktopKitchenCabinetValidator Tests")
class BaseCooktopKitchenCabinetValidatorTest {

    private BaseCooktopKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseCooktopKitchenCabinetValidator();
    }

    private KitchenServiceValidationException assertValidationFailure(CabinetRequest request) {
        ArrayList<String> existingCabinets = new ArrayList<>();
        KitchenServiceValidationException exception = org.junit.jupiter.api.Assertions.assertThrows(
                KitchenServiceValidationException.class,
                () -> validator.validate(request, existingCabinets));

        assertThat(exception.getCode()).isEqualTo("ex.validation.failed");
        assertThat(exception.getLogMessage()).contains("Kitchen validation failed");
        return exception;
    }

    private CabinetRequest buildRequest(int width, int height, int depth) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .cooktopFrontType(CooktopFrontTypeEnum.TWO_DOORS)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest buildDrawerRequest(int width, int height, int depth, int drawerQty) {
        return CabinetRequest.builder()
                .width(width)
                .height(height)
                .depth(depth)
                .cooktopFrontType(CooktopFrontTypeEnum.DRAWERS)
                .drawerRequest(DrawerRequest.builder().drawerQuantity(drawerQty).build())
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Null request validation")
    class NullRequestTests {

        @Test
        @DisplayName("Should throw exception when request is null")
        void shouldThrowWhenRequestIsNull() {
            KitchenServiceValidationException exception = assertValidationFailure(null);

            assertThat(exception.getLogMessage()).contains("request=null");
        }
    }

    @Nested
    @DisplayName("Width validation (450–900mm, step 50mm)")
    class WidthTests {

        @ParameterizedTest(name = "valid width {0}mm")
        @ValueSource(ints = {450, 500, 550, 600, 650, 700, 750, 800, 850, 900})
        @DisplayName("Should accept all valid widths (step 50mm)")
        void shouldAcceptValidWidths(int width) {
            assertThatCode(() -> validator.validate(buildRequest(width, 720, 560), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid width {0}mm — out of range")
        @ValueSource(ints = {300, 400, 449, 901, 1000})
        @DisplayName("Should reject widths outside 450–900mm range")
        void shouldRejectWidthsOutOfRange(int width) {
            KitchenServiceValidationException exception = assertValidationFailure(buildRequest(width, 720, 560));

            assertThat(exception.getLogMessage()).contains("Width must be between 450 and 900 mm");
        }

    }

    @Nested
    @DisplayName("Height validation (600–900mm)")
    class HeightTests {

        @ParameterizedTest(name = "valid height {0}mm")
        @ValueSource(ints = {600, 720, 800, 900})
        @DisplayName("Should accept heights in range 600–900mm")
        void shouldAcceptValidHeights(int height) {
            assertThatCode(() -> validator.validate(buildRequest(600, height, 560), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid height {0}mm")
        @ValueSource(ints = {100, 599, 901, 1200})
        @DisplayName("Should reject heights outside 600–900mm range")
        void shouldRejectHeightsOutOfRange(int height) {
            KitchenServiceValidationException exception = assertValidationFailure(buildRequest(600, height, 560));

            assertThat(exception.getLogMessage()).contains("Height must be in the range 600");
        }
    }

    @Nested
    @DisplayName("Depth validation (400–700mm)")
    class DepthTests {

        @ParameterizedTest(name = "valid depth {0}mm")
        @ValueSource(ints = {400, 500, 560, 600, 700})
        @DisplayName("Should accept depths in range 400–700mm")
        void shouldAcceptValidDepths(int depth) {
            assertThatCode(() -> validator.validate(buildRequest(600, 720, depth), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid depth {0}mm")
        @ValueSource(ints = {100, 399, 701, 800})
        @DisplayName("Should reject depths outside 400–700mm range")
        void shouldRejectDepthsOutOfRange(int depth) {
            KitchenServiceValidationException exception = assertValidationFailure(buildRequest(600, 720, depth));

            assertThat(exception.getLogMessage()).contains("Depth must be between 400 and 700 mm");
        }
    }

    @Nested
    @DisplayName("Drawer quantity validation (2–3, only for DRAWERS front type)")
    class DrawerQuantityTests {

        @ParameterizedTest(name = "valid drawer qty {0}")
        @ValueSource(ints = {2, 3})
        @DisplayName("Should accept 2 or 3 drawers for DRAWERS front type")
        void shouldAcceptValidDrawerQuantity(int qty) {
            assertThatCode(() -> validator.validate(buildDrawerRequest(600, 720, 560, qty), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest(name = "invalid drawer qty {0}")
        @ValueSource(ints = {0, 1, 4, 5})
        @DisplayName("Should reject invalid drawer quantities for DRAWERS front type")
        void shouldRejectInvalidDrawerQuantity(int qty) {
            KitchenServiceValidationException exception = assertValidationFailure(
                    buildDrawerRequest(600, 720, 560, qty));

            assertThat(exception.getLogMessage()).containsIgnoringCase("drawer quantity");
        }

        @Test
        @DisplayName("Should not validate drawer qty for TWO_DOORS front type")
        void shouldNotValidateDrawerQtyForDoorFront() {
            // TWO_DOORS z "dziwną" wartością szuflad — nie powinno rzucić błędu
            CabinetRequest request = CabinetRequest.builder()
                    .width(600).height(720).depth(560)
                    .cooktopFrontType(CooktopFrontTypeEnum.TWO_DOORS)
                    .drawerRequest(DrawerRequest.builder().drawerQuantity(0).build())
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
        @DisplayName("Should accept valid induction cooktop cabinet with drawers")
        void shouldAcceptValidDrawersCabinet() {
            assertThatCode(() -> validator.validate(buildDrawerRequest(600, 720, 560, 3), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should accept valid gas cooktop cabinet with doors")
        void shouldAcceptValidDoorsCabinet() {
            assertThatCode(() -> validator.validate(buildRequest(900, 720, 560), new ArrayList<>()))
                    .doesNotThrowAnyException();
        }
    }
}
