package pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lucki.furniture_api.infrastructure.persistence.entity.BaseEntity;

/**
 * Wersja projektu: migawka {@code ProjectSnapshot} w JSON, jedna na numer wersji projektu.
 */
@Entity
@Table(
        name = "kitchen_project_snapshot",
        uniqueConstraints = @UniqueConstraint(name = "uk_project_snapshot_version",
                columnNames = {"project_id", "project_version"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KitchenProjectSnapshotEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private KitchenProjectEntity project;

    @Column(name = "project_version", nullable = false)
    private Integer projectVersion;

    @Column(name = "snapshot_json", nullable = false, columnDefinition = "TEXT")
    private String snapshotJson;
}
