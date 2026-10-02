package pl.lucki.furniture_api.kitchen.api.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.CornerCabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrainerFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.FridgeFreestandingTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.FridgeSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.HoodFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.SinkFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;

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
     * Nazwa szafki nadana przez użytkownika (opcjonalna). Zapisywana w konfiguracji szafki i zwracana przy odczycie
     * projektu; identyfikatorem pozostaje {@link #cabinetId}.
     */
    @Size(max = 100, message = "Cabinet name must not exceed 100 characters")
    private String name;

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
     * Pozycja Y od podłogi (w mm). 0 = szafka stojąca na podłodze (dolna) > 0 = szafka wisząca (np. 1400mm od podłogi).
     * Dla szafek wiszących obliczana dynamicznie na podstawie positioningMode i ustawień projektu.
     */
    @Min(value = 0, message = "Position Y cannot be negative")
    private int positionY;

    // ============ Pozycjonowanie szafek wiszących ============

    /**
     * Tryb pozycjonowania szafki wiszącej: RELATIVE_TO_CEILING lub RELATIVE_TO_COUNTERTOP. Null dla szafek dolnych i
     * słupków.
     */
    private PositioningMode positioningMode;

    /**
     * Odstęp od blatu (w mm) — używany gdy positioningMode = RELATIVE_TO_COUNTERTOP. Minimum 450mm (walidowane w
     * PlacementValidator).
     */
    @Min(value = 0, message = "Gap from countertop cannot be negative")
    private Integer gapFromCountertopMm;

    /**
     * Odstęp od górnej krawędzi słupka (w mm) — używany gdy szafka wisząca jest pozycjonowana względem sufitu
     * (RELATIVE_TO_CEILING) i w zasięgu X istnieje słupek (TALL_CABINET). Wartość null = brak offsetu (0mm).
     */
    @Min(value = 0, message = "cabinet.gapFromAnchorMm.min")
    @Max(value = 500, message = "cabinet.gapFromAnchorMm.max")
    private Integer gapFromAnchorMm;

    /**
     * Blokada szafek wiszących powyżej tego elementu. Gdy true, frontend automatycznie przesuwa szafki wiszące (UPPER)
     * obok tego elementu, a backend odrzuca request jeśli szafka wisząca zachodzi na ten element w osi X. Dotyczy
     * wyłącznie szafek FULL-zone: TALL_CABINET, BASE_FRIDGE.
     */
    private Boolean blockUpperAbove;

    /**
     * Pusta przestrzeń (mm) wstawiona PRZED tą szafką w trakcie auto-layoutu. Frontend liczy to do positionX szafki,
     * więc backend traktuje to jako pole metadanych — nie jest osobno walidowane (samo przesunięcie positionX
     * ograniczone jest walidacją granic ściany / overlap). Domyślnie 0.
     */
    @Min(value = 0, message = "cabinet.gapBeforeMm.min")
    @Max(value = 5000, message = "cabinet.gapBeforeMm.max")
    private Integer gapBeforeMm;

    /**
     * Strona wyspy (FRONT / BACK) dla szafki na ścianie typu ISLAND. Pozostałe typy ścian muszą mieć null lub FRONT
     * (walidowane w PlacementValidator.validateIslandLayout). Wartość null jest traktowana jako FRONT (kompatybilność
     * wsteczna dla MAIN/LEFT/RIGHT/CORNER_*).
     */
    private CabinetSideEnum cabinetSide;

    // ============ Opcje konfiguracyjne ============

    @Min(value = 0, message = "Shelf quantity cannot be negative")
    private int shelfQuantity;

    private boolean varnishedFront;

    // ============ Materiały ============

    @Valid
    private MaterialRequest materialRequest;

    @Size(max = 100)
    private String materialPresetCode;

    // ============ Szuflady ============

    private DrawerRequest drawerRequest;

    /**
     * Układ frontów dla BASE_WITH_DRAWERS. Brak wartości w starszym zapisie oznacza EQUAL, chyba że zapis zawiera
     * drawerRequest.drawerFrontDetails — wtedy jest to legacy CUSTOM.
     */
    private DrawerLayoutTypeEnum drawerLayoutType;

    // ============ Cargo ============

    private CargoVariantEnum cargoVariant;
    private CargoBrandEnum cargoBrand;
    private FrontTypeEnum pantryPassageFrontType;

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

    // ============ Segmenty kaskadowe (dla UPPER_CASCADE) ============

    /**
     * Lista segmentów szafki kaskadowej (dla UPPER_CASCADE). Zawsze dokładnie 2 segmenty: dolny (orderIndex=0, głębszy)
     * i górny (orderIndex=1, płytszy). Przechowywane w configuration_json do odtworzenia konfiguracji.
     */
    @Valid
    private List<CascadeSegmentRequest> cascadeSegments;

    // ============ Obudowa boczna ============

    /**
     * Konfiguracja obudowy lewej strony szafki. null lub typ=NONE oznacza brak obudowy po tej stronie.
     */
    private EnclosureConfig leftEnclosure;

    /**
     * Konfiguracja obudowy prawej strony szafki. null lub typ=NONE oznacza brak obudowy po tej stronie.
     */
    private EnclosureConfig rightEnclosure;

    /**
     * Głębokość zabudowy (odległość od tylnej ściany) w mm dla tej konkretnej szafki. null = użyj wartości z globalnych
     * ustawień użytkownika.
     */
    @Min(value = 1, message = "Distance from wall must be positive if set")
    private Integer distanceFromWallMm;

    // ============ Sposób budowy wieńca dolnego ============

    /**
     * Nowy sposób liczenia desek szafek dolnych: dolny wieniec ma pełną szerokość zewnętrzną (W - 2×VENEER), a boki
     * opierają się na nim (krótsze o grubość wieńca, veneerY=1). Dotyczy tylko szafek dolnych: BASE_ONE_DOOR,
     * BASE_TWO_DOOR, BASE_WITH_DRAWERS, BASE_SINK.
     */
    private boolean bottomWreathOnFloor;

    /**
     * Sposób osadzenia frontu względem korpusu. Brak wartości w starszym JSON-ie projektu oznacza OVERLAY.
     */
    private FrontMountingTypeEnum frontMountingType;

    // ============ Sink cabinet (BASE_SINK) specific fields ============

    /**
     * Front type variant for sink cabinet: ONE_DOOR, TWO_DOORS, or DRAWER.
     */
    private SinkFrontTypeEnum sinkFrontType;

    /**
     * Whether the sink apron (false front / masking panel) is enabled (default: true). When true, the front type
     * resolves to SINK_ONE_DOOR / SINK_TWO_DOORS / SINK_DRAWER. When false, standard ONE_DOOR / TWO_DOORS / DRAWER
     * strategies are used.
     */
    private boolean sinkApronEnabled;

    /**
     * Height of the sink apron in millimetres (50–200mm, default: 150mm). Only relevant when sinkApronEnabled is true.
     */
    private int sinkApronHeightMm;

    // ============ Cooktop cabinet (BASE_COOKTOP) specific fields ============

    /**
     * Type of cooktop installed above: GAS or INDUCTION. GAS → no HDF back panel (ventilation required by
     * PN-83/B-03430). INDUCTION → standard full HDF back.
     */
    private CooktopTypeEnum cooktopType;

    /**
     * Front configuration for cooktop cabinet: DRAWERS, TWO_DOORS, or ONE_DOOR.
     */
    private CooktopFrontTypeEnum cooktopFrontType;

    // ============ Hood cabinet (UPPER_HOOD) specific fields ============

    /**
     * Front type for hood cabinet: FLAP, TWO_DOORS, or OPEN.
     */
    private HoodFrontTypeEnum hoodFrontType;

    /**
     * Whether the internal hood screen (blenda wewnętrzna) is included.
     */
    private boolean hoodScreenEnabled;

    /**
     * Height (depth into cabinet) of the hood screen panel in mm (50–200mm).
     */
    private int hoodScreenHeightMm;

    // ============ Drainer cabinet (UPPER_DRAINER) specific fields ============

    /**
     * Front ociekacza: OPEN, ONE_DOOR lub TWO_DOORS. Brak wartości w starszym zapisie oznacza OPEN.
     */
    private DrainerFrontTypeEnum drainerFrontType;

    // ============ Oven cabinet (BASE_OVEN) specific fields ============

    /**
     * Height type of the built-in oven: STANDARD (595mm) or COMPACT (455mm).
     */
    private OvenHeightTypeEnum ovenHeightType;

    /**
     * Lower section type: LOW_DRAWER, HINGED_DOOR, or NONE.
     */
    private OvenLowerSectionTypeEnum ovenLowerSectionType;

    /**
     * Whether the oven apron strip is enabled.
     */
    private boolean ovenApronEnabled;

    /**
     * Height of the oven apron in mm (30–150mm).
     */
    private int ovenApronHeightMm;

    // ============ Fridge cabinet (BASE_FRIDGE) specific fields ============

    /**
     * Section type for built-in fridge cabinet: ONE_DOOR or TWO_DOORS. ONE_DOOR  → single door spanning full height.
     * TWO_DOORS → upper (fridge) + lower (freezer) fronts; requires lowerFrontHeightMm.
     */
    private FridgeSectionTypeEnum fridgeSectionType;

    /**
     * Height of the lower front (freezer compartment) in mm. Only relevant when fridgeSectionType=TWO_DOORS. Valid
     * range: 500–900mm.
     */
    private int lowerFrontHeightMm;

    /**
     * Door/division type for freestanding refrigerator (BASE_FRIDGE_FREESTANDING) — SVG only. SINGLE_DOOR | TWO_DOORS |
     * SIDE_BY_SIDE.
     */
    private FridgeFreestandingTypeEnum fridgeFreestandingType;

    // ============ Upper cabinet front options (UPPER_LIFT_UP, legacy UPPER_ONE_DOOR, UPPER_CASCADE) ============

    /**
     * True = front wiszacej to klapa lift-up (FrontTypeEnum.UPWARDS).
     *
     * <p>Wspierane dla dedykowanego UPPER_LIFT_UP, legacy UPPER_ONE_DOOR i UPPER_CASCADE.
     *
     * @JsonProperty jest wymagany, bo Lombok getter to isLiftUp() i Jackson bez adnotacji mapuje to na "liftUp".</p>
     */
    @JsonProperty("isLiftUp")
    private boolean liftUp;

    /**
     * Typ podnośnika klapy dla UPPER_LIFT_UP (tylko gdy {@code liftUp = true}). Domyślnie {@code GAS_GTV} dla zgodności
     * wstecznej — null po stronie doboru komponentów traktowany jest jak GAS_GTV.
     */
    private LiftMechanismTypeEnum liftMechanismType;

    /**
     * Czy dozwolony jest dobór trzeciego mechanizmu podnośnika Aventos (HK-S / HF top) dla zbyt ciężkiego frontu.
     * {@code false} = domyślnie (front poza zakresem LF → błąd 422). Przekazywane do {@code AventosLiftCalculator}; nie
     * zmienia liczby sztuk w BOM, wpływa wyłącznie na akceptację/dobór mechanizmu (effectiveLf = LF / 1.5).
     */
    private boolean allowThirdLiftMechanism;

    /**
     * Nominalna wysokość GÓRNEGO frontu w mm dla asymetrycznego frontu składanego Aventos HF top
     * ({@code TKH = 2 × górny + szczelina}, doc §10.4). {@code null} = front symetryczny (V1).
     */
    private Integer hfUpperFrontHeightMm;

    /**
     * True = front wychodzi ponad górny wieniec szafki wiszącej o extendedFrontMm (domyślnie 23mm). Dostępne:
     * UPPER_ONE_DOOR, UPPER_TWO_DOOR, UPPER_HOOD, UPPER_CASCADE.
     *
     * @JsonProperty wymagany — getter isFrontExtended(), Jackson mapuje na "frontExtended" bez adnotacji.
     */
    @JsonProperty("isFrontExtended")
    private boolean frontExtended;
}
