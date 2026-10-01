package pl.lucki.furniture_api.kitchen.domain.countertop;

/**
 * Wybór blatu przechodzącego przez narożnik, zapisany w konfiguracji blatu ściany bocznej (LEFT/RIGHT) narożnika.
 */
public enum CornerPassThrough {

    /**
     * Reguła z układu narożnika: ściana z szafką narożną w narożniku, inaczej ściana A (MAIN).
     */
    AUTO,

    /**
     * Przechodzi blat ściany, w której konfiguracji zapisano wybór (ściana boczna narożnika).
     */
    THIS_WALL,

    /**
     * Przechodzi blat sąsiedniej ściany (ściana A narożnika).
     */
    NEIGHBOR
}
