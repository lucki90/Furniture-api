package pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEventEntity;

@Repository
public interface KitchenProjectEventRepository extends JpaRepository<KitchenProjectEventEntity, Long> {

    /** Oś czasu projektu od najnowszego zdarzenia, z autorem. */
    @Query("SELECT e FROM KitchenProjectEventEntity e LEFT JOIN FETCH e.actor "
            + "WHERE e.project.id = :projectId ORDER BY e.createdAt DESC, e.id DESC")
    List<KitchenProjectEventEntity> findHistory(@Param("projectId") Long projectId);
}
