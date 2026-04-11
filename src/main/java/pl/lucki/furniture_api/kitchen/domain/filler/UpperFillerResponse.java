package pl.lucki.furniture_api.kitchen.domain.filler;

import java.math.BigDecimal;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpperFillerResponse {

    private boolean enabled;
    private int totalLengthMm;
    private int heightMm;
    private int segmentCount;
    private boolean wasSplit;
    private List<UpperFillerSegmentDto> segments;
    private BigDecimal totalCost;

    /**
     * False gdy przynajmniej jedna cena wymagana do kalkulacji nie istnieje w katalogu.
     * TODO(frontend): pokazać użytkownikowi ostrzeżenie o niekompletnej wycenie.
     */
    private boolean pricingComplete;

    private List<String> missingPriceEntries;
}
