package pl.lucki.furniture_api.api.cabinet.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

/**
 * Request DTO for corner cabinet specific configuration.
 *
 * <p>Corner cabinets (L-shape) have two widths - one for each wall they connect.
 * They support various internal organization mechanisms.</p>
 *
 * <p>Dimensions constraints:</p>
 * <ul>
 *   <li>Base cabinet: widthA/widthB 800-1000mm, depth 560mm, height 820-870mm</li>
 *   <li>Upper cabinet: widthA/widthB 600-900mm, depth 300-350mm, height 600-900mm</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CornerCabinetRequest {

    /**
     * Width on wall A (main wall) in millimeters. Base cabinet: 800-1000mm, Upper cabinet: 600-900mm.
     */
    @Min(value = CabinetConstraints.CORNER_WIDTH_MIN, message = "ex.corner.widthA.min")
    @Max(value = CabinetConstraints.CORNER_WIDTH_MAX, message = "ex.corner.widthA.max")
    private int widthA;

    /**
     * Width on wall B (side wall) in millimeters. Base cabinet: 800-1000mm, Upper cabinet: 600-900mm. Nullable — null
     * for Type B (blind/rectangular) cabinets which have only widthA. Bean Validation @Min/@Max annotations are skipped
     * for null (validated by custom KitchenCabinetValidator).
     */
    @Min(value = CabinetConstraints.CORNER_WIDTH_MIN, message = "ex.corner.widthB.min")
    @Max(value = CabinetConstraints.CORNER_WIDTH_MAX, message = "ex.corner.widthB.max")
    private Integer widthB;

    /**
     * Type of internal organization mechanism. Some mechanisms are only available for base cabinets.
     */
    @NotNull(message = "ex.corner.mechanism.required")
    private CornerMechanismTypeEnum mechanism;

    /**
     * Number of shelves inside the cabinet. Only applicable when mechanism is FIXED_SHELVES. Base cabinet: 0-4 shelves,
     * Upper cabinet: 1-3 shelves.
     */
    @Min(value = CabinetConstraints.SHELF_QUANTITY_MIN, message = "ex.corner.shelfQuantity.min")
    @Max(value = CabinetConstraints.CORNER_SHELF_QUANTITY_MAX, message = "ex.corner.shelfQuantity.max")
    private Integer shelfQuantity;

    /**
     * Whether this is an upper (hanging) corner cabinet. If true, only FIXED_SHELVES and NONE mechanisms are allowed.
     * If false, this is a base corner cabinet with countertop.
     */
    private boolean upperCabinet;

    // ============ Type A (L-shaped) specific fields ============

    /**
     * Door opening type for L-shaped corner cabinets (Type A): TWO_DOORS (default), BIFOLD (harmonijka)
     * or BLIND (one arm without front). Not applicable for Type B (blind corner) cabinets. Default: TWO_DOORS.
     */
    private CornerOpeningTypeEnum cornerOpeningType;

    // ============ Type B (blind/rectangular) specific fields ============

    /**
     * Width of the active swing-out front (front uchylny) in millimetres. Applies only to Type B cabinets:
     * BLIND_CORNER, MAGIC_CORNER_*, LE_MANS_*. Valid range: 350–600mm.
     *
     * <p>Pole nullable — bean validation @Min/@Max pomija null. Dla Type A (L-shape) wartość zostaje null,
     * dla Type B wartość MUSI mieścić się w zakresie 350-600 (sprawdza {@code CornerCabinetKitchenCabinetValidator}).
     * Iter.6 (2026-05-29): rozluźnienie @Min(400)→@Min(350) — Magic Corner Standard dopuszcza linię LINE_400
     * (Y-min 396mm); precyzyjne minimum per-system/per-line egzekwuje domenowy validator.</p>
     */
    @Min(value = 350, message = "ex.corner.frontUchylnyWidth.min")
    @Max(value = 600, message = "ex.corner.frontUchylnyWidth.max")
    private Integer frontUchylnyWidthMm;

    /**
     * Whether the Magic Corner active front is mounted on the pull-out mechanism (not on hinges). When true: front
     * attached to pull-out arm (no hinge milling needed). When false (default): front mounted on standard hinges.
     * Applicable only when mechanism is a Magic Corner variant.
     */
    private boolean magicCornerFrontOnHinges;

    /**
     * Handedness (left/right) of the active front and mechanism. Relevant for one-sided Type B systems
     * (Le Mans, Magic Corner). Nullable — null means "not specified". Used by BOM auto-remarks (doc §13).
     */
    private CornerHandednessEnum handedness;

    /**
     * Required door opening angle in degrees. Per-system constraint (doc §12): Le Mans ≥ 85°, Magic Corner Comfort
     * ≤ 90°, Magic Corner Standard ≤ 75°. Nullable — null skips the angle validation. Valid hard bounds: 0–180°.
     */
    @Min(value = 0, message = "ex.corner.openingAngle.min")
    @Max(value = 180, message = "ex.corner.openingAngle.max")
    private Integer openingAngleDeg;

    /**
     * Active-front thickness in millimetres. Per-system constraint (doc §12): Le Mans requires 16–19mm.
     * Nullable — null skips the thickness validation. Valid hard bounds: 10–25mm.
     */
    @Min(value = 10, message = "ex.corner.frontThickness.min")
    @Max(value = 25, message = "ex.corner.frontThickness.max")
    private Integer frontThicknessMm;

    /**
     * Manufacturer front-width line (Y-min family) for Type B systems. Nullable — null means "line not specified"
     * (validator falls back to the system minimum). See {@link CornerSystemLineEnum}.
     */
    private CornerSystemLineEnum systemLine;

    /**
     * Typ uchwytu w szafce ślepej (Type B). Steruje szerokością blendy narożnikowej X:
     * SCREWED=50mm, MILLED=15mm, PUSH_TO_OPEN=0mm. Używany przez {@code BlindCornerFillerCalculator}
     * i przez UI helper do auto-doboru szerokości szafki (wzór str. 169: S = 580 - 50 + X + Y + 4).
     * Default: SCREWED (przykręcany — najczęstszy w praktyce).
     * Pole nullable — null traktujemy jako SCREWED (kompatybilność wsteczna dla istniejących projektów).
     */
    private CornerHandleTypeEnum cornerHandleType;

    /**
     * Szerokość widocznej części frontu ślepego (FS1) w mm — Iteracja 2 [B1] — książka str. 169.
     *
     * <p>Optymalizacja kosztu materiału: front ślepy (FS) ma 2 części:</p>
     * <ul>
     *   <li><b>FS1</b> ({@code blindPanelVisibleWidthMm}) — z materiału FRONTU (drogi MDF lakier),
     *       widoczna jako "blenda" ~50mm; reszta (FS1 - X) chowa się za sąsiednią szafką</li>
     *   <li><b>FS2</b> (FS - FS1) — z materiału KORPUSU (tańsza płyta laminowana), całkowicie ukryta</li>
     * </ul>
     *
     * <p>Wartość domyślna: 150mm (zgodnie z przykładem książki str. 169).</p>
     * <p>Gdy null → split wyłączony (cały front ślepy z materiału frontu, jak przed Iteracją 2).</p>
     * <p>Zakres dozwolony: {@link CornerHandleTypeEnum#getFillerWidthMm() X} - 600mm.
     * Min = X (musi pokrywać minimum blendę), max 600mm (typowo nie ma sensu więcej niż połowa frontu).</p>
     */
    /**
     * Bean Validation allows 0-600mm, while the real minimum (0/15/50 depending on handle type)
     * is enforced by the domain validator. Bean validation still skips null (split disabled).
     */
    @Min(value = 0, message = "ex.corner.blindPanelVisibleWidth.min")
    @Max(value = 600, message = "ex.corner.blindPanelVisibleWidth.max")
    private Integer blindPanelVisibleWidthMm;

    /**
     * Sposób konstrukcji wieńca i półek dla L-shape (Type A): 2 prostokąty vs 1 płyta L-CNC.
     *
     * <p>Patrz {@link CornerWreathConstructionTypeEnum}:</p>
     * <ul>
     *   <li>{@link CornerWreathConstructionTypeEnum#SPLIT_RECTANGLES} (default) — 2 prostokątne płyty per wieniec/półka</li>
     *   <li>{@link CornerWreathConstructionTypeEnum#L_SHAPE_CNC} — 1 płyta L-shape z CNC (książka str. 173)</li>
     * </ul>
     *
     * <p>Default null → traktowane jako SPLIT_RECTANGLES (kompatybilność wsteczna). Aplikuje się tylko do Type A
     * (L-shape z mechanizmami FIXED_SHELVES, CAROUSEL_270, CAROUSEL_360, NONE), Type B (blind) ignoruje to pole.</p>
     *
     * <p><b>Iteration 4 (2026-05-24) - option II:</b> backend introduced L-shape support.
     * UI dropdown and Excel/BOM auto-remarks were added in Iteration 5b (2026-05-28).</p>
     */
    private CornerWreathConstructionTypeEnum wreathConstructionType;
}
