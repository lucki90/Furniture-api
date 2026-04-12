package pl.lucki.furniture_api.api.prices.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User-facing board price entry. Combines board variant data with its current price and source info.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardPriceResponse {

    private Long id;
    private String materialCode;
    private String materialName;
    private Integer thicknessMm;
    private String colorCode;
    private String colorName;

    /**
     * Hex color for UI swatch preview (Option A). Format: #RRGGBB.
     * TODO Option C: replace with thumbnailUrl for image preview.
     */
    private String colorHex;

    private boolean varnished;
    private boolean materialActive;
    private BigDecimal pricePerM2;
    private boolean priceConfigured;

    /**
     * Price source: OWN (user's own price), GLOBAL (system/admin price).
     */
    private String source;

    private Long priceEntryId;
    private LocalDateTime updatedAt;
}
