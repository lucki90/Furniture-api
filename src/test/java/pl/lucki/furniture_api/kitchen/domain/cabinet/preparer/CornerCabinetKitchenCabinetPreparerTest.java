package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerOpeningTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerWreathConstructionTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;

@DisplayName("CornerCabinetKitchenCabinetPreparer Tests")
class CornerCabinetKitchenCabinetPreparerTest {

    private CornerCabinetKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new CornerCabinetKitchenCabinetPreparer();
    }

    private CabinetRequest createTypeABaseRequest(int widthA,
            CornerMechanismTypeEnum mechanism, Integer shelfQty, CornerOpeningTypeEnum openingType) {
        CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                .widthA(widthA)
                .widthB(900)
                .mechanism(mechanism)
                .shelfQuantity(shelfQty)
                .upperCabinet(false)
                .cornerOpeningType(openingType)
                .build();

        return CabinetRequest.builder()
                .height(720)
                .depth(510)
                .cornerRequest(cornerRequest)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest createTypeAUpperRequest(
            CornerMechanismTypeEnum mechanism, Integer shelfQty) {
        CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                .widthA(700)
                .widthB(700)
                .mechanism(mechanism)
                .shelfQuantity(shelfQty)
                .upperCabinet(true)
                .build();

        return CabinetRequest.builder()
                .height(720)
                .depth(330)
                .cornerRequest(cornerRequest)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest createTypeBRequest(CornerMechanismTypeEnum mechanism,
            Integer shelfQty, Integer frontUchylnyWidthMm) {
        CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                .widthA(1000)
                .mechanism(mechanism)
                .shelfQuantity(shelfQty)
                .frontUchylnyWidthMm(frontUchylnyWidthMm)
                .upperCabinet(false)
                .build();

        return CabinetRequest.builder()
                .height(720)
                .depth(510)
                .cornerRequest(cornerRequest)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    // ==================== DEFAULT REQUEST INITIALIZATION ====================

    @Nested
    @DisplayName("Default cornerRequest initialization")
    class DefaultInitializationTests {

        @Test
        @DisplayName("Should create default cornerRequest when null")
        void shouldCreateDefaultCornerRequestWhenNull() {
            CabinetRequest request = CabinetRequest.builder()
                    .height(720).depth(510)
                    .cornerRequest(null)
                    .materialRequest(MaterialRequest.builder().build())
                    .build();

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCornerRequest()).isNotNull();
        }

        @Test
        @DisplayName("Should use default widthA=900 when cornerRequest is null")
        void shouldDefaultWidthA900() {
            CabinetRequest request = CabinetRequest.builder()
                    .height(720).depth(510).cornerRequest(null)
                    .materialRequest(MaterialRequest.builder().build()).build();

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCornerRequest().getWidthA()).isEqualTo(900);
        }

        @Test
        @DisplayName("Should use default FIXED_SHELVES mechanism when cornerRequest is null")
        void shouldDefaultMechanismFixedShelves() {
            CabinetRequest request = CabinetRequest.builder()
                    .height(720).depth(510).cornerRequest(null)
                    .materialRequest(MaterialRequest.builder().build()).build();

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCornerRequest().getMechanism())
                    .isEqualTo(CornerMechanismTypeEnum.FIXED_SHELVES);
        }

        @Test
        @DisplayName("Should use default TWO_DOORS opening type when cornerRequest is null")
        void shouldDefaultOpeningTypeTwoDoors() {
            CabinetRequest request = CabinetRequest.builder()
                    .height(720).depth(510).cornerRequest(null)
                    .materialRequest(MaterialRequest.builder().build()).build();

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCornerRequest().getCornerOpeningType())
                    .isEqualTo(CornerOpeningTypeEnum.TWO_DOORS);
        }
    }

    // ==================== TYPE A BASE CABINET ====================

    @Nested
    @DisplayName("Type A base cabinet configuration")
    class TypeABaseConfigTests {

        @Test
        @DisplayName("Should set CabinetType to CORNER for Type A base")
        void shouldSetCabinetTypeToCorner() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CORNER);
        }

        @Test
        @DisplayName("Should set depth to 510mm for Type A base (spójne z resztą BASE_*; książka str. 47, 173)")
        void shouldSetDepthTo510ForTypeABase() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDepth()).isEqualTo(510);
        }

        @Test
        @DisplayName("Should set coveredWithCounterTop to true for base cabinet")
        void shouldSetCoveredWithCounterTopTrue() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isCoveredWithCounterTop()).isTrue();
        }

        @Test
        @DisplayName("Should set standingOnFeet to true for base cabinet")
        void shouldSetStandingOnFeetTrue() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isStandingOnFeet()).isTrue();
        }

        @Test
        @DisplayName("Should set hanging to false for base cabinet")
        void shouldSetHangingFalse() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHanging()).isFalse();
        }

        @Test
        @DisplayName("Should set width from widthA")
        void shouldSetWidthFromWidthA() {
            CabinetRequest request = createTypeABaseRequest(
                    950, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getWidth()).isEqualTo(950);
        }
    }

    @Nested
    @DisplayName("Type A base cabinet — Front type resolution")
    class TypeABaseFrontTypeTests {

        @Test
        @DisplayName("Iter.5a [A6]: Should set CORNER_TWO_DOORS front when openingType is TWO_DOORS (nowa formuła F1/F2 per ramię)")
        void shouldSetTwoDoorsForTwoDoorsOpening() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2,
                    CornerOpeningTypeEnum.TWO_DOORS);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CORNER_TWO_DOORS);
        }

        @Test
        @DisplayName("Iter.5a [A6]: Should set CORNER_TWO_DOORS front by default when openingType is null")
        void shouldSetTwoDoorsWhenOpeningTypeIsNull() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CORNER_TWO_DOORS);
        }

        @Test
        @DisplayName("Should set CORNER_BIFOLD front when openingType is BIFOLD")
        void shouldSetCornerBifoldForBifoldOpening() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2,
                    CornerOpeningTypeEnum.BIFOLD);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CORNER_BIFOLD);
        }
    }

    @Nested
    @DisplayName("Type A base cabinet — Shelf quantity")
    class TypeABaseShelfQuantityTests {

        @Test
        @DisplayName("Should use provided shelf quantity for FIXED_SHELVES")
        void shouldUseProvidedShelfQuantityForFixedShelves() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 3, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isEqualTo(3);
        }

        @Test
        @DisplayName("Should default to 2 shelves for FIXED_SHELVES when quantity is null")
        void shouldDefaultTo2ShelvesForFixedShelves() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, null, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isEqualTo(2);
        }

        @Test
        @DisplayName("Should set 0 shelves for CAROUSEL_270 (mechanism provides storage)")
        void shouldSetZeroShelvesForCarousel270() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.CAROUSEL_270, null, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set 0 shelves for CAROUSEL_360")
        void shouldSetZeroShelvesForCarousel360() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.CAROUSEL_360, null, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set 0 shelves for NONE mechanism")
        void shouldSetZeroShelvesForNone() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.NONE, null, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }
    }

    // ==================== TYPE A CAROUSEL MECHANISM (270/360) ====================

    @Nested
    @DisplayName("Type A base cabinet — Carousel mechanism (270/360) configuration")
    class CarouselMechanismConfigTests {

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should route carousel to CabinetType CORNER (Type A L-shaped)")
        void shouldSetCabinetTypeToCorner(String mechanismName) {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.valueOf(mechanismName), null, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CORNER);
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should set depth to 510mm for carousel base (Type A, spójne z BASE_*)")
        void shouldSetDepthTo510(String mechanismName) {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.valueOf(mechanismName), null, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDepth()).isEqualTo(510);
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should force 0 shelves for carousel (mechanism provides internal storage)")
        void shouldForceZeroShelvesEvenWhenRequested(String mechanismName) {
            // Nawet gdy użytkownik poda liczbę półek, karuzela ją ignoruje (kosz obrotowy zajmuje wnętrze).
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.valueOf(mechanismName), 3, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should be a base cabinet (standing on feet, covered with countertop, not hanging)")
        void shouldBeBaseCabinet(String mechanismName) {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.valueOf(mechanismName), null, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isStandingOnFeet()).isTrue();
            assertThat(result.isCoveredWithCounterTop()).isTrue();
            assertThat(result.isHanging()).isFalse();
            assertThat(result.isHangingOnRail()).isFalse();
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should set width from widthA for carousel")
        void shouldSetWidthFromWidthA(String mechanismName) {
            CabinetRequest request = createTypeABaseRequest(
                    1000, CornerMechanismTypeEnum.valueOf(mechanismName), null, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getWidth()).isEqualTo(1000);
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should resolve CORNER_TWO_DOORS front by default for carousel (L-shaped front)")
        void shouldSetTwoDoorsFrontByDefault(String mechanismName) {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.valueOf(mechanismName), null,
                    CornerOpeningTypeEnum.TWO_DOORS);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CORNER_TWO_DOORS);
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should resolve CORNER_BIFOLD front when openingType is BIFOLD for carousel")
        void shouldSetBifoldFrontForBifoldOpening(String mechanismName) {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.valueOf(mechanismName), null,
                    CornerOpeningTypeEnum.BIFOLD);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CORNER_BIFOLD);
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should coerce carousel to FIXED_SHELVES when forced to upper cabinet (base-only mechanism)")
        void shouldCoerceToFixedShelvesWhenUpper(String mechanismName) {
            CabinetRequest request = createTypeAUpperRequest(
                    CornerMechanismTypeEnum.valueOf(mechanismName), 0);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCornerRequest().getMechanism())
                    .isEqualTo(CornerMechanismTypeEnum.FIXED_SHELVES);
        }
    }

    // ==================== TYPE A UPPER CABINET ====================

    @Nested
    @DisplayName("Type A upper cabinet configuration")
    class TypeAUpperConfigTests {

        @Test
        @DisplayName("Should set CabinetType to CORNER for Type A upper")
        void shouldSetCabinetTypeToCornerForUpper() {
            CabinetRequest request = createTypeAUpperRequest(
                    CornerMechanismTypeEnum.FIXED_SHELVES, 2);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CORNER);
        }

        @Test
        @DisplayName("Should set hanging to true for upper cabinet")
        void shouldSetHangingTrueForUpper() {
            CabinetRequest request = createTypeAUpperRequest(
                    CornerMechanismTypeEnum.FIXED_SHELVES, 2);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHanging()).isTrue();
        }

        @Test
        @DisplayName("Should set hangingOnRail to true for upper cabinet")
        void shouldSetHangingOnRailTrueForUpper() {
            CabinetRequest request = createTypeAUpperRequest(
                    CornerMechanismTypeEnum.FIXED_SHELVES, 2);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isHangingOnRail()).isTrue();
        }

        @Test
        @DisplayName("Iter.5a [A6]: Should always set CORNER_TWO_DOORS front for upper cabinet (no bifold)")
        void shouldAlwaysSetTwoDoorsForUpper() {
            CabinetRequest request = createTypeAUpperRequest(
                    CornerMechanismTypeEnum.FIXED_SHELVES, 2);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CORNER_TWO_DOORS);
        }

        @Test
        @DisplayName("Should fallback to FIXED_SHELVES when mechanism not allowed for upper")
        void shouldFallbackToFixedShelvesForUpperWhenMechanismNotAllowed() {
            CabinetRequest request = createTypeAUpperRequest(
                    CornerMechanismTypeEnum.CAROUSEL_270, 0);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCornerRequest().getMechanism())
                    .isEqualTo(CornerMechanismTypeEnum.FIXED_SHELVES);
        }

        @Test
        @DisplayName("Should set coveredWithCounterTop to false for upper cabinet")
        void shouldSetCoveredWithCounterTopFalseForUpper() {
            CabinetRequest request = createTypeAUpperRequest(
                    CornerMechanismTypeEnum.FIXED_SHELVES, 2);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isCoveredWithCounterTop()).isFalse();
        }
    }

    // ==================== TYPE B BLIND CABINET ====================

    @Nested
    @DisplayName("Type B blind cabinet configuration")
    class TypeBConfigTests {

        @Test
        @DisplayName("Should set CabinetType to CORNER_BLIND for BLIND_CORNER")
        void shouldSetCabinetTypeToCornerBlindForBlindCorner() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 1, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CORNER_BLIND);
        }

        @Test
        @DisplayName("Should set CabinetType to CORNER_BLIND for MAGIC_CORNER_COMFORT")
        void shouldSetCabinetTypeToCornerBlindForMagicCorner() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT, null, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CORNER_BLIND);
        }

        @Test
        @DisplayName("Should set CabinetType to CORNER_BLIND for LE_MANS_I")
        void shouldSetCabinetTypeToCornerBlindForLeMans() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.LE_MANS_I, null, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CORNER_BLIND);
        }

        @Test
        @DisplayName("Should set FrontType to CORNER_BLIND for Type B")
        void shouldSetFrontTypeToCornerBlind() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 1, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CORNER_BLIND);
        }

        @Test
        @DisplayName("Should set depth to 510mm for Type B")
        void shouldSetDepthTo510ForTypeB() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 1, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDepth()).isEqualTo(510);
        }

        @Test
        @DisplayName("Should set coveredWithCounterTop to true for Type B base")
        void shouldSetCoveredWithCounterTopTrueForTypeB() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 1, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isCoveredWithCounterTop()).isTrue();
        }

        @Test
        @DisplayName("Should default frontUchylnyWidthMm to 500 when not set")
        void shouldDefaultFrontUchylnyWidthMmTo500() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 1, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCornerRequest().getFrontUchylnyWidthMm()).isEqualTo(500);
        }

        @Test
        @DisplayName("Should set 0 shelves for MAGIC_CORNER_STANDARD")
        void shouldSetZeroShelvesForMagicCorner() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.MAGIC_CORNER_STANDARD, null, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should set 0 shelves for LE_MANS_II")
        void shouldSetZeroShelvesForLeMans() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.LE_MANS_II, null, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("Should use provided shelf quantity for BLIND_CORNER")
        void shouldUseProvidedShelfQuantityForBlindCorner() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 2, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isEqualTo(2);
        }

        @Test
        @DisplayName("Should default to 0 shelves for BLIND_CORNER when quantity is null")
        void shouldDefaultToZeroShelvesForBlindCornerWhenNull() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, null, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getShelfQuantity()).isZero();
        }

        @Test
        @DisplayName("B4: Should clear wreathConstructionType for Type B (was set for Type A)")
        void shouldClearWreathConstructionTypeForTypeB() {
            // Simulate user switching from Type A (L_SHAPE_CNC selected) to Type B
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 1, 500);
            request.getCornerRequest().setWreathConstructionType(
                    CornerWreathConstructionTypeEnum.L_SHAPE_CNC);

            CabinetRequest result = preparer.prepare(request);

            // prepareTypeB() must clear wreathConstructionType — it is Type A only
            assertThat(result.getCornerRequest().getWreathConstructionType()).isNull();
        }
    }

    // ==================== TYPE B UPPER (HANGING BLIND CORNER) ====================

    @Nested
    @DisplayName("Type B upper (hanging blind corner) configuration")
    class TypeBUpperConfigTests {

        private CabinetRequest createUpperBlindRequest() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 1, 500);
            request.getCornerRequest().setUpperCabinet(true);
            return request;
        }

        @Test
        @DisplayName("Upper blind corner hangs on a rail without feet or countertop")
        void shouldConfigureUpperBlindAsHangingWithoutFeet() {
            CabinetRequest result = preparer.prepare(createUpperBlindRequest());

            assertThat(result.isHanging()).isTrue();
            assertThat(result.isHangingOnRail()).isTrue();
            assertThat(result.isStandingOnFeet()).isFalse();
            assertThat(result.isCoveredWithCounterTop()).isFalse();
        }

        @Test
        @DisplayName("Upper blind corner keeps blind construction but uses book depth 320mm")
        void shouldUseBookDepthForUpper() {
            CabinetRequest result = preparer.prepare(createUpperBlindRequest());

            assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.CORNER_BLIND);
            assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.CORNER_BLIND);
            assertThat(result.getDepth()).isEqualTo(320);
            assertThat(result.getCornerRequest().isUpperCabinet()).isTrue();
        }

        @Test
        @DisplayName("Bottom blind corner keeps depth 510mm (upper-only depth change)")
        void shouldKeepBottomDepthForNonUpper() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.BLIND_CORNER, 1, 500);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDepth()).isEqualTo(510);
            assertThat(result.getCornerRequest().isUpperCabinet()).isFalse();
        }

        @Test
        @DisplayName("Upper blind corner honors the extended-front flag")
        void shouldHonorExtendedFrontForUpperBlind() {
            CabinetRequest request = createUpperBlindRequest();
            request.setFrontExtended(true);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isFrontExtended()).isTrue();
        }

        @Test
        @DisplayName("Magic Corner with upper flag is forced back to a bottom cabinet (no hanging variant)")
        void shouldForceMagicCornerUpperBackToBottom() {
            CabinetRequest request = createTypeBRequest(
                    CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT, null, 500);
            request.getCornerRequest().setUpperCabinet(true);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getCornerRequest().isUpperCabinet()).isFalse();
            assertThat(result.isHanging()).isFalse();
            assertThat(result.isStandingOnFeet()).isTrue();
            assertThat(result.isCoveredWithCounterTop()).isTrue();
        }
    }

    // ==================== MATERIAL SETTINGS ====================

    @Nested
    @DisplayName("Material settings")
    class MaterialSettingsTests {

        @Test
        @DisplayName("Should set box material to CHIPBOARD")
        void shouldSetBoxMaterialToChipboard() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getBoxMaterial())
                    .isEqualTo(MaterialCode.BOARD_CHIPBOARD);
        }

        @Test
        @DisplayName("Should set box board thickness to 18mm")
        void shouldSetBoxBoardThicknessTo18() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getBoxBoardThickness()).isEqualTo(18);
        }

        @Test
        @DisplayName("Should set front board thickness to 18mm")
        void shouldSetFrontBoardThicknessTo18() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getMaterialRequest().getFrontBoardThickness()).isEqualTo(18);
        }
    }

    // ==================== COMMON SETTINGS ====================

    @Nested
    @DisplayName("Common settings")
    class CommonSettingsTests {

        @Test
        @DisplayName("Should set needBacks to true")
        void shouldSetNeedBacksToTrue() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isNeedBacks()).isTrue();
        }

        @Test
        @DisplayName("Should set backInGroove to false")
        void shouldSetBackInGrooveFalse() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isBackInGroove()).isFalse();
        }

        @Test
        @DisplayName("Should set frontExtended to false")
        void shouldSetFrontExtendedFalse() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.isFrontExtended()).isFalse();
        }

        @Test
        @DisplayName("Should clear drawerRequest")
        void shouldClearDrawerRequest() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getDrawerRequest()).isNull();
        }

        @Test
        @DisplayName("Should clear segments")
        void shouldClearSegments() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result.getSegments()).isNull();
        }

        @Test
        @DisplayName("Should return the same request object")
        void shouldReturnSameRequestObject() {
            CabinetRequest request = createTypeABaseRequest(
                    900, CornerMechanismTypeEnum.FIXED_SHELVES, 2, null);

            CabinetRequest result = preparer.prepare(request);

            assertThat(result).isSameAs(request);
        }
    }
}
