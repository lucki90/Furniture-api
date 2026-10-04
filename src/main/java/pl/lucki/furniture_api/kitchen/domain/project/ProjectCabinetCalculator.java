package pl.lucki.furniture_api.kitchen.domain.project;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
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

    /**
     * @param cabinet szafka z kontraktu projektu; bez materiałów — materiały domyślne użytkownika
     * @return wynik kalkulacji szafki; błędy konfiguracji jako wyjątki z kodem domenowym
     */
    public CabinetResponse calculate(ProjectCabinetRequest cabinet) {
        UserSettingsResponse settings = userSettingsService.getSettings();
        CabinetRequest request = ProjectCabinetRequestMapper.toCabinetRequest(
                cabinet,
                userSettingsService.getDimensionSettings(),
                ProjectSettingsDefaults.plinthHeightMm(settings),
                ProjectSettingsDefaults.plinthSetbackMm(settings));
        if (request.getMaterialRequest() == null) {
            request.setMaterialRequest(ProjectSettingsDefaults.materials(settings));
        }
        return kitchenService.calculate(request);
    }
}
