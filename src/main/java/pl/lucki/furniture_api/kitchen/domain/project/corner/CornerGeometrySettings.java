package pl.lucki.furniture_api.kitchen.domain.project.corner;

import org.springframework.lang.Nullable;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;

/**
 * Ustawienia geometrii narożnika wyznaczone z ustawień użytkownika — jedyne miejsce fallbacków.
 *
 * @param defaultFrontThicknessMm grubość frontu, gdy szafka nie ma własnej grubości w {@code materialRequest}
 * @param cornerClearanceMm       luz narożny między frontem szafki a szafką z sąsiedniej ściany (blenda narożna)
 * @param enclosureFillerWidthMm  szerokość blendy obudowy bez własnego override'u
 * @param lyzwaRecessMm           wcięcie łyżwy: o ile blat męski (dochodzący) wchodzi w blat żeński (przechodzący)
 *                                za jego front
 */
public record CornerGeometrySettings(
        int defaultFrontThicknessMm,
        int cornerClearanceMm,
        int enclosureFillerWidthMm,
        int lyzwaRecessMm) {

    static final int FALLBACK_FRONT_THICKNESS_MM = 18;
    static final int FALLBACK_FILLER_WIDTH_MM = 50;
    static final int FALLBACK_LYZWA_RECESS_MM = 30;

    /**
     * Luz narożny pochodzi z tego samego ustawienia co szerokość blendy ({@code defaultFillerWidthMm}).
     */
    public static CornerGeometrySettings from(@Nullable UserSettingsResponse settings) {
        int frontThicknessMm = settings != null && settings.getDefaultFrontBoardThickness() != null
                && settings.getDefaultFrontBoardThickness() > 0
                ? settings.getDefaultFrontBoardThickness()
                : FALLBACK_FRONT_THICKNESS_MM;
        int fillerWidthMm = settings != null && settings.getDefaultFillerWidthMm() != null
                && settings.getDefaultFillerWidthMm() >= 0
                ? settings.getDefaultFillerWidthMm()
                : FALLBACK_FILLER_WIDTH_MM;
        int lyzwaRecessMm = settings != null && settings.getCountertopLyzwaRecessMm() != null
                && settings.getCountertopLyzwaRecessMm() >= 0
                ? settings.getCountertopLyzwaRecessMm()
                : FALLBACK_LYZWA_RECESS_MM;
        return new CornerGeometrySettings(frontThicknessMm, fillerWidthMm, fillerWidthMm, lyzwaRecessMm);
    }
}
