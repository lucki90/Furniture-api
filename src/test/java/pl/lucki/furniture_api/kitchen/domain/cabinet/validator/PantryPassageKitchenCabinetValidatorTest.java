package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("PantryPassageKitchenCabinetValidator Tests")
class PantryPassageKitchenCabinetValidatorTest {

    private PantryPassageKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PantryPassageKitchenCabinetValidator();
    }

    private CabinetRequest validRequest() {
        return CabinetRequest.builder()
                .width(900)
                .height(2200)
                .depth(120)
                .shelfQuantity(0)
                .frontType(FrontTypeEnum.TWO_DOORS)
                .varnishedFront(false)
                .attachedPlinthHeightMm(100)
                .attachedPlinthSetbackMm(40)
                .materialRequest(MaterialRequest.builder().build())
                .build();
    }

    @Test
    void shouldAcceptValidPantryPassageRequest() {
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(validRequest(), errors)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectWidthBelowMinimum() {
        CabinetRequest request = validRequest();
        request.setWidth(449);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    void shouldRejectDepthDifferentThan120() {
        CabinetRequest request = validRequest();
        request.setDepth(119);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    void shouldRejectMissingAttachedPlinthHeight() {
        CabinetRequest request = validRequest();
        request.setAttachedPlinthHeightMm(null);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    void shouldRejectAttachedPlinthSetbackGreaterThanDepth() {
        CabinetRequest request = validRequest();
        request.setAttachedPlinthSetbackMm(130);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }

    @Test
    void shouldAcceptSingleDoorUpTo600mmWidth() {
        CabinetRequest request = validRequest();
        request.setWidth(600);
        request.setFrontType(FrontTypeEnum.ONE_DOOR);
        List<String> errors = new ArrayList<>();

        assertThatCode(() -> validator.validate(request, errors)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectSingleDoorAbove600mmWidth() {
        CabinetRequest request = validRequest();
        request.setWidth(601);
        request.setFrontType(FrontTypeEnum.ONE_DOOR);
        List<String> errors = new ArrayList<>();

        assertThatThrownBy(() -> validator.validate(request, errors))
                .isInstanceOf(KitchenServiceValidationException.class);
    }
}
