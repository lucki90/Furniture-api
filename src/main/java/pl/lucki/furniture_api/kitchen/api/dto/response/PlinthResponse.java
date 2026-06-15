package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.plinth.FeetType;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthMaterialType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlinthResponse {

    private boolean enabled;
    private FeetType feetType;
    private int feetHeightMm;
    private int plinthHeightMm;
    private int totalLengthMm;
    private PlinthMaterialType materialType;
    private String colorCode;
    private int setbackMm;
    private List<PlinthSegmentResponse> segments;
    private int segmentCount;
    private boolean wasSplit;
    private String splitReason;
    private List<ComponentDto> components;
    private int totalFeetCount;
    private int totalMountingClipCount;
    private BigDecimal totalMaterialCost;
    private BigDecimal totalCuttingCost;
    private BigDecimal totalComponentsCost;
    private BigDecimal totalCost;

    /**
     * False gdy przynajmniej jedna cena wymagana do kalkulacji nie istnieje w katalogu. Front pokazuje wtedy
     * ostrzeżenie o niekompletnej wycenie (toast w {@code KitchenPageComponent}).
     */
    private boolean pricingComplete;

    private List<String> missingPriceEntries;
}
