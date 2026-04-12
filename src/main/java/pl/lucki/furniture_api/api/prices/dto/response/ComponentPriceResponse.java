package pl.lucki.furniture_api.api.prices.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User-facing component variant price entry. Combines component variant data with its current price.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComponentPriceResponse {

    private Long id;
    private Long componentId;
    private String componentCode;
    /**
     * Translation key of the parent component (e.g. "COMPONENT.HINGE")
     */
    private String componentName;
    private String category;
    private String modelCode;
    private String additionalInfo;
    private String unit;
    private BigDecimal pricePerUnit;
    private boolean priceConfigured;
    private boolean componentActive;
    private boolean variantActive;
    private Long priceEntryId;
    private LocalDateTime updatedAt;
}
