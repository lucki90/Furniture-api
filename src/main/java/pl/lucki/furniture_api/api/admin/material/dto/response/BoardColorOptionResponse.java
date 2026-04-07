package pl.lucki.furniture_api.api.admin.material.dto.response;

/**
 * Lightweight response for color dropdowns — used by settings UI to populate
 * board color selects without loading full variant data.
 *
 * @param colorCode  Machine-readable color identifier stored in BoardVariantEntity and UserSettings (e.g. "WHITE")
 * @param colorName  Human-readable display name (e.g. "Biały")
 * @param colorHex   Hex color for swatch preview (e.g. "#FFFFFF"); may be null if not configured
 * @param varnished  True when this variant is a varnished (lakierowany) front
 */
public record BoardColorOptionResponse(
        String colorCode,
        String colorName,
        String colorHex,
        boolean varnished
) {}
