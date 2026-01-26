package pl.lucki.furniture_api.infrastructure.service.pricing.catalog.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.model.PriceEntryId;

@Repository
public interface PriceEntryRepository extends JpaRepository<PriceEntryEntity, PriceEntryId> {

  @Query("SELECT p FROM PriceEntryEntity p WHERE p.priceEntryId.category = :category")
  List<PriceEntryEntity> findByCategory(@Param("category") String category);

  @Query("SELECT p FROM PriceEntryEntity p WHERE p.isActive = true")
  List<PriceEntryEntity> findAllActive();

  @Query("SELECT p FROM PriceEntryEntity p WHERE p.isActive = true AND p.priceEntryId.category = :category")
  List<PriceEntryEntity> findActiveByCat(@Param("category") String category);

  default Optional<PriceEntryEntity> findByKey(String category, String variantKey) {
    return findById(new PriceEntryId(category, variantKey));
  }

  @Query("SELECT p FROM PriceEntryEntity p WHERE p.priceEntryId.variantKey = :variantKey AND p.isActive = true")
  Optional<PriceEntryEntity> findByVariantKey(@Param("variantKey") String variantKey);
}
