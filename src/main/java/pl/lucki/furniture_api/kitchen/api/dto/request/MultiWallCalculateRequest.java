package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do kalkulacji projektu kuchni z wieloma ścianami.
 * Nie wymaga nazwy projektu - służy tylko do kalkulacji bez zapisu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MultiWallCalculateRequest {

    @NotEmpty(message = "At least one wall is required")
    @Valid
    private List<ProjectWallRequest> walls;
}
