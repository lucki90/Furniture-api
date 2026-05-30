package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.model.JobDto;

/**
 * Podsumowanie pojedynczej szafki w projekcie. Zawiera pozycję, wymiary, szczegóły kalkulacji i koszty.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CabinetSummary {

    // ============ Identyfikacja ============

    /**
     * ID szafki (z requestu).
     */
    private String cabinetId;

    /**
     * Typ szafki kuchennej.
     */
    private String kitchenCabinetType;

    /**
     * Mechanizm narożnika (np. MAGIC_CORNER_COMFORT, LE_MANS_I) — tylko CORNER_CABINET.
     * Null dla pozostałych typów. Używane do auto-uwag BOM/Excel (§13 doc narożnikowego).
     */
    private String cornerMechanism;

    // ============ Pozycja i wymiary ============

    /**
     * Pozycja X od lewej krawędzi ściany (w mm).
     */
    private int positionX;

    /**
     * Pozycja Y od podłogi (w mm).
     */
    private int positionY;

    /**
     * Szerokość szafki (w mm).
     */
    private int width;

    /**
     * Wysokość szafki (w mm).
     */
    private int height;

    /**
     * Głębokość szafki (w mm).
     */
    private int depth;
    /**
     * Zewnętrzna szerokość lewej obudowy (w mm). 0 gdy brak obudowy.
     */
    private int enclosureLeftOuterWidthMm;
    /**
     * Zewnętrzna szerokość prawej obudowy (w mm). 0 gdy brak obudowy.
     */
    private int enclosureRightOuterWidthMm;

    // ============ Szczegóły kalkulacji ============

    /**
     * Deski do rozcięcia.
     */
    private Set<BoardDto> boards;

    /**
     * Komponenty (zawiasy, prowadnice, itp.).
     */
    private Set<ComponentDto> components;

    /**
     * Prace (cięcie, montaż, itp.).
     */
    private Set<JobDto> jobs;

    // ============ Koszty ============

    private BigDecimal boardCost;
    /**
     * Koszt komponentów (bez odpadu z cięcia płyt).
     */
    private BigDecimal componentCost;
    /**
     * Koszt odpadu z cięcia płyt (wydzielony z komponentów). W kalkulacji wielościennej może zostać wyzerowany, jeśli
     * odpad jest agregowany globalnie dla całego projektu.
     */
    private BigDecimal wasteCost;
    private BigDecimal jobCost;
    /**
     * Koszt całkowity (boardCost + componentCost + wasteCost + jobCost).
     */
    private BigDecimal totalCost;
}
