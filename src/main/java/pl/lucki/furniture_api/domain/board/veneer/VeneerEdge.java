package pl.lucki.furniture_api.domain.board.veneer;

/**
 * Identifies a specific edge of a furniture board that is veneered (okleinowana).
 *
 * <ul>
 *   <li>{@link #FRONT}  - front edge</li>
 *   <li>{@link #BACK}   - back edge</li>
 *   <li>{@link #TOP}    - top edge</li>
 *   <li>{@link #BOTTOM} - bottom edge</li>
 * </ul>
 *
 * <p>The terms TOP/BOTTOM/FRONT/BACK refer to the board's position in the assembled cabinet,
 * not to its raw X/Y axes in the BOM. The mapping from {@code veneerX/veneerY} counts
 * to concrete edges is done by {@link VeneerEdgeResolver}.</p>
 */
public enum VeneerEdge {
    FRONT,
    BACK,
    TOP,
    BOTTOM;

    /**
     * Returns the Polish label for this edge (kept for backward compatibility).
     */
    public String toPolishLabel() {
        return toLabel("PL");
    }

    /**
     * Returns the localized label for this edge.
     */
    public String toLabel(String lang) {
        boolean english = "EN".equalsIgnoreCase(lang);
        return switch (this) {
            case FRONT -> english ? "front" : "przód";
            case BACK -> english ? "back" : "tył";
            case TOP -> english ? "top" : "góra";
            case BOTTOM -> english ? "bottom" : "dół";
        };
    }
}
