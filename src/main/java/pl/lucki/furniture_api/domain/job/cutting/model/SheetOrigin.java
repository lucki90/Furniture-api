package pl.lucki.furniture_api.domain.job.cutting.model;

/**
 * Pochodzenie arkusza, na którym układamy formatki.
 *
 * <p>Dziś silnik dostaje wyłącznie arkusze {@link #NEW_SHEET}, bo magazyn zrzynek jest tylko szwem architektonicznym
 * (implementacja no-op, bez tabel w bazie). Rozróżnienie istnieje od pierwszej wersji, żeby włączenie realnego
 * magazynu sprowadzało się do podmiany dostawcy arkuszy, a nie do przepisywania packera i wyceny.</p>
 */
public enum SheetOrigin {

    /** Arkusz z pełnego formatu handlowego — kupowany, wliczany do kosztu materiału. */
    NEW_SHEET,

    /** Zrzynka odzyskana z wcześniejszego rozkroju — materiał już opłacony, zużycie nie generuje nowego kosztu. */
    OFFCUT
}
