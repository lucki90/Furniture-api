package pl.lucki.furniture_api.api.admin.price.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pojedynczy wpis w historii cen.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceHistoryItemResponse {

    private Long id;
    private BigDecimal price;
    private String source;
    private LocalDateTime recordedAt;
}
