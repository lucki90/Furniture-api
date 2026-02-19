package pl.lucki.furniture_api.kitchen.domain.filler;

/**
 * Typ blendy (panelu wypełniającego).
 * Blendy służą do wypełniania przestrzeni między szafkami a ścianą
 * lub między szafkami w różnych konfiguracjach.
 */
public enum FillerPanelType {
    /**
     * Blenda boczna - przy ścianie, wypełnia przestrzeń między szafką a ścianą.
     */
    SIDE_FILLER,

    /**
     * Blenda górna - nad szafkami górnymi, do sufitu.
     */
    TOP_FILLER,

    /**
     * Blenda dolna - między cokołem a szafką (rzadko używana).
     */
    BOTTOM_FILLER,

    /**
     * Blenda narożna - w narożniku, między szafkami na dwóch ścianach.
     */
    CORNER_FILLER,

    /**
     * Blenda między szafkami - wypełnia przestrzeń między dwiema szafkami.
     */
    BETWEEN_FILLER
}
