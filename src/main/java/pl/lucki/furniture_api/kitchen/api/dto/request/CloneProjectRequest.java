package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request do sklonowania istniejącego projektu kuchni. Nazwa jest opcjonalna — gdy pusta, backend stosuje prefiks
 * "Kopia — ".
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CloneProjectRequest {

    @Size(max = 255, message = "Project name must be at most 255 characters")
    private String name;

    /** Wersja źródła do sklonowania (z historii projektu); {@code null} — bieżący stan projektu. */
    private Integer fromVersion;

    public CloneProjectRequest(String name) {
        this.name = name;
    }
}
