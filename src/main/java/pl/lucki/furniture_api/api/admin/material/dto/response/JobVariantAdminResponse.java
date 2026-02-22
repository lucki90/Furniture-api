package pl.lucki.furniture_api.api.admin.material.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z danymi wariantu pracy dla panelu administracyjnego.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobVariantAdminResponse {

    private Long id;
    private Long jobId;
    private String jobCode;
    private String jobCategory;
    private String variantCode;
    private String unit;
    private Long materialId;
    private Integer thicknessThresholdMm;
    private Long priceEntryId;
    private BigDecimal currentPrice;
    private String translationKey;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
