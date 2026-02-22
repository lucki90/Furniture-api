package pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

/**
 * Entity representing a wall in a kitchen project. Each wall has dimensions and contains cabinet placements.
 */
@Entity
@Table(
        name = "kitchen_wall",
        indexes = {
                @Index(name = "idx_kitchen_wall_project", columnList = "project_id"),
                @Index(name = "idx_kitchen_wall_type", columnList = "wall_type")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KitchenWallEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private KitchenProjectEntity project;

    @Enumerated(EnumType.STRING)
    @Column(name = "wall_type", nullable = false, length = 50)
    private WallTypeEnum wallType;

    @Column(name = "width_mm", nullable = false)
    private Integer widthMm;

    @Column(name = "height_mm", nullable = false)
    private Integer heightMm;

    @Column(name = "wall_cost", precision = 12, scale = 2)
    private BigDecimal wallCost;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "wall", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("positionX ASC, positionY DESC")
    @Builder.Default
    private Set<KitchenCabinetPlacementEntity> cabinetPlacements = new LinkedHashSet<>();

    // Helper methods
    public void addCabinetPlacement(KitchenCabinetPlacementEntity placement) {
        cabinetPlacements.add(placement);
        placement.setWall(this);
    }

    public void removeCabinetPlacement(KitchenCabinetPlacementEntity placement) {
        cabinetPlacements.remove(placement);
        placement.setWall(null);
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        Class<?> oEffectiveClass = o instanceof HibernateProxy
                ? ((HibernateProxy) o).getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass()
                : this.getClass();
        if (thisEffectiveClass != oEffectiveClass) {
            return false;
        }
        KitchenWallEntity that = (KitchenWallEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
