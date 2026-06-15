package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Typ uchwytu w szafce ślepej narożnej (Type B). Wpływa na wymaganą szerokość blendy narożnikowej (X) pomiędzy frontem
 * szafki a sąsiednią szafką, oraz na wzór auto-doboru szerokości szafki.
 *
 * <p>Wzór z książki Wasiak v.2.3 str. 168–169 (sekcja 6):</p>
 * <pre>
 *   S = 580 - 50 + X + Y + 4
 *   gdzie X = szerokość blendy zależna od typu uchwytu
 * </pre>
 *
 * <p>Wartości X dla poszczególnych typów:</p>
 * <ul>
 *   <li>{@link #SCREWED} (przykręcany) — X = 50 mm (referencyjne z książki str. 169)</li>
 *   <li>{@link #MILLED} (frezowany) — X = 15 mm (wąska szczelina, uchwyt frezowany w froncie)</li>
 *   <li>{@link #PUSH_TO_OPEN} (push-to-open) — X = 0 mm (bez uchwytu, brak blendy zewnętrznej)</li>
 * </ul>
 *
 * <p>Domyślny typ: {@link #SCREWED} (najczęstszy w praktyce, zgodny z przykładami książki).</p>
 */
public enum CornerHandleTypeEnum {

    /**
     * Uchwyt przykręcany (poręczowy) — X = 50 mm. Standardowy typ z książki str. 169.
     */
    SCREWED(50),

    /**
     * Uchwyt frezowany (uchwyt-skrytka wycięty w froncie) — X = 15 mm.
     */
    MILLED(15),

    /**
     * Push-to-open (bez uchwytu, otwierany przyciśnięciem) — X = 0 mm.
     */
    PUSH_TO_OPEN(0);

    private final int fillerWidthMm;

    CornerHandleTypeEnum(int fillerWidthMm) {
        this.fillerWidthMm = fillerWidthMm;
    }

    /**
     * Zwraca szerokość blendy narożnikowej (X) w milimetrach.
     */
    public int getFillerWidthMm() {
        return fillerWidthMm;
    }
}
