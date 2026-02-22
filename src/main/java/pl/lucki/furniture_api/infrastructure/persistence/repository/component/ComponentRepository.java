package pl.lucki.furniture_api.infrastructure.persistence.repository.component;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentEntity;

@Repository
public interface ComponentRepository extends JpaRepository<ComponentEntity, Long> {

    Optional<ComponentEntity> findByCode(String code);

    @Query("SELECT c FROM ComponentEntity c WHERE c.isActive = true ORDER BY c.code")
    List<ComponentEntity> findAllActive();

    @Query("SELECT c FROM ComponentEntity c LEFT JOIN FETCH c.variants WHERE c.code = :code AND c.isActive = true")
    Optional<ComponentEntity> findByCodeWithVariants(String code);

    @Query("SELECT DISTINCT c FROM ComponentEntity c LEFT JOIN FETCH c.variants WHERE c.isActive = true")
    List<ComponentEntity> findAllActiveWithVariants();
}
