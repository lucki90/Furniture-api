package pl.lucki.furniture_api.domain.pricing.key;

import java.util.Map;
import java.util.Objects;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

/**
 * Type-safe key for board prices. Category format: MATERIAL_THICKNESS (e.g., "CHIPBOARD_16", "MDF_18") Variant format:
 * color_varnished (e.g., "WHITE_false", "BLACK_true")
 */
public record BoardPriceKey(
        String material,
        int thickness,
        String color,
        boolean varnished
) {

    public BoardPriceKey {
        Objects.requireNonNull(material, "material cannot be null");
        if (material.isBlank()) {
            throw new BaseValidationException(
                    "ex.validation.board.price.key.material.blank",
                    "material cannot be blank");
        }
        Objects.requireNonNull(color, "color cannot be null");
        if (color.isBlank()) {
            throw new BaseValidationException(
                    "ex.validation.board.price.key.color.blank",
                    "color cannot be blank");
        }
        if (thickness <= 0) {
            throw new BaseValidationException(
                    "ex.validation.board.price.key.thickness.positive",
                    "thickness must be positive",
                    Map.of("thickness", String.valueOf(thickness)));
        }
    }

    public String toCategory() {
        return material + "_" + thickness;
    }

    public String toVariantKey() {
        return color + "_" + varnished;
    }

    public static BoardPriceKey from(BoardDto board) {
        Objects.requireNonNull(board, "board cannot be null");
        return new BoardPriceKey(
                board.getMaterial(),
                board.getBoardThickness(),
                board.getColor(),
                board.isVarnished()
        );
    }
}
