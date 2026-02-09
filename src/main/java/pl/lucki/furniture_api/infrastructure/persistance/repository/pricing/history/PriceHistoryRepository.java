package pl.lucki.furniture_api.infrastructure.persistance.repository.pricing.history;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistance.entity.pricing.history.PriceHistoryEntity;

@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistoryEntity, Long> {

  @Query("SELECT h FROM PriceHistoryEntity h WHERE h.priceEntryId = :priceEntryId ORDER BY h.recordedAt DESC")
  List<PriceHistoryEntity> findByPriceEntryId(@Param("priceEntryId") Long priceEntryId);

  @Query("SELECT h FROM PriceHistoryEntity h WHERE h.priceEntryId = :priceEntryId ORDER BY h.recordedAt DESC LIMIT 1")
  Optional<PriceHistoryEntity> findLatestByPriceEntryId(@Param("priceEntryId") Long priceEntryId);
}
