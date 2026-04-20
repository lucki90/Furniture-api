package pl.lucki.furniture_api.domain.pricing.key;

import java.util.Objects;
import pl.lucki.furniture_api.domain.component.ComponentCategoryEnum;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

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
        if (model.isBlank()) {
            throw new BaseValidationException(
                    "ex.validation.component.price.key.model.blank",
                    "model cannot be blank");
        }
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
     * Creates a ComponentPriceKey from string values using case-insensitive enum lookup.
     */
    public static ComponentPriceKey fromStrings(String category, String model) {
        Objects.requireNonNull(category, "category cannot be null");
        Objects.requireNonNull(model, "model cannot be null");
        if (category.isBlank()) {
            throw new BaseValidationException(
                    "ex.validation.component.price.key.category.blank",
                    "category cannot be blank");
        }
        try {
            return new ComponentPriceKey(ComponentCategoryEnum.valueOf(category.trim().toUpperCase()), model);
        } catch (IllegalArgumentException e) {
            throw new BaseValidationException(
                    "ex.validation.component.price.key.category.invalid",
                    "Unknown component category for price key: " + category,
                    e);
        }
    }

    public String toCategory() {
        return category.name();
    }

    public String toVariantKey() {
        return model;
    }
}
