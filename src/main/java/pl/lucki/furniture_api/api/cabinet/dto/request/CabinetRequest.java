package pl.lucki.furniture_api.api.cabinet.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.CascadeSegmentRequest;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoBrandEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CargoVariantEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.CooktopTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrainerFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.FridgeFreestandingTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.FridgeSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.HoodFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenHeightTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.SinkFrontTypeEnum;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "cabinet")
public class CabinetRequest {

    //only kitchen cabinets section
    private KitchenCabinetTypeEnum kitchenCabinetType;

    //universal section
    /**
     * Profil konstrukcyjny korpusu, niezależny od sposobu osadzenia frontu.
     */
    private CabinetTypeEnum cabinetType;

    /**
     * Położenie frontu względem korpusu. Brak pola w starszym JSON-ie oznacza {@code OVERLAY}; legacy
     * {@code cabinetType=INTERNAL} jest rozwiązywane centralnie jako {@code STANDARD + INSET}.
     */
    private FrontMountingTypeEnum frontMountingType;
    private OpeningModelEnum openingType;

    // wymiary zewnętrzne
    @Min(value = CabinetConstraints.HEIGHT_MIN, message = "ex.cabinet.height.min")
    @Max(value = CabinetConstraints.HEIGHT_MAX, message = "ex.cabinet.height.max")
    private int height;

    @Min(value = CabinetConstraints.WIDTH_MIN, message = "ex.cabinet.width.min")
    @Max(value = CabinetConstraints.WIDTH_MAX, message = "ex.cabinet.width.max")
    private int width;

    @Min(value = CabinetConstraints.DEPTH_MIN, message = "ex.cabinet.depth.min")
    @Max(value = CabinetConstraints.DEPTH_MAX, message = "ex.cabinet.depth.max")
    private int depth;

    @Min(value = CabinetConstraints.SHELF_QUANTITY_MIN, message = "ex.cabinet.shelfQuantity.min")
    @Max(value = CabinetConstraints.SHELF_QUANTITY_MAX, message = "ex.cabinet.shelfQuantity.max")
    private int shelfQuantity;

    // fronty
    private FrontTypeEnum frontType;
    private boolean varnishedFront;
    @JsonProperty("isFrontExtended")
    private boolean isFrontExtended; //tylko w zwyklych szafkach, NIE W INTERNALACH

    /**
     * True = front wiszacej to klapa lift-up (UPWARDS), false = standardowe drzwi obrotowe.
     *
     * <p>Wspierane dla legacy UPPER_ONE_DOOR, dedykowanego UPPER_LIFT_UP i UPPER_CASCADE.
     *
     * @JsonProperty jest wymagany, bo Lombok getter to isLiftUp() i Jackson bez adnotacji mapuje to na "liftUp".</p>
     */
    @JsonProperty("isLiftUp")
    private boolean liftUp;

    /**
     * Typ podnośnika klapy (tylko gdy {@code liftUp = true} / front UPWARDS). Domyślnie {@code GAS_GTV} dla zgodności
     * wstecznej — null traktowany jest jak GAS_GTV po stronie doboru komponentów.
     */
    private LiftMechanismTypeEnum liftMechanismType;

    /**
     * Czy dozwolony jest dobór trzeciego (dodatkowego) mechanizmu podnośnika Aventos (HK-S / HF top) przy froncie zbyt
     * ciężkim dla pojedynczej pary mechanizmów. {@code false} = domyślnie (front poza zakresem LF → błąd 422). Flaga
     * jest przekazywana do {@code AventosLiftCalculator}; gdy trzeci mechanizm jest faktycznie potrzebny, BOM dostaje
     * osobny, oznaczony wiersz {@code *_SINGLE}. Samo włączenie flagi nie wymusza trzeciego mechanizmu, jeśli
     * standardowy dobór mieści się w zakresie.
     */
    private boolean allowThirdLiftMechanism;

    /**
     * Nominalna wysokość GÓRNEGO frontu w mm dla asymetrycznego frontu składanego Aventos HF top
     * ({@code TKH = 2 × górny + szczelina}, doc §10.4). {@code null} = front symetryczny (V1). Większy front musi być u
     * góry — walidują to walidator szafki i {@code AventosLiftCalculator}.
     */
    private Integer hfUpperFrontHeightMm;

    // szuflady
    @Valid
    private DrawerRequest drawerRequest;

