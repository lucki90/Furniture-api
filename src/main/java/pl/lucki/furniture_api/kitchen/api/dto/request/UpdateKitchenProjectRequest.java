package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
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

    private ProjectStatusEnum status;

    @NotEmpty(message = "At least one wall is required")
    @Valid
    private List<ProjectWallRequest> walls;
}
