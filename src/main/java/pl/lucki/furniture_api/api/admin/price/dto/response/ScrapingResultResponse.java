package pl.lucki.furniture_api.api.admin.price.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z wynikiem scrapingu ceny.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScrapingResultResponse {

    private Long priceEntryId;
    private String priceEntryName;
    private boolean success;
    private BigDecimal previousPrice;
    private BigDecimal newPrice;
    private BigDecimal priceDifference;
    private String errorMessage;
    private LocalDateTime scrapedAt;
}
