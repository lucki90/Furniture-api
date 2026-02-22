package pl.lucki.furniture_api.infrastructure.persistence.repository.config;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.config.GasLiftMatrixEntity;

@Repository
public interface GasLiftMatrixRepository extends JpaRepository<GasLiftMatrixEntity, Long> {

    @Query("SELECT g FROM GasLiftMatrixEntity g WHERE g.liftType = :liftType ORDER BY g.maxWidthMm, g.maxHeightMm")
    List<GasLiftMatrixEntity> findByLiftType(String liftType);

    @Query("SELECT g FROM GasLiftMatrixEntity g WHERE g.liftType = :liftType AND g.isAvailable = true "
            + "ORDER BY g.maxWidthMm, g.maxHeightMm")
    List<GasLiftMatrixEntity> findAvailableByLiftType(String liftType);
}
