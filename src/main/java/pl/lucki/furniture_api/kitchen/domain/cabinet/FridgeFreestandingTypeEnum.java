package pl.lucki.furniture_api.kitchen.domain.cabinet;

/**
 * Visual type of freestanding refrigerator (BASE_FRIDGE_FREESTANDING). Used only for SVG front-view visualization — no
 * boards are calculated.
 *
 * <ul>
 *   <li>{@link #SINGLE_DOOR} — standard fridge-only, one door panel in SVG.</li>
 *   <li>{@link #TWO_DOORS}   — fridge on top + freezer on bottom; horizontal dividing line in SVG.</li>
 *   <li>{@link #SIDE_BY_SIDE} — fridge and freezer side by side; vertical dividing line in SVG.</li>
 * </ul>
 */
public enum FridgeFreestandingTypeEnum {

    /**
     * Single-door refrigerator (no freezer compartment or fully integrated).
     */
    SINGLE_DOOR,

    /**
     * Two-door fridge: larger fridge compartment on top, smaller freezer on bottom. SVG: horizontal division line at
     * approximately 2/3 from top.
     */
    TWO_DOORS,

    /**
     * Side-by-side fridge+freezer: equal-width compartments placed horizontally. SVG: vertical division line in the
     * middle.
     */
    SIDE_BY_SIDE
}
