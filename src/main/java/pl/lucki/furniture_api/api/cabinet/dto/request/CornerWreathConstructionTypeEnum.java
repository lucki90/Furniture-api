package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Sposób konstrukcji wieńca i półek w szafce narożnej Type A (L-shape).
 *
 * <p>Wybór wpływa na liczbę i kształt płyt w BOM:</p>
 * <ul>
 *   <li>{@link #SPLIT_RECTANGLES} (default) — 2 prostokątne płyty per wieniec/półka
 *       (Part A: widthA-T, Part B: widthB-depth). Tańsza w produkcji (bez CNC),
 *       wymaga ręcznego łączenia. To historyczna implementacja kodu.</li>
 *   <li>{@link #L_SHAPE_CNC} — 1 płyta L-shape per wieniec/półka z wycięciem CNC w rogu wewnętrznym.
 *       Zgodne z książką Wasiak v.2.3 str. 173 (sekcja 7). Droższe (wymaga maszyny CNC),
 *       ale sztywniejsze i estetyczniejsze.</li>
 * </ul>
 *
 * <p>Domyślny tryb: {@link #SPLIT_RECTANGLES} (kompatybilność wsteczna).</p>
 *
 * <p>Iteracja 4 (2026-05-24) — BE only, bez UI. UI dropdown w przyszłej iteracji (5)
 * razem z Excel/BOM obsługą L-shape kształtu.</p>
 */
public enum CornerWreathConstructionTypeEnum {

    /**
     * 2 prostokątne płyty per wieniec/półka — Part A + Part B. Tańsza, default.
     */
    SPLIT_RECTANGLES,

    /**
     * 1 płyta L-shape z wycięciem CNC w rogu wewnętrznym. Książka str. 173 (sekcja 7). Droższa, sztywniejsza.
     */
    L_SHAPE_CNC
}
