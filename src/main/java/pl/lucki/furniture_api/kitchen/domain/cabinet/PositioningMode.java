package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Tryb pozycjonowania szafek wiszacych (UPPER_*).
 *
 * <p>Okresla, wzgledem czego liczona jest pozycja szafki wiszacej:</p>
 * <ul>
 *   <li>{@link #RELATIVE_TO_CEILING} - od sufitu w dol (z uwzglednieniem blendy gornej)</li>
 *   <li>{@link #RELATIVE_TO_COUNTERTOP} - od blatu w gore (z minimalnym odstepem 450mm)</li>
 * </ul>
 */
public enum PositioningMode {

    /**
     * Pozycjonowanie od sufitu. Top szafki = wysokosc sciany - blenda gorna.
     */
    RELATIVE_TO_CEILING,

    /**
     * Pozycjonowanie od blatu. Bottom szafki = wysokosc blatu + odstep (min 450mm).
     */
    RELATIVE_TO_COUNTERTOP
}
