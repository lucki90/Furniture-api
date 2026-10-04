package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Zmiana nazwy własnego presetu szafki. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RenameCabinetPresetRequest {

    @NotBlank(message = "Preset name is required")
    @Size(max = 100, message = "Preset name must be at most 100 characters")
    private String name;
}
