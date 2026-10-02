package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("BaseCargoKitchenCabinetValidator Tests")
class BaseCargoKitchenCabinetValidatorTest {

    private BaseCargoKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseCargoKitchenCabinetValidator();
    }

    private CabinetRequest validMechanismRequest() {
        return CabinetRequest.builder()
                .width(300)
                .height(720)
                .depth(560)
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .cargoVariant(CargoVariantEnum.MECHANISM)
                .cargoBrand(CargoBrandEnum.BLUM)
                .drawerRequest(DrawerRequest.builder()
                        .drawerQuantity(3)
                        .build())
                .build();
    }

    private CabinetRequest validDrawersRequest() {
        return CabinetRequest.builder()
                .width(300)
                .height(720)
                .depth(560)
                .varnishedFront(false)
                .materialRequest(MaterialRequest.builder().build())
                .cargoVariant(CargoVariantEnum.DRAWERS)
                .drawerRequest(DrawerRequest.builder()
                        .drawerQuantity(3)
                        .drawerModel(DrawerModelEnum.ANTARO_TANDEMBOX)
                        .build())
                .build();
    }

    @ParameterizedTest
    @ValueSource(ints = {150, 175, 200, 250, 300, 450, 500, 600})
    void shouldAcceptWidthsWithinRange(int width) {
        CabinetRequest request = validMechanismRequest();
        request.setWidth(width);
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {100, 149, 601})
    void shouldRejectWidthsOutsideRange(int width) {
        CabinetRequest request = validMechanismRequest();
        request.setWidth(width);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    void shouldRequireDrawerRequestForMechanismVariant() {
        CabinetRequest request = validMechanismRequest();
        request.setDrawerRequest(null);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    void shouldRequireCargoBrandForMechanismVariant() {
        CabinetRequest request = validMechanismRequest();
        request.setCargoBrand(null);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    void shouldRequireDrawerRequestForDrawersVariant() {
        CabinetRequest request = validDrawersRequest();
        request.setDrawerRequest(null);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 3})
    void shouldAcceptDrawerQuantitiesTwoAndThree(int quantity) {
        CabinetRequest request = validDrawersRequest();
        request.getDrawerRequest().setDrawerQuantity(quantity);
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 4})
    void shouldRejectInvalidDrawerQuantities(int quantity) {
        CabinetRequest request = validDrawersRequest();
        request.getDrawerRequest().setDrawerQuantity(quantity);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    void shouldAcceptAnyAvailableDrawerModelForDrawersVariant() {
        CabinetRequest request = validDrawersRequest();
        request.getDrawerRequest().setDrawerModel(DrawerModelEnum.SEVROLL_BALL);
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectMissingDrawerModelForDrawersVariant() {
        CabinetRequest request = validDrawersRequest();
        request.getDrawerRequest().setDrawerModel(null);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {680, 720, 760})
    void shouldAcceptHeightWithinNewRange(int height) {
        CabinetRequest request = validMechanismRequest();
        request.setHeight(height);
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {600, 679, 761, 900})
    void shouldRejectHeightOutsideNewRange(int height) {
        CabinetRequest request = validMechanismRequest();
        request.setHeight(height);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {510, 530, 560})
    void shouldAcceptDepthForMechanismVariant(int depth) {
        CabinetRequest request = validMechanismRequest();
        request.setDepth(depth);
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {300, 350, 509, 561})
    void shouldRejectDepthOutsideMechanismRange(int depth) {
        CabinetRequest request = validMechanismRequest();
        request.setDepth(depth);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {509, 561})
    void shouldUseMechanismDepthRangeWhenVariantIsMissing(int depth) {
        CabinetRequest request = validMechanismRequest();
        request.setCargoVariant(null);
        request.setDepth(depth);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {510, 560})
    void shouldAcceptMechanismDepthRangeWhenVariantIsMissing(int depth) {
        CabinetRequest request = validMechanismRequest();
        request.setCargoVariant(null);
        request.setDepth(depth);
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {300, 400, 510, 560})
    void shouldAcceptDepthForDrawersVariant(int depth) {
        CabinetRequest request = validDrawersRequest();
        request.setDepth(depth);
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {299, 561})
    void shouldRejectDepthOutsideDrawersRange(int depth) {
        CabinetRequest request = validDrawersRequest();
        request.setDepth(depth);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }
}
