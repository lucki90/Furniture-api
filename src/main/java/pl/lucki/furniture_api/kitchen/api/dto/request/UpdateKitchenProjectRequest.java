package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;

/**
 * Request do aktualizacji istniejącego projektu kuchni.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateKitchenProjectRequest {

    @NotBlank(message = "Project name is required")
    @Size(max = 255, message = "Project name must be at most 255 characters")
    private String name;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    // ── Dane klienta (opcjonalne) ────────────────────────────────────────────

    @Size(max = 255, message = "Client name must be at most 255 characters")
    private String clientName;

    @Size(max = 50, message = "Client phone must be at most 50 characters")
    private String clientPhone;

    @Size(max = 255, message = "Client email must be at most 255 characters")
    private String clientEmail;

    private ProjectStatusEnum status;

    @NotEmpty(message = "At least one wall is required")
    @Valid
    private List<ProjectWallRequest> walls;

    // ============ Global project settings ============

    @Min(value = 80, message = "project.plinthHeight.min")
    @Max(value = 200, message = "project.plinthHeight.max")
    private Integer plinthHeightMm;

    @Min(value = 18, message = "project.countertopThickness.min")
    @Max(value = 80, message = "project.countertopThickness.max")
    private Integer countertopThicknessMm;

    @Min(value = 0, message = "project.upperFillerHeight.min")
    @Max(value = 150, message = "project.upperFillerHeight.max")
    private Integer upperFillerHeightMm;
}
