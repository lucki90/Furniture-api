package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.model.JobDto;

/**
 * Odpowiedź z kalkulacji projektu kuchni z wieloma ścianami. Zawiera szczegóły per ściana oraz zagregowane
 * podsumowanie.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MultiWallCalculateResponse {

    // ============ Per-wall details ============

    /**
     * Szczegóły kalkulacji dla każdej ściany.
     */
    private List<WallCalculationSummary> walls;

    // ============ Aggregated summary ============

    /**
     * Całkowita liczba ścian.
     */
    private int wallCount;

    /**
     * Całkowita liczba szafek we wszystkich ścianach.
     */
    private int totalCabinetCount;

    /**
     * Czy wszystkie szafki na wszystkich ścianach się mieszczą.
     */
    private boolean allFit;

    /**
     * Suma kosztów wszystkich desek.
     */
    private BigDecimal totalBoardCost;

    /**
     * Suma kosztów wszystkich komponentów (bez odpadu z cięcia płyt).
     */
    private BigDecimal totalComponentCost;

    /**
     * Suma kosztów odpadu z cięcia płyt. Odpad jest już wliczony w totalProjectCost, ale wydzielony tu dla prezentacji
     * UI. Dla kalkulacji wielościennych odpad liczony jest globalnie dla całego projektu.
     */
    private BigDecimal totalWasteCost;

    /**
     * Globalne pozycje odpadu z cięcia płyt dla całego projektu. Nie są duplikowane na poziomie pojedynczych szafek ani
     * ścian.
     */
    private Set<ComponentDto> globalWasteComponents;

    /**
     * Suma kosztów wszystkich prac.
     */
    private BigDecimal totalJobCost;

    /**
     * Globalne pozycje cięcia płyt dla całego projektu. Nie są duplikowane na poziomie pojedynczych szafek ani ścian.
     */
    private Set<JobDto> globalCuttingJobs;

    /**
     * Suma kosztów wszystkich obudów bocznych. Wliczona w totalProjectCost (przez wallTotalCost z każdej ściany).
     */
    private BigDecimal totalEnclosureCost;

    /**
     * Suma kosztów blend górnych (listwy nad szafkami wiszącymi).
     */
    private BigDecimal totalUpperFillerCost;

    /**
     * Całkowity koszt projektu (wszystkie ściany, z odpadem, z obudowami, z blendą górną). Równanie: totalBoardCost +
     * totalComponentCost + totalWasteCost + totalJobCost + totalEnclosureCost + totalUpperFillerCost +
     * totalCornerCountertopCost ≈ totalProjectCost.
     */
    private BigDecimal totalProjectCost;

    // ============ Corner countertops (Faza 13.1) ============

    /**
     * Połączenia blatów w narożnikach (kuchnie L i U), po jednym na narożnik wyznaczony z typów ścian. Kwadrat
     * narożny jest częścią blatu ściany-właściciela, więc połączenie nie ma własnego materiału. Null = projekt bez
     * narożników.
     */
    private List<CornerCountertopResponse> cornerCountertops;

    /**
     * Suma kosztów połączeń blatów w narożnikach; wliczona do {@link #totalProjectCost}.
     */
    private BigDecimal totalCornerCountertopCost;

    // ============ Island warnings (Faza 13.4) ============

    /**
     * Soft warnings dotyczące wyspy kuchennej: AGD (zlew/płyta/zmywarka), clearance od ścian. Lista kluczy i18n (np.
     * {@code warning.island.sink.plumbing}). Null lub pusta lista = brak wyspy lub brak warningów. Nie blokuje
     * zapisu/kalkulacji — tylko informacja dla użytkownika.
     */
    private List<String> islandWarnings;

    // ============ Layout warnings (narożniki, Faza 20.4) ============

    /**
     * Ostrzeżenia układu narożników ({@code warning.corner.*}) z argumentami do komunikatu. Null = brak ostrzeżeń.
     * Kolizje szafek w narożniku nie trafiają tutaj — są błędem kalkulacji (HTTP 422).
     */
    private List<LayoutWarningResponse> layoutWarnings;
}
