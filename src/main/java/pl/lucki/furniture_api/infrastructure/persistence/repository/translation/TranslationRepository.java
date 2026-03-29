package pl.lucki.furniture_api.infrastructure.persistence.repository.translation;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.translation.TranslationEntity;

@Repository
public interface TranslationRepository extends JpaRepository<TranslationEntity, Long> {

    /**
     * Finds a translation by key and language (for upsert operations).
     */
    Optional<TranslationEntity> findByTranslationKeyAndLang(String translationKey, String lang);
}
