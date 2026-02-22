package pl.lucki.furniture_api.api.admin.material.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z danymi wariantu komponentu dla panelu administracyjnego.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComponentVariantAdminResponse {

    private Long id;
    private Long componentId;
    private String componentCode;
    private String componentCategory;
    private String modelCode;
    private String additionalInfo;
    private Long priceEntryId;
    private BigDecimal currentPrice;
    private String translationKey;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
