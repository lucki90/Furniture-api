package pl.lucki.furniture_api.infrastructure.persistence.repository.pricing.catalog;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;

/**
 * Repository for price entries. Uses Long ID as primary key.
 */
@Repository
public interface PriceEntryRepository extends JpaRepository<PriceEntryEntity, Long> {

    @Query("SELECT p FROM PriceEntryEntity p WHERE p.isActive = true")
    List<PriceEntryEntity> findAllActive();

    /**
     * Finds all active price entries with given IDs.
     */
    @Query("SELECT p FROM PriceEntryEntity p WHERE p.id IN :ids AND p.isActive = true")
    List<PriceEntryEntity> findActiveByIds(@Param("ids") List<Long> ids);

    /**
     * Finds all price entries with pagination support.
     */
    @Query("SELECT p FROM PriceEntryEntity p ORDER BY p.id ASC")
    Page<PriceEntryEntity> findAllPaged(Pageable pageable);

    /**
     * Finds active price entries with pagination support.
     */
    @Query("SELECT p FROM PriceEntryEntity p WHERE p.isActive = true ORDER BY p.id ASC")
    Page<PriceEntryEntity> findAllActivePaged(Pageable pageable);

    /**
     * Searches price entries by name (case-insensitive).
     */
    @Query("SELECT p FROM PriceEntryEntity p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<PriceEntryEntity> searchByName(@Param("name") String name, Pageable pageable);

    /**
     * Searches active price entries by name (case-insensitive).
     */
    @Query("""
            SELECT p FROM PriceEntryEntity p
            WHERE p.isActive = true
              AND LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))
            """)
    Page<PriceEntryEntity> searchActiveByName(@Param("name") String name, Pageable pageable);

    /**
     * Finds a single active price entry by exact name ignoring case.
     */
    java.util.Optional<PriceEntryEntity> findFirstByNameIgnoreCaseAndIsActiveTrue(String name);
}
