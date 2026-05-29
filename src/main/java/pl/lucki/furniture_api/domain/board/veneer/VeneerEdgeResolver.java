package pl.lucki.furniture_api.domain.board.veneer;

import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;

/**
 * Resolves the concrete set of veneered edges for a board given its name and raw veneer counts.
 *
 * <p>The mapping is deterministic and based on the physical role of each board in the
 * assembled cabinet:</p>
 * <ul>
 *   <li><b>SIDE boards</b>: veneerX=1 → FRONT edge; veneerY counts → TOP and/or BOTTOM edges</li>
 *   <li><b>Horizontal boards</b> (wreaths, shelves, aprons): veneerY=1 → FRONT edge;
 *       veneerY=2 → FRONT+BACK; veneerX=2 → two lateral ends (mapped to BOTTOM+TOP)</li>
 *   <li><b>Front boards</b>: veneerX=veneerY=2 → ALL 4 edges; 0 → NONE (varnished)</li>
 *   <li><b>Internal boards</b> (HDF, drawer internals): always NONE</li>
 * </ul>
 *
 * <p>Note on horizontal boards (WREATH, TOP_WREATH): when veneerX=2, it indicates both
 * lateral end-edges are visible (e.g. bottom wreath on floor — sides rest on top, not alongside).
 * These ends are represented as {@link VeneerEdge#BOTTOM} and {@link VeneerEdge#TOP}
 * as a pragmatic approximation — the totalEdgeCount() is always correct.</p>
 */
@Component
public class VeneerEdgeResolver {

    /**
     * Resolves veneered edges from a board name string (as stored in BoardDto.boardName).
     *
     * @param boardNameStr the board name string (must match a {@link BoardNameEnum} constant)
     * @param veneerX      number of X-direction veneered edges (0–2)
     * @param veneerY      number of Y-direction veneered edges (0–2)
     * @return the resolved set of edges; never null
     */
    public VeneerEdges resolve(String boardNameStr, int veneerX, int veneerY) {
        if (boardNameStr == null) {
            return resolveFromCounts(veneerX, veneerY);
        }
        try {
            return resolve(BoardNameEnum.valueOf(boardNameStr), veneerX, veneerY);
        } catch (IllegalArgumentException e) {
            return resolveFromCounts(veneerX, veneerY);
        }
    }

    /**
     * Resolves veneered edges from a {@link BoardNameEnum} constant.
     *
     * @param boardName the board name enum constant
     * @param veneerX   number of X-direction veneered edges (0–2)
     * @param veneerY   number of Y-direction veneered edges (0–2)
     * @return the resolved set of edges; never null
     */
    public VeneerEdges resolve(BoardNameEnum boardName, int veneerX, int veneerY) {
        return switch (boardName) {
            case SIDE_NAME -> resolveSide(veneerX, veneerY);
            case WREATH_NAME, WREATH_L_SHAPE -> resolveWreath(veneerX, veneerY);
            case TOP_WREATH_NAME, TOP_WREATH_L_SHAPE -> resolveTopWreath(veneerY);
            case SHELF_NAME, SHELF_L_SHAPE, HOOD_SCREEN, CARGO_STRIP, CORNER_PANEL, OVEN_APRON, SEGMENT_DIVIDER_NAME,
                 PASSAGE_PLINTH_FACE, PASSAGE_PLINTH_RECESSED, BLIND_FILLER_OUTER ->
                    resolveShelfLike(veneerY);
            case FRONT_NAME, FRONT_DRAWER_NAME, SINK_APRON, BLIND_PANEL, BLIND_PANEL_HIDDEN,
                 BIFOLD_INNER_FRONT, OVEN_TRAY_FRONT -> resolveFront(veneerX, veneerY);
            case HDF_NAME, BASE_DRAWER_NAME, BACK_DRAWER_NAME,
                 FRONT_SUPPORTER_DRAWER_NAME, SIDE_DRAWER_NAME, BLIND_FILLER_INNER,
                 CORNER_BACK_PANEL_B -> VeneerEdges.NONE;
        };
    }

