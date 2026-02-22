package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

/**
 * Request dla pojedynczej szafki w projekcie kuchni. Zawiera wszystkie dane potrzebne do kalkulacji + pozycję
 * (placement).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectCabinetRequest {

    /**
     * Unikalny identyfikator szafki w projekcie (generowany przez frontend).
     */
    @NotBlank(message = "Cabinet ID is required")
    private String cabinetId;

    /**
     * Typ szafki kuchennej (BASE_ONE_DOOR, BASE_TWO_DOOR, itp.).
     */
    @NotNull(message = "Kitchen cabinet type is required")
    private KitchenCabinetTypeEnum kitchenCabinetType;

    /**
     * Typ otwarcia szafki (HANDLE, CLICK, MILLED, NONE).
     */
    @NotNull(message = "Opening type is required")
    private OpeningModelEnum openingType;

    // ============ Wymiary ============

    @Min(value = 100, message = "Height must be at least 100mm")
    private int height;

    @Min(value = 100, message = "Width must be at least 100mm")
    private int width;

    @Min(value = 100, message = "Depth must be at least 100mm")
    private int depth;

    // ============ Placement (pozycja na ścianie) ============

    /**
     * Pozycja X od lewej krawędzi ściany (w mm). Dla MVP: szafki ustawiane od lewej do prawej, X obliczane
     * automatycznie.
     */
    @Min(value = 0, message = "Position X cannot be negative")
    private int positionX;

    /**
     * Pozycja Y od podłogi (w mm). 0 = szafka stojąca na podłodze (dolna) > 0 = szafka wisząca (np. 1400mm od podłogi)
     */
    @Min(value = 0, message = "Position Y cannot be negative")
    private int positionY;

    // ============ Opcje konfiguracyjne ============

    @Min(value = 0, message = "Shelf quantity cannot be negative")
    private int shelfQuantity;

    private boolean varnishedFront;

    // ============ Materiały ============

    @Valid
    private MaterialRequest materialRequest;

    // ============ Szuflady ============

    private DrawerRequest drawerRequest;

    // ============ Segmenty (dla TALL_CABINET) ============

    /**
     * Lista segmentów szafki (dla typów wielosegmentowych jak TALL_CABINET). Każdy segment może być szufladami,
     * drzwiami lub otwartą półką.
     */
    @Valid
    private List<SegmentRequest> segments;

    // ============ Narożnik (dla CORNER_CABINET) ============

    /**
     * Konfiguracja szafki narożnej (CORNER_CABINET). Zawiera wymiary na obu ścianach i typ mechanizmu organizacji
     * wewnętrznej.
     */
    @Valid
    private CornerCabinetRequest cornerRequest;
}
