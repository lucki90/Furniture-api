package pl.lucki.furniture_api.domain.board.validation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

@DisplayName("CabinetRequestValidator Tests")
class CabinetRequestValidatorTest {

    private CabinetRequestValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CabinetRequestValidator();
    }

    private CabinetRequest validRequest() {
        return CabinetRequest.builder()
                .cabinetType(CabinetTypeEnum.STANDARD)
                .frontType(FrontTypeEnum.ONE_DOOR)
                .height(720)
                .width(400)
                .depth(530)
                .shelfQuantity(2)
                .materialRequest(MaterialRequest.builder()
                        .boxMaterial("CHIPBOARD")
                        .frontMaterial("MDF")
                        .boxBoardThickness(18)
                        .frontBoardThickness(18)
                        .build())
                .build();
    }

    @Nested
    @DisplayName("Null request")
    class NullRequestTests {

        @Test
        @DisplayName("Should throw NullPointerException when request is null")
        void shouldThrowWhenRequestIsNull() {
            assertThrows(NullPointerException.class, () -> validator.validate(null));
        }
    }

    @Nested
    @DisplayName("Valid request passes")
    class ValidRequestTests {

        @Test
        @DisplayName("Should pass for a fully valid request")
        void shouldPassForValidRequest() {
            assertThatCode(() -> validator.validate(validRequest()))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("CabinetType validation")
    class CabinetTypeTests {

        @Test
        @DisplayName("Should fail when cabinetType is null")
        void shouldFailWhenCabinetTypeIsNull() {
            CabinetRequest req = validRequest();
            req.setCabinetType(null);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: CabinetType is required", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("FrontType validation")
    class FrontTypeTests {

        @Test
        @DisplayName("Should fail when frontType is null and no segments")
        void shouldFailWhenFrontTypeIsNullAndNoSegments() {
            CabinetRequest req = validRequest();
            req.setFrontType(null);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: FrontType is required", exception.getLogMessage());
        }

        @Test
        @DisplayName("Front DOWNWARDS całej szafki jest odrzucany — klapa w dół tylko w segmencie słupka")
        void shouldRejectWholeCabinetDownwardsFront() {
            CabinetRequest req = validRequest();
            req.setFrontType(FrontTypeEnum.DOWNWARDS);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.front.type.downwards.segment.only", exception.getCode());
        }

        @Test
        @DisplayName("Segment drzwi z klapą w dół przechodzi")
        void shouldPassForDownwardsSegment() {
            CabinetRequest req = validRequest();
            req.setFrontType(null);
            req.setSegments(List.of(SegmentRequest.builder()
                    .segmentType(SegmentTypeEnum.DOOR)
                    .frontType(FrontTypeEnum.DOWNWARDS)
                    .height(600)
                    .build()));

            assertThatCode(() -> validator.validate(req)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass when frontType is null but segments are present")
        void shouldPassWhenFrontTypeIsNullButSegmentsPresent() {
            CabinetRequest req = validRequest();
            req.setFrontType(null);
            SegmentRequest segment = SegmentRequest.builder()
                    .segmentType(SegmentTypeEnum.DOOR)
                    .height(300)
                    .build();
            req.setSegments(List.of(segment));

            assertThatCode(() -> validator.validate(req))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Dimension validation")
    class DimensionTests {

        @ParameterizedTest
        @ValueSource(ints = {100, 500, 1000, 2000, 2600})
        @DisplayName("Should pass for valid heights")
        void shouldPassForValidHeights(int height) {
            CabinetRequest req = validRequest();
            req.setHeight(height);

            assertThatCode(() -> validator.validate(req)).doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 50, 99})
        @DisplayName("Should fail when height is below minimum")
        void shouldFailForHeightBelowMin(int height) {
            CabinetRequest req = validRequest();
            req.setHeight(height);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Height must be at least 100 mm (was " + height + ")",
                    exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when height exceeds maximum")
        void shouldFailWhenHeightExceedsMax() {
            CabinetRequest req = validRequest();
            req.setHeight(2601);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Height must be at most 2600 mm (was 2601)", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when width is too small")
        void shouldFailWhenWidthTooSmall() {
            CabinetRequest req = validRequest();
            req.setWidth(99);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Width must be at least 100 mm (was 99)", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when depth is too large")
        void shouldFailWhenDepthTooLarge() {
            CabinetRequest req = validRequest();
            req.setDepth(801);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Depth must be at most 800 mm (was 801)", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("MaterialRequest validation")
    class MaterialRequestTests {

        @Test
        @DisplayName("Should fail when materialRequest is null")
        void shouldFailWhenMaterialRequestIsNull() {
            CabinetRequest req = validRequest();
            req.setMaterialRequest(null);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: MaterialRequest is required", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when boxMaterial is null")
        void shouldFailWhenBoxMaterialIsNull() {
            CabinetRequest req = validRequest();
            req.getMaterialRequest().setBoxMaterial(null);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Box material is required", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when frontMaterial is null")
        void shouldFailWhenFrontMaterialIsNull() {
            CabinetRequest req = validRequest();
            req.getMaterialRequest().setFrontMaterial(null);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Front material is required", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when boxBoardThickness is zero")
        void shouldFailWhenBoxBoardThicknessIsZero() {
            CabinetRequest req = validRequest();
            req.getMaterialRequest().setBoxBoardThickness(0);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Box board thickness must be positive", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when frontBoardThickness is zero")
        void shouldFailWhenFrontBoardThicknessIsZero() {
            CabinetRequest req = validRequest();
            req.getMaterialRequest().setFrontBoardThickness(0);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Front board thickness must be positive", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("Shelf quantity validation")
    class ShelfQuantityTests {

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 10, 20})
        @DisplayName("Should pass for valid shelf quantities")
        void shouldPassForValidShelfQuantity(int qty) {
            CabinetRequest req = validRequest();
            req.setShelfQuantity(qty);

            assertThatCode(() -> validator.validate(req)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when shelfQuantity is negative")
        void shouldFailWhenShelfQuantityNegative() {
            CabinetRequest req = validRequest();
            req.setShelfQuantity(-1);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Shelf quantity cannot be negative", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when shelfQuantity exceeds maximum")
        void shouldFailWhenShelfQuantityExceedsMax() {
            CabinetRequest req = validRequest();
            req.setShelfQuantity(21);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Shelf quantity cannot exceed 20 (was 21)", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("Drawer request validation")
    class DrawerRequestTests {

        @Test
        @DisplayName("Should pass when drawerRequest is null")
        void shouldPassWhenDrawerRequestIsNull() {
            CabinetRequest req = validRequest();
            req.setDrawerRequest(null);

            assertThatCode(() -> validator.validate(req)).doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when DRAWER front type has zero drawer quantity")
        void shouldFailWhenDrawerFrontTypeHasZeroQuantity() {
            CabinetRequest req = validRequest();
            req.setFrontType(FrontTypeEnum.DRAWER);
            req.setDrawerRequest(DrawerRequest.builder().drawerQuantity(0).build());

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Drawer quantity has to be at least 1 when front type is DRAWER",
                    exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when drawerQuantity exceeds maximum")
        void shouldFailWhenDrawerQuantityExceedsMax() {
            CabinetRequest req = validRequest();
            req.setDrawerRequest(DrawerRequest.builder().drawerQuantity(11).build());

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Drawer quantity cannot exceed 10 (was 11)", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when drawerFrontDetails count does not match drawerQuantity")
        void shouldFailWhenDrawerFrontDetailsCountDoesNotMatchQuantity() {
            CabinetRequest req = validRequest();
            req.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(3)
                    .drawerFrontDetails(List.of(
                            DrawerFrontDetail.builder().height(120).build(),
                            DrawerFrontDetail.builder().height(140).build()))
                    .build());

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals(
                    "Validation failed: Drawer front details count must match drawer quantity (quantity=3, details=2)",
                    exception.getLogMessage());
        }

        @ParameterizedTest
        @CsvSource({
                "50,  Drawer front height at index 0 must be at least 100 mm (was 50)",
                "2601, Drawer front height at index 0 must be at most 2600 mm (was 2601)"
        })
        @DisplayName("Should fail when drawerFrontDetail height is invalid")
        void shouldFailWhenDrawerFrontDetailHeightInvalid(int height, String expectedSuffix) {
            CabinetRequest req = validRequest();
            DrawerFrontDetail detail = new DrawerFrontDetail();
            detail.setHeight(height);
            req.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(1)
                    .drawerFrontDetails(List.of(detail))
                    .build());

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: " + expectedSuffix, exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("Segment validation")
    class SegmentTests {

        @Test
        @DisplayName("Should fail when segment has null type")
        void shouldFailWhenSegmentTypeIsNull() {
            CabinetRequest req = validRequest();
            req.setFrontType(null);
            SegmentRequest segment = SegmentRequest.builder()
                    .segmentType(null)
                    .height(400)
                    .build();
            req.setSegments(List.of(segment));

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Segment 0: segmentType is required", exception.getLogMessage());
        }

        @Test
        @DisplayName("Should fail when segment height is below minimum")
        void shouldFailWhenSegmentHeightBelowMin() {
            CabinetRequest req = validRequest();
            req.setFrontType(null);
            SegmentRequest segment = SegmentRequest.builder()
                    .segmentType(SegmentTypeEnum.DOOR)
                    .height(50)
                    .build();
            req.setSegments(List.of(segment));

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Validation failed: Segment 0: height must be at least 100 mm", exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("Multiple errors collected")
    class MultipleErrorsTests {

        @Test
        @DisplayName("Should collect multiple errors in one exception")
        void shouldCollectMultipleErrors() {
            CabinetRequest req = validRequest();
            req.setCabinetType(null);
            req.setFrontType(null);
            req.setHeight(50);  // too small

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(req));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals(
                    "Validation failed: CabinetType is required; FrontType is required; Height must be at least 100 mm (was 50)",
                    exception.getLogMessage());
        }
    }

    @Nested
    @DisplayName("Inset front mounting validation")
    class InsetFrontMountingTests {

        @Test
        void shouldAcceptStandardInsetDoor() {
            CabinetRequest request = validRequest();
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        }

        @Test
        void shouldAcceptBottomWreathOnFloorInsetDoor() {
            CabinetRequest request = validRequest();
            request.setCabinetType(CabinetTypeEnum.BOTTOM_ON_FLOOR);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        }

        @Test
        void shouldRejectInsetForUnsupportedCarcassProfile() {
            CabinetRequest request = validRequest();
            request.setCabinetType(CabinetTypeEnum.DISHWASHER);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(request));

            assertEquals("ex.cabinet.front.mounting.carcass.unsupported", exception.getCode());
        }

        @Test
        void shouldAcceptInsetSinkFront() {
            CabinetRequest request = validRequest();
            request.setCabinetType(CabinetTypeEnum.SINK);
            request.setFrontType(FrontTypeEnum.SINK_ONE_DOOR);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        }

        @Test
        void shouldRejectInsetSinkDrawerWithoutCompleteDrawerHardwarePipeline() {
            CabinetRequest request = validRequest();
            request.setCabinetType(CabinetTypeEnum.SINK);
            request.setFrontType(FrontTypeEnum.SINK_DRAWER);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(request));

            assertEquals("ex.cabinet.front.mounting.front.type.unsupported", exception.getCode());
        }

        @Test
        void shouldAcceptInsetCargoFront() {
            CabinetRequest request = validRequest();
            request.setCabinetType(CabinetTypeEnum.CARGO);
            request.setFrontType(FrontTypeEnum.CARGO_DRAWERS);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        }

        @Test
        void shouldAcceptInsetOvenLowDrawer() {
            CabinetRequest request = validRequest();
            request.setCabinetType(CabinetTypeEnum.BASE_OVEN);
            request.setFrontType(FrontTypeEnum.OPEN);
            request.setOvenLowerSectionType(OvenLowerSectionTypeEnum.LOW_DRAWER);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);

            assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        }

        @Test
        void shouldAcceptInsetSegments() {
            CabinetRequest request = validRequest();
            request.setFrontType(null);
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);
            request.setSegments(List.of(
                    SegmentRequest.builder()
                            .orderIndex(0)
                            .segmentType(SegmentTypeEnum.DOOR)
                            .frontType(FrontTypeEnum.ONE_DOOR)
                            .height(360)
                            .build(),
                    SegmentRequest.builder()
                            .orderIndex(1)
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .frontType(FrontTypeEnum.DRAWER)
                            .height(360)
                            .drawerRequest(DrawerRequest.builder().drawerQuantity(2).build())
                            .build()));

            assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        }

        @Test
        void shouldAcceptInsetGasLiftFront() {
            CabinetRequest request = validRequest();
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);
            request.setFrontType(FrontTypeEnum.UPWARDS);
            request.setLiftMechanismType(LiftMechanismTypeEnum.GAS_GTV);

            assertThatCode(() -> validator.validate(request)).doesNotThrowAnyException();
        }

        @Test
        void shouldRejectInsetAventosFrontWithoutDedicatedMountingBlocks() {
            CabinetRequest request = validRequest();
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);
            request.setFrontType(FrontTypeEnum.UPWARDS);
            request.setLiftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_TOP);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(request));

            assertEquals("ex.cabinet.front.mounting.lift.unsupported", exception.getCode());
        }

        @Test
        void shouldRejectExtendedInsetFront() {
            CabinetRequest request = validRequest();
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);
            request.setFrontExtended(true);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(request));

            assertEquals("ex.cabinet.front.mounting.extended.unsupported", exception.getCode());
        }

        @Test
        void shouldRejectInsetSideGapBelowTwoMillimeters() {
            CabinetRequest request = validRequest();
            request.setFrontMountingType(FrontMountingTypeEnum.INSET);
            request.setDimensionSettings(UserDimensionSettings.builder()
                    .spaceBetweenSideAndFrontMm(1)
                    .build());

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(request));

            assertEquals("ex.cabinet.front.mounting.gap.too.small", exception.getCode());
        }

        @Test
        void shouldRejectLegacyInternalWithOverlay() {
            CabinetRequest request = validRequest();
            request.setCabinetType(CabinetTypeEnum.INTERNAL);
            request.setFrontMountingType(FrontMountingTypeEnum.OVERLAY);

            BoardServiceException exception = assertThrows(BoardServiceException.class,
                    () -> validator.validate(request));

            assertEquals("ex.cabinet.front.mounting.legacy.conflict", exception.getCode());
        }
    }
}
