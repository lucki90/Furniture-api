package pl.lucki.furniture_api.infrastructure.persistence.repository.material;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialTypeEntity;

@Repository
public interface MaterialTypeRepository extends JpaRepository<MaterialTypeEntity, Long> {

    Optional<MaterialTypeEntity> findByCode(String code);

    @Query("SELECT mt FROM MaterialTypeEntity mt WHERE mt.active = true ORDER BY mt.code")
    List<MaterialTypeEntity> findAllActive();
}
