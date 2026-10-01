package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopEdgeType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CountertopResponse {

    private boolean enabled;
    private int totalLengthMm;
    private int depthMm;
    private Integer frontOverhangMm;
    private Integer backOverhangMm;
    private Integer leftOverhangMm;
    private Integer rightOverhangMm;
    private Integer manualLengthMm;
    private int thicknessMm;
    private Integer maxBaseCorpusHeightMm;
    private Integer computedCountertopHeightMm;
    private CountertopMaterialType materialType;
    private String colorCode;
    private CountertopJointType jointType;
    private CountertopEdgeType frontEdgeType;
    private CountertopEdgeType leftEdgeType;
    private CountertopEdgeType rightEdgeType;
    private CountertopEdgeType backEdgeType;

    /**
     * Zapisane połączenie blatów w narożniku, w którym ta ściana jest ścianą boczną. Odtwarzane przy odczycie
     * projektu; {@code null} — ustawienia domyślne.
     */
    private CornerJointResponse cornerJoint;
    private BigDecimal islandSurfaceM2;

    /**
     * Lista segmentów blatu. Blat może być podzielony na wiele segmentów.
     */
    private List<CountertopSegmentResponse> segments;
    private int segmentCount;
    private boolean wasSplit;
    private String splitReason;
    private List<ComponentDto> components;
    private BigDecimal totalMaterialCost;
    private BigDecimal totalCuttingCost;
    private BigDecimal totalEdgingCost;
    private BigDecimal totalComponentsCost;
    private BigDecimal totalCost;

    /**
     * False gdy przynajmniej jedna cena wymagana do kalkulacji nie istnieje w katalogu. Front pokazuje wtedy
     * ostrzeżenie o niekompletnej wycenie (toast w {@code KitchenPageComponent}).
     */
    private boolean pricingComplete;

    private List<String> missingPriceEntries;
}
