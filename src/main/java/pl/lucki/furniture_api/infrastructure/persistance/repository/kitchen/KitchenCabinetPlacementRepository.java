package pl.lucki.furniture_api.infrastructure.persistance.repository.kitchen;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistance.entity.kitchen.KitchenCabinetPlacementEntity;

@Repository
public interface KitchenCabinetPlacementRepository extends JpaRepository<KitchenCabinetPlacementEntity, Long> {

    /**
     * Find all cabinet placements for a wall.
     */
    List<KitchenCabinetPlacementEntity> findByWallIdAndIsActiveTrueOrderByPositionXAscPositionYDesc(Long wallId);

    /**
     * Count cabinets on a wall.
     */
    long countByWallIdAndIsActiveTrue(Long wallId);

    /**
     * Delete all placements for a wall (soft delete handled by service).
     */
    void deleteByWallId(Long wallId);
}
