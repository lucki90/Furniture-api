package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do kalkulacji całego projektu kuchni. Zawiera wymiary ściany oraz listę szafek z ich placementem.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KitchenProjectRequest {

    @NotNull(message = "Wall configuration is required")
    @Valid
    private KitchenWallRequest wall;

    @NotEmpty(message = "At least one cabinet is required")
    @Valid
    private List<ProjectCabinetRequest> cabinets;
}
