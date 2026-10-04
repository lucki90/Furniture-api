package pl.lucki.furniture_api.kitchen.domain.project;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

/**
 * Kalkulacja pojedynczej szafki z kontraktu projektu poza projektem (walidacja presetu, przeliczenie listy szafek):
 * to samo mapowanie co w kalkulacji projektu, ustawienia wymiarów i cokołu użytkownika.
 */
@Component
@RequiredArgsConstructor
public class ProjectCabinetCalculator {

    private final KitchenService kitchenService;
    private final UserSettingsService userSettingsService;

    /** Ustawienia użytkownika do kalkulacji — przy liście szafek odczytywane raz. */
    public record CalculationSettings(UserSettingsResponse user, UserDimensionSettings dimensions) {
    }

    public CalculationSettings currentSettings() {
        return new CalculationSettings(userSettingsService.getSettings(), userSettingsService.getDimensionSettings());
    }

    /**
     * @param cabinet szafka z kontraktu projektu; bez materiałów — materiały domyślne użytkownika
     * @return wynik kalkulacji szafki; błędy konfiguracji jako wyjątki z kodem domenowym
     */
    public CabinetResponse calculate(ProjectCabinetRequest cabinet) {
        return calculate(cabinet, currentSettings());
    }

    public CabinetResponse calculate(ProjectCabinetRequest cabinet, CalculationSettings settings) {
        CabinetRequest request = ProjectCabinetRequestMapper.toCabinetRequest(
                cabinet,
                settings.dimensions(),
                ProjectSettingsDefaults.plinthHeightMm(settings.user()),
                ProjectSettingsDefaults.plinthSetbackMm(settings.user()));
        if (request.getMaterialRequest() == null) {
            request.setMaterialRequest(ProjectSettingsDefaults.materials(settings.user()));
        }
        return kitchenService.calculate(request);
    }
}