    /**
     * Układ frontów szuflad dla {@code BASE_WITH_DRAWERS} (domyślnie {@code EQUAL}):
     * <ul>
     *   <li>{@code EQUAL} — wszystkie szuflady jednakowej wysokości frontu</li>
     *   <li>{@code MIXED_LOW_TOP} — 1 niska na górze (141mm) + N wysokich poniżej (zgodne z książką Wasiak v.2.3
     *       str. 40, 43)</li>
     *   <li>{@code CUSTOM} — wysokości frontów podane przez użytkownika w {@code drawerRequest.drawerFrontDetails}</li>
     * </ul>
     */
    private DrawerLayoutTypeEnum drawerLayoutType;

    // cargo
    private CargoVariantEnum cargoVariant;
    private CargoBrandEnum cargoBrand;

    // materialy
    @NotNull(message = "ex.cabinet.materialRequest.required")
    @Valid
    private MaterialRequest materialRequest;

    private boolean needBacks;
    private boolean isStandingOnFeet;
    @JsonProperty("isCoveredWithCounterTop")
    private boolean isCoveredWithCounterTop; //ta opcja tylko przy stojacych ?
    @JsonProperty("isHanging")
    private boolean isHanging;
    @JsonProperty("isHangingOnRail")
    private boolean isHangingOnRail; //jesli to na true
    @JsonProperty("isBackInGroove")
    private boolean isBackInGroove; // to automatycznie furmularz to tez zaznacza na true

    /**
     * Height of the plinth attached to pantry-passage door leaves. Derived from the active wall/project plinth
     * configuration; 0 means no attached plinth.
     */
    private Integer attachedPlinthHeightMm;

    /**
     * Setback of the plinth attached to pantry-passage door leaves. Derived from the active wall/project plinth
     * configuration; 0 means no attached plinth.
     */
    private Integer attachedPlinthSetbackMm;

    /**
     * Lista segmentów dla szafek wielosegmentowych (np. słupek TALL_CABINET). Jeśli null lub pusta - szafka jest
     * jednosegmentowa (kompatybilność wsteczna). Suma wysokości segmentów musi być równa wysokości netto szafki.
     */
    @Valid
    private List<SegmentRequest> segments;

    /**
     * Konfiguracja szafki narożnej (CORNER_CABINET). Zawiera wymiary na obu ścianach i typ mechanizmu organizacji
     * wewnętrznej. Jeśli null - szafka nie jest narożna.
     */
    @Valid
    private CornerCabinetRequest cornerRequest;

    /**
     * Nowy sposób liczenia desek szafek dolnych: dolny wieniec ma pełną szerokość zewnętrzną, a boki opierają się na
     * nim. Skutkuje użyciem formuły {@code CabinetTypeEnum.BOTTOM_ON_FLOOR} zamiast {@code STANDARD} dla szafek dolnych
     * (BASE_*).
     *
     * <p>Różnice w wymiarach (szafka 600×720mm, T=18mm):</p>
     * <ul>
     *   <li>Bok: 700mm (zamiast 718mm), veneerY=1 (zamiast 2)</li>
     *   <li>Wieniec dolny: 598mm (zamiast 564mm), veneerX=2 (zamiast 0)</li>
     * </ul>
     */
    private boolean bottomWreathOnFloor;

    // ============ Sink cabinet (BASE_SINK) specific fields ============

    /**
     * Front type variant for sink cabinet: ONE_DOOR, TWO_DOORS, or DRAWER. Used by
     * {@link pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseSinkKitchenCabinetPreparer} to determine the
     * correct {@link FrontTypeEnum}.
     */
    private SinkFrontTypeEnum sinkFrontType;

    /**
     * Whether the sink apron (false front / masking panel) is enabled. When true, the front type is resolved to
     * SINK_ONE_DOOR / SINK_TWO_DOORS / SINK_DRAWER. When false, standard ONE_DOOR / TWO_DOORS / DRAWER strategies are
     * used.
     */
    private boolean sinkApronEnabled;

    /**
     * Height of the sink apron (false front) in millimetres. Valid range: 50–200mm (typically 150mm by default). Only
     * relevant when {@link #sinkApronEnabled} is true.
     */
    private int sinkApronHeightMm;

    // ============ Cooktop cabinet (BASE_COOKTOP) specific fields ============

    /**
     * Type of cooktop installed above: GAS or INDUCTION. GAS → no HDF back panel (ventilation required by
     * PN-83/B-03430). INDUCTION → standard full HDF back.
     */
    private CooktopTypeEnum cooktopType;

    /**
     * Front configuration for cooktop cabinet: DRAWERS, TWO_DOORS, or ONE_DOOR. DRAWERS is most ergonomic (pots and
     * pans access while cooking).
     */
    private CooktopFrontTypeEnum cooktopFrontType;

    // ============ Hood cabinet (UPPER_HOOD) specific fields ============

