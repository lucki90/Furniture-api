package pl.lucki.furniture_api.infrastructure.persistence.entity.material;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

/**
 * Entity representing a base material (e.g., CHIPBOARD, MDF, HDF). Each material belongs to a material type and has a
 * translation key for UI display.
 */
@Entity
@Table(
        name = "material",
        indexes = {
                @Index(name = "idx_material_type", columnList = "material_type_id"),
                @Index(name = "idx_material_code", columnList = "code"),
                @Index(name = "idx_material_active", columnList = "is_active")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_type_id", nullable = false)
    private MaterialTypeEntity materialType;

    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(name = "translation_key", nullable = false, length = 255)
    private String translationKey;

    /**
     * Gęstość materiału w kg/dm³ — właściwość fizyczna (np. CHIPBOARD=0.7, MDF=0.9, HDF=0.8).
     */
    @Column(name = "density_kg_dm3", precision = 6, scale = 4)
    private BigDecimal densityKgDm3;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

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
        MaterialEntity that = (MaterialEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

}
