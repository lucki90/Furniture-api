package pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
import pl.lucki.furniture_api.kitchen.domain.project.WallTypeEnum;

@Repository
public interface KitchenWallRepository extends JpaRepository<KitchenWallEntity, Long> {

    /**
     * Find all walls for a project.
     */
    List<KitchenWallEntity> findByProjectIdAndIsActiveTrueOrderByWallTypeAsc(Long projectId);

    /**
     * Find wall by project and wall type.
     */
    Optional<KitchenWallEntity> findByProjectIdAndWallTypeAndIsActiveTrue(Long projectId, WallTypeEnum wallType);

    /**
     * Find wall with all cabinet placements eagerly loaded.
     */
    @Query("""
            SELECT w FROM KitchenWallEntity w
            LEFT JOIN FETCH w.cabinetPlacements
            WHERE w.id = :wallId AND w.isActive = true
            """)
    Optional<KitchenWallEntity> findByIdWithCabinets(@Param("wallId") Long wallId);

    /**
     * Check if wall type already exists in project.
     */
    boolean existsByProjectIdAndWallTypeAndIsActiveTrue(Long projectId, WallTypeEnum wallType);
}
