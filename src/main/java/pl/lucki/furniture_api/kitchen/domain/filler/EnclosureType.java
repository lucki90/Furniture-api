package pl.lucki.furniture_api.kitchen.domain.filler;

/**
 * Typy obudowy bocznej szafki. Każda strona (lewa/prawa) szafki może mieć niezależny wariant.
 */
public enum EnclosureType {

    /**
     * Brak obudowy – strona otwarta (domyślnie).
     */
    NONE,

    /**
     * Płyta boczna + cokół prostopadły do ściany. Generuje 2 płyty: korpus boczny (H=corpusH, D=distMm) + cokół
     * (H=plinthH, D=distMm).
     */
    SIDE_PLATE_WITH_PLINTH,

    /**
     * Płyta boczna do podłogi (bez cokołu prostopadłego). Generuje 1 płytę: H = corpusH + plinthH (pełna wysokość do
     * podłogi), D = distMm.
     */
    SIDE_PLATE_TO_FLOOR,

    /**
     * Blenda równoległa do frontu szafki (z opcjonalną podporą). Generuje 1 płytę blendy (W=fillerWidthMm, H=corpusH -
     * 2*frontGapMm) i opcjonalnie podporę (W=fillerWidthMm, H=corpusH - supportHReduction).
     * Szerokość podpory jest równa szerokości blendy; konfigurowalna redukcja dotyczy wyłącznie wysokości podpory.
     */
    PARALLEL_FILLER_STRIP
}
