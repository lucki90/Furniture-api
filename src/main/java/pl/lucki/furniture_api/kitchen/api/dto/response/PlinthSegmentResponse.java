package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthMaterialType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlinthSegmentResponse {

    private int segmentIndex;
    private int lengthMm;
    private int heightMm;
    private PlinthMaterialType materialType;
    private String colorCode;
    private int positionX;
    private int setbackMm;
    private boolean requiresJoint;
    private String startCabinetId;
    private String endCabinetId;
    private int mountingClipCount;
    private BigDecimal materialCost;
    private BigDecimal cuttingCost;
    private BigDecimal totalCost;
    private boolean materialPriceConfigured;
    private boolean cuttingPriceConfigured;
}