    /**
     * Front type for hood cabinet: FLAP (lift-up, most common), TWO_DOORS, or OPEN. FLAP boards have identical
     * dimensions to ONE_DOOR; the lift mechanism is hardware.
     */
    private HoodFrontTypeEnum hoodFrontType;

    /**
     * Whether the internal hood screen (blenda wewnętrzna / panel maskujący) is included. The screen is a horizontal
     * panel fixed at the front-bottom of the corpus interior, masking the hood mechanism (fan, controls) from view.
     * Default: true for built-in hood cabinets.
     */
    private boolean hoodScreenEnabled;

    /**
     * Height (depth into cabinet) of the hood screen panel in millimetres. Valid range: 50–200mm (typically 100mm
     * default). Only relevant when {@link #hoodScreenEnabled} is true.
     */
    private int hoodScreenHeightMm;

    /**
     * Konfiguracja segmentów szafki kaskadowej (UPPER_CASCADE). Każdy segment obliczany jest jako osobna wisząca szafka
     * (własna głębokość, wysokość, front). Gdy lista jest niepusta i typ to UPPER_CASCADE, {@link KitchenService}
     * dzieli kalkulację na tyle sub-requestów ile jest segmentów, a wyniki są łączone.
     */
    @Valid
    private List<CascadeSegmentRequest> cascadeSegments;

    // ============ Oven cabinet (BASE_OVEN) specific fields ============

    /**
     * Height type of the built-in oven: STANDARD (595mm slot) or COMPACT (455mm slot). Determines the oven slot height
     * used in OvenCabinetCalcFormula.
     */
    private OvenHeightTypeEnum ovenHeightType;

    /**
     * Lower section type below the oven slot: LOW_DRAWER, HINGED_DOOR, or NONE. LOW_DRAWER  → OvenTrayCalculator adds
     * tray bottom/back/front; frontType=OPEN on corpus. HINGED_DOOR → standard ONE_DOOR front; standard hinges added.
     * NONE        → no boards below; frontType=OPEN.
     */
    private OvenLowerSectionTypeEnum ovenLowerSectionType;

    /**
     * Whether an oven apron (decorative filler strip above oven slot) is included. When true, OvenApronCalculator adds
     * a horizontal panel of ovenApronHeightMm × shelfWidth().
     */
    private boolean ovenApronEnabled;

    /**
     * Height of the oven apron strip in millimetres (30–150mm). Only relevant when ovenApronEnabled is true.
     */
    private int ovenApronHeightMm;

    // ============ Fridge cabinet (BASE_FRIDGE) specific fields ============

    /**
     * Section type for built-in fridge cabinet: ONE_DOOR (single door) or TWO_DOORS (fridge + freezer). ONE_DOOR  →
     * FrontTypeEnum.ONE_DOOR (single front spanning full height). TWO_DOORS → FrontTypeEnum.FRIDGE_TWO_DOORS
     * (upper=fridge, lower=freezer; requires lowerFrontHeightMm).
     */
    private FridgeSectionTypeEnum fridgeSectionType;

    /**
     * Height of the lower front (freezer compartment) in millimetres. Only relevant when fridgeSectionType=TWO_DOORS.
     * Valid range: 500–900mm (default ~713mm). Formula: upperFrontH = cabinetH - lowerFrontH - 3 (gap) - 3 (top
     * offset).
     */
    private int lowerFrontHeightMm;

    /**
     * Door/division type for freestanding refrigerator (BASE_FRIDGE_FREESTANDING) — for SVG visualization only.
     * SINGLE_DOOR: silver rectangle, no division line. TWO_DOORS:   horizontal division line at ~lowerFrontHeightMm
     * from bottom. SIDE_BY_SIDE: vertical division line in the middle.
     */
    private FridgeFreestandingTypeEnum fridgeFreestandingType;

    // ==================== UPPER_DRAINER ====================

    /**
     * Front type for UPPER_DRAINER cabinet. Determines visual front and openings calculation.
     */
    private DrainerFrontTypeEnum drainerFrontType;

    /**
     * Per-user configurable technical dimensions (veneer, HDF thickness, gaps etc.). Set by KitchenProjectService
     * before calculation. Not validated by API — it is injected by the service layer. When null, the calculation
     * formula falls back to {@link UserDimensionSettings#defaults()}.
     */
    private UserDimensionSettings dimensionSettings;

    /**
     * Kierunki słoja. Z requestu przychodzi nadpisanie projektu (pola opcjonalne); przed kalkulacją
     * {@code AloneStandingCabinetService} zastępuje je ustawieniami efektywnymi z {@code GrainDirectionResolver}.
     */
    private GrainDirections grainDirections;

}
