package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Request dla pojedynczej ściany w projekcie kuchni.
 * Zawiera typ ściany, wymiary, szafki oraz konfigurację blatu i cokołu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectWallRequest {

    @NotNull(message = "Wall type is required")
    private WallTypeEnum wallType;

    @Min(value = 500, message = "Wall width must be at least 500mm")
    @Max(value = 10000, message = "Wall width must be at most 10000mm")
    private int widthMm;

    @Min(value = 1500, message = "Wall height must be at least 1500mm")
    @Max(value = 3500, message = "Wall height must be at most 3500mm")
    private int heightMm;

    @Valid
    private List<ProjectCabinetRequest> cabinets;

    /**
     * Konfiguracja blatu dla tej ściany.
     * Jeśli null - używane są wartości domyślne (blat włączony, laminat 38mm).
     */
    @Valid
    private CountertopRequest countertop;

    /**
     * Konfiguracja cokołu dla tej ściany.
     * Jeśli null - używane są wartości domyślne (cokół włączony, nóżki 100mm).
     */
    @Valid
    private PlinthRequest plinth;

    /**
     * Lista blend (paneli wypełniających) dla tej ściany.
     * Blendy są dodawane ręcznie przez użytkownika.
     */
    @Valid
    private List<FillerPanelRequest> fillerPanels;
}
