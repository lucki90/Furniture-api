package pl.lucki.furniture_api.domain.board.veneer;

/**
 * Identifies a specific edge of a furniture board that is veneered (okleinowana).
 *
 * <ul>
 *   <li>{@link #FRONT}  — przednia krawędź (widoczna od przodu szafki)</li>
 *   <li>{@link #BACK}   — tylna krawędź</li>
 *   <li>{@link #TOP}    — górna krawędź</li>
 *   <li>{@link #BOTTOM} — dolna krawędź</li>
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
     * Returns the Polish label for this edge (used in BOM and Excel).
     */
    public String toPolishLabel() {
        return switch (this) {
            case FRONT -> "przód";
            case BACK -> "tył";
            case TOP -> "góra";
            case BOTTOM -> "dół";
        };
    }
}
