package pl.lucki.furniture_api.infrastructure.persistence.repository.material;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialPresetEntity;

@Repository
public interface MaterialPresetRepository extends JpaRepository<MaterialPresetEntity, Long> {

    @Query("""
            SELECT preset FROM MaterialPresetEntity preset
            JOIN FETCH preset.boxBoardVariant boxVariant
            JOIN FETCH boxVariant.material boxMaterial
            JOIN FETCH preset.frontBoardVariant frontVariant
            JOIN FETCH frontVariant.material frontMaterial
            JOIN FETCH preset.backBoardVariant backVariant
            JOIN FETCH backVariant.material backMaterial
            WHERE preset.active = true
            ORDER BY preset.sortOrder, preset.code
            """)
    List<MaterialPresetEntity> findAllActiveWithVariants();
}
