package pl.lucki.furniture_api.api.prices.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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
public class UpdateBoardPriceRequest {

    @NotNull
    @DecimalMin("0.01")
    @DecimalMax("99999.99")
    private BigDecimal pricePerM2;

    @Size(max = 200)
    private String colorName;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Kolor hex musi być w formacie #RRGGBB")
    private String colorHex;
}
