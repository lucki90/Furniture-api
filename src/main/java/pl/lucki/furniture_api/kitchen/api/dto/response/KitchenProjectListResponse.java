package pl.lucki.furniture_api.kitchen.api.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;

/**
 * DTO for listing kitchen projects (without full details).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenProjectListResponse {

    private Long id;
    private String name;
    private String description;
    private ProjectStatusEnum status;
    private BigDecimal totalCost;
    private int wallCount;
    private int cabinetCount;
    private Integer version;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}
