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

/**
 * Entity representing per-user global settings (e.g. default kitchen dimensions).
 * One row per user (UNIQUE constraint on user_id).
 * Currently hardcoded to userId=1 (system user) — will be replaced with SecurityContext when auth is added.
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

    @Builder.Default
    @Column(name = "default_support_width_reduction_mm", nullable = false)
    private Integer defaultSupportWidthReductionMm = 50;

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
        UserSettingsEntity that = (UserSettingsEntity) o;
        return getId() != null && Objects.equals(getId(), that.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }
}
