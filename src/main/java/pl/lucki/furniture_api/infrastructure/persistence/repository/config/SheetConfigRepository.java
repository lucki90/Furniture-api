package pl.lucki.furniture_api.infrastructure.persistence.repository.config;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.config.SheetConfigEntity;

@Repository
public interface SheetConfigRepository extends JpaRepository<SheetConfigEntity, Long> {

    Optional<SheetConfigEntity> findByConfigKey(String configKey);

    @Query("SELECT sc FROM SheetConfigEntity sc WHERE sc.isActive = true")
    List<SheetConfigEntity> findAllActive();
}
