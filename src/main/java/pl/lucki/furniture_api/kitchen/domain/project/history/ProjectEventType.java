package pl.lucki.furniture_api.kitchen.domain.project.history;

/**
 * Zdarzenie na osi czasu projektu. Etykiety: tłumaczenia {@code PROJECT_EVENT.<typ>}.
 */
public enum ProjectEventType {
    /** Utworzenie projektu, także jako klonu (źródło w podsumowaniu). Tworzy wersję. */
    CREATED,
    /** Zapis treści projektu. Tworzy wersję. */
    SAVED,
    /** Zapis treści otwartej ze starszej wersji. Tworzy wersję. */
    RESTORED,
    STATUS_CHANGED,
    PRICING_CHANGED,
    OFFER_GENERATED;

    /** Czy zdarzenie tworzy wersję projektu, do której można wrócić. */
    public boolean createsVersion() {
        return this == CREATED || this == SAVED || this == RESTORED;
    }
}
