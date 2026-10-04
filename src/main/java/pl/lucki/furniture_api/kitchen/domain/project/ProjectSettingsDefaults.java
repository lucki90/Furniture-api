package pl.lucki.furniture_api.kitchen.domain.project;

import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;

/**
 * Wartości z ustawień użytkownika z zapasowymi wartościami domyślnymi — dla kalkulacji szafki poza zapisanym
 * projektem (presety, przeliczenie listy szafek).
 */
public final class ProjectSettingsDefaults {

    static final int DEFAULT_PLINTH_HEIGHT_MM = 100;
    static final int DEFAULT_PLINTH_SETBACK_MM = 40;

    /** Jak {@code DEFAULT_MATERIAL_DEFAULTS} na froncie — gdy użytkownik nie ustawił materiałów. */
    static final String DEFAULT_BOARD_MATERIAL = "CHIPBOARD";
    static final int DEFAULT_BOARD_THICKNESS_MM = 18;
    static final String DEFAULT_BOARD_COLOR = "WHITE";

    private ProjectSettingsDefaults() {
    }

    public static int plinthHeightMm(UserSettingsResponse settings) {
        return settings != null && settings.getDefaultPlinthHeightMm() != null
                ? settings.getDefaultPlinthHeightMm()
                : DEFAULT_PLINTH_HEIGHT_MM;
    }

    public static int plinthSetbackMm(UserSettingsResponse settings) {
        return settings != null && settings.getDefaultPlinthSetbackMm() != null
                ? settings.getDefaultPlinthSetbackMm()
                : DEFAULT_PLINTH_SETBACK_MM;
    }

    /** Domyślne materiały korpusu i frontu użytkownika. */
    public static MaterialRequest materials(UserSettingsResponse settings) {
        UserSettingsResponse source = settings != null ? settings : new UserSettingsResponse();
        return MaterialRequest.builder()
                .boxMaterial(valueOr(source.getDefaultBoxMaterial(), DEFAULT_BOARD_MATERIAL))
                .boxBoardThickness(valueOr(source.getDefaultBoxBoardThickness(), DEFAULT_BOARD_THICKNESS_MM))
                .boxColor(valueOr(source.getDefaultBoxColor(), DEFAULT_BOARD_COLOR))
                .frontMaterial(valueOr(source.getDefaultFrontMaterial(), DEFAULT_BOARD_MATERIAL))
                .frontBoardThickness(valueOr(source.getDefaultFrontBoardThickness(), DEFAULT_BOARD_THICKNESS_MM))
                .frontColor(valueOr(source.getDefaultFrontColor(), DEFAULT_BOARD_COLOR))
                .build();
    }

    private static <T> T valueOr(T value, T fallback) {
        return value != null ? value : fallback;
    }
}
