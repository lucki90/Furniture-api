package pl.lucki.furniture_api.kitchen.domain.filler;

import pl.lucki.furniture_api.kitchen.api.dto.request.EnclosureConfig;

/**
 * Szerokość, jaką obudowa boczna zajmuje wzdłuż ściany obok korpusu szafki.
 *
 * <p>Jedno źródło reguły dla kalkulacji obudów i geometrii narożników. Spójne z frontendem:
 * {@code ProjectWallAddonsRequestBuilder.enclosureOuterWidthMm()}.</p>
 */
public final class EnclosureOuterWidth {

    /**
     * Grubość płyty boku obudowy.
     */
    public static final int BOARD_THICKNESS_MM = 18;

    private EnclosureOuterWidth() {
    }

    /**
     * @param config        konfiguracja obudowy jednej strony szafki (może być {@code null})
     * @param fillerWidthMm szerokość blendy z ustawień, używana gdy blenda nie ma własnego override'u
     * @return szerokość zajęta wzdłuż ściany w mm; 0 dla braku obudowy
     */
    public static int outerWidthMm(EnclosureConfig config, int fillerWidthMm) {
        if (config == null || config.getType() == null || config.getType() == EnclosureType.NONE) {
            return 0;
        }
        if (config.getType() == EnclosureType.PARALLEL_FILLER_STRIP) {
            return config.getFillerWidthOverrideMm() != null
                    ? config.getFillerWidthOverrideMm()
                    : fillerWidthMm;
        }
        return BOARD_THICKNESS_MM;
    }
}
