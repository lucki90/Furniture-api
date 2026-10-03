package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("TallCabinetKitchenCabinetValidator Tests")
class TallCabinetKitchenCabinetValidatorTest {

    private TallCabinetKitchenCabinetValidator validator;
    private List<String> errors;

    @BeforeEach
    void setUp() {
        validator = new TallCabinetKitchenCabinetValidator();
        errors = new ArrayList<>();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .width(450)
                .height(2000) // Valid corpus height (user enters directly, no plinth subtraction)
                .depth(560)
                .materialRequest(MaterialRequest.builder().build())
                .segments(List.of(
                        SegmentRequest.builder()
                                .segmentType(SegmentTypeEnum.DRAWER)
                                .height(500)
                                .frontType(FrontTypeEnum.DRAWER)
                                .drawerRequest(DrawerRequest.builder()
                                        .drawerQuantity(3)
                                        .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                        .build())
                                .build(),
                        SegmentRequest.builder()
                                .segmentType(SegmentTypeEnum.DOOR)
                                .height(1500) // 500 + 1500 = 2000 = corpus height
                                .frontType(FrontTypeEnum.ONE_DOOR)
                                .shelfQuantity(2)
                                .build()
                ))
                .build();
    }

    private KitchenServiceValidationException assertValidationFailure(CabinetRequest request) {
        KitchenServiceValidationException exception =
                assertThrows(KitchenServiceValidationException.class, () -> validator.validate(request, errors));

        assertThat(exception.getCode()).isEqualTo("ex.validation.failed");
        assertThat(exception.getLogMessage()).contains("Kitchen validation failed");
        return exception;
    }

    private void assertError(String code, String... expectedFragments) {
        assertThat(errors).anySatisfy(error -> {
            assertThat(error).startsWith(code);
            assertThat(error).contains(expectedFragments);
        });
    }

    @Nested
    @DisplayName("Null request validation")
    class NullRequestValidationTests {

        @Test
        @DisplayName("Should throw exception when request is null")
        void shouldThrowExceptionWhenRequestIsNull() {
            KitchenServiceValidationException exception = assertValidationFailure(null);

            assertThat(exception.getLogMessage()).contains("request=null");
        }

        @Test
        @DisplayName("Should add error message when request is null")
        void shouldAddErrorMessageWhenRequestIsNull() {
            catchThrowableOfType(
                    () -> validator.validate(null, errors),
                    KitchenServiceValidationException.class
            );

            assertThat(errors).contains("ex.tall.request.required|request=null");
        }
    }

    @Nested
    @DisplayName("Height validation")
    class HeightValidationTests {

        @ParameterizedTest
        @ValueSource(ints = {1700, 1800, 1900, 2000, 2100, 2300, 2500})
        @DisplayName("Should pass validation for valid height values")
        void shouldPassValidationForValidHeightValues(int height) {
            CabinetRequest request = createValidRequest();
            request.setHeight(height);
            // Adjust segments to match corpus height (user enters directly)
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(height - 500)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation when height is below minimum (1700mm)")
        void shouldFailValidationWhenHeightBelowMinimum() {
            CabinetRequest request = createValidRequest();
            request.setHeight(1699);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.tall.height.range", "min=1700", "max=2500", "height=1699");
        }

        @Test
        @DisplayName("Should fail validation when height is above maximum (2500mm)")
        void shouldFailValidationWhenHeightAboveMaximum() {
            CabinetRequest request = createValidRequest();
            request.setHeight(2501);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.tall.height.range", "min=1700", "max=2500", "height=2501");
        }
    }

    @Nested
    @DisplayName("Width validation")
    class WidthValidationTests {

        @ParameterizedTest
        @ValueSource(ints = {300, 350, 400, 450, 500, 550, 600})
        @DisplayName("Should pass validation for valid width values (50mm steps)")
        void shouldPassValidationForValidWidthValues(int width) {
            CabinetRequest request = createValidRequest();
            request.setWidth(width);

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation when width is below minimum (300mm)")
        void shouldFailValidationWhenWidthBelowMinimum() {
            CabinetRequest request = createValidRequest();
            request.setWidth(299);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.tall.width.range", "min=300", "max=900", "width=299");
        }

        @Test
        @DisplayName("Should fail validation when width is above maximum (600mm)")
        void shouldFailValidationWhenWidthAboveMaximum() {
            CabinetRequest request = createValidRequest();
            request.setWidth(901);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.tall.width.range", "min=300", "max=900", "width=901");
        }

    }

