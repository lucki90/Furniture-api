package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;

/**
 * DTO for full kitchen project details including walls and cabinets.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenProjectDetailResponse {

    private Long id;
    private String name;
    private String description;
    private String clientName;
    private String clientPhone;
    private String clientEmail;
    private ProjectStatusEnum status;
    private Integer version;

    // Dozwolone przejscia statusu z aktualnego stanu
    private Set<ProjectStatusEnum> allowedTransitions;

    // Aggregated costs
    private BigDecimal totalCost;
    private BigDecimal totalBoardsCost;
    private BigDecimal totalComponentsCost;
    private BigDecimal totalJobsCost;

    // Global project settings
    private Integer plinthHeightMm;
    private Integer countertopThicknessMm;
    private Integer upperFillerHeightMm;

    // Room dimensions (optional — for island clearance validation)
    private Integer roomWidthMm;
    private Integer roomDepthMm;

    /**
     * Nadpisanie kierunku słoja w projekcie (fronty, boki, płyty poziome). Puste pole — ustawienie użytkownika;
     * rozstrzyga {@code GrainDirectionResolver}.
     */
    private GrainDirections grainDirections;

    // Walls with cabinets
    private List<WallDetailResponse> walls;

    // Workflow timestamps
    private LocalDateTime offerSentAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime productionStartedAt;
    private LocalDateTime installationStartedAt;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;

    // Metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
