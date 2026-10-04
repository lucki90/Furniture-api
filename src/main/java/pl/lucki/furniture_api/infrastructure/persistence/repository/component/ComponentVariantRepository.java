package pl.lucki.furniture_api.infrastructure.persistence.repository.component;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentVariantEntity;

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

    /**
     * Finds all component variants with pagination.
     */
    @Query("SELECT cv FROM ComponentVariantEntity cv JOIN FETCH cv.component ORDER BY cv.component.code, cv.modelCode")
    Page<ComponentVariantEntity> findAllPaged(Pageable pageable);

    /**
     * Finds active component variants with pagination.
     */
    @Query("SELECT cv FROM ComponentVariantEntity cv JOIN FETCH cv.component WHERE cv.isActive = true ORDER BY cv.component.code, cv.modelCode")
    Page<ComponentVariantEntity> findAllActivePaged(Pageable pageable);

    /**
     * Searches component variants by component code or model code.
     */
    @Query("SELECT cv FROM ComponentVariantEntity cv JOIN FETCH cv.component c "
            + "WHERE LOWER(c.code) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(cv.modelCode) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "ORDER BY c.code, cv.modelCode")
    Page<ComponentVariantEntity> searchByCodeOrModel(@Param("search") String search, Pageable pageable);

    /**
     * Searches active component variants by component code or model code. The active flag is applied to both
     * alternatives of the text match, in the query, before pagination.
     */
    @Query("SELECT cv FROM ComponentVariantEntity cv JOIN FETCH cv.component c "
            + "WHERE (LOWER(c.code) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(cv.modelCode) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND cv.isActive = true "
            + "ORDER BY c.code, cv.modelCode")
    Page<ComponentVariantEntity> searchActiveByCodeOrModel(@Param("search") String search, Pageable pageable);

    /**
     * Returns all component variants with component eagerly loaded (avoids N+1). Ordered by category, component code,
     * model code — for user price panel display.
     */
    @Query("SELECT cv FROM ComponentVariantEntity cv JOIN FETCH cv.component c "
            + "ORDER BY c.category, c.code, cv.modelCode")
    List<ComponentVariantEntity> findAllWithComponent();
}
