package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("BaseOpenKitchenCabinetValidator Tests")
class BaseOpenKitchenCabinetValidatorTest {

    private BaseOpenKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseOpenKitchenCabinetValidator();
    }

    private CabinetRequest createValidRequest() {
        return CabinetRequest.builder()
                .width(450)
                .height(720)
                .depth(530)
                .shelfQuantity(2)
                .varnishedFront(true)
                .materialRequest(MaterialRequest.builder()
                        .frontMaterial(MaterialCode.BOARD_CHIPBOARD)
                        .build())
                .build();
    }

    @ParameterizedTest
    @ValueSource(ints = {150, 200, 450, 900})
    @DisplayName("should pass for valid widths 150-900 mm")
    void shouldPassForValidWidths(int width) {
        CabinetRequest request = createValidRequest();
        request.setWidth(width);

        assertThatCode(() -> validator.validate(request, new ArrayList<>()))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {100, 149, 901, 1200})
    @DisplayName("should fail for invalid widths outside 150-900 mm")
    void shouldFailForInvalidWidths(int width) {
        CabinetRequest request = createValidRequest();
        request.setWidth(width);
        List<String> errors = new ArrayList<>();

        KitchenServiceValidationException exception = org.junit.jupiter.api.Assertions.assertThrows(
                KitchenServiceValidationException.class,
                () -> validator.validate(request, errors));

        assertThat(exception.getLogMessage()).contains("Width must be between 150 and 900 mm");
    }

    @Test
    @DisplayName("should not enforce varnished front material rules because cabinet has no front")
    void shouldNotEnforceVarnishedFrontRules() {
        CabinetRequest request = createValidRequest();
        request.setVarnishedFront(true);
        request.setMaterialRequest(MaterialRequest.builder().frontMaterial(null).build());

        assertThatCode(() -> validator.validate(request, new ArrayList<>()))
                .doesNotThrowAnyException();
    }
}
