package pl.lucki.furniture_api.kitchen.domain.user;

import lombok.Builder;
import lombok.Getter;

/**
 * Konfigurowalne wymiary techniczne szafek kuchennych.
 *
 * <p>Domyślne wartości ({@link #defaults()}) zapewniają pełną kompatybilność wsteczną.</p>
 */
@Getter
@Builder
public class UserDimensionSettings {

    // ==================== HDF back panel ====================

    /**
     * Grubość płyty HDF (tył szafki). Domyślnie 3mm.
     */
    private final int hdfThicknessMm;

    /**
     * Odległość nutu pod HDF od tylnej krawędzi boku/wieńca. Domyślnie 20mm.
     */
    private final int hdfGrooveDistanceMm;

    /**
     * Głębokość nutu pod HDF. Domyślnie 10mm.
     */
    private final int hdfGrooveDepthMm;

    /**
     * Odległość płyty HDF od krawędzi korpusu (montaż od tyłu). Domyślnie 4mm (zgodnie z książką
     * "Jak zrobić meble kuchenne na wymiar" T. Wasiak v.2.3 str. 163: `PLECY = (W-4) × (S-4)`,
     * czyli 2mm luzu z każdej strony).
     */
    private final int hdfBorderDistanceMm;

    // ==================== Front / doors ====================

    /**
     * Wysunięcie frontu poza krawędź ramy (nad cokołem lub bokiem). Domyślnie 2mm.
     */
    private final int frontShiftMm;

    /**
     * Naddatek wysokości frontu dla górnych szafek wiszących (EXTENDED_FRONT). Domyślnie 23mm.
     */
    private final int extendedFrontMm;

    // ==================== Veneer ====================

    /**
     * Grubość okleiny krawędziowej na jedną krawędź. Domyślnie 1mm.
     */
    private final int veneerMm;

    // ==================== Spacing / clearances ====================

    /**
     * Szczelina między bokiem a frontem. Domyślnie 2mm.
     */
    private final int spaceBetweenSideAndFrontMm;

    /**
     * Szczelina pionowa między wieńcem a frontem (góra/dół drzwi). Domyślnie 3mm.
     */
    private final int spaceBetweenWreathAndFrontMm;

    /**
     * Szczelina pionowa między dwoma sąsiednimi frontami (drzwiami). Domyślnie 4mm.
     */
    private final int verticallySpaceBetweenTwoFrontsMm;

    /**
     * Szczelina pozioma między frontami szuflad. Domyślnie 3mm.
     */
    private final int horizontallySpaceBetweenTwoFrontsMm;

    // ==================== Shelf ====================

    /**
     * Wcięcie półki od boku (z każdej strony). Domyślnie 1mm.
     */
    private final int shelfCutoutWidthMm;

    /**
     * Wcięcie półki od tylnej ściany (głębokość). Domyślnie 2mm.
     */
    private final int shelfCutoutDepthMm;

    // ==================== Drawer board thickness ====================

    /**
     * Grubość płyt szuflad systemu Blum Antaro / Tandembox. Stała właściwość systemu (16mm) — nie modyfikowana przez
     * użytkownika.
     */
    private final int antaroTandemboxDrawerThicknessMm;

    /**
     * Grubość płyt szuflad systemu Sevroll Ball Slide. Konfigurowalna (domyślnie 18mm, zakres 16–22mm).
     */
    private final int ballSlideSevrollDrawerThicknessMm;

    // ==================== Derived / computed ====================

    /**
     * Wartości domyślne dla nowych użytkowników i backward-compatibility testów.
     */
    public static UserDimensionSettings defaults() {
        return UserDimensionSettings.builder()
                .hdfThicknessMm(3)
                .hdfGrooveDistanceMm(20)
                .hdfGrooveDepthMm(10)
                .hdfBorderDistanceMm(4)
                .frontShiftMm(2)
                .extendedFrontMm(23)
                .veneerMm(1)
                .spaceBetweenSideAndFrontMm(2)
                .spaceBetweenWreathAndFrontMm(3)
                .verticallySpaceBetweenTwoFrontsMm(4)
                .horizontallySpaceBetweenTwoFrontsMm(3)
                .shelfCutoutWidthMm(1)
                .shelfCutoutDepthMm(2)
                .antaroTandemboxDrawerThicknessMm(16)
                .ballSlideSevrollDrawerThicknessMm(18)
                .build();
    }

    // ==================== Factory ====================

    /**
     * Pochodna wartość: HDF_GROOVE_17 = hdfGrooveDistance - hdfThickness. Nie jest przechowywana w DB — obliczana
     * automatycznie. Używana przy obliczaniu szerokości tylnej ścianki montowanej w nucie.
     */
    public int hdfGroove17() {
        return hdfGrooveDistanceMm - hdfThicknessMm;
    }
}
