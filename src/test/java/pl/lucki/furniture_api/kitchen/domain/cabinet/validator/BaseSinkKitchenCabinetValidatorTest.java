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
import pl.lucki.furniture_api.kitchen.domain.cabinet.SinkFrontTypeEnum;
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
                .height(720)   // valid: 680–760
                .width(600)    // valid for TWO_DOORS: 600–1000
                .depth(510)    // valid: 500–620
                .sinkFrontType(SinkFrontTypeEnum.TWO_DOORS)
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
    @DisplayName("Height validation (680-760mm)")
    class HeightTests {

        @ParameterizedTest
        @ValueSource(ints = {680, 700, 720, 740, 760})
        @DisplayName("Should pass for valid heights")
        void shouldPassForValidHeights(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {100, 600, 679})
        @DisplayName("Should fail for heights below minimum")
        void shouldFailForHeightsBelowMin(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {761, 800, 900})
        @DisplayName("Should fail for heights above maximum")
        void shouldFailForHeightsAboveMax(int height) {
            CabinetRequest req = createValidRequest();
            req.setHeight(height);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Width validation per front-type (book str. 41)")
    class WidthPerFrontTypeTests {

        @ParameterizedTest
        @ValueSource(ints = {450, 500, 600})
        @DisplayName("ONE_DOOR: should pass for valid widths (450-600)")
        void oneDoorShouldPassForValidWidths(int width) {
            CabinetRequest req = createValidRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.ONE_DOOR);
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {200, 449, 601, 1000})
        @DisplayName("ONE_DOOR: should fail outside 450-600")
        void oneDoorShouldFailOutsideRange(int width) {
            CabinetRequest req = createValidRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.ONE_DOOR);
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {600, 800, 1000})
        @DisplayName("TWO_DOORS: should pass for valid widths (600-1000)")
        void twoDoorsShouldPassForValidWidths(int width) {
            CabinetRequest req = createValidRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.TWO_DOORS);
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {400, 599, 1001, 1200})
        @DisplayName("TWO_DOORS: should fail outside 600-1000")
        void twoDoorsShouldFailOutsideRange(int width) {
            CabinetRequest req = createValidRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.TWO_DOORS);
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {450, 600, 750, 900})
        @DisplayName("DRAWER: should pass for valid widths (450-900)")
        void drawerShouldPassForValidWidths(int width) {
            CabinetRequest req = createValidRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.DRAWER);
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {200, 449, 901, 1200})
        @DisplayName("DRAWER: should fail outside 450-900")
        void drawerShouldFailOutsideRange(int width) {
            CabinetRequest req = createValidRequest();
            req.setSinkFrontType(SinkFrontTypeEnum.DRAWER);
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {450, 600, 1000})
        @DisplayName("null sinkFrontType: should pass for fallback union range (450-1000)")
        void nullFrontTypeShouldPassForUnionRange(int width) {
            CabinetRequest req = createValidRequest();
            req.setSinkFrontType(null);
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {400, 449, 1001, 1200})
        @DisplayName("null sinkFrontType: should fail outside fallback union")
        void nullFrontTypeShouldFailOutsideUnion(int width) {
            CabinetRequest req = createValidRequest();
            req.setSinkFrontType(null);
            req.setWidth(width);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Depth validation (500-620mm)")
    class DepthTests {

        @ParameterizedTest
        @ValueSource(ints = {500, 510, 560, 620})
        @DisplayName("Should pass for valid depths")
        void shouldPassForValidDepths(int depth) {
            CabinetRequest req = createValidRequest();
            req.setDepth(depth);

            ArrayList<String> errors = emptyErrors();
            assertThatCode(() -> validator.validate(req, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {300, 400, 499})
        @DisplayName("Should fail for depth below minimum")
        void shouldFailForDepthBelowMin(int depth) {
            CabinetRequest req = createValidRequest();
            req.setDepth(depth);

            ArrayList<String> errors = emptyErrors();
            assertThatThrownBy(() -> validator.validate(req, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {621, 700, 800})
        @DisplayName("Should fail for depth above maximum")
        void shouldFailForDepthAboveMax(int depth) {
            CabinetRequest req = createValidRequest();
            req.setDepth(depth);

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
