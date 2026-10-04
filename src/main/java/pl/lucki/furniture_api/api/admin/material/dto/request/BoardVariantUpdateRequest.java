package pl.lucki.furniture_api.api.admin.material.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do aktualizacji wariantu płyty.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardVariantUpdateRequest {

    @Min(value = 2, message = "Thickness must be at least 2 mm")
    @Max(value = 50, message = "Thickness must be at most 50 mm")
    private Integer thicknessMm;

    // null/pominięte = brak zmiany; podane musi zawierać znak niebędący białym znakiem (null jest pomijany przez @Pattern)
    @Pattern(regexp = "(?s)(?U).*\\S.*", message = "ex.board.variant.color.code.blank")
    @Size(max = 100, message = "Color code must be at most 100 characters")
    private String colorCode;

    @Size(max = 200, message = "Color name must be at most 200 characters")
    private String colorName;

    @Size(max = 7, message = "Color hex must be at most 7 characters")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "ex.board.variant.color.hex.invalid")
    private String colorHex;

    private Boolean varnished;

    @DecimalMin(value = "0.0", message = "Density must be positive")
    private BigDecimal densityKgDm3;

    /**
     * Aktualizacja ceny — backend aktualizuje istniejący price_entry.
     */
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal currentPrice;

    @Size(max = 255, message = "Translation key must be at most 255 characters")
    private String translationKey;

    private Boolean active;
}
