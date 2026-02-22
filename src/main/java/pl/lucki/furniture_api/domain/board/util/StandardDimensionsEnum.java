package pl.lucki.furniture_api.domain.board.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Standard dimensions used in cabinet board calculations.
 *
 * <p>All values are in millimeters (mm). These constants define industry-standard
 * spacing, thicknesses, and offsets used when calculating board dimensions for furniture cabinets.</p>
 *
 * <p>Categories of dimensions:</p>
 * <ul>
 *   <li><b>Board thickness:</b> {@link #THIN_BOARD_THICKNESS}, {@link #STANDARD_BOARD_THICKNESS}, {@link #HDF_THICKNESS}</li>
 *   <li><b>HDF back panel:</b> {@link #HDF_GROOVE_DISTANCE}, {@link #HDF_GROOVE_DEPTH}, {@link #HDF_GROOVE_17}, {@link #HDF_BORDER_DISTANCE}</li>
 *   <li><b>Front spacing:</b> {@link #FRONT_SHIFT}, {@link #EXTENDED_FRONT}, {@link #SPACE_BETWEEN_SIDE_AND_FRONT}, etc.</li>
 *   <li><b>Veneer:</b> {@link #VENEER}</li>
 *   <li><b>Shelf:</b> {@link #SHELF_CUTOUT_WIDTH}, {@link #SHELF_CUTOUT_DEPTH}</li>
 * </ul>
 */
@AllArgsConstructor
@Getter
public enum StandardDimensionsEnum {

    /**
     * Thickness of thin boards used in drawer systems like Blum Antaro (16 mm).
     */
    THIN_BOARD_THICKNESS(16),

    /**
     * Standard HDF (High-Density Fiberboard) back panel thickness (3 mm).
     */
    HDF_THICKNESS(3),

    /**
     * Distance from back edge when HDF is mounted in a groove (20 mm). Used for calculating board depths when back
     * panel is in groove.
     */
    HDF_GROOVE_DISTANCE(20),

    /**
     * Depth of the groove for HDF back panel (10 mm).
     */
    HDF_GROOVE_DEPTH(10),

    /**
     * Combined HDF groove offset for certain calculations (17 mm). Used when calculating HDF back width with groove
     * mounting.
     */
    HDF_GROOVE_17(17),

    /**
     * Distance from cabinet edge to HDF back panel border (5 mm). Used for calculating HDF dimensions when not in
     * groove.
     */
    HDF_BORDER_DISTANCE(5),

    /**
     * Standard chipboard/MDF thickness for cabinet boxes (18 mm).
     */
    STANDARD_BOARD_THICKNESS(18),

    /**
     * Distance the front door is shifted back from cabinet edge (2 mm). Ensures proper door alignment and prevents
     * protrusion.
     */
    FRONT_SHIFT(2),

    /**
     * Additional height for extended fronts on hanging cabinets (23 mm). Used when the front extends below the cabinet
     * bottom for aesthetic purposes.
     */
    EXTENDED_FRONT(23),

    /**
     * Thickness of edge veneer/banding (1 mm per side). Applied to visible board edges for finishing.
     */
    VENEER(1),

    /**
     * Gap between cabinet side panel and front door (2 mm). Ensures door can open without rubbing against the side.
     */
    SPACE_BETWEEN_SIDE_AND_FRONT(2),

    /**
     * Gap between wreath (top/bottom) and front door (3 mm). Vertical spacing for proper door operation.
     */
    SPACE_BETWEEN_WREATH_AND_FRONT(3),

    /**
     * Gap between two adjacent front doors (4 mm). Prevents doors from rubbing against each other.
     */
    VERTICALLY_SPACE_BETWEEN_TWO_FRONTS(4),

    /**
     * Gap between two adjacent drawer fronts (3 mm). Ensures smooth drawer operation.
     */
    HORIZONTALLY_SPACE_BETWEEN_TWO_FRONTS(3),

    /**
     * Width reduction for shelf cutout (1 mm per side). Allows shelf to fit between sides with tolerance.
     */
    SHELF_CUTOUT_WIDTH(1),

    /**
     * Depth reduction for shelf cutout (2 mm). Provides clearance at back of shelf.
     */
    SHELF_CUTOUT_DEPTH(2);

    /**
     * The dimension value in millimeters.
     */
    private final int distance;
}
