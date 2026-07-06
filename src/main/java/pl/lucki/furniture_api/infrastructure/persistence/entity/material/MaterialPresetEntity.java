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
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;

@Entity
@Table(
        name = "material_preset",
        indexes = @Index(name = "idx_material_preset_active", columnList = "is_active, sort_order")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaterialPresetEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(name = "translation_key", nullable = false, length = 255)
    private String translationKey;

    @Column(name = "description_translation_key", length = 255)
    private String descriptionTranslationKey;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "box_board_variant_id", nullable = false)
    private BoardVariantEntity boxBoardVariant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "front_board_variant_id", nullable = false)
    private BoardVariantEntity frontBoardVariant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "back_board_variant_id", nullable = false)
    private BoardVariantEntity backBoardVariant;

    @Column(name = "box_veneer_color_code", length = 100)
    private String boxVeneerColorCode;

    @Column(name = "front_veneer_color_code", length = 100)
    private String frontVeneerColorCode;

    @Column(name = "varnished_front", nullable = false)
    @Builder.Default
    private boolean varnishedFront = false;

    @Column(name = "is_default", nullable = false)
    @Builder.Default
    private boolean defaultPreset = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private int sortOrder = 0;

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
        MaterialPresetEntity that = (MaterialPresetEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy thisProxy
                ? thisProxy.getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
