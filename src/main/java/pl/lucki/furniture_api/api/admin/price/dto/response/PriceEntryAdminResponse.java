package pl.lucki.furniture_api.api.admin.price.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z danymi pozycji cenowej dla panelu administracyjnego.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceEntryAdminResponse {

    private Long id;
    private String name;
    private String description;
    private String unit;
    private String currency;
    private BigDecimal currentPrice;
    private String sourceUrl;
    private String urlSelector;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
