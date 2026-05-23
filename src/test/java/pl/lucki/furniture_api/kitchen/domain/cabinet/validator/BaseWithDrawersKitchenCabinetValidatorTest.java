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
                .height(720)     // valid: 680-760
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
        @ValueSource(ints = {300, 400, 500, 600, 700, 800, 900, 1000, 1100, 1200})
        @DisplayName("Should pass for valid widths (300-1200mm, book Wasiak str. 43)")
        void shouldPassForValidWidths(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {100, 200, 250, 299, 1201, 1300, 1500})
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
        @ValueSource(ints = {0, 1, 7, 8, 10})
        @DisplayName("Should fail for invalid drawer quantities (below min or above max)")
        void shouldFailForInvalidDrawerQuantities(int quantity) {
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
                    .height(680)      // minimum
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
                    .width(1200)      // maximum (book Wasiak str. 43)
                    .height(760)      // maximum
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
