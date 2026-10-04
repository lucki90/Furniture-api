package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Zapis własnego presetu z szafki projektu. Pozycja, materiały, nazwa i identyfikator szafki są pomijane.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCabinetPresetRequest {

    @NotBlank(message = "Preset name is required")
    @Size(max = 100, message = "Preset name must be at most 100 characters")
    private String name;

    @NotNull
    @Valid
    private ProjectCabinetRequest cabinet;
}
