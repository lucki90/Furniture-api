package pl.lucki.furniture_api.domain.component.corner;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;

/**
 * Component representing corner cabinet mechanism (Magic Corner, carousel, Le Mans, etc.).
 *
 * <p>Model codes matching component_variant.model_code in database:</p>
 * <ul>
 *   <li>MAGIC_CORNER_COMFORT / MAGIC_CORNER_STANDARD - Blum/Hettich style pull-out shelves</li>
 *   <li>CAROUSEL_270 - 270° rotating carousel</li>
 *   <li>CAROUSEL_360 - 360° rotating carousel</li>
 *   <li>LE_MANS_I / LE_MANS_II - Le Mans (kidney-shaped) pull-out shelves</li>
 * </ul>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class CornerMechanismComponent extends ComponentDto {

    /**
     * The mechanism model code (e.g., MAGIC_CORNER_COMFORT, CAROUSEL_270). Used for price lookup in component_variant
     * table.
     */
    private String mechanismModel;

    /**
     * Width of the cabinet (for size-based pricing if needed).
     */
    private int cabinetWidthA;

    /**
     * Width B of the corner cabinet. Nullable — null for Type B (blind/rectangular) corner cabinets.
     */
    private Integer cabinetWidthB;

    @Override
    public ComponentDto copy() {
        return this.toBuilder().build();
    }
}
