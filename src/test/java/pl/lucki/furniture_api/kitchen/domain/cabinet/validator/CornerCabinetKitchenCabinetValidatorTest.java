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
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerHandleTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerMechanismTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerOpeningTypeEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerSystemLineEnum;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("CornerCabinetKitchenCabinetValidator Tests")
class CornerCabinetKitchenCabinetValidatorTest {

    private CornerCabinetKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new CornerCabinetKitchenCabinetValidator();
    }

    // ==================== HELPER METHODS ====================

    private CabinetRequest createValidTypeABaseRequest() {
        CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                .widthA(900)
                .widthB(900)
                .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                .shelfQuantity(2)
                .upperCabinet(false)
                .build();

        return CabinetRequest.builder()
                .width(900)
                .height(720)      // valid: 680-760
                .depth(510)       // forced by preparer (zmiana 2026-05-24: 560 → 510)
                .varnishedFront(false)
                .cornerRequest(cornerRequest)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest createValidTypeAUpperRequest() {
        CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                .widthA(700)
                .widthB(700)
                .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                .shelfQuantity(2)
                .upperCabinet(true)
                .build();

        return CabinetRequest.builder()
                .width(700)
                .height(720)      // valid: 600-900
                .depth(330)       // valid: 300-350
                .varnishedFront(false)
                .cornerRequest(cornerRequest)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    private CabinetRequest createValidTypeBRequest() {
        CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                .widthA(1000)
                .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                .shelfQuantity(1)
                .frontUchylnyWidthMm(500)
                .upperCabinet(false)
                .build();

        return CabinetRequest.builder()
                .width(1000)
                .height(720)      // valid: 680-760
                .depth(510)       // forced by preparer
                .varnishedFront(false)
                .cornerRequest(cornerRequest)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    /**
     * Wiszący ślepy narożnik (upper BLIND_CORNER) — książkowa geometria: depth 320, width 660–960, height 300–1200,
     * półki 0–4, front uchylny min 296mm.
     */
    private CabinetRequest createValidTypeBUpperRequest() {
        CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                .widthA(800)      // valid: 660-960
                .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                .shelfQuantity(2)
                .frontUchylnyWidthMm(500)
                .upperCabinet(true)
                .build();

        return CabinetRequest.builder()
                .width(800)
                .height(720)      // valid upper blind: 300-1200
                .depth(320)       // forced by preparer for upper blind
                .varnishedFront(false)
                .cornerRequest(cornerRequest)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    // ==================== NULL TESTS ====================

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

        @Test
        @DisplayName("Should throw exception when cornerRequest is null")
        void shouldThrowWhenCornerRequestIsNull() {
            CabinetRequest request = CabinetRequest.builder()
                    .width(900).height(720).depth(560)
                    .cornerRequest(null)
                    .materialRequest(MaterialRequest.builder().build())
                    .build();
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should throw exception when mechanism is null")
        void shouldThrowWhenMechanismIsNull() {
            CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                    .widthA(900).widthB(900).mechanism(null).shelfQuantity(2).build();
            CabinetRequest request = CabinetRequest.builder()
                    .width(900).height(720).depth(560)
                    .cornerRequest(cornerRequest)
                    .materialRequest(MaterialRequest.builder().build())
                    .build();
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    // ==================== TYPE A BASE TESTS ====================

    @Nested
    @DisplayName("Type A Base Cabinet — Width A validation")
    class TypeABaseWidthATests {

        @ParameterizedTest
        @ValueSource(ints = {600, 700, 800, 860, 900, 1000, 1100, 1200})
        @DisplayName("Should pass for valid widthA values (600-1200mm — książka str. 47, 173)")
        void shouldPassForValidWidthA(int widthA) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setWidthA(widthA);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {400, 500, 599, 1201, 1300, 1500})
        @DisplayName("Should fail for widthA out of range")
        void shouldFailForWidthAOutOfRange(int widthA) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setWidthA(widthA);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

    }

    @Nested
    @DisplayName("Type A Base Cabinet — Width B validation")
    class TypeABaseWidthBTests {

        @ParameterizedTest
        @ValueSource(ints = {600, 700, 730, 800, 900, 1000, 1200})
        @DisplayName("Should pass for valid widthB values (600-1200mm — przykład książki str. 173: widthB=730)")
        void shouldPassForValidWidthB(int widthB) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setWidthB(widthB);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {400, 500, 599, 1201, 1300})
        @DisplayName("Should fail for widthB out of range")
        void shouldFailForWidthBOutOfRange(int widthB) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setWidthB(widthB);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type A Base Cabinet — Height validation")
    class TypeABaseHeightTests {

        @ParameterizedTest
        @ValueSource(ints = {680, 700, 720, 740, 760})
        @DisplayName("Should pass for valid heights (680-760mm)")
        void shouldPassForValidHeights(int height) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {500, 600, 679, 761, 800, 900})
        @DisplayName("Should fail for invalid heights")
        void shouldFailForInvalidHeights(int height) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type A Base Cabinet — Shelf quantity validation")
    class TypeABaseShelfTests {

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 2, 3, 4})
        @DisplayName("Should pass for valid shelf quantities (0-4) with FIXED_SHELVES")
        void shouldPassForValidShelfQuantity(int shelfQty) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setShelfQuantity(shelfQty);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 5, 6})
        @DisplayName("Should fail for invalid shelf quantities with FIXED_SHELVES")
        void shouldFailForInvalidShelfQuantity(int shelfQty) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setShelfQuantity(shelfQty);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should not validate shelf quantity for CAROUSEL_270 (no shelves needed)")
        void shouldNotValidateShelfForCarousel270() {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.CAROUSEL_270);
            request.getCornerRequest().setShelfQuantity(null);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should not validate shelf quantity for NONE mechanism")
        void shouldNotValidateShelfForNone() {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.NONE);
            request.getCornerRequest().setShelfQuantity(null);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    // ==================== TYPE A UPPER TESTS ====================

    @Nested
    @DisplayName("Type A Upper Cabinet — Width validation")
    class TypeAUpperWidthTests {

        @ParameterizedTest
        @ValueSource(ints = {600, 650, 700, 750, 800, 850, 900})
        @DisplayName("Should pass for valid upper widths (600-900mm, step 50mm)")
        void shouldPassForValidUpperWidths(int width) {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.getCornerRequest().setWidthA(width);
            request.getCornerRequest().setWidthB(width);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {500, 599, 901, 1000})
        @DisplayName("Should fail for upper widthA out of range")
        void shouldFailForUpperWidthAOutOfRange(int width) {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.getCornerRequest().setWidthA(width);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type A Upper Cabinet — Height validation")
    class TypeAUpperHeightTests {

        @ParameterizedTest
        @ValueSource(ints = {600, 700, 720, 800, 900})
        @DisplayName("Should pass for valid upper heights (600-900mm)")
        void shouldPassForValidUpperHeights(int height) {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {500, 599, 901, 1000})
        @DisplayName("Should fail for invalid upper heights")
        void shouldFailForInvalidUpperHeights(int height) {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type A Upper Cabinet — Depth validation")
    class TypeAUpperDepthTests {

        @ParameterizedTest
        @ValueSource(ints = {300, 330, 350})
        @DisplayName("Should pass for valid upper depths (300-350mm)")
        void shouldPassForValidUpperDepths(int depth) {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.setDepth(depth);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {200, 299, 351, 400, 560})
        @DisplayName("Should fail for invalid upper depths")
        void shouldFailForInvalidUpperDepths(int depth) {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.setDepth(depth);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type A Upper Cabinet — Mechanism validation")
    class TypeAUpperMechanismTests {

        @Test
        @DisplayName("Should pass for FIXED_SHELVES on upper cabinet")
        void shouldPassForFixedShelvesOnUpper() {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.FIXED_SHELVES);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for NONE on upper cabinet")
        void shouldPassForNoneOnUpper() {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.NONE);
            request.getCornerRequest().setShelfQuantity(null);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should allow BIFOLD opening type on upper cabinet")
        void shouldAllowBifoldOpeningTypeOnUpper() {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.getCornerRequest().setCornerOpeningType(CornerOpeningTypeEnum.BIFOLD);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should allow BLIND opening type on upper cabinet")
        void shouldAllowBlindOpeningTypeOnUpper() {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.getCornerRequest().setCornerOpeningType(CornerOpeningTypeEnum.BLIND);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360", "MAGIC_CORNER_COMFORT", "LE_MANS_I"})
        @DisplayName("Should fail for mechanism not allowed on upper cabinet")
        void shouldFailForMechanismNotAllowedOnUpper(String mechanismName) {
            CabinetRequest request = createValidTypeAUpperRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.valueOf(mechanismName));
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    // ==================== TYPE A CAROUSEL MECHANISM (270/360) ====================

    @Nested
    @DisplayName("Type A Base Cabinet — Carousel mechanism (270/360) validation")
    class CarouselMechanismTests {

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should pass a valid carousel base cabinet (L-shaped, widthA/widthB in range)")
        void shouldPassValidCarouselBase(String mechanismName) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.valueOf(mechanismName));
            request.getCornerRequest().setShelfQuantity(null);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {600, 800, 900, 1200})
        @DisplayName("Should accept valid widthA (600-1200mm) for carousel base")
        void shouldAcceptValidWidthA(int widthA) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.CAROUSEL_270);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setWidthA(widthA);
            request.setWidth(widthA);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {599, 1201})
        @DisplayName("Should reject widthA out of range for carousel base")
        void shouldRejectWidthAOutOfRange(int widthA) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.CAROUSEL_360);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setWidthA(widthA);
            request.setWidth(widthA);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {599, 1201})
        @DisplayName("Should reject widthB out of range for carousel base")
        void shouldRejectWidthBOutOfRange(int widthB) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.CAROUSEL_270);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setWidthB(widthB);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {679, 761})
        @DisplayName("Should reject height out of range (680-760mm) for carousel base")
        void shouldRejectHeightOutOfRange(int height) {
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.CAROUSEL_360);
            request.getCornerRequest().setShelfQuantity(null);
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(strings = {"CAROUSEL_270", "CAROUSEL_360"})
        @DisplayName("Should NOT validate shelf quantity for carousel (mechanism provides storage)")
        void shouldNotValidateShelfQuantity(String mechanismName) {
            // Karuzela ignoruje liczbę półek — nawet wartość spoza zakresu FIXED_SHELVES nie blokuje.
            CabinetRequest request = createValidTypeABaseRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.valueOf(mechanismName));
            request.getCornerRequest().setShelfQuantity(99);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    // ==================== TYPE B TESTS ====================

    @Nested
    @DisplayName("Type B — Valid requests")
    class TypeBValidTests {

        @Test
        @DisplayName("Should pass for valid BLIND_CORNER request")
        void shouldPassForValidBlindCorner() {
            CabinetRequest request = createValidTypeBRequest();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for valid MAGIC_CORNER_COMFORT request (no shelf required)")
        void shouldPassForValidMagicCorner() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT);
            request.getCornerRequest().setShelfQuantity(null);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for valid LE_MANS_I request (no shelf required)")
        void shouldPassForValidLeMans() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.LE_MANS_I);
            request.getCornerRequest().setShelfQuantity(null);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Type B — Width A validation (800-1200mm)")
    class TypeBWidthATests {

        @ParameterizedTest
        @ValueSource(ints = {800, 850, 900, 1000, 1050, 1100, 1150, 1200})
        @DisplayName("Should pass for valid Type B widths (800-1200mm, step 50mm)")
        void shouldPassForValidTypeBWidths(int widthA) {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setWidthA(widthA);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {600, 700, 799, 1201, 1300})
        @DisplayName("Should fail for Type B widthA out of range")
        void shouldFailForTypeBWidthAOutOfRange(int widthA) {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setWidthA(widthA);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

    }

    @Nested
    @DisplayName("Type B — Upper cabinet eligibility (only BLIND_CORNER hangs)")
    class TypeBUpperEligibilityTests {

        @Test
        @DisplayName("Should pass when BLIND_CORNER is set as an upper (hanging) corner cabinet")
        void shouldPassForBlindCornerAsUpperCabinet() {
            CabinetRequest request = createValidTypeBUpperRequest();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when MAGIC_CORNER_COMFORT is set as upper cabinet")
        void shouldFailForMagicCornerAsUpperCabinet() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT);
            request.getCornerRequest().setUpperCabinet(true);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when LE_MANS_II is set as upper cabinet")
        void shouldFailForLeMansAsUpperCabinet() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.LE_MANS_II);
            request.getCornerRequest().setUpperCabinet(true);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type B Upper (wiszący ślepy narożnik) — książkowe wymiary")
    class TypeBUpperBlindDimensionTests {

        @ParameterizedTest
        @ValueSource(ints = {660, 700, 800, 900, 960})
        @DisplayName("Should pass for valid upper-blind widthA (660-960mm)")
        void shouldPassForValidUpperBlindWidth(int widthA) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.getCornerRequest().setWidthA(widthA);
            request.setWidth(widthA);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {500, 659, 961, 1000, 1200})
        @DisplayName("Should fail for upper-blind widthA out of range (660-960mm)")
        void shouldFailForUpperBlindWidthOutOfRange(int widthA) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.getCornerRequest().setWidthA(widthA);
            request.setWidth(widthA);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {300, 600, 720, 1000, 1200})
        @DisplayName("Should pass for valid upper-blind height (300-1200mm)")
        void shouldPassForValidUpperBlindHeight(int height) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {200, 299, 1201, 1500})
        @DisplayName("Should fail for upper-blind height out of range (300-1200mm)")
        void shouldFailForUpperBlindHeightOutOfRange(int height) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.setHeight(height);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should pass for upper-blind depth = 320mm")
        void shouldPassForUpperBlindDepth320() {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.setDepth(320);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {300, 350, 510})
        @DisplayName("Should fail for upper-blind depth other than 320mm")
        void shouldFailForUpperBlindDepthNot320(int depth) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.setDepth(depth);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 2, 3, 4})
        @DisplayName("Should pass for valid upper-blind shelf quantity (0-4)")
        void shouldPassForValidUpperBlindShelfQuantity(int shelfQty) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.getCornerRequest().setShelfQuantity(shelfQty);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {5, 6})
        @DisplayName("Should fail for upper-blind shelf quantity above 4")
        void shouldFailForUpperBlindShelfQuantityTooHigh(int shelfQty) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.getCornerRequest().setShelfQuantity(shelfQty);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {296, 350, 400, 500, 600})
        @DisplayName("Should pass for valid upper-blind front uchylny (296-600mm)")
        void shouldPassForValidUpperBlindFrontUchylny(int frontWidth) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.getCornerRequest().setFrontUchylnyWidthMm(frontWidth);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {200, 295, 601, 700})
        @DisplayName("Should fail for upper-blind front uchylny out of range (296-600mm)")
        void shouldFailForUpperBlindFrontUchylnyOutOfRange(int frontWidth) {
            CabinetRequest request = createValidTypeBUpperRequest();
            request.getCornerRequest().setFrontUchylnyWidthMm(frontWidth);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type B — frontUchylnyWidthMm validation (400-600mm)")
    class TypeBFrontUchylnyTests {

        @ParameterizedTest
        @ValueSource(ints = {400, 450, 500, 550, 600})
        @DisplayName("Should pass for valid frontUchylnyWidthMm (400-600mm)")
        void shouldPassForValidFrontUchylnyWidth(int frontWidth) {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setFrontUchylnyWidthMm(frontWidth);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {200, 300, 399, 601, 700, 800})
        @DisplayName("Should fail for frontUchylnyWidthMm out of range")
        void shouldFailForFrontUchylnyWidthOutOfRange(int frontWidth) {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setFrontUchylnyWidthMm(frontWidth);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when frontUchylnyWidthMm is null")
        void shouldFailWhenFrontUchylnyWidthIsNull() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setFrontUchylnyWidthMm(null);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type B - blindPanelVisibleWidthMm — próg blendy = max(uchwyt, grubość frontu)")
    class TypeBBlindPanelVisibleWidthTests {

        // Książka (decyzja 2026-06-02 pkt 8): blenda z uchwytem przykręcanym ≥ 50mm,
        // bez wystającego uchwytu (MILLED / PUSH_TO_OPEN) ≥ grubość frontu (domyślnie 18mm).
        // resolveFrontThicknessMm → materialRequest pusty (frontBoardThickness=0) → fallback 18mm.

        @Test
        @DisplayName("Should allow 18 mm (front thickness floor) for MILLED handle")
        void shouldAllowFrontThicknessFloorForMilledHandle() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setCornerHandleType(CornerHandleTypeEnum.MILLED);
            request.getCornerRequest().setBlindPanelVisibleWidthMm(18);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should reject 17 mm for MILLED handle (below front thickness floor)")
        void shouldRejectBelowFrontThicknessFloorForMilledHandle() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setCornerHandleType(CornerHandleTypeEnum.MILLED);
            request.getCornerRequest().setBlindPanelVisibleWidthMm(17);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should allow 50 mm for SCREWED handle")
        void shouldAllowMinimumForScrewedHandle() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setCornerHandleType(CornerHandleTypeEnum.SCREWED);
            request.getCornerRequest().setBlindPanelVisibleWidthMm(50);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should allow 18 mm (front thickness floor) for PUSH_TO_OPEN handle")
        void shouldAllowFrontThicknessFloorForPushToOpenHandle() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setCornerHandleType(CornerHandleTypeEnum.PUSH_TO_OPEN);
            request.getCornerRequest().setBlindPanelVisibleWidthMm(18);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should reject 17 mm for PUSH_TO_OPEN handle (below front thickness floor)")
        void shouldRejectBelowFrontThicknessFloorForPushToOpenHandle() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setCornerHandleType(CornerHandleTypeEnum.PUSH_TO_OPEN);
            request.getCornerRequest().setBlindPanelVisibleWidthMm(17);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should reject 49 mm for SCREWED handle")
        void shouldRejectBelowMinimumForScrewedHandle() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setCornerHandleType(CornerHandleTypeEnum.SCREWED);
            request.getCornerRequest().setBlindPanelVisibleWidthMm(49);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should use explicit front thickness floor when material front board is set (MILLED, 20mm)")
        void shouldUseMaterialFrontThicknessFloor() {
            CabinetRequest request = createValidTypeBRequest();
            request.getMaterialRequest().setFrontBoardThickness(20);
            request.getCornerRequest().setCornerHandleType(CornerHandleTypeEnum.MILLED);
            request.getCornerRequest().setBlindPanelVisibleWidthMm(19);
            List<String> errors = new ArrayList<>();

            // floor = max(15, 20) = 20 → 19 rejected
            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    @Nested
    @DisplayName("Type B — BLIND_CORNER shelf quantity validation (0-2)")
    class TypeBShelfTests {

        @ParameterizedTest
        @ValueSource(ints = {0, 1, 2})
        @DisplayName("Should pass for valid BLIND_CORNER shelf quantities (0-2)")
        void shouldPassForValidBlindCornerShelfQuantity(int shelfQty) {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setShelfQuantity(shelfQty);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 3, 4})
        @DisplayName("Should fail for invalid BLIND_CORNER shelf quantities")
        void shouldFailForInvalidBlindCornerShelfQuantity(int shelfQty) {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setShelfQuantity(shelfQty);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    // ==================== VARNISHED FRONT TESTS ====================

    @Nested
    @DisplayName("Varnished front validation")
    class VarnishedFrontTests {

        @Test
        @DisplayName("Should pass when varnished front with MDF material (Type A)")
        void shouldPassWhenVarnishedFrontWithMdfTypeA() {
            CabinetRequest request = createValidTypeABaseRequest();
            request.setVarnishedFront(true);
            request.setMaterialRequest(MaterialRequest.builder()
                    .frontMaterial(MaterialCode.BOARD_MDF).build());
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when varnished front without material request")
        void shouldFailWhenVarnishedFrontWithoutMaterial() {
            CabinetRequest request = createValidTypeABaseRequest();
            request.setVarnishedFront(true);
            request.setMaterialRequest(null);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when varnished front with non-MDF material")
        void shouldFailWhenVarnishedFrontWithChipboard() {
            CabinetRequest request = createValidTypeABaseRequest();
            request.setVarnishedFront(true);
            request.setMaterialRequest(MaterialRequest.builder()
                    .frontMaterial(MaterialCode.BOARD_CHIPBOARD).build());
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }

    // ==================== BOUNDARY / INTEGRATION TESTS ====================

    @Nested
    @DisplayName("Boundary values")
    class BoundaryTests {

        @Test
        @DisplayName("Should pass for minimum valid Type A base values (600×600 — przykład sekcji 7 zaokrąglony w dół)")
        void shouldPassForMinimumTypeABase() {
            CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                    .widthA(600).widthB(600)
                    .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                    .shelfQuantity(0).upperCabinet(false).build();

            CabinetRequest request = CabinetRequest.builder()
                    .width(600).height(680).depth(510)
                    .cornerRequest(cornerRequest)
                    .materialRequest(MaterialRequest.builder().build())
                    .varnishedFront(false).build();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for maximum valid Type A base values (1200×1200)")
        void shouldPassForMaximumTypeABase() {
            CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                    .widthA(1200).widthB(1200)
                    .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                    .shelfQuantity(4).upperCabinet(false).build();

            CabinetRequest request = CabinetRequest.builder()
                    .width(1200).height(760).depth(510)
                    .cornerRequest(cornerRequest)
                    .materialRequest(MaterialRequest.builder().build())
                    .varnishedFront(false).build();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for asymmetric Type A from book section 7 (str. 173): widthA=878, widthB=730")
        void shouldPassForAsymmetricBookExample() {
            CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                    .widthA(878).widthB(730)
                    .mechanism(CornerMechanismTypeEnum.FIXED_SHELVES)
                    .shelfQuantity(1).upperCabinet(false).build();

            CabinetRequest request = CabinetRequest.builder()
                    .width(878).height(720).depth(510)
                    .cornerRequest(cornerRequest)
                    .materialRequest(MaterialRequest.builder().build())
                    .varnishedFront(false).build();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for minimum valid Type B values")
        void shouldPassForMinimumTypeB() {
            CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                    .widthA(800)
                    .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                    .shelfQuantity(0).frontUchylnyWidthMm(400)
                    .upperCabinet(false).build();

            CabinetRequest request = CabinetRequest.builder()
                    .width(800).height(680).depth(510)
                    .cornerRequest(cornerRequest)
                    .materialRequest(MaterialRequest.builder().build())
                    .varnishedFront(false).build();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should pass for maximum valid Type B values")
        void shouldPassForMaximumTypeB() {
            CornerCabinetRequest cornerRequest = CornerCabinetRequest.builder()
                    .widthA(1200)
                    .mechanism(CornerMechanismTypeEnum.BLIND_CORNER)
                    .shelfQuantity(2).frontUchylnyWidthMm(600)
                    .upperCabinet(false).build();

            CabinetRequest request = CabinetRequest.builder()
                    .width(1200).height(760).depth(510)
                    .cornerRequest(cornerRequest)
                    .materialRequest(MaterialRequest.builder().build())
                    .varnishedFront(false).build();
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    // ==================== PER-SYSTEM TYPE B TESTS (manufacturer reference §12) ====================

    @Nested
    @DisplayName("Type B — Le Mans per-system constraints (angle ≥ 85°, front 16–19mm)")
    class LeMansSystemTests {

        @ParameterizedTest
        @ValueSource(strings = {"LE_MANS_I", "LE_MANS_II"})
        @DisplayName("Should pass when opening angle ≥ 85° and front thickness 16–19mm")
        void shouldPassForValidLeMansConstraints(String mechanismName) {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.valueOf(mechanismName));
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setOpeningAngleDeg(90);
            request.getCornerRequest().setFrontThicknessMm(18);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail when Le Mans opening angle below 85°")
        void shouldFailForLowOpeningAngle() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.LE_MANS_I);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setOpeningAngleDeg(80);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @ParameterizedTest
        @ValueSource(ints = {10, 15, 20, 25})
        @DisplayName("Should fail when Le Mans front thickness outside 16–19mm")
        void shouldFailForFrontThicknessOutOfRange(int thickness) {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.LE_MANS_II);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setFrontThicknessMm(thickness);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should pass when Le Mans angle/thickness are null (skipped)")
        void shouldPassWhenAngleAndThicknessNull() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.LE_MANS_I);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setOpeningAngleDeg(null);
            request.getCornerRequest().setFrontThicknessMm(null);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should fail using the real material front thickness (not the corner metadata field)")
        void shouldFailWhenMaterialFrontThicknessOutOfRange() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.LE_MANS_II);
            request.getCornerRequest().setShelfQuantity(null);
            // Corner metadata says 18mm (valid) but the physical front board is 25mm — must fail.
            request.getCornerRequest().setFrontThicknessMm(18);
            request.setMaterialRequest(MaterialRequest.builder().frontBoardThickness(25).build());
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should pass when real material front thickness is valid even if corner metadata is out of range")
        void shouldPassWhenMaterialFrontThicknessValidDespiteCornerMetadata() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.LE_MANS_I);
            request.getCornerRequest().setShelfQuantity(null);
            // Corner metadata is stale/out of range, but the physical front board is 18mm — material wins.
            request.getCornerRequest().setFrontThicknessMm(25);
            request.setMaterialRequest(MaterialRequest.builder().frontBoardThickness(18).build());
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("Type B — Magic Corner per-system constraints (angle + line)")
    class MagicCornerSystemTests {

        @Test
        @DisplayName("Should fail when Magic Corner Comfort angle above 90°")
        void shouldFailForComfortAngleAbove90() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setOpeningAngleDeg(95);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when Magic Corner Standard angle above 75°")
        void shouldFailForStandardAngleAbove75() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_STANDARD);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setOpeningAngleDeg(80);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when Magic Corner Comfort uses LINE_400 (not in Comfort grid)")
        void shouldFailForComfortLine400() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setSystemLine(CornerSystemLineEnum.LINE_400);
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should fail when Magic Corner Standard front below 396mm Y-min")
        void shouldFailForStandardFrontBelowYMin() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_STANDARD);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setFrontUchylnyWidthMm(380); // below 396 default Y-min
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }

        @Test
        @DisplayName("Should pass when Magic Corner Standard front meets 396mm Y-min")
        void shouldPassForStandardFrontAtYMin() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_STANDARD);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setFrontUchylnyWidthMm(400);
            request.getCornerRequest().setOpeningAngleDeg(70);
            List<String> errors = new ArrayList<>();

            assertThatCode(() -> validator.validate(request, errors))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Should enforce line Y-min when system line is set (LINE_550 → ≥546mm)")
        void shouldEnforceLineYMin() {
            CabinetRequest request = createValidTypeBRequest();
            request.getCornerRequest().setMechanism(CornerMechanismTypeEnum.MAGIC_CORNER_COMFORT);
            request.getCornerRequest().setShelfQuantity(null);
            request.getCornerRequest().setSystemLine(CornerSystemLineEnum.LINE_550);
            request.getCornerRequest().setFrontUchylnyWidthMm(500); // below 546 → fail
            List<String> errors = new ArrayList<>();

            assertThatThrownBy(() -> validator.validate(request, errors))
                    .isInstanceOf(KitchenServiceValidationException.class);
        }
    }
}
