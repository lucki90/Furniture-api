package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerResponse;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Podsumowanie kalkulacji dla pojedynczej ściany. Używane w odpowiedzi kalkulacji wielu ścian.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WallCalculationSummary {

    /**
     * Typ ściany.
     */
    private WallTypeEnum wallType;

    /**
     * Szerokość ściany w mm.
     */
    private int widthMm;

    /**
     * Wysokość ściany w mm.
     */
    private int heightMm;

    /**
     * Lista szafek z pozycjami i kosztami.
     */
    private List<CabinetSummary> cabinets;

    /**
     * Kalkulacja blatu dla tej ściany.
     */
    private CountertopResponse countertop;

    /**
     * Kalkulacja cokołu dla tej ściany.
     */
    private PlinthResponse plinth;

    /**
     * Lista blend (paneli wypełniających) dla tej ściany.
     */
    private List<FillerPanelResponse> fillerPanels;

    /**
     * Lista obudów bocznych dla tej ściany (po jednej per strona per szafka z obudową ≠ NONE).
     */
    private List<EnclosureResponse> enclosures;

    /**
     * Blenda górna (listwa nad szafkami wiszącymi). Może być podzielona na segmenty gdy łączna długość > 2800 mm.
     */
    private UpperFillerResponse upperFiller;

    // ============ Layout summary ============

    /**
     * Liczba szafek na tej ścianie.
     */
    private int cabinetCount;

    /**
     * Użyta szerokość (szafki dolne).
     */
    private int usedWidthBottom;

    /**
     * Pozostała szerokość (szafki dolne).
     */
    private int remainingWidthBottom;

    /**
     * Użyta szerokość (szafki górne).
     */
    private int usedWidthTop;

    /**
     * Pozostała szerokość (szafki górne).
     */
    private int remainingWidthTop;

    /**
     * Czy wszystkie szafki mieszczą się na tej ścianie.
     */
    private boolean fits;

    // ============ Cost summary ============

    /**
     * Koszt desek dla tej ściany.
     */
    private BigDecimal boardCost;

    /**
     * Koszt komponentów dla tej ściany (bez odpadu z cięcia płyt).
     */
    private BigDecimal componentCost;

    /**
     * Koszt odpadu z cięcia płyt dla tej ściany. W kalkulacji wielościennej projekt może liczyć odpad globalnie,
     * wtedy pole pozostaje równe zero.
     */
    private BigDecimal wasteCost;

    /**
     * Koszt pracy dla tej ściany.
     */
    private BigDecimal jobCost;

    /**
     * Koszt szafek (suma boardCost + componentCost + jobCost).
     */
    private BigDecimal cabinetsCost;

    /**
     * Koszt blatu.
     */
    private BigDecimal countertopCost;

    /**
     * Koszt cokołu.
     */
    private BigDecimal plinthCost;

    /**
     * Koszt blend.
     */
    private BigDecimal fillerPanelsCost;

    /**
     * Koszt obudów bocznych.
     */
    private BigDecimal enclosuresCost;

    /**
     * Koszt blendy górnej.
     */
    private BigDecimal upperFillerCost;

    /**
     * Całkowity koszt tej ściany (szafki + blat + cokół + blendy + obudowy + blenda górna).
     */
    private BigDecimal wallTotalCost;
}
