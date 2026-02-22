package pl.lucki.furniture_api.infrastructure.persistence.repository.config;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.config.HingeThresholdEntity;

@Repository
public interface HingeThresholdRepository extends JpaRepository<HingeThresholdEntity, Long> {

    @Query("SELECT h FROM HingeThresholdEntity h WHERE h.isActive = true ORDER BY h.sortOrder ASC")
    List<HingeThresholdEntity> findAllActiveOrdered();
}
