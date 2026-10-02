package pl.lucki.furniture_api.infrastructure.persistence.entity.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.SideGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;

/**
 * Entity representing per-user global settings (e.g. default kitchen dimensions). One row per user (UNIQUE constraint
 * on user_id). Currently hardcoded to userId=1 (system user) — will be replaced with SecurityContext when auth is
 * added.
 */
@Entity
@Table(name = "user_settings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSettingsEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Builder.Default
    @Column(name = "default_plinth_height_mm", nullable = false)
    private Integer defaultPlinthHeightMm = 100;

    @Builder.Default
    @Column(name = "default_countertop_thickness_mm", nullable = false)
    private Integer defaultCountertopThicknessMm = 38;

    @Builder.Default
    @Column(name = "default_upper_filler_height_mm", nullable = false)
    private Integer defaultUpperFillerHeightMm = 100;

    // --- Ustawienia obudowy szafek ---

    @Builder.Default
    @Column(name = "default_distance_from_wall_mm", nullable = false)
    private Integer defaultDistanceFromWallMm = 560;

    @Builder.Default
    @Column(name = "default_plinth_setback_mm", nullable = false)
    private Integer defaultPlinthSetbackMm = 60;

    @Builder.Default
    @Column(name = "default_filler_width_mm", nullable = false)
    private Integer defaultFillerWidthMm = 50;

    @Builder.Default
    @Column(name = "default_front_gap_mm", nullable = false)
    private Integer defaultFrontGapMm = 2;

    @Builder.Default
    @Column(name = "default_support_height_reduction_mm", nullable = false)
    private Integer defaultSupportHeightReductionMm = 30;

    // --- Konfigurowalne wymiary techniczne szafek ---

    @Builder.Default
    @Column(name = "hdf_thickness_mm", nullable = false)
    private Integer hdfThicknessMm = 3;

    @Builder.Default
    @Column(name = "hdf_groove_distance_mm", nullable = false)
    private Integer hdfGrooveDistanceMm = 20;

    @Builder.Default
    @Column(name = "hdf_groove_depth_mm", nullable = false)
    private Integer hdfGrooveDepthMm = 10;

    @Builder.Default
    @Column(name = "hdf_border_distance_mm", nullable = false)
    private Integer hdfBorderDistanceMm = 4;

    @Builder.Default
    @Column(name = "front_shift_mm", nullable = false)
    private Integer frontShiftMm = 2;

    @Builder.Default
    @Column(name = "extended_front_mm", nullable = false)
    private Integer extendedFrontMm = 23;

    @Builder.Default
    @Column(name = "veneer_mm", nullable = false)
    private Integer veneerMm = 1;

    @Builder.Default
    @Column(name = "space_between_side_and_front_mm", nullable = false)
    private Integer spaceBetweenSideAndFrontMm = 2;

    @Builder.Default
    @Column(name = "space_between_wreath_and_front_mm", nullable = false)
    private Integer spaceBetweenWreathAndFrontMm = 3;

    @Builder.Default
    @Column(name = "vertically_space_between_two_fronts_mm", nullable = false)
    private Integer verticallySpaceBetweenTwoFrontsMm = 4;

    @Builder.Default
    @Column(name = "horizontally_space_between_two_fronts_mm", nullable = false)
    private Integer horizontallySpaceBetweenTwoFrontsMm = 3;

    @Builder.Default
    @Column(name = "shelf_cutout_width_mm", nullable = false)
    private Integer shelfCutoutWidthMm = 1;

    @Builder.Default
    @Column(name = "shelf_cutout_depth_mm", nullable = false)
    private Integer shelfCutoutDepthMm = 2;

    // --- Grubości płyt szuflad ---

    /**
     * Grubość płyt szuflad systemu Blum Antaro / Tandembox (16mm). Stała właściwość systemu szuflad — nie modyfikowana
     * przez API, tylko odczytywana.
     */
    @Builder.Default
    @Column(name = "antaro_tandembox_drawer_thickness_mm", nullable = false)
    private Integer antaroTandemboxDrawerThicknessMm = 16;

    /**
     * Grubość płyt szuflad systemu Sevroll Ball Slide (domyślnie 18mm, zakres 16–22mm). Konfigurowalna per użytkownik —
     * zależy od grubości płyty korpusu warsztatu.
     */
    @Builder.Default
    @Column(name = "ball_slide_sevroll_drawer_thickness_mm", nullable = false)
    private Integer ballSlideSevrollDrawerThicknessMm = 18;

    // --- Marże i rabaty ---

    @Builder.Default
    @Column(name = "markup_materials_pct", nullable = false, precision = 5, scale = 2)
    private java.math.BigDecimal markupMaterialsPct = java.math.BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "markup_components_pct", nullable = false, precision = 5, scale = 2)
    private java.math.BigDecimal markupComponentsPct = java.math.BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "markup_jobs_pct", nullable = false, precision = 5, scale = 2)
    private java.math.BigDecimal markupJobsPct = java.math.BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "default_discount_pct", nullable = false, precision = 5, scale = 2)
    private java.math.BigDecimal defaultDiscountPct = java.math.BigDecimal.ZERO;

    // --- Ustawienia kalkulacji odpadu i kierunku słoi ---

    @Builder.Default
    @Column(name = "waste_chipboard_enabled", nullable = false)
    private Boolean wasteChipboardEnabled = true;

    @Builder.Default
    @Column(name = "waste_hdf_enabled", nullable = false)
    private Boolean wasteHdfEnabled = false;

    @Builder.Default
    @Column(name = "waste_mdf_enabled", nullable = false)
    private Boolean wasteMdfEnabled = false;

    @Builder.Default
    @Column(name = "grain_continuity_enabled", nullable = false)
    private Boolean grainContinuityEnabled = false;

    // --- Parametry rozkroju gilotynowego ---

    /** Rzaz, czyli grubość tarczy piły — własność warsztatu, nie pojedynczego projektu. */
    @Builder.Default
    @Column(name = "cutting_kerf_mm", nullable = false)
    private Integer cuttingKerfMm = 3;

    /** Nazwa wartości {@code OptimizationPriority} — czego pilnujemy przy wyborze zwycięskiego rozkroju. */
    @Builder.Default
    @Column(name = "cutting_optimization_priority", nullable = false, length = 30)
    private String cuttingOptimizationPriority = "LEAST_WASTE";

    // --- Łączenie blatów ---

    /** Wcięcie łyżwy: o ile blat męski (dochodzący) wchodzi w blat żeński (przechodzący) za jego front. */
    @Builder.Default
    @Column(name = "countertop_lyzwa_recess_mm", nullable = false)
    private Integer countertopLyzwaRecessMm = 30;

    /** Zapas na docięcie doliczany do każdego końca formatki blatu (materiał i wycena, rysunek bez zmian). */
    @Builder.Default
    @Column(name = "countertop_cut_allowance_mm", nullable = false)
    private Integer countertopCutAllowanceMm = 0;

    // --- Kierunek słoja płyt (wartości domyślne warsztatu; projekt może je nadpisać) ---

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "front_grain_direction", nullable = false, length = 20)
    private FrontGrainDirectionEnum frontGrainDirection = FrontGrainDirectionEnum.ALONG_HEIGHT;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "side_grain_direction", nullable = false, length = 20)
    private SideGrainDirectionEnum sideGrainDirection = SideGrainDirectionEnum.ALONG_HEIGHT;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "panel_grain_direction", nullable = false, length = 20)
    private PanelGrainDirectionEnum panelGrainDirection = PanelGrainDirectionEnum.ALONG_WIDTH;

    // ============ DANE FIRMY (używane w ofercie PDF) ============

    @Column(name = "company_name", length = 255)
    private String companyName;

    @Column(name = "company_address", length = 500)
    private String companyAddress;

    @Column(name = "company_phone", length = 50)
    private String companyPhone;

    @Column(name = "company_email", length = 255)
    private String companyEmail;

    @Builder.Default
    @Column(name = "offer_validity_days", nullable = false)
    private Integer offerValidityDays = 14;

    // ============ DOMYŚLNE MATERIAŁY I KOLORY PŁYT ============

    @Builder.Default
    @Column(name = "default_box_material", nullable = false, length = 50)
    private String defaultBoxMaterial = "CHIPBOARD";

    @Builder.Default
    @Column(name = "default_box_board_thickness", nullable = false)
    private Integer defaultBoxBoardThickness = 18;

    @Builder.Default
    @Column(name = "default_box_color", nullable = false, length = 100)
    private String defaultBoxColor = "WHITE";

    @Builder.Default
    @Column(name = "default_front_material", nullable = false, length = 50)
    private String defaultFrontMaterial = "CHIPBOARD";

    @Builder.Default
    @Column(name = "default_front_board_thickness", nullable = false)
    private Integer defaultFrontBoardThickness = 18;

    @Builder.Default
    @Column(name = "default_front_color", nullable = false, length = 100)
    private String defaultFrontColor = "WHITE";

    @Builder.Default
    @Column(name = "default_back_material", nullable = false, length = 50)
    private String defaultBackMaterial = "HDF";

    @Builder.Default
    @Column(name = "default_back_board_thickness", nullable = false)
    private Integer defaultBackBoardThickness = 3;

    @Builder.Default
    @Column(name = "default_sheet_size_mode", nullable = false, length = 20)
    private String defaultSheetSizeMode = "FULL";

    @Builder.Default
    @Column(name = "default_varnished_front", nullable = false)
    private Boolean defaultVarnishedFront = false;

    @Column(name = "default_material_preset_code", length = 100)
    private String defaultMaterialPresetCode;

    // ── Logo firmy (opcjonalne, max 500KB, PNG/JPEG) ──────────────────────────

    @Column(name = "company_logo", columnDefinition = "BYTEA")
    private byte[] companyLogo;

    @Column(name = "company_logo_content_type", length = 50)
    private String companyLogoContentType;

    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        Class<?> oEffectiveClass = o instanceof HibernateProxy oProxy
                ? oProxy.getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy thisProxy
                ? thisProxy.getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) {
            return false;
        }
        UserSettingsEntity that = (UserSettingsEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy thisProxy
                ? thisProxy.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
