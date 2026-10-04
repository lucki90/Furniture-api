package pl.lucki.furniture_api.kitchen.api.contract;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.preset.CabinetPresetConfigurationSanitizer;

/**
 * P5: wbudowane presety z changesetu 64 liczą się jak szafki projektu (materiały domyślne użytkownika) i są już
 * w postaci presetu (bez pozycji i materiałów).
 */
@DisplayName("Wbudowane presety szafek — kontrakt")
class CabinetPresetBuiltInContractTest {

    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();
    private static final ObjectMapper MAPPER = new ObjectMapper().findAndRegisterModules();
    private static final Pattern CONFIGURATION = Pattern.compile("'(\\{\"kitchenCabinetType\".*})'");

    @Test
    @DisplayName("P5: trzy wbudowane presety liczą się i nie zawierają pozycji ani materiałów")
    void builtInPresetsCalculate() throws Exception {
        List<ProjectCabinetRequest> presets = builtInConfigurations();

        assertThat(presets).extracting(ProjectCabinetRequest::getKitchenCabinetType).containsExactly(
                KitchenCabinetTypeEnum.BASE_WITH_DRAWERS,
                KitchenCabinetTypeEnum.BASE_ONE_DOOR,
                KitchenCabinetTypeEnum.UPPER_ONE_DOOR);
        for (ProjectCabinetRequest preset : presets) {
            assertThat(MAPPER.writeValueAsString(CabinetPresetConfigurationSanitizer.strip(
                    MAPPER.convertValue(preset, ProjectCabinetRequest.class))))
                    .as("preset %s jest już bez pozycji i materiałów", preset.getKitchenCabinetType())
                    .isEqualTo(MAPPER.writeValueAsString(preset));
            assertThat(preset.getWidth()).isEqualTo(600);

            preset.setCabinetId("preset");
            CabinetResponse response = SUPPORT.projectCabinetCalculator().calculate(preset);

            assertThat(response.getBoards()).as("formatki %s", preset.getKitchenCabinetType()).isNotEmpty();
        }
    }

    private static List<ProjectCabinetRequest> builtInConfigurations() throws Exception {
        String changeset = SUPPORT.readFixture("database/changelog/64-cabinet-presets.sql");
        Matcher matcher = CONFIGURATION.matcher(changeset);
        List<ProjectCabinetRequest> configurations = new ArrayList<>();
        while (matcher.find()) {
            configurations.add(MAPPER.readValue(matcher.group(1), ProjectCabinetRequest.class));
        }
        return configurations;
    }
}
