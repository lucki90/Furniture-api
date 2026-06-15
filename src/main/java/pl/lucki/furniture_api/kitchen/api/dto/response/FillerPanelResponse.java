package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelType;

/**
 * Response z kalkulacji pojedynczej blendy.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FillerPanelResponse {

    private FillerPanelType fillerType;
    private int widthMm;
    private int heightMm;
    private int thicknessMm;
    private int positionX;
    private int positionY;
    private String materialCode;
    private String colorCode;
    private String adjacentCabinetId;
    private boolean leftSide;
    private List<ComponentDto> components;
    private BigDecimal materialCost;
    private BigDecimal cuttingCost;
    private BigDecimal veneerCost;
    private BigDecimal componentsCost;
    private BigDecimal totalCost;
    private boolean materialPriceConfigured;
    private boolean cuttingPriceConfigured;
    private boolean veneerPriceConfigured;

    /**
     * False gdy przynajmniej jedna cena wymagana do kalkulacji nie istnieje w katalogu. Front pokazuje wtedy
     * ostrzeżenie o niekompletnej wycenie (toast w {@code KitchenPageComponent}).
     */
    private boolean pricingComplete;

    /**
     * Lista brakujących wpisów katalogu cen wykorzystanych przez kalkulację blendy.
     */
    private List<String> missingPriceEntries;
}
