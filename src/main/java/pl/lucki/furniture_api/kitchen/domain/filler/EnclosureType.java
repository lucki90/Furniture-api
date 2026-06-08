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
     * Blenda równoległa do frontu szafki (z opcjonalną podporą). Generuje 1 płytę blendy
     * (W=fillerWidthMm, H=corpusH - 2*frontGapMm) i opcjonalnie podporę
     * (W=fillerWidthMm, H=corpusH - supportHReduction).
     *
     * Uwaga (Bug-fix 2026-06-08, Codex P2): szerokość podpory jest teraz równa szerokości blendy
     * (defaultSupportWidthReductionMm NIE jest już używane w kalkulacji — wcześniej zerowało wąską
     * podporę do 1mm). TODO(podpora-W-martwe-ustawienie): usunąć martwe ustawienie albo rozdzielić
     * semantykę redukcji szerokości dla różnych typów podpór — patrz ROADMAP §5.
     */
    PARALLEL_FILLER_STRIP
}
