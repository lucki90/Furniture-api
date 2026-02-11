package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * DTO for wall details including dimensions and cabinet placements.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WallDetailResponse {

    private Long id;
    private WallTypeEnum wallType;
    private int widthMm;
    private int heightMm;
    private BigDecimal wallCost;

    // Cabinet placements on this wall
    private List<CabinetPlacementResponse> cabinets;

    // Summary
    private int cabinetCount;
    private int usedWidthMm;
    private int remainingWidthMm;
}
