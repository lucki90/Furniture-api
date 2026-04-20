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
 * Wynik kalkulacji narożnego segmentu blatu łączącego dwie ściany.
 *
 * <p>Narożnik to kwadratowy (lub prostokątny) fragment blatu w miejscu styku dwóch ścian,
 * pocięty po przekątnej pod kątem 45° (miter joint). Dwa trójkąty z cięcia trafiają do ściany A i ściany B.</p>
 *
 * <pre>
 *   depthA × depthB  (np. 600×600mm)
 *   ┌───────┐
 *   │╲  B   │
 *   │  ╲    │
 *   │ A  ╲  │
 *   └───────┘
 *   ^ miter line (cięcie 45°)
 * </pre>
 * <p>
 * TODO 13.1: Uzupełnić o segmenty cięcia, koszty oklejenia krawędzi narożnika, obliczenia
 *            materiałowe (aktualnie zwraca zera — implementacja w zadaniu 13.1).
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
     * Koszt materiału narożnego segmentu blatu.
     */
    private BigDecimal materialCost;

    /**
     * Koszt komponentów łączących (śruby, łączniki).
     */
    private BigDecimal jointCost;

    /**
     * Łączny koszt (materialCost + jointCost).
     */
    private BigDecimal totalCost;

    /**
     * Komponenty łączące (śruby Confirmat, łączniki blatowe).
     */
    private List<ComponentDto> components;

    /**
     * Czy ceny były kompletne? false = brakuje wpisu cenowego dla materiału blatu.
     */
    private boolean pricingComplete;

    /**
     * Lista brakujących kluczy cenowych (gdy pricingComplete=false).
     */
    private List<String> missingPriceEntries;
}
