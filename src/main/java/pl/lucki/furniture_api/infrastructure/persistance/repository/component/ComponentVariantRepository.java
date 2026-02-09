package pl.lucki.furniture_api.infrastructure.persistance.repository.component;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistance.entity.component.ComponentVariantEntity;

@Repository
public interface ComponentVariantRepository extends JpaRepository<ComponentVariantEntity, Long> {

  @Query("SELECT cv FROM ComponentVariantEntity cv JOIN cv.component c "
      + "WHERE c.code = :componentCode AND cv.modelCode = :modelCode AND cv.isActive = true")
  Optional<ComponentVariantEntity> findByComponentCodeAndModelCode(String componentCode,
      String modelCode);

  @Query("SELECT cv FROM ComponentVariantEntity cv WHERE cv.component.id = :componentId AND cv.isActive = true")
  List<ComponentVariantEntity> findByComponentId(Long componentId);

  @Query("SELECT cv FROM ComponentVariantEntity cv JOIN cv.component c "
      + "WHERE c.code = :componentCode AND cv.isActive = true")
  List<ComponentVariantEntity> findByComponentCode(String componentCode);

  @Query("SELECT cv FROM ComponentVariantEntity cv JOIN cv.component c "
      + "WHERE c.category = :category AND cv.isActive = true")
  List<ComponentVariantEntity> findByCategory(String category);
}
