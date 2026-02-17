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
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("BaseWithDrawersKitchenCabinetValidator Tests")
class BaseWithDrawersKitchenCabinetValidatorTest {

    private BaseWithDrawersKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseWithDrawersKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
            .width(450)      // valid: 300-600
            .height(850)     // valid: 820-870
            .depth(530)      // valid: 500-560
            .varnishedFront(false)
            .materialRequest(MaterialRequest.builder().build())
            .drawerRequest(DrawerRequest.builder()
                .drawerQuantity(3)
                .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                .build())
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
        @ValueSource(ints = {300, 350, 400, 450, 500, 550, 600})
        @DisplayName("Should pass for valid widths (300-600mm, step 50mm)")
        void shouldPassForValidWidths(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {100, 200, 250, 299})
        @DisplayName("Should fail when width below minimum (300mm)")
        void shouldFailWhenWidthBelowMinimum(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {601, 650, 700, 1000})
        @DisplayName("Should fail when width above maximum (600mm)")
        void shouldFailWhenWidthAboveMaximum(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {315, 325, 375, 425, 575})
        @DisplayName("Should fail when width not in 50mm steps")
        void shouldFailWhenWidthNotInSteps(int width) {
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
        @ValueSource(ints = {700, 750, 800, 819})
        @DisplayName("Should fail when height below minimum (820mm)")
        void shouldFailWhenHeightBelowMinimum(int height) {
            CabinetRequest request = createValidRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {871, 900, 1000})
        @DisplayName("Should fail when height above maximum (870mm)")
        void shouldFailWhenHeightAboveMaximum(int height) {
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
        @ValueSource(ints = {400, 450, 499})
        @DisplayName("Should fail when depth below minimum (500mm)")
        void shouldFailWhenDepthBelowMinimum(int depth) {
            CabinetRequest request = createValidRequest();
            request.setDepth(depth);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {561, 600, 700})
        @DisplayName("Should fail when depth above maximum (560mm)")
        void shouldFailWhenDepthAboveMaximum(int depth) {
            CabinetRequest request = createValidRequest();
            request.setDepth(depth);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Drawer validation")
    class DrawerTests {

        @ParameterizedTest
        @ValueSource(ints = {2, 3, 4, 5, 6})
        @DisplayName("Should pass for valid drawer quantities (2-6)")
        void shouldPassForValidDrawerQuantities(int quantity) {
            CabinetRequest request = createValidRequest();
            request.getDrawerRequest().setDrawerQuantity(quantity);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1})
        @DisplayName("Should fail when drawer quantity below minimum (2)")
        void shouldFailWhenDrawerQuantityBelowMinimum(int quantity) {
            CabinetRequest request = createValidRequest();
            request.getDrawerRequest().setDrawerQuantity(quantity);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {7, 8, 10})
        @DisplayName("Should fail when drawer quantity above maximum (6)")
        void shouldFailWhenDrawerQuantityAboveMaximum(int quantity) {
            CabinetRequest request = createValidRequest();
            request.getDrawerRequest().setDrawerQuantity(quantity);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when drawer request is null")
        void shouldFailWhenDrawerRequestIsNull() {
            CabinetRequest request = createValidRequest();
            request.setDrawerRequest(null);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when drawer model is null")
        void shouldFailWhenDrawerModelIsNull() {
            CabinetRequest request = createValidRequest();
            request.getDrawerRequest().setDrawerModel(null);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should pass with ANTARO_TANDEMBOX drawer model")
        void shouldPassWithAntaroDrawerModel() {
            CabinetRequest request = createValidRequest();
            request.getDrawerRequest().setDrawerModel(DrawerModelEnum.ANTARO_TANDEMBOX);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass with SEVROLL_BALL drawer model")
        void shouldPassWithSevrollDrawerModel() {
            CabinetRequest request = createValidRequest();
            request.getDrawerRequest().setDrawerModel(DrawerModelEnum.SEVROLL_BALL);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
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
                .width(300)       // minimum
                .height(820)      // minimum
                .depth(500)       // minimum
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .drawerRequest(DrawerRequest.builder()
                    .drawerQuantity(2)  // minimum
                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                    .build())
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
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .drawerRequest(DrawerRequest.builder()
                    .drawerQuantity(6)  // maximum
                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                    .build())
                .build();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                .doesNotThrowAnyException();
        }
    }
}
