package pl.lucki.furniture_api.infrastructure.persistence.entity.config;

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

/**
 * Entity representing a depth-to-slide-length mapping for a drawer system. Maps internal cabinet depth to the required
 * slide rail length.
 */
@Entity
@Table(name = "drawer_slide_mapping")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DrawerSlideMappingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drawer_system_id", nullable = false)
    private DrawerSystemEntity drawerSystem;

    @Column(name = "max_depth_mm", nullable = false)
    private Integer maxDepthMm;

    @Column(name = "slide_length_mm", nullable = false)
    private Integer slideLengthMm;

    @Column(name = "is_max_value", nullable = false)
    private Boolean isMaxValue = false;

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
        DrawerSlideMappingEntity that = (DrawerSlideMappingEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
