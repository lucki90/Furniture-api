package pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectStatusEnum;

@Repository
public interface KitchenProjectRepository extends JpaRepository<KitchenProjectEntity, Long> {

    /**
     * Find all active projects for a specific owner.
     */
    List<KitchenProjectEntity> findByOwnerIdAndIsActiveTrueOrderByCreatedAtDesc(Long ownerId);

    /**
     * Find project by ID with all walls and cabinet placements eagerly loaded.
     */
    @Query("""
            SELECT DISTINCT p FROM KitchenProjectEntity p
            LEFT JOIN FETCH p.walls w
            LEFT JOIN FETCH w.cabinetPlacements
            WHERE p.id = :projectId AND p.isActive = true
            """)
    Optional<KitchenProjectEntity> findByIdWithWallsAndCabinets(@Param("projectId") Long projectId);

    /**
     * Find project by ID with all walls and cabinet placements eagerly loaded for a specific owner.
     */
    @Query("""
            SELECT DISTINCT p FROM KitchenProjectEntity p
            LEFT JOIN FETCH p.walls w
            LEFT JOIN FETCH w.cabinetPlacements
            WHERE p.id = :projectId AND p.owner.id = :ownerId AND p.isActive = true
            """)
    Optional<KitchenProjectEntity> findByIdWithWallsAndCabinetsAndOwnerId(
            @Param("projectId") Long projectId,
            @Param("ownerId") Long ownerId);

    /**
     * Find active project by ID with all walls and cabinet placements eagerly loaded for a specific owner.
     */
    @Query("""
            SELECT DISTINCT p FROM KitchenProjectEntity p
            LEFT JOIN FETCH p.walls w
            LEFT JOIN FETCH w.cabinetPlacements
            WHERE p.id = :projectId AND p.owner.id = :ownerId AND p.isActive = true
            """)
    Optional<KitchenProjectEntity> findActiveByIdWithWallsAndCabinetsAndOwnerId(
            @Param("projectId") Long projectId,
            @Param("ownerId") Long ownerId);

    /**
     * Find active project by ID for a specific owner.
     */
    Optional<KitchenProjectEntity> findByIdAndOwnerIdAndIsActiveTrue(Long projectId, Long ownerId);

    /**
     * Find all projects by status.
     */
    List<KitchenProjectEntity> findByStatusAndIsActiveTrueOrderByUpdatedAtDesc(ProjectStatusEnum status);

    /**
     * Find projects by owner and status.
     */
    List<KitchenProjectEntity> findByOwnerIdAndStatusAndIsActiveTrueOrderByUpdatedAtDesc(
            Long ownerId, ProjectStatusEnum status);

    /**
     * Check if project exists and belongs to owner.
     */
    boolean existsByIdAndOwnerIdAndIsActiveTrue(Long projectId, Long ownerId);

    /**
     * Count projects by owner.
     */
    long countByOwnerIdAndIsActiveTrue(Long ownerId);
}
