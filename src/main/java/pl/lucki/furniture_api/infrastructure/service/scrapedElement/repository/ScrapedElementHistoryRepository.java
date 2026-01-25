package pl.lucki.furniture_api.infrastructure.service.scrapedElement.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementHistoryEntity;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementId;

@Repository
public interface ScrapedElementHistoryRepository extends JpaRepository<ScrapedElementHistoryEntity, Long> {

  List<ScrapedElementHistoryEntity> findByScrapedElementId(ScrapedElementId scrapedElementId);
}
