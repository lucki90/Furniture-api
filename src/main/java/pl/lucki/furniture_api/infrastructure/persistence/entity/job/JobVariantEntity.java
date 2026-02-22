package pl.lucki.furniture_api.infrastructure.persistence.entity.job;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;

/**
 * Entity representing a specific job variant with price and optional conditions. Example: BOARD_CUTTING +
 * NORMAL_LESS_THAN_20 + threshold 20mm → price_entry_id=5
 */
@Entity
@Table(name = "job_variant")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class JobVariantEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private JobEntity job;

    @Column(name = "variant_code", nullable = false, length = 100)
    private String variantCode;

    @Column(name = "unit", nullable = false, length = 50)
    private String unit;

    @Column(name = "material_id")
    private Long materialId;

    @Column(name = "thickness_threshold_mm")
    private Integer thicknessThresholdMm;

    @Column(name = "price_entry_id", nullable = false)
    private Long priceEntryId;

    @Column(name = "translation_key", length = 255)
    private String translationKey;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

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
        JobVariantEntity that = (JobVariantEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
