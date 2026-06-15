package pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.PositioningMode;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;

/**
 * Entity representing a cabinet placement on a kitchen wall. Stores position, cabinet configuration and calculated
 * costs.
 */
@Entity
@Table(
        name = "kitchen_cabinet_placement",
        indexes = {
                @Index(name = "idx_cabinet_placement_wall", columnList = "wall_id"),
                @Index(name = "idx_cabinet_placement_type", columnList = "cabinet_type")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KitchenCabinetPlacementEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "wall_id", nullable = false)
    private KitchenWallEntity wall;

    // Position on the wall (mm from left edge and from floor)
    @Column(name = "position_x", nullable = false)
    private Integer positionX;

    @Column(name = "position_y", nullable = false)
    private Integer positionY;

    // Cabinet type
    @Enumerated(EnumType.STRING)
    @Column(name = "cabinet_type", nullable = false, length = 50)
    private KitchenCabinetTypeEnum cabinetType;

    // Cabinet dimensions
    @Column(name = "width_mm", nullable = false)
    private Integer widthMm;

    @Column(name = "height_mm", nullable = false)
    private Integer heightMm;

    @Column(name = "depth_mm", nullable = false)
    private Integer depthMm;

    // Material configuration
    @Column(name = "box_material_code", nullable = false, length = 50)
    private String boxMaterialCode;

    @Column(name = "box_thickness_mm", nullable = false)
    private Integer boxThicknessMm;

    @Column(name = "box_color_code", nullable = false, length = 50)
    private String boxColorCode;

    @Column(name = "front_material_code", length = 50)
    private String frontMaterialCode;

    @Column(name = "front_thickness_mm")
    private Integer frontThicknessMm;

    @Column(name = "front_color_code", length = 50)
    private String frontColorCode;

    // Additional configuration stored as JSON
    @Column(name = "configuration_json", columnDefinition = "TEXT")
    private String configurationJson;

    // Opening type
    @Column(name = "opening_type", length = 50)
    private String openingType;

    // Calculated costs
    @Column(name = "boards_cost", precision = 10, scale = 2)
    private BigDecimal boardsCost;

    @Column(name = "components_cost", precision = 10, scale = 2)
    private BigDecimal componentsCost;

    @Column(name = "jobs_cost", precision = 10, scale = 2)
    private BigDecimal jobsCost;

    @Column(name = "total_cost", precision = 10, scale = 2)
    private BigDecimal totalCost;

    // Positioning mode for upper cabinets
    @Enumerated(EnumType.STRING)
    @Column(name = "positioning_mode", length = 30)
    private PositioningMode positioningMode;

    @Column(name = "gap_from_countertop_mm")
    private Integer gapFromCountertopMm;

    @Column(name = "gap_from_anchor_mm")
    private Integer gapFromAnchorMm;

    /**
     * Gdy true, żadna szafka wisząca nie może być umieszczona nad tym elementem (FULL-zone).
     */
    @Column(name = "block_upper_above", nullable = false)
    @Builder.Default
    private Boolean blockUpperAbove = false;

    /**
     * Pusta przestrzeń (mm) przed tą szafką w auto-layoutie ściany. Używane głównie dla wysp, gdzie środek strony BACK
     * chcemy zostawić wolny pod krzesła. Default 0.
     */
    @Column(name = "gap_before_mm", nullable = false)
    @Builder.Default
    private Integer gapBeforeMm = 0;

    /**
     * Strona wyspy (FRONT/BACK). Dla szafek na ścianie ISLAND — określa po której stronie stoi. Default FRONT dla
     * kompatybilności wstecznej i dla wszystkich nie-ISLAND ścian.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "cabinet_side", nullable = false, length = 10)
    @Builder.Default
    private CabinetSideEnum cabinetSide = CabinetSideEnum.FRONT;

    // Display order within wall
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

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
        KitchenCabinetPlacementEntity that = (KitchenCabinetPlacementEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy thisProxy
                ? thisProxy.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
