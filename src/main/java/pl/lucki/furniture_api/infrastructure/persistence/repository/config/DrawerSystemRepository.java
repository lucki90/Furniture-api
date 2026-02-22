package pl.lucki.furniture_api.infrastructure.persistence.repository.config;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.config.DrawerSystemEntity;

@Repository
public interface DrawerSystemRepository extends JpaRepository<DrawerSystemEntity, Long> {

    Optional<DrawerSystemEntity> findBySystemCode(String systemCode);

    @Query("SELECT ds FROM DrawerSystemEntity ds LEFT JOIN FETCH ds.slideMappings "
            + "WHERE ds.systemCode = :systemCode AND ds.isActive = true")
    Optional<DrawerSystemEntity> findBySystemCodeWithMappings(String systemCode);

    @Query("SELECT ds FROM DrawerSystemEntity ds WHERE ds.isActive = true")
    List<DrawerSystemEntity> findAllActive();
}
