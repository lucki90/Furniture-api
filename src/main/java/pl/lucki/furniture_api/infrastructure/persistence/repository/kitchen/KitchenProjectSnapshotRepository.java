package pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen;

import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectSnapshotEntity;

@Repository
public interface KitchenProjectSnapshotRepository extends JpaRepository<KitchenProjectSnapshotEntity, Long> {

    Optional<KitchenProjectSnapshotEntity> findByProjectIdAndProjectVersion(Long projectId, Integer projectVersion);

    boolean existsByProjectIdAndProjectVersion(Long projectId, Integer projectVersion);

    @Query("SELECT s.projectVersion FROM KitchenProjectSnapshotEntity s WHERE s.project.id = :projectId")
    Set<Integer> findVersions(@Param("projectId") Long projectId);
}
