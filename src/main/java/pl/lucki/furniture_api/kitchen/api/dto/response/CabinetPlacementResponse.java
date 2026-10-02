package pl.lucki.furniture_api.kitchen.api.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.CascadeSegmentRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.EnclosureConfig;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrainerFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;

/**
 * DTO for cabinet placement details on a wall.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CabinetPlacementResponse {

    private Long id;
    private String cabinetId; // Client-side UUID
    /**
     * Nazwa szafki nadana przez użytkownika; {@code null} — brak nazwy albo zapis sprzed pola {@code name}.
     */
    private String name;
    private KitchenCabinetTypeEnum cabinetType;

    // Position on wall
    private int positionX;
    private int positionY;
    private PositioningMode positioningMode;
    private Integer gapFromCountertopMm;
    private Integer gapFromAnchorMm;
    private boolean blockUpperAbove;
    /**
     * Pusta przestrzeń (mm) wstawiona przed szafką w auto-layoutie (głównie wyspy, default 0).
     */
    private Integer gapBeforeMm;
    private CabinetSideEnum cabinetSide;

    // Dimensions
    private int widthMm;
    private int heightMm;
    private int depthMm;

    // Materials
    private String boxMaterialCode;
    private int boxThicknessMm;
    private String boxColorCode;
    private String frontMaterialCode;
    private Integer frontThicknessMm;
    private String frontColorCode;
    private MaterialRequest materialRequest;
    private String materialPresetCode;

    // Opening
    private String openingType;

    // General options
    private Boolean bottomWreathOnFloor;
    private FrontMountingTypeEnum frontMountingType;
    private Boolean varnishedFront;

    // Additional configuration - drawers
    private Integer drawerQuantity;
    private String drawerModel;
    private DrawerLayoutTypeEnum drawerLayoutType;
    private List<Integer> drawerCustomHeightsMm;
    private Integer shelfQuantity;
    private String cargoVariant;
    private String cargoBrand;
    private String pantryPassageFrontType;

    // Additional configuration - corner cabinet
    private Integer cornerWidthA;
    private Integer cornerWidthB;
    private String cornerMechanism;
    private Integer cornerShelfQuantity;
    private Boolean isUpperCorner;
    private String cornerOpeningType;
    private Integer cornerFrontUchylnyWidthMm;
    private Boolean magicCornerFrontOnHinges;
    // Iter.1B [B11] — typ uchwytu w szafce ślepej (steruje blendą narożnikową X)
    private String cornerHandleType;
    // Iter.2 [B1] — split frontu ślepego (FS1 + FS2) dla oszczędności drogiego materiału frontu
    private Boolean blindPanelSplitEnabled;
    private Integer blindPanelVisibleWidthMm;
    // Iter.4 [A2 opcja C] — sposób konstrukcji wieńca/półek dla L-shape (SPLIT_RECTANGLES / L_SHAPE_CNC)
    private String wreathConstructionType;
    // Faza 1 — parametry systemu Magic Corner / Le Mans (Type B)
    private String cornerHandedness;
    private Integer cornerOpeningAngleDeg;
    private Integer cornerFrontThicknessMm;
    private String cornerSystemLine;

    // Additional configuration - tall cabinet segments
    private List<SegmentRequest> segments;

    // Cascade segments (UPPER_CASCADE)
    private List<CascadeSegmentRequest> cascadeSegments;

    // Upper cabinet front options
    @JsonProperty("isLiftUp")
    private Boolean liftUp;
    /**
     * Typ podnośnika klapy dla UPPER_LIFT_UP — round-trip do edycji projektu (legacy → GAS_GTV).
     */
    private LiftMechanismTypeEnum liftMechanismType;
    /**
     * Czy dozwolony trzeci mechanizm podnośnika Aventos (HK-S / HF top) — round-trip do edycji projektu.
     */
    private Boolean allowThirdLiftMechanism;
    /**
     * Wysokość górnego frontu (mm) asymetrycznego HF top — round-trip do edycji projektu; null = symetryczny.
     */
    private Integer hfUpperFrontHeightMm;
    @JsonProperty("isFrontExtended")
    private Boolean frontExtended;

    // Sink (BASE_SINK)
    private String sinkFrontType;
    private Boolean sinkApronEnabled;
    private Integer sinkApronHeightMm;

    // Cooktop (BASE_COOKTOP)
    private String cooktopType;
    private String cooktopFrontType;

    // Hood (UPPER_HOOD)
    private String hoodFrontType;
    private Boolean hoodScreenEnabled;
    private Integer hoodScreenHeightMm;

    // Drainer (UPPER_DRAINER)
    private DrainerFrontTypeEnum drainerFrontType;

    // Oven (BASE_OVEN)
    private String ovenHeightType;
    private String ovenLowerSectionType;
    private Boolean ovenApronEnabled;
    private Integer ovenApronHeightMm;

    // Fridge (BASE_FRIDGE / BASE_FRIDGE_FREESTANDING)
    private String fridgeSectionType;
    private Integer lowerFrontHeightMm;
    private String fridgeFreestandingType;

    // Enclosures
    private EnclosureConfig leftEnclosure;
    private EnclosureConfig rightEnclosure;
    private int enclosureLeftOuterWidthMm;
    private int enclosureRightOuterWidthMm;
    private Integer distanceFromWallMm;

    // Costs
    private BigDecimal boardsCost;
    private BigDecimal componentsCost;
    private BigDecimal jobsCost;
    private BigDecimal totalCost;

    private int displayOrder;
}
