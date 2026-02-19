package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

/**
 * DTO for cabinet placement details on a wall.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CabinetPlacementResponse {

    private Long id;
    private String cabinetId; // Client-side ID
    private KitchenCabinetTypeEnum cabinetType;

    // Position on wall
    private int positionX;
    private int positionY;

    // Dimensions
    private int widthMm;
    private int heightMm;
    private int depthMm;

    // Materials
    private String boxMaterialCode;
    private int boxThicknessMm;
    private String boxColorCode;
    private String frontMaterialCode;
    private Integer frontThicknessMm;
    private String frontColorCode;

    // Opening
    private String openingType;

    // Additional configuration - drawers
    private Integer drawerQuantity;
    private String drawerModel;
    private Integer shelfQuantity;

    // Additional configuration - corner cabinet
    private Integer cornerWidthA;
    private Integer cornerWidthB;
    private String cornerMechanism;
    private Integer cornerShelfQuantity;
    private Boolean isUpperCorner;

    // Additional configuration - tall cabinet segments
    private List<SegmentRequest> segments;

    // Costs
    private BigDecimal boardsCost;
    private BigDecimal componentsCost;
    private BigDecimal jobsCost;
    private BigDecimal totalCost;

    private int displayOrder;
}
