package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopEdgeType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountertopSegmentResponse {

    private int segmentIndex;
    private int lengthMm;
    private int depthMm;
    private int thicknessMm;
    private CountertopMaterialType materialType;
    private String colorCode;
    private int positionX;
    private int positionY;
    private CountertopJointType leftJointType;
    private CountertopJointType rightJointType;
    private CountertopEdgeType frontEdgeType;
    private CountertopEdgeType leftEdgeType;
    private CountertopEdgeType rightEdgeType;
    private CountertopEdgeType backEdgeType;
    private boolean hasUserNotice;
    private String userNoticeKey;
    private BigDecimal materialCost;
    private BigDecimal cuttingCost;
    private BigDecimal edgingCost;
    private BigDecimal totalCost;
    private boolean materialPriceConfigured;
    private boolean cuttingPriceConfigured;
    private boolean edgingPriceConfigured;
}
