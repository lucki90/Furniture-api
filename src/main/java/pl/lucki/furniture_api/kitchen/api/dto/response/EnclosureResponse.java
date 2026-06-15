package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureType;

/**
 * Response z kalkulacji obudowy bocznej dla jednej strony jednej szafki.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnclosureResponse {

    private String cabinetId;
    private boolean leftSide;
    private EnclosureType enclosureType;
    private List<EnclosureBoardDto> boards;
    private BigDecimal materialCost;
    private BigDecimal cuttingCost;
    private BigDecimal totalCost;
    private boolean materialPriceConfigured;
    private boolean cuttingPriceConfigured;

    /**
     * False gdy przynajmniej jedna cena wymagana do kalkulacji nie istnieje w katalogu. Front pokazuje wtedy
     * ostrzeżenie o niekompletnej wycenie (toast w {@code KitchenPageComponent}).
     */
    private boolean pricingComplete;

    private List<String> missingPriceEntries;
}
