package pl.lucki.furniture_api.infrastructure.persistence.repository.material;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;

@Repository
public interface MaterialRepository extends JpaRepository<MaterialEntity, Long> {

    Optional<MaterialEntity> findByCode(String code);

    @Query("SELECT m FROM MaterialEntity m WHERE m.active = true ORDER BY m.code")
    List<MaterialEntity> findAllActive();

    @Query("SELECT m FROM MaterialEntity m  WHERE m.code = :code AND m.active = true")
    Optional<MaterialEntity> findByCodeWithVariants(String code);

    @Query("SELECT m FROM MaterialEntity m  WHERE m.active = true")
    List<MaterialEntity> findAllActiveWithVariants();
}