    /**
     * Side panel (vertical board, left/right wall of cabinet).
     * <ul>
     *   <li>veneerX=1 → FRONT (the narrow edge facing the cabinet front — always veneered)</li>
     *   <li>veneerY=2 → TOP + BOTTOM (standard formula: both horizontal edges exposed)</li>
     *   <li>veneerY=1 → TOP only (BottomOnFloor: bottom edge hidden under floor wreath)</li>
     * </ul>
     */
    private VeneerEdges resolveSide(int veneerX, int veneerY) {
        boolean hasFront = veneerX >= 1;
        boolean hasTop = veneerY >= 1;
        boolean hasBottom = veneerY >= 2;

        if (!hasFront && !hasTop) {
            return VeneerEdges.NONE;
        }
        if (hasFront && hasBottom) {
            return VeneerEdges.of(VeneerEdge.FRONT, VeneerEdge.TOP, VeneerEdge.BOTTOM);
        }
        if (hasFront && hasTop) {
            return VeneerEdges.of(VeneerEdge.FRONT, VeneerEdge.TOP);
        }
        if (hasFront) {
            return VeneerEdges.of(VeneerEdge.FRONT);
        }
        if (hasBottom) {
            return VeneerEdges.of(VeneerEdge.TOP, VeneerEdge.BOTTOM);
        }
        return VeneerEdges.of(VeneerEdge.TOP);
    }

    /**
     * Bottom wreath (horizontal board, fits between cabinet sides).
     * <ul>
     *   <li>veneerY=1 → FRONT (front long edge visible)</li>
     *   <li>veneerX=2 → BOTTOM + TOP (both lateral ends visible; sides rest on top of wreath)</li>
     * </ul>
     */
    private VeneerEdges resolveWreath(int veneerX, int veneerY) {
        boolean hasFront = veneerY >= 1;
        boolean hasBack = veneerY >= 2;
        boolean hasLateralEnds = veneerX >= 2;

        if (!hasFront && !hasLateralEnds) {
            return VeneerEdges.NONE;
        }
        if (hasFront && hasBack && hasLateralEnds) {
            return VeneerEdges.ALL;
        }
        if (hasFront && hasBack) {
            return VeneerEdges.of(VeneerEdge.FRONT, VeneerEdge.BACK);
        }
        if (hasFront && hasLateralEnds) {
            return VeneerEdges.of(VeneerEdge.FRONT, VeneerEdge.BOTTOM, VeneerEdge.TOP);
        }
        if (hasFront) {
            return VeneerEdges.of(VeneerEdge.FRONT);
        }
        return VeneerEdges.of(VeneerEdge.BOTTOM, VeneerEdge.TOP);
    }

    /**
     * Top wreath (horizontal board at the top of the cabinet).
     * <ul>
     *   <li>veneerY=1 → FRONT</li>
     *   <li>veneerY=2 → FRONT + BACK (both depth-facing long edges visible)</li>
     * </ul>
     */
    private VeneerEdges resolveTopWreath(int veneerY) {
        return switch (veneerY) {
            case 0 -> VeneerEdges.NONE;
            case 1 -> VeneerEdges.of(VeneerEdge.FRONT);
            default -> VeneerEdges.of(VeneerEdge.FRONT, VeneerEdge.BACK);
        };
    }

    /**
     * Shelf-like horizontal boards (shelf, hood screen, corner panel, oven apron, segment divider).
     * <p>veneerY=1 → FRONT (front long edge visible); 0 → NONE.</p>
     */
    private VeneerEdges resolveShelfLike(int veneerY) {
        return veneerY >= 1 ? VeneerEdges.of(VeneerEdge.FRONT) : VeneerEdges.NONE;
    }

    /**
     * Front-type boards (fronts, aprons, blind panels).
     * <p>veneerX=veneerY=2 → ALL 4 edges (non-varnished); veneerX=veneerY=0 → NONE (varnished).</p>
     */
    private VeneerEdges resolveFront(int veneerX, int veneerY) {
        if (veneerX == 0 && veneerY == 0) {
            return VeneerEdges.NONE;
        }
        if (veneerX >= 2 && veneerY >= 2) {
            return VeneerEdges.ALL;
        }
        return resolveFromCounts(veneerX, veneerY);
    }

    /**
     * Fallback: resolves edges purely from raw counts, used for unknown board names or edge cases not covered by
     * board-specific logic.
     */
    private VeneerEdges resolveFromCounts(int veneerX, int veneerY) {
        int total = veneerX + veneerY;
        return switch (total) {
            case 0 -> VeneerEdges.NONE;
            case 1 -> VeneerEdges.of(VeneerEdge.FRONT);
            case 2 -> VeneerEdges.of(VeneerEdge.FRONT, VeneerEdge.BOTTOM);
            case 3 -> VeneerEdges.of(VeneerEdge.FRONT, VeneerEdge.BOTTOM, VeneerEdge.TOP);
            default -> VeneerEdges.ALL;
        };
    }
}
