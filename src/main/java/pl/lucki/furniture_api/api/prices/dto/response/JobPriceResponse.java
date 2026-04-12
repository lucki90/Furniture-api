package pl.lucki.furniture_api.api.prices.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User-facing job variant price entry. Combines job variant data with its current price.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPriceResponse {

    private Long id;
    private Long jobId;
    private String jobCode;
    /**
     * Translation key of the parent job (e.g. "JOB.BOARD_CUTTING").
     */
    private String jobName;
    private String jobCategory;
    private String variantCode;
    private String unit;
    /**
     * Optional thickness threshold — relevant for board-cutting variants.
     */
    private Integer thicknessThresholdMm;
    private BigDecimal pricePerUnit;
    private boolean priceConfigured;
    private boolean jobActive;
    private boolean variantActive;
    private Long priceEntryId;
    private LocalDateTime updatedAt;
}
