package pl.lucki.furniture_api.api.cabinet.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

/**
 * Request DTO for corner cabinet specific configuration.
 *
 * <p>Corner cabinets (L-shape) have two widths - one for each wall they connect.
 * They support various internal organization mechanisms.</p>
 *
 * <p>Dimensions constraints:</p>
 * <ul>
 *   <li>Base cabinet: widthA/widthB 800-1000mm, depth 560mm, height 820-870mm</li>
 *   <li>Upper cabinet: widthA/widthB 600-900mm, depth 300-350mm, height 600-900mm</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CornerCabinetRequest {

    /**
     * Width on wall A (main wall) in millimeters. Base cabinet: 800-1000mm, Upper cabinet: 600-900mm.
     */
    @Min(value = CabinetConstraints.CORNER_WIDTH_MIN, message = "corner.widthA.min")
    @Max(value = CabinetConstraints.CORNER_WIDTH_MAX, message = "corner.widthA.max")
    private int widthA;

    /**
     * Width on wall B (side wall) in millimeters. Base cabinet: 800-1000mm, Upper cabinet: 600-900mm.
     */
    @Min(value = CabinetConstraints.CORNER_WIDTH_MIN, message = "corner.widthB.min")
    @Max(value = CabinetConstraints.CORNER_WIDTH_MAX, message = "corner.widthB.max")
    private int widthB;

    /**
     * Type of internal organization mechanism. Some mechanisms are only available for base cabinets.
     */
    @NotNull(message = "corner.mechanism.required")
    private CornerMechanismTypeEnum mechanism;

    /**
     * Number of shelves inside the cabinet. Only applicable when mechanism is FIXED_SHELVES. Base cabinet: 0-4 shelves,
     * Upper cabinet: 1-3 shelves.
     */
    @Min(value = CabinetConstraints.SHELF_QUANTITY_MIN, message = "corner.shelfQuantity.min")
    @Max(value = CabinetConstraints.CORNER_SHELF_QUANTITY_MAX, message = "corner.shelfQuantity.max")
    private Integer shelfQuantity;

    /**
     * Whether this is an upper (hanging) corner cabinet. If true, only FIXED_SHELVES and NONE mechanisms are allowed.
     * If false, this is a base corner cabinet with countertop.
     */
    private boolean upperCabinet;
}
