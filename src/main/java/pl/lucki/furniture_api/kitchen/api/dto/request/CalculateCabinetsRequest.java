package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Przeliczenie listy szafek z kontraktu projektu (np. masowa zmiana) — każda osobno. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalculateCabinetsRequest {

    public static final int MAX_CABINETS = 200;

    @NotEmpty(message = "Cabinets are required")
    @Size(max = MAX_CABINETS, message = "At most 200 cabinets can be calculated at once")
    @Valid
    private List<ProjectCabinetRequest> cabinets;
}
