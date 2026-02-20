package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;

/**
 * Request do zmiany statusu projektu.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeProjectStatusRequest {

    @NotNull(message = "Status is required")
    private ProjectStatusEnum status;
}
