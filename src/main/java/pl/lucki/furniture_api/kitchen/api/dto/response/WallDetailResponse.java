package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.IslandAdjacentSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * DTO for wall details including dimensions, cabinet placements, countertop, plinth and filler panels.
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

    // Countertop (blat)
    private CountertopResponse countertop;

    // Plinth (cokół)
    private PlinthResponse plinth;

    // Filler panels (blendy)
    private List<FillerPanelResponse> fillerPanels;

    // Island-specific fields (only when wallType == ISLAND)
    private Integer islandDepthMm;
    private IslandAdjacentSideEnum adjacentToWall;
    private Boolean leftSidePanelEnabled;
    private Boolean rightSidePanelEnabled;
    private Boolean backBlendaEnabled;

    // Summary
    private int cabinetCount;
    private int usedWidthMm;
    private int remainingWidthMm;

    // Cost breakdown
    private BigDecimal cabinetsCost;
    private BigDecimal countertopCost;
    private BigDecimal plinthCost;
    private BigDecimal fillerPanelsCost;
}
