package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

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
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

@DisplayName("TallCabinetKitchenCabinetPreparer Tests")
class TallCabinetKitchenCabinetPreparerTest {

    private TallCabinetKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new TallCabinetKitchenCabinetPreparer();
    }

    private CabinetRequest createInputRequest(int height) {
        return CabinetRequest.builder()
                .width(450)
                .height(height)
                .depth(560)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest createInputRequestWithSegments(List<SegmentRequest> segments) {
        return CabinetRequest.builder()
                .width(450)
                .height(2000)
                .depth(560)
                .materialRequest(MaterialRequest.builder().build())
                .segments(segments)
                .build();
    }

    @Nested
    @DisplayName("Cabinet type configuration")
    class CabinetTypeConfigTests {

        @Test
        @DisplayName("Should set cabinet type to STANDARD")
        void shouldSetCabinetTypeToStandard() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.STANDARD);
        }

        @Test
        @DisplayName("Should set front type to null (segments have own front types)")
        void shouldSetFrontTypeToNull() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isNull();
        }
    }

    @Nested
    @DisplayName("Tall cabinet settings")
    class TallCabinetSettingsTests {

        @Test
        @DisplayName("Should set covered with counter top to false (tall cabinet)")
        void shouldSetCoveredWithCounterTopFalse() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isCoveredWithCounterTop()).isFalse();
        }

        @Test
        @DisplayName("Should set hanging to false")
        void shouldSetHangingFalse() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHanging()).isFalse();
        }

        @Test
        @DisplayName("Should set hanging on rail to false")
        void shouldSetHangingOnRailFalse() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHangingOnRail()).isFalse();
        }

        @Test
        @DisplayName("Should set standingOnFeet to false — feet calculated by PlinthCalculationService (FEET_100), not ComponentService (KITCHEN_STANDARD)")
        void shouldSetStandingOnFeetFalse() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            // false żeby uniknąć duplikatu nóżek: PlinthCalculationService dodaje FEET_100,
            // a ComponentService.calculateFeet() dodałby KITCHEN_STANDARD gdy standingOnFeet=true.
            assertThat(result.isStandingOnFeet()).isFalse();
        }

        @Test
        @DisplayName("Should set need backs to true")
        void shouldSetNeedBacksTrue() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isNeedBacks()).isTrue();
        }

        @Test
        @DisplayName("Should set back in groove to false")
        void shouldSetBackInGrooveFalse() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isBackInGroove()).isFalse();
        }

        @Test
        @DisplayName("Should set front extended to false")
        void shouldSetFrontExtendedFalse() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isFrontExtended()).isFalse();
        }

        @Test
        @DisplayName("Should set shelf quantity to 0 (shelves are per segment)")
        void shouldSetShelfQuantityToZero() {
            CabinetRequest request = createInputRequest(2000);
            request.setShelfQuantity(5); // should be overwritten

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set drawer request to null (drawers are per segment)")
        void shouldSetDrawerRequestToNull() {
            CabinetRequest request = createInputRequest(2000);
            request.setDrawerRequest(DrawerRequest.builder()
                    .drawerQuantity(3)
                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                    .build());

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest()).isNull();
        }
    }

    @Nested
    @DisplayName("Segment preparation")
    class SegmentPreparationTests {

        @Test
        @DisplayName("Should set order index for each segment")
        void shouldSetOrderIndexForEachSegment() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1000)
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.OPEN_SHELF)
                            .height(500)
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments()).hasSize(3);
            assertThat(result.getSegments().get(0).getOrderIndex()).isZero();
            assertThat(result.getSegments().get(1).getOrderIndex()).isEqualTo(1);
            assertThat(result.getSegments().get(2).getOrderIndex()).isEqualTo(2);
        }

        @Test
        @DisplayName("Should handle null segments list")
        void shouldHandleNullSegmentsList() {
            CabinetRequest request = createInputRequest(2000);
            request.setSegments(null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments()).isNull();
        }

        @Test
        @DisplayName("Should handle empty segments list")
        void shouldHandleEmptySegmentsList() {
            CabinetRequest request = createInputRequest(2000);
            request.setSegments(List.of());

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Drawer segment preparation")
    class DrawerSegmentPreparationTests {

        @Test
        @DisplayName("Should set default front type to DRAWER for drawer segment")
        void shouldSetDefaultFrontTypeForDrawerSegment() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .frontType(null) // No front type specified
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getFrontType()).isEqualTo(FrontTypeEnum.DRAWER);
        }

        @Test
        @DisplayName("Should create drawer request with defaults when not specified")
        void shouldCreateDrawerRequestWithDefaults() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .drawerRequest(null) // No drawer request
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            DrawerRequest drawerRequest = result.getSegments().get(0).getDrawerRequest();
            assertThat(drawerRequest).isNotNull();
            assertThat(drawerRequest.getDrawerQuantity()).isEqualTo(3); // Default
            assertThat(drawerRequest.getDrawerModel()).isEqualTo(DrawerModelEnum.ANTARO_TANDEMBOX); // Default
        }

        @Test
        @DisplayName("Should preserve existing drawer quantity")
        void shouldPreserveExistingDrawerQuantity() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(5)
                                    .drawerModel(DrawerModelEnum.SEVROLL_BALL)
                                    .build())
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getDrawerRequest().getDrawerQuantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("Should preserve existing drawer model")
        void shouldPreserveExistingDrawerModel() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.SEVROLL_BALL)
                                    .build())
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getDrawerRequest().getDrawerModel())
                    .isEqualTo(DrawerModelEnum.SEVROLL_BALL);
        }

        @Test
        @DisplayName("Should preserve drawer base HDF setting")
        void shouldPreserveDrawerBaseHdf() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .drawerBaseHdf(true)
                                    .build())
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getDrawerRequest().isDrawerBaseHdf()).isTrue();
        }

        @Test
        @DisplayName("Should set drawer front details to null (equal height drawers)")
        void shouldSetDrawerFrontDetailsToNull() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .drawerRequest(DrawerRequest.builder()
                                    .drawerQuantity(3)
                                    .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                                    .build())
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getDrawerRequest().getDrawerFrontDetails()).isNull();
        }
    }

    @Nested
    @DisplayName("Door segment preparation")
    class DoorSegmentPreparationTests {

        @Test
        @DisplayName("Should set default front type to ONE_DOOR for door segment")
        void shouldSetDefaultFrontTypeForDoorSegment() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(2000)
                            .frontType(null) // No front type specified
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Should preserve existing front type for door segment")
        void shouldPreserveExistingFrontTypeForDoorSegment() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(2000)
                            .frontType(FrontTypeEnum.TWO_DOORS) // Existing
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getFrontType()).isEqualTo(FrontTypeEnum.TWO_DOORS);
        }

        @Test
        @DisplayName("Should set default shelf quantity to 0 for door segment")
        void shouldSetDefaultShelfQuantityForDoorSegment() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(2000)
                            .shelfQuantity(null) // No shelf quantity specified
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should preserve existing shelf quantity for door segment")
        void shouldPreserveExistingShelfQuantityForDoorSegment() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(2000)
                            .shelfQuantity(3)
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getShelfQuantity()).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("Open shelf segment preparation")
    class OpenShelfSegmentPreparationTests {

        @Test
        @DisplayName("Should set default front type to OPEN for open shelf segment")
        void shouldSetDefaultFrontTypeForOpenShelfSegment() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.OPEN_SHELF)
                            .height(2000)
                            .frontType(null) // No front type specified
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getFrontType()).isEqualTo(FrontTypeEnum.OPEN);
        }

        @Test
        @DisplayName("Should set default shelf quantity to 0 for open shelf segment")
        void shouldSetDefaultShelfQuantityForOpenShelfSegment() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.OPEN_SHELF)
                            .height(2000)
                            .shelfQuantity(null) // No shelf quantity specified
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0).getShelfQuantity()).isZero();
        }
    }

    @Nested
    @DisplayName("Appliance segment preparation")
    class ApplianceSegmentPreparationTests {

        @ParameterizedTest
        @ValueSource(strings = {"OVEN", "MICROWAVE"})
        @DisplayName("Should set OPEN front type and zero shelves for appliance segment")
        void shouldSetDefaultsForApplianceSegment(String segmentTypeName) {
            SegmentTypeEnum segmentType = SegmentTypeEnum.valueOf(segmentTypeName);
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(segmentType)
                            .height(700)
                            .frontType(null)
                            .shelfQuantity(3)
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0))
                    .extracting(SegmentRequest::getFrontType, SegmentRequest::getShelfQuantity)
                    .containsExactly(FrontTypeEnum.OPEN, 0);
        }

        @Test
        @DisplayName("Should not mutate shelves for fridge built in segment (rejected later by validator)")
        void shouldLeaveFridgeBuiltInSegmentForValidatorToReject() {
            // FRIDGE_BUILT_IN to wewnętrzny artefakt BASE_FRIDGE — preparer nie zeruje już defensywnie półek
            // (martwa gałąź usunięta); segment jest odrzucany w TallCabinetKitchenCabinetValidator. Preparer
            // ustawia tylko domyślny typ frontu z wyczerpującego switcha i zostawia półki bez zmian.
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.FRIDGE_BUILT_IN)
                            .height(2000)
                            .frontType(null)
                            .shelfQuantity(2)
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments().get(0))
                    .extracting(SegmentRequest::getFrontType, SegmentRequest::getShelfQuantity)
                    .containsExactly(FrontTypeEnum.FRIDGE_TWO_DOORS, 2);
        }
    }

    @Nested
    @DisplayName("Material configuration")
    class MaterialConfigTests {

        @Test
        @DisplayName("Should set box material to CHIPBOARD")
        void shouldSetBoxMaterialToChipboard() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getBoxMaterial())
                    .isEqualTo(MaterialCode.BOARD_CHIPBOARD);
        }

        @Test
        @DisplayName("Should set box board thickness to 18mm")
        void shouldSetBoxBoardThickness18() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getBoxBoardThickness()).isEqualTo(18);
        }

        @Test
        @DisplayName("Should set front board thickness to 18mm")
        void shouldSetFrontBoardThickness18() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getFrontBoardThickness()).isEqualTo(18);
        }
    }

    @Nested
    @DisplayName("Height adjustment")
    class HeightAdjustmentTests {

        @ParameterizedTest
        @ValueSource(ints = {1700, 2000, 2500})
        @DisplayName("Should not modify corpus height for valid range")
        void shouldNotModifyCorpusHeight(int height) {
            CabinetRequest request = createInputRequest(height);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getHeight()).isEqualTo(height);
        }
    }

    @Nested
    @DisplayName("Return value")
    class ReturnValueTests {

        @Test
        @DisplayName("Should return the same request object (mutated)")
        void shouldReturnSameRequestObject() {
            CabinetRequest request = createInputRequest(2000);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result).isSameAs(request);
        }

        @Test
        @DisplayName("Should preserve original width and depth")
        void shouldPreserveOriginalWidthAndDepth() {
            CabinetRequest request = createInputRequest(2000);
            request.setWidth(500);
            request.setDepth(580);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getWidth()).isEqualTo(500);
            assertThat(result.getDepth()).isEqualTo(580);
        }
    }

    @Nested
    @DisplayName("Complete segment configuration")
    class CompleteSegmentConfigurationTests {

        @Test
        @DisplayName("Should correctly prepare cabinet with multiple segment types")
        void shouldCorrectlyPrepareMultipleSegmentTypes() {
            CabinetRequest request = createInputRequestWithSegments(List.of(
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DRAWER)
                            .height(500)
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.DOOR)
                            .height(1000)
                            .shelfQuantity(2)
                            .build(),
                    SegmentRequest.builder()
                            .segmentType(SegmentTypeEnum.OPEN_SHELF)
                            .height(500)
                            .build()
            ));

            CabinetRequest result = preparer.prepare(request);

            // Verify drawer segment
            SegmentRequest drawerSegment = result.getSegments().get(0);
            assertThat(drawerSegment.getFrontType()).isEqualTo(FrontTypeEnum.DRAWER);
            assertThat(drawerSegment.getDrawerRequest()).isNotNull();
            assertThat(drawerSegment.getDrawerRequest().getDrawerQuantity()).isEqualTo(3);
            assertThat(drawerSegment.getDrawerRequest().getDrawerModel()).isEqualTo(DrawerModelEnum.ANTARO_TANDEMBOX);

            // Verify door segment
            SegmentRequest doorSegment = result.getSegments().get(1);
            assertThat(doorSegment.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
            assertThat(doorSegment.getShelfQuantity()).isEqualTo(2);

            // Verify open shelf segment
            SegmentRequest openShelfSegment = result.getSegments().get(2);
            assertThat(openShelfSegment.getFrontType()).isEqualTo(FrontTypeEnum.OPEN);
            assertThat(openShelfSegment.getShelfQuantity()).isZero();
        }
    }
}