    @Nested
    @DisplayName("Depth validation")
    class DepthValidationTests {

        @ParameterizedTest
        @ValueSource(ints = {500, 520, 540, 560, 580, 600})
        @DisplayName("Should pass validation for valid depth values")
        void shouldPassValidationForValidDepthValues(int depth) {
            CabinetRequest request = createValidRequest();
            request.setDepth(depth);

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation when depth is below minimum (500mm)")
        void shouldFailValidationWhenDepthBelowMinimum() {
            CabinetRequest request = createValidRequest();
            request.setDepth(499);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.tall.depth.range", "min=500", "max=600", "depth=499");
        }

        @Test
        @DisplayName("Should fail validation when depth is above maximum (600mm)")
        void shouldFailValidationWhenDepthAboveMaximum() {
            CabinetRequest request = createValidRequest();
            request.setDepth(601);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.tall.depth.range", "min=500", "max=600", "depth=601");
        }
    }

    @Nested
    @DisplayName("Segment validation")
    class SegmentValidationTests {

        @Test
        @DisplayName("Should fail validation when segments list is null")
        void shouldFailValidationWhenSegmentsNull() {
            CabinetRequest request = createValidRequest();
            request.setSegments(null);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.no.segments", "segments=empty");
        }

        @Test
        @DisplayName("Should fail validation when segments list is empty")
        void shouldFailValidationWhenSegmentsEmpty() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of());

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.no.segments", "segments=empty");
        }

        @Test
        @DisplayName("Should fail validation when segment heights don't match cabinet height")
        void shouldFailValidationWhenSegmentHeightsMismatch() {
            CabinetRequest request = createValidRequest();
            request.setHeight(2000); // corpus height
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1000) // 500 + 1000 = 1500, but need 2000
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.height.mismatch", "actual=1500", "expected=2000", "tolerance=5");
        }

