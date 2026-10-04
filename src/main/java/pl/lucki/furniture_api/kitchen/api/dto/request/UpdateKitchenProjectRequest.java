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
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;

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

    @Min(value = 80, message = "ex.project.plinthHeight.min")
    @Max(value = 200, message = "ex.project.plinthHeight.max")
    private Integer plinthHeightMm;

    @Min(value = 18, message = "ex.project.countertopThickness.min")
    @Max(value = 80, message = "ex.project.countertopThickness.max")
    private Integer countertopThicknessMm;

    @Min(value = 0, message = "ex.project.upperFillerHeight.min")
    @Max(value = 150, message = "ex.project.upperFillerHeight.max")
    private Integer upperFillerHeightMm;

    // ============ Room dimensions (for island clearance validation) ============

    /**
     * Opcjonalna szerokość pomieszczenia (mm). Używane do walidacji clearance wyspy (soft warning gdy odstęp do ściany
     * &lt; 1067mm, NKBA 42").
     */
    @Min(value = 1000, message = "ex.room.width.min")
    @Max(value = 20000, message = "ex.room.width.max")
    private Integer roomWidthMm;

    /**
     * Opcjonalna głębokość pomieszczenia (mm). Jak {@code roomWidthMm} — clearance walidation.
     */
    @Min(value = 1000, message = "ex.room.depth.min")
    @Max(value = 20000, message = "ex.room.depth.max")
    private Integer roomDepthMm;

    /**
     * Nadpisanie kierunku słoja w projekcie (fronty, boki, płyty poziome). Puste pole — ustawienie użytkownika;
     * rozstrzyga {@code GrainDirectionResolver}.
     */
    private GrainDirections grainDirections;

    /**
     * Wersja projektu, z której otwarto zapisywaną treść (przywrócenie z historii); {@code null} — zwykły zapis.
     * Trafia tylko do historii projektu.
     */
    private Integer restoredFromVersion;

    /**
     * Wersja projektu, na której pracował użytkownik. Inna niż bieżąca — projekt zapisano w międzyczasie w innym
     * miejscu i zapis jest odrzucany ({@code ex.project.version.conflict}); {@code null} — bez sprawdzenia
     * (starsi klienci API).
     */
    private Integer expectedVersion;
}
