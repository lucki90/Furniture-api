package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;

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
    private ProjectStatusEnum status;
    private Integer version;

    // Aggregated costs
    private BigDecimal totalCost;
    private BigDecimal totalBoardsCost;
    private BigDecimal totalComponentsCost;
    private BigDecimal totalJobsCost;

    // Walls with cabinets
    private List<WallDetailResponse> walls;

    // Metadata
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
