package pl.lucki.furniture_api.infrastructure.service.translation.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.service.translation.model.TranslationEntity;

@Repository
public interface TranslationRepository extends JpaRepository<TranslationEntity, Long> {

  List<TranslationEntity> findByCategory(String category);

  List<TranslationEntity> findByCategoryIn(List<String> categories);

  Optional<TranslationEntity> findByCategoryAndKey(String category, String key);
}
