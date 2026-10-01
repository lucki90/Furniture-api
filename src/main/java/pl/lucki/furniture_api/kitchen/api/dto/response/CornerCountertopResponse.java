package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopJointType;

/**
 * Połączenie blatów dwóch ścian w narożniku.
 *
 * <p>Kwadrat narożny {@code depthA × depthB} należy do blatu ściany-właściciela ({@link #ownerWallIndex}), który
 * przechodzi przez narożnik; blat ściany dostawionej kończy się na jego krawędzi. Dlatego narożnik nie ma własnego
 * materiału — wynik opisuje miejsce i sposób łączenia oraz komponenty łączące. Wymiary służą wizualizacji połączenia.
 * Gdy blaty w narożniku się nie łączą, wymiary, koszty i komponenty są zerowe.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CornerCountertopResponse {

    /**
     * Indeks ściany A (poziomej) w tablicy walls[] requesta.
     */
    private int wallAIndex;

    /**
     * Indeks ściany B (pionowej — LEFT lub RIGHT) w tablicy walls[] requesta.
     */
    private int wallBIndex;

    /**
     * Indeks ściany, której blat przechodzi przez narożnik; {@code null}, gdy blaty w narożniku się nie łączą.
     */
    private Integer ownerWallIndex;

    /**
     * Szerokość narożnego segmentu = głębokość blatu ściany B (depthB). Zazwyczaj ~600mm.
     */
    private int cornerWidthMm;

    /**
     * Głębokość narożnego segmentu = głębokość blatu ściany A (depthA). Zazwyczaj ~600mm.
     */
    private int cornerDepthMm;

    /**
     * Grubość blatu (mm) — taka sama jak blat obu ścian.
     */
    private int thicknessMm;

    /**
     * Typ łączenia (domyślnie MITER_JOINT).
     */
    private CountertopJointType jointType;

    /**
     * Koszt materiału narożnika — zawsze 0, bo kwadrat narożny jest częścią blatu ściany-właściciela.
     */
    private BigDecimal materialCost;

    /**
     * Koszt komponentów łączących (śruby, łączniki).
     */
    private BigDecimal jointCost;

    /**
     * Łączny koszt połączenia (materialCost + jointCost).
     */
    private BigDecimal totalCost;

    /**
     * Komponenty łączące (śruby Confirmat, łączniki blatowe).
     */
    private List<ComponentDto> components;

    /**
     * Czy ceny były kompletne? Połączenie nie wymaga wpisu cenowego materiału.
     */
    private boolean pricingComplete;

    /**
     * Lista brakujących kluczy cenowych (gdy pricingComplete=false).
     */
    private List<String> missingPriceEntries;
}