        @Test
        @DisplayName("Should pass validation when segment heights are within tolerance (±5mm)")
        void shouldPassValidationWhenSegmentHeightsWithinTolerance() {
            CabinetRequest request = createValidRequest();
            request.setHeight(2000); // corpus height
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1503) // 500 + 1503 = 2003, within 5mm tolerance of 2000
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation when segment height is below minimum (100mm)")
        void shouldFailValidationWhenSegmentHeightBelowMinimum() {
            CabinetRequest request = createValidRequest();
            request.setHeight(2000); // corpus height
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(99) // Below minimum
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(1)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1901)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.height.min", "segmentNumber=1", "min=100", "segmentHeight=99");
        }
    }

    @Nested
    @DisplayName("Drawer segment validation")
    class DrawerSegmentValidationTests {

        @Test
        @DisplayName("Should fail validation when drawer segment has no drawer request")
        void shouldFailValidationWhenDrawerRequestNull() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(null) // Missing drawer request
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1500)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.drawer.request.required", "segmentNumber=1", "drawerRequest=null");
        }

        @Test
        @DisplayName("Should fail validation when drawer model is null")
        void shouldFailValidationWhenDrawerModelNull() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(null) // Missing model
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1500)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.drawer.model.required", "segmentNumber=1", "drawerModel=null");
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 2, 3, 4, 5, 6})
        @DisplayName("Should pass validation for valid drawer quantity values (1-6)")
        void shouldPassValidationForValidDrawerQuantity(int quantity) {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(quantity)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1500)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 7, 10})
        @DisplayName("Should fail validation when drawer quantity is out of range (1-6)")
        void shouldFailValidationWhenDrawerQuantityOutOfRange(int quantity) {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(quantity)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1500)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.drawer.quantity",
                    "segmentNumber=1", "min=1", "max=6", "drawerQuantity=" + quantity);
        }

        @Test
        @DisplayName("Should fail validation when drawer segment has invalid front type")
        void shouldFailValidationWhenDrawerSegmentHasInvalidFrontType() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.ONE_DOOR) // Invalid for drawer
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1500)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.invalid.front.type",
                    "segmentNumber=1", "segmentType=DRAWER", "frontType=ONE_DOOR");
        }
    }

    @Nested
    @DisplayName("Door segment validation")
    class DoorSegmentValidationTests {

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 2, 3, 4, 5, 6})
        @DisplayName("Should pass validation for valid shelf quantity values (0-6)")
        void shouldPassValidationForValidShelfQuantity(int shelfQuantity) {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1500)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .shelfQuantity(shelfQuantity)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 7, 10})
        @DisplayName("Should fail validation when shelf quantity is out of range")
        void shouldFailValidationWhenShelfQuantityOutOfRange(int shelfQuantity) {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1500)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .shelfQuantity(shelfQuantity)
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.shelf.quantity",
                    "segmentNumber=2", "min=0", "max=6", "shelfQuantity=" + shelfQuantity);
        }

        @Test
        @DisplayName("Should pass validation for ONE_DOOR front type")
        void shouldPassValidationForOneDoorFrontType() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(2000)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should pass validation for TWO_DOORS front type")
        void shouldPassValidationForTwoDoorsFrontType() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(2000)
                            .frontType(FrontTypeEnum.TWO_DOORS)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation when door segment has invalid front type")
        void shouldFailValidationWhenDoorSegmentHasInvalidFrontType() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(2000)
                            .frontType(FrontTypeEnum.DRAWER) // Invalid for door
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.invalid.front.type",
                    "segmentNumber=1", "segmentType=DOOR", "frontType=DRAWER");
        }
    }

    @Nested
    @DisplayName("Open shelf segment validation")
    class OpenShelfSegmentValidationTests {

        @Test
        @DisplayName("Should pass validation for OPEN front type")
        void shouldPassValidationForOpenFrontType() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.OPEN_SHELF)
                            .height(2000)
                            .frontType(FrontTypeEnum.OPEN)
                            .shelfQuantity(2)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation when open shelf segment has invalid front type")
        void shouldFailValidationWhenOpenShelfHasInvalidFrontType() {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.OPEN_SHELF)
                            .height(2000)
                            .frontType(FrontTypeEnum.ONE_DOOR) // Invalid for open shelf
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.invalid.front.type",
                    "segmentNumber=1", "segmentType=OPEN_SHELF", "frontType=ONE_DOOR");
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 7, 10})
        @DisplayName("Should fail validation when open shelf has invalid shelf quantity")
        void shouldFailValidationWhenOpenShelfHasInvalidShelfQuantity(int shelfQuantity) {
            CabinetRequest request = createValidRequest();
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.OPEN_SHELF)
                            .height(2000)
                            .frontType(FrontTypeEnum.OPEN)
                            .shelfQuantity(shelfQuantity)
                            .build()
            ));

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.segment.shelf.quantity",
                    "segmentNumber=1", "min=0", "max=6", "shelfQuantity=" + shelfQuantity);
        }
    }

    @Nested
    @DisplayName("Appliance segment validation")
    class ApplianceSegmentValidationTests {

        @ParameterizedTest
        @ValueSource(strings = {"OVEN", "MICROWAVE"})
        @DisplayName("Should pass validation for appliance slot with OPEN front and no shelves")
        void shouldPassValidationForValidApplianceSlot(String segmentTypeName) {
            SegmentTypeEnum segmentType = SegmentTypeEnum.valueOf(segmentTypeName);
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(segmentType)
                            .height(636) // światło 600 (pierwszy segment: − wieniec i przegroda)
                            .frontType(FrontTypeEnum.OPEN)
                            .shelfQuantity(0)
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1364)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .shelfQuantity(2)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @ParameterizedTest
        @ValueSource(strings = {"OVEN", "MICROWAVE"})
        @DisplayName("Should fail validation when appliance slot has shelves")
        void shouldFailValidationWhenApplianceSlotHasShelves(String segmentTypeName) {
            SegmentTypeEnum segmentType = SegmentTypeEnum.valueOf(segmentTypeName);
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(segmentType)
                            .height(636) // światło 600 (pierwszy segment: − wieniec i przegroda)
                            .frontType(FrontTypeEnum.OPEN)
                            .shelfQuantity(1)
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1364)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            KitchenServiceValidationException exception = assertValidationFailure(request);

            assertThat(exception.getLogMessage()).contains("ex.segment.appliance.shelves");
            assertError("ex.segment.appliance.shelves",
                    "segmentNumber=1", "segmentType=" + segmentTypeName, "shelfQuantity=1");
        }

        @ParameterizedTest
        @ValueSource(strings = {"OVEN", "MICROWAVE"})
        @DisplayName("Should fail validation when appliance slot has invalid front type")
        void shouldFailValidationWhenApplianceSlotHasInvalidFrontType(String segmentTypeName) {
            SegmentTypeEnum segmentType = SegmentTypeEnum.valueOf(segmentTypeName);
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(segmentType)
                            .height(636) // światło 600 (pierwszy segment: − wieniec i przegroda)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .shelfQuantity(0)
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1364)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            KitchenServiceValidationException exception = assertValidationFailure(request);

            assertThat(exception.getLogMessage()).contains("ex.segment.invalid.front.type");
            assertError("ex.segment.invalid.front.type",
                    "segmentNumber=1", "segmentType=" + segmentTypeName, "frontType=ONE_DOOR");
        }

        @ParameterizedTest
        @ValueSource(strings = {"OVEN", "MICROWAVE"})
        @DisplayName("Should fail validation when appliance slot has drawer configuration")
        void shouldFailValidationWhenApplianceSlotHasDrawerConfiguration(String segmentTypeName) {
            SegmentTypeEnum segmentType = SegmentTypeEnum.valueOf(segmentTypeName);
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(segmentType)
                            .height(636) // światło 600 (pierwszy segment: − wieniec i przegroda)
                            .frontType(FrontTypeEnum.OPEN)
                            .shelfQuantity(0)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(1)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1364)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .build()
            ));

            KitchenServiceValidationException exception = assertValidationFailure(request);

            assertThat(exception.getLogMessage()).contains("ex.segment.drawer.not.allowed");
            assertError("ex.segment.drawer.not.allowed",
                    "segmentNumber=1", "segmentType=" + segmentTypeName, "drawerRequest=present");
        }
    }

    @Nested
    @DisplayName("Fridge built in segment validation")
    class FridgeBuiltInSegmentValidationTests {

        @Test
        @DisplayName("Should reject fridge built in segment even with a fridge front type")
        void shouldRejectFridgeBuiltInSegmentWithFridgeFrontType() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.FRIDGE_BUILT_IN)
                            .height(2000)
                            .frontType(FrontTypeEnum.FRIDGE_TWO_DOORS)
                            .shelfQuantity(0)
                            .build()
            ));

            KitchenServiceValidationException exception = assertValidationFailure(request);

            assertThat(exception.getLogMessage()).contains("ex.segment.fridge.built.in.not.allowed");
            assertError("ex.segment.fridge.built.in.not.allowed",
                    "segmentNumber=1", "segmentType=FRIDGE_BUILT_IN");
        }

        @Test
        @DisplayName("Should reject fridge built in segment regardless of front type")
        void shouldRejectFridgeBuiltInSegmentRegardlessOfFrontType() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.FRIDGE_BUILT_IN)
                            .height(2000)
                            .frontType(FrontTypeEnum.OPEN)
                            .shelfQuantity(0)
                            .build()
            ));

            KitchenServiceValidationException exception = assertValidationFailure(request);

            assertThat(exception.getLogMessage()).contains("ex.segment.fridge.built.in.not.allowed");
            assertError("ex.segment.fridge.built.in.not.allowed",
                    "segmentNumber=1", "segmentType=FRIDGE_BUILT_IN");
        }
    }

    @Nested
    @DisplayName("Varnished front validation")
    class VarnishedFrontValidationTests {

        @Test
        @DisplayName("Should pass validation when varnished front is false")
        void shouldPassValidationWhenVarnishedFrontFalse() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setVarnishedFront(false);

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should pass validation when varnished front with MDF material")
        void shouldPassValidationWhenVarnishedFrontWithMdf() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setVarnishedFront(true);
            request.getMaterialRequest().setFrontMaterial(MaterialCode.BOARD_MDF);

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should fail validation when varnished front but material request is null")
        void shouldFailValidationWhenVarnishedFrontButMaterialRequestNull() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setVarnishedFront(true);
            request.setMaterialRequest(null);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.front.material.required", "frontMaterial=null");
        }

        @Test
        @DisplayName("Should fail validation when varnished front but front material is null")
        void shouldFailValidationWhenVarnishedFrontButFrontMaterialNull() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setVarnishedFront(true);
            request.getMaterialRequest().setFrontMaterial(null);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.front.material.required", "frontMaterial=null");
        }

        @Test
        @DisplayName("Should fail validation when varnished front with non-MDF material")
        void shouldFailValidationWhenVarnishedFrontWithNonMdf() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setVarnishedFront(true);
            request.getMaterialRequest().setFrontMaterial(MaterialCode.BOARD_CHIPBOARD);

            catchThrowableOfType(
                    () -> validator.validate(request, errors),
                    KitchenServiceValidationException.class
            );

            assertError("ex.front.material.mdf.required", "frontMaterial=CHIPBOARD");
        }
    }

    @Nested
    @DisplayName("Multiple segments validation")
    class MultipleSegmentsValidationTests {

        @Test
        @DisplayName("Should pass validation for cabinet with three segments")
        void shouldPassValidationForThreeSegments() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setHeight(2000); // corpus height
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(FrontTypeEnum.DRAWER)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1100)
                            .frontType(FrontTypeEnum.TWO_DOORS)
                            .shelfQuantity(2)
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.OPEN_SHELF)
                            .height(400)
                            .frontType(FrontTypeEnum.OPEN)
                            .shelfQuantity(1)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("Should pass validation for cabinet with single door segment")
        void shouldPassValidationForSingleSegment() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560
            request.setHeight(2000); // corpus height
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(2000)
                            .frontType(FrontTypeEnum.TWO_DOORS)
                            .shelfQuantity(4)
                            .build()
            ));

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }
    }

    @Nested
    @DisplayName("Complete valid request")
    class CompleteValidRequestTests {

        @Test
        @DisplayName("Should pass validation for complete valid request")
        void shouldPassValidationForCompleteValidRequest() {
            CabinetRequest request = createValidRequest();
            request.setWidth(600); // wnęka AGD 60 cm: szerokość w świetle 564 ≥ 560

            validator.validate(request, errors);

            assertThat(errors).isEmpty();
        }
    }

    @Nested
    @DisplayName("OVEN segment — światło wnęki (SegmentLayout), nie wysokość segmentu")
    class OvenSegmentOpeningTests {

        /** Piekarnik w pierwszym segmencie: światło = wysokość − wieniec górny − przegroda (2 × 18 mm). */
        private CabinetRequest createRequestWithOvenSegment(int ovenSegmentHeight, OvenHeightTypeEnum ovenType) {
            int doorHeight = 2000 - ovenSegmentHeight;
            return CabinetRequest.builder()
                    .width(600)
                    .height(2000)
                    .depth(560)
                    .materialRequest(MaterialRequest.builder().build())
                    .segments(List.of(
                            SegmentRequest.builder()
                                    .segmentType(SegmentTypeEnum.OVEN)
                                    .height(ovenSegmentHeight)
                                    .frontType(FrontTypeEnum.OPEN)
                                    .ovenHeightType(ovenType)
                                    .build(),
                            SegmentRequest.builder()
                                    .segmentType(SegmentTypeEnum.DOOR)
                                    .height(doorHeight)
                                    .orderIndex(1)
                                    .frontType(FrontTypeEnum.ONE_DOOR)
                                    .build()
                    ))
                    .build();
        }

        @ParameterizedTest(name = "STANDARD: segment {0} mm (światło ≥ 600) przechodzi")
        @ValueSource(ints = {636, 700})
        void standardOvenOpeningPasses(int segmentHeight) {
            validator.validate(createRequestWithOvenSegment(segmentHeight, OvenHeightTypeEnum.STANDARD), errors);

            assertThat(errors).isEmpty();
        }

        @Test
        @DisplayName("STANDARD: segment 600 mm ma światło 564 — za nisko")
        void standardOvenSegment600Fails() {
            assertValidationFailure(createRequestWithOvenSegment(600, OvenHeightTypeEnum.STANDARD));

            assertError("ex.segment.appliance.niche.too.low",
                    "segmentNumber=1", "segmentType=OVEN", "applianceType=STANDARD", "openingHeight=564",
                    "minHeight=600");
        }

        @Test
        @DisplayName("COMPACT: światło 455 przechodzi, segment 455 (światło 419) — za nisko")
        void compactOven() {
            validator.validate(createRequestWithOvenSegment(491, OvenHeightTypeEnum.COMPACT), errors);
            assertThat(errors).isEmpty();

            assertValidationFailure(createRequestWithOvenSegment(455, OvenHeightTypeEnum.COMPACT));
            assertError("ex.segment.appliance.niche.too.low",
                    "segmentNumber=1", "applianceType=COMPACT", "openingHeight=419", "minHeight=455");
        }

        @Test
        @DisplayName("OVEN bez typu wnęki sprawdzany jak standard (projekty sprzed pola)")
        void ovenWithoutTypeIsStandard() {
            assertValidationFailure(createRequestWithOvenSegment(300, null));

            assertError("ex.segment.appliance.niche.too.low",
                    "segmentNumber=1", "applianceType=STANDARD", "openingHeight=264", "minHeight=600");
        }
    }
}
