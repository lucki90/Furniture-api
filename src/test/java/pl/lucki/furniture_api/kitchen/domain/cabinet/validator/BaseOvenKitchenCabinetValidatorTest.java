package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOvenKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("BaseOvenKitchenCabinetValidator Tests")
class BaseOvenKitchenCabinetValidatorTest {

    private BaseOvenKitchenCabinetValidator validator;

    @BeforeEach
    void setUp() {
        validator = new BaseOvenKitchenCabinetValidator();
    }

    private CabinetRequest buildVarnishedRequest(String frontMaterial) {
        return CabinetRequest.builder()
                .width(600)
                .height(820)
                .depth(560)
                .ovenHeightType(OvenHeightTypeEnum.STANDARD)
                .varnishedFront(true)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .frontMaterial(frontMaterial)
                        .build())
                .build();
    }

    @Test
    @DisplayName("Should pass when varnished oven lower front uses MDF")
    void shouldPassWhenVarnishedFrontUsesMdf() {
        CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_MDF);
        assertThatCode(() -> validator.validate(request, new ArrayList<>()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Should fail when varnished oven lower front does not use MDF")
    void shouldFailWhenVarnishedFrontDoesNotUseMdf() {
        CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_CHIPBOARD);
        assertThatThrownBy(() -> validator.validate(request, new ArrayList<>()))
                .isInstanceOf(KitchenServiceValidationException.class)
                .satisfies(ex -> assertThat(((KitchenServiceValidationException) ex).getLogMessage())
                        .contains("ex.front.material.mdf.required", "frontMaterial=CHIPBOARD"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 16, 18, 25})
    void shouldValidateUsingTheNormalizedCorpusThickness(int requestedThickness) {
        CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_MDF);
        request.setHeight(710);
        request.getMaterialRequest().setBoxBoardThickness(requestedThickness);

        assertThatCode(() -> validator.validate(request, new ArrayList<>())).doesNotThrowAnyException();
        assertThat(request.getMaterialRequest().getBoxBoardThickness()).isEqualTo(requestedThickness);

        new BaseOvenKitchenCabinetPreparer().prepare(request);
        assertThat(new OvenCabinetCalcFormula().lowerSectionHeight(request)).isEqualTo(56);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 16, 18, 25})
    void shouldRejectCabinetTooShortAfterCorpusThicknessNormalization(int requestedThickness) {
        CabinetRequest request = buildVarnishedRequest(MaterialCode.BOARD_MDF);
        request.setHeight(700);
        request.getMaterialRequest().setBoxBoardThickness(requestedThickness);

        assertThatThrownBy(() -> validator.validate(request, new ArrayList<>()))
                .isInstanceOf(KitchenServiceValidationException.class)
                .satisfies(ex -> assertThat(((KitchenServiceValidationException) ex).getLogMessage())
                        .contains("Sekcja dolna: 46mm"));
    }
}
