package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpperFillerSegmentDto {

    private int segmentIndex;
    private int positionX;
    private int lengthMm;
    private int heightMm;
    private boolean requiresJoint;
    private BigDecimal materialCost;
    private BigDecimal cuttingCost;
    private BigDecimal totalCost;
    private boolean materialPriceConfigured;
    private boolean cuttingPriceConfigured;
}
