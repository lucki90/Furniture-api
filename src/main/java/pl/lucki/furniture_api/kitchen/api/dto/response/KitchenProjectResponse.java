package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerResponse;

/**
 * Odpowiedź z kalkulacji całego projektu kuchni. Zawiera layout szafek oraz podsumowanie kosztów.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenProjectResponse {

    private WallSummary wall;
    private List<CabinetSummary> cabinets;
    private CountertopResponse countertop;
    private PlinthResponse plinth;
    private List<FillerPanelResponse> fillerPanels;
    private List<EnclosureResponse> enclosures;
    private UpperFillerResponse upperFiller;

    private int usedWidthBottom;
    private int remainingWidthBottom;
    private int usedWidthTop;
    private int remainingWidthTop;
    private boolean fits;

    private BigDecimal totalBoardCost;
    private BigDecimal totalComponentCost;
    private BigDecimal totalJobCost;
    private BigDecimal totalWasteCost;
    private BigDecimal totalCountertopCost;
    private BigDecimal totalPlinthCost;
    private BigDecimal totalFillerPanelsCost;
    private BigDecimal totalEnclosuresCost;
    private BigDecimal totalUpperFillerCost;
    private BigDecimal totalProjectCost;
}
