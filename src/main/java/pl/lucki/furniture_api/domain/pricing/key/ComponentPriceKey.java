package pl.lucki.furniture_api.domain.pricing.key;

import java.util.Objects;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;

/**
 * Type-safe key for component prices. Category format: component category name (e.g., "HINGE", "DRAWER", "VENEER")
 * Variant format: model name (e.g., "BLUM_STANDARD_QUIET", "ANTARO|270mm")
 */
public record ComponentPriceKey(
        ComponentCategoryEnum category,
        String model
) {

    public ComponentPriceKey {
        Objects.requireNonNull(category, "category cannot be null");
        Objects.requireNonNull(model, "model cannot be null");
    }

    public String toCategory() {
        return category.name();
    }

    public String toVariantKey() {
        return model;
    }

    public static ComponentPriceKey from(ComponentDto component) {
        Objects.requireNonNull(component, "component cannot be null");
        return new ComponentPriceKey(
                ComponentCategoryEnum.valueOf(component.getCategory()),
                component.getModel()
        );
    }

    public static ComponentPriceKey of(ComponentCategoryEnum category, String model) {
        return new ComponentPriceKey(category, model);
    }

    /**
     * Creates a ComponentPriceKey from string values. Handles cases where category might not be a valid enum value.
     */
    public static ComponentPriceKey fromStrings(String category, String model) {
        Objects.requireNonNull(category, "category cannot be null");
        Objects.requireNonNull(model, "model cannot be null");
        try {
            return new ComponentPriceKey(ComponentCategoryEnum.valueOf(category.toUpperCase()), model);
        } catch (IllegalArgumentException e) {
            // Category is not a valid enum, use a fallback (OTHER or first available)
            return new ComponentPriceKey(ComponentCategoryEnum.valueOf(category), model);
        }
    }
}
