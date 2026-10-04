package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectCabinetCalculator")
class ProjectCabinetCalculatorTest {

    @Mock
    private KitchenService kitchenService;
    @Mock
    private UserSettingsService userSettingsService;

    private ProjectCabinetCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new ProjectCabinetCalculator(kitchenService, userSettingsService);
        when(userSettingsService.getDimensionSettings()).thenReturn(UserDimensionSettings.defaults());
        when(kitchenService.calculate(any())).thenReturn(new CabinetResponse());
    }

    @Test
    @DisplayName("szafka bez materiałów liczy się z materiałami domyślnymi użytkownika")
    void defaultMaterialsOfUser() {
        when(userSettingsService.getSettings()).thenReturn(UserSettingsResponse.builder()
                .defaultBoxMaterial("MDF").defaultBoxBoardThickness(16).defaultBoxColor("GREY")
                .defaultFrontColor("BLACK")
                .build());

        calculator.calculate(cabinet(null));

        MaterialRequest materials = calculatedRequest().getMaterialRequest();
        assertThat(materials.getBoxMaterial()).isEqualTo("MDF");
        assertThat(materials.getBoxBoardThickness()).isEqualTo(16);
        assertThat(materials.getBoxColor()).isEqualTo("GREY");
        assertThat(materials.getFrontMaterial()).isEqualTo("CHIPBOARD");
        assertThat(materials.getFrontBoardThickness()).isEqualTo(18);
        assertThat(materials.getFrontColor()).isEqualTo("BLACK");
    }

    @Test
    @DisplayName("bez ustawień użytkownika — materiały i cokół zapasowe; materiały szafki mają pierwszeństwo")
    void fallbacksAndOwnMaterials() {
        when(userSettingsService.getSettings()).thenReturn(null);
        MaterialRequest own = MaterialRequest.builder()
                .boxMaterial("CHIPBOARD").boxBoardThickness(18).boxColor("CASHMERE").build();

        calculator.calculate(cabinet(null));
        assertThat(calculatedRequest().getMaterialRequest().getBoxColor()).isEqualTo("WHITE");

        calculator.calculate(cabinet(own));
        assertThat(calculatedRequest().getMaterialRequest().getBoxColor()).isEqualTo("CASHMERE");
        assertThat(ProjectSettingsDefaults.plinthHeightMm(null)).isEqualTo(100);
        assertThat(ProjectSettingsDefaults.plinthSetbackMm(null)).isEqualTo(40);
    }

    private CabinetRequest calculatedRequest() {
        ArgumentCaptor<CabinetRequest> captor = ArgumentCaptor.forClass(CabinetRequest.class);
        verify(kitchenService, org.mockito.Mockito.atLeastOnce()).calculate(captor.capture());
        return captor.getValue();
    }

    private static ProjectCabinetRequest cabinet(MaterialRequest materials) {
        return ProjectCabinetRequest.builder()
                .cabinetId("preset")
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .openingType(OpeningModelEnum.HANDLE)
                .width(600)
                .height(720)
                .depth(500)
                .shelfQuantity(1)
                .materialRequest(materials)
                .build();
    }
}
