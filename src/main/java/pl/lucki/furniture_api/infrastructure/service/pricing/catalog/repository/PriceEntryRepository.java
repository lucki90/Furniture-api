package pl.lucki.furniture_api.infrastructure.service.pricing.catalog.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryEntity;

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
}
