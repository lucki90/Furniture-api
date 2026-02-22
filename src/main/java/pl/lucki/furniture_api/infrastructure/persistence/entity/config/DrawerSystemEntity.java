package pl.lucki.furniture_api.infrastructure.persistence.entity.config;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.proxy.HibernateProxy;

/**
 * Entity representing a drawer system specification. Contains system parameters (board thickness, min depth) and slide
 * length mappings.
 */
@Entity
@Table(name = "drawer_system")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DrawerSystemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "system_code", nullable = false, unique = true, length = 50)
    private String systemCode;

    @Column(name = "manufacturer", length = 100)
    private String manufacturer;

    @Column(name = "board_thickness_mm", nullable = false)
    private Integer boardThicknessMm;

    @Column(name = "min_slide_adjusted_depth", nullable = false)
    private Integer minSlideAdjustedDepth;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "translation_key", length = 255)
    private String translationKey;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @OneToMany(mappedBy = "drawerSystem", fetch = FetchType.LAZY)
    @OrderBy("maxDepthMm ASC")
    private List<DrawerSlideMappingEntity> slideMappings = new ArrayList<>();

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
        DrawerSystemEntity that = (DrawerSystemEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
