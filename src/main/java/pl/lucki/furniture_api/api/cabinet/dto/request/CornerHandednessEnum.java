package pl.lucki.furniture_api.api.cabinet.dto.request;

/**
 * Handedness (chirality) of a corner cabinet's active front / mechanism — which wall the swing-out front opens toward.
 *
 * <p>Relevant for Type B (blind/rectangular) corner systems (Le Mans, Magic Corner) where the mechanism is one-sided.
 * For BOM/manufacturing the joiner must know whether the active front and pull-out are mounted on the left or right
 * side. Nullable on the request — null means "not specified / symmetric".</p>
 *
 * <p>_cabinets_doc/07-corner-systems-manufacturer-reference.md §11, §13.</p>
 */
public enum CornerHandednessEnum {

    /**
     * Active front / mechanism on the LEFT side (opens toward the left wall).
     */
    LEFT,

    /**
     * Active front / mechanism on the RIGHT side (opens toward the right wall).
     */
    RIGHT
}
