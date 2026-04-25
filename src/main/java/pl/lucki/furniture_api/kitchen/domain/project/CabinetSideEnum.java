package pl.lucki.furniture_api.kitchen.domain.project;

/**
 * Strona wyspy kuchennej, po której znajduje się szafka.
 * Dotyczy tylko ścian typu {@link WallTypeEnum#ISLAND}.
 *
 * <p>Wyspa jest modelowana jako pojedyncza ściana z dwiema stronami — szafki FRONT i BACK
 * stykają się plecami w środku wyspy. Każda strona ma własny layout (osobne liczniki X).
 * Na innych typach ścian pole {@code cabinetSide} powinno być null lub FRONT.</p>
 */
public enum CabinetSideEnum {
    /**
     * Szafka na froncie wyspy (widoczna od "przodu" — domyślna strona dla wszystkich typów ścian).
     */
    FRONT,

    /**
     * Szafka na tyle wyspy (widoczna od "tyłu"). Dozwolone wyłącznie dla {@link WallTypeEnum#ISLAND}.
     */
    BACK
}
