package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.FridgeSectionTypeEnum;

@DisplayName("BaseFridgeKitchenCabinetPreparer Tests")
class BaseFridgeKitchenCabinetPreparerTest {

    private BaseFridgeKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseFridgeKitchenCabinetPreparer();
    }

    private CabinetRequest createRequest(FridgeSectionTypeEnum sectionType, int shelfQty) {
        return CabinetRequest.builder()
                .width(600)
                .height(2000)
                .depth(560)
                .shelfQuantity(shelfQty)
                .fridgeSectionType(sectionType)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Nested
    @DisplayName("Cabinet type configuration")
    class CabinetTypeTests {

        @Test
        @DisplayName("Should set cabinet type to FRIDGE")
        void shouldSetCabinetTypeToFridge() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.FRIDGE);
        }

        @Test
        @DisplayName("Should not set covered with counter top (full-height cabinet)")
        void shouldNotSetCoveredWithCounterTop() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.isCoveredWithCounterTop()).isFalse();
        }

        @Test
        @DisplayName("Should set standing on feet to false (like TALL_CABINET)")
        void shouldSetStandingOnFeetFalse() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.isStandingOnFeet()).isFalse();
        }

        @Test
        @DisplayName("Should set hanging to false")
        void shouldSetHangingFalse() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.isHanging()).isFalse();
        }

        @Test
        @DisplayName("Should set hanging on rail to false")
        void shouldSetHangingOnRailFalse() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.isHangingOnRail()).isFalse();
        }

        @Test
        @DisplayName("Should set front extended to false")
        void shouldSetFrontExtendedFalse() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.isFrontExtended()).isFalse();
        }
    }

    @Nested
    @DisplayName("Front type resolution")
    class FrontTypeTests {

        @Test
        @DisplayName("Should set front type to ONE_DOOR for ONE_DOOR section type")
        void shouldSetOneDoorForOneDoorSectionType() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("Should set front type to FRIDGE_TWO_DOORS for TWO_DOORS section type")
        void shouldSetFridgeTwoDoorsForTwoDoorsSectionType() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.TWO_DOORS, 0));
            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.FRIDGE_TWO_DOORS);
        }

        @Test
        @DisplayName("Should default to FRIDGE_TWO_DOORS when section type is null")
        void shouldDefaultToFridgeTwoDoorsWhenNull() {
            CabinetRequest result = preparer.prepare(createRequest(null, 0));
            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.FRIDGE_TWO_DOORS);
        }
    }

    @Nested
    @DisplayName("HDF back panel logic (shelf-based)")
    class HdfBackLogicTests {

        @Test
        @DisplayName("Should set needBacks=false when shelfQuantity=0 (no shelf, no HDF)")
        void shouldSetNeedBacksFalseWhenNoShelf() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.TWO_DOORS, 0));
            assertThat(result.isNeedBacks()).isFalse();
            assertThat(result.isBackInGroove()).isFalse();
        }

        @Test
        @DisplayName("Should set needBacks=true when shelfQuantity>0 (variant with shelf)")
        void shouldSetNeedBacksTrueWhenShelfPresent() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.TWO_DOORS, 1));
            assertThat(result.isNeedBacks()).isTrue();
            assertThat(result.isBackInGroove()).isTrue();
        }

        @Test
        @DisplayName("Should set needBacks=true for any shelf quantity > 0")
        void shouldSetNeedBacksTrueForAnyShelfQty() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 2));
            assertThat(result.isNeedBacks()).isTrue();
        }
    }

    @Nested
    @DisplayName("Material configuration")
    class MaterialTests {

        @Test
        @DisplayName("Should set box material to CHIPBOARD")
        void shouldSetBoxMaterialToChipboard() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.getMaterialRequest().getBoxMaterial())
                    .isEqualTo(MaterialCode.BOARD_CHIPBOARD);
        }

        @Test
        @DisplayName("Should set box board thickness to 18mm")
        void shouldSetBoxBoardThickness18() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.getMaterialRequest().getBoxBoardThickness()).isEqualTo(18);
        }

        @Test
        @DisplayName("Should set front board thickness to 18mm")
        void shouldSetFrontBoardThickness18() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.getMaterialRequest().getFrontBoardThickness()).isEqualTo(18);
        }
    }

    @Nested
    @DisplayName("Drawer configuration")
    class DrawerTests {

        @Test
        @DisplayName("Should set drawer quantity to 0 (no drawers in fridge cabinet)")
        void shouldSetDrawerQuantityZero() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.getDrawerRequest()).isNotNull();
            assertThat(result.getDrawerRequest().getDrawerQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set drawer model to null")
        void shouldSetDrawerModelNull() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0));
            assertThat(result.getDrawerRequest().getDrawerModel()).isNull();
        }
    }

    @Nested
    @DisplayName("Return value")
    class ReturnValueTests {

        @Test
        @DisplayName("Should return same request object (mutated)")
        void shouldReturnSameRequestObject() {
            CabinetRequest request = createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0);
            CabinetRequest result = preparer.prepare(request);
            assertThat(result).isSameAs(request);
        }

        @Test
        @DisplayName("Should preserve original dimensions")
        void shouldPreserveOriginalDimensions() {
            CabinetRequest request = createRequest(FridgeSectionTypeEnum.ONE_DOOR, 0);
            CabinetRequest result = preparer.prepare(request);
            assertThat(result.getWidth()).isEqualTo(600);
            assertThat(result.getHeight()).isEqualTo(2000);
            assertThat(result.getDepth()).isEqualTo(560);
        }
    }

    @Nested
    @DisplayName("Upper sections (szafka nad lodówką)")
    class UpperSectionsTests {

        private CabinetRequest createRequestWithUpperSections(FridgeSectionTypeEnum sectionType,
                List<SegmentRequest> upperSections) {
            CabinetRequest request = createRequest(sectionType, 0);
            request.setSegments(upperSections);
            return request;
        }

        @Test
        @DisplayName("When upper sections present, frontType should be null (segments handle fronts)")
        void shouldSetFrontTypeNullWhenUpperSectionsPresent() {
            List<SegmentRequest> upper = List.of(
                    SegmentRequest.builder().height(400).orderIndex(0).build()
            );
            CabinetRequest result = preparer.prepare(
                    createRequestWithUpperSections(FridgeSectionTypeEnum.TWO_DOORS, upper));
            assertThat(result.getFrontType()).isNull();
        }

        @Test
        @DisplayName("When upper sections present, FRIDGE_BUILT_IN segment appended at end")
        void shouldAppendFridgeBuiltInSegmentAtEnd() {
            List<SegmentRequest> upper = List.of(
                    SegmentRequest.builder().height(400).orderIndex(0).build()
            );
            CabinetRequest result = preparer.prepare(
                    createRequestWithUpperSections(FridgeSectionTypeEnum.TWO_DOORS, upper));

            assertThat(result.getSegments()).isNotNull().hasSize(2);
            SegmentRequest last = result.getSegments().get(1);
            assertThat(last.getSegmentType()).isEqualTo(SegmentTypeEnum.FRIDGE_BUILT_IN);
        }

        @Test
        @DisplayName("FRIDGE_BUILT_IN segment height = total height minus upper sections")
        void fridgeSegmentHeightShouldBeRemainder() {
            List<SegmentRequest> upper = List.of(
                    SegmentRequest.builder().height(400).orderIndex(0).build()
            );
            // cabinet height = 2000, upper = 400 → fridge = 1600
            CabinetRequest result = preparer.prepare(
                    createRequestWithUpperSections(FridgeSectionTypeEnum.TWO_DOORS, upper));

            SegmentRequest fridgeSegment = result.getSegments().get(1);
            assertThat(fridgeSegment.getHeight()).isEqualTo(1600);
        }

        @Test
        @DisplayName("FRIDGE_BUILT_IN segment gets frontType FRIDGE_TWO_DOORS for TWO_DOORS section")
        void fridgeSegmentFrontTypeShouldMatchSectionType() {
            List<SegmentRequest> upper = List.of(
                    SegmentRequest.builder().height(400).orderIndex(0).build()
            );
            CabinetRequest result = preparer.prepare(
                    createRequestWithUpperSections(FridgeSectionTypeEnum.TWO_DOORS, upper));

            SegmentRequest fridgeSegment = result.getSegments().get(1);
            assertThat(fridgeSegment.getFrontType()).isEqualTo(FrontTypeEnum.FRIDGE_TWO_DOORS);
        }

        @Test
        @DisplayName("FRIDGE_BUILT_IN segment gets frontType ONE_DOOR for ONE_DOOR section")
        void fridgeSegmentFrontTypeShouldBeOneDoorForOneDoorSection() {
            List<SegmentRequest> upper = List.of(
                    SegmentRequest.builder().height(400).orderIndex(0).build()
            );
            CabinetRequest result = preparer.prepare(
                    createRequestWithUpperSections(FridgeSectionTypeEnum.ONE_DOOR, upper));

            SegmentRequest fridgeSegment = result.getSegments().get(1);
            assertThat(fridgeSegment.getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
        }

        @Test
        @DisplayName("FRIDGE_BUILT_IN segment orderIndex equals number of upper sections")
        void fridgeSegmentOrderIndexShouldFollowUpperSections() {
            List<SegmentRequest> upper = List.of(
                    SegmentRequest.builder().height(300).orderIndex(0).build(),
                    SegmentRequest.builder().height(200).orderIndex(1).build()
            );
            CabinetRequest result = preparer.prepare(
                    createRequestWithUpperSections(FridgeSectionTypeEnum.TWO_DOORS, upper));

            assertThat(result.getSegments()).hasSize(3);
            SegmentRequest fridgeSegment = result.getSegments().get(2);
            assertThat(fridgeSegment.getOrderIndex()).isEqualTo(2);
            assertThat(fridgeSegment.getHeight()).isEqualTo(2000 - 300 - 200); // 1500
        }

        @Test
        @DisplayName("Without upper sections, classic path sets frontType (not null)")
        void withoutUpperSectionsFrontTypeShouldBeSet() {
            CabinetRequest result = preparer.prepare(createRequest(FridgeSectionTypeEnum.TWO_DOORS, 0));
            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.FRIDGE_TWO_DOORS);
        }
    }
}
