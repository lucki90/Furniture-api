package pl.lucki.furniture_api.domain.cabinet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

class ResolvedCabinetProfileTest {

    @Test
    void shouldCreateInsetCalculatorDecoratingBottomWreathOnFloorCarcass() {
        ResolvedCabinetProfile profile = new ResolvedCabinetProfile(
                CabinetTypeEnum.BOTTOM_ON_FLOOR,
                FrontMountingTypeEnum.INSET,
                false);
        CabinetRequest request = CabinetRequest.builder()
                .width(600)
                .height(720)
                .depth(500)
                .materialRequest(MaterialRequest.builder()
                        .boxBoardThickness(18)
                        .frontBoardThickness(18)
                        .build())
                .build();

        CabinetTypeCalcFormulaInterface calculator = profile.createCalculator(UserDimensionSettings.defaults());

        assertThat(calculator.sideHeight(request)).isEqualTo(700);
        assertThat(calculator.sideVeneerY()).isEqualTo(1);
        assertThat(calculator.bottomWreathWidth(request)).isEqualTo(598);
        assertThat(calculator.bottomWreathVeneerX()).isEqualTo(2);
        assertThat(calculator.singleFrontWidth(request, 0)).isEqualTo(560);
        assertThat(calculator.frontHeight(request, 0)).isEqualTo(678);
    }
}
