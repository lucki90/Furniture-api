package pl.lucki.furniture_api.infrastructure.service.scrapedElement.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementHistoryEntity;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementId;

@Repository
public interface ScrapedElementHistoryRepository extends JpaRepository<ScrapedElementHistoryEntity, ScrapedElementId> {

}
