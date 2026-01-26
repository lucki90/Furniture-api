package pl.lucki.furniture_api.infrastructure.service.pricing.history.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.model.PriceHistoryEntity;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistoryEntity, Long> {

  @Query("SELECT h FROM PriceHistoryEntity h WHERE h.category = :category AND h.variantKey = :variantKey ORDER BY h.recordedAt DESC")
  List<PriceHistoryEntity> findByPriceEntry(@Param("category") String category,
      @Param("variantKey") String variantKey);

  @Query("SELECT h FROM PriceHistoryEntity h WHERE h.category = :category AND h.variantKey = :variantKey ORDER BY h.recordedAt DESC LIMIT 1")
  PriceHistoryEntity findLatestByPriceEntry(@Param("category") String category,
      @Param("variantKey") String variantKey);
}
