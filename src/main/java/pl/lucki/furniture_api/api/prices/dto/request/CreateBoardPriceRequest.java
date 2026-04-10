package pl.lucki.furniture_api.api.prices.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBoardPriceRequest {

    @NotBlank
    @Size(max = 50)
    private String materialCode;

    @NotNull
    @Min(1)
    @Max(50)
    private Integer thicknessMm;

    @NotBlank
    @Size(max = 100)
    private String colorCode;

    @Size(max = 200)
    private String colorName;

    /**
     * Format: #RRGGBB. Opcjonalny — do podglądu koloru w UI.
     */
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Kolor hex musi być w formacie #RRGGBB")
    private String colorHex;

    private boolean varnished;

    @NotNull
    @DecimalMin("0.01")
    @DecimalMax("99999.99")
    private BigDecimal pricePerM2;
}
