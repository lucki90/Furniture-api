package pl.lucki.furniture_api.infrastructure.persistence.repository.pricing.catalog;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.UserPriceOverrideEntity;

@Repository
public interface UserPriceOverrideRepository extends JpaRepository<UserPriceOverrideEntity, Long> {

    @Query("SELECT upo FROM UserPriceOverrideEntity upo "
            + "WHERE upo.userId = :userId AND upo.priceEntryId = :priceEntryId AND upo.isActive = true")
    Optional<UserPriceOverrideEntity> findByUserIdAndPriceEntryId(Long userId, Long priceEntryId);

    @Query("SELECT upo FROM UserPriceOverrideEntity upo "
            + "WHERE upo.userId = :userId AND upo.isActive = true")
    List<UserPriceOverrideEntity> findByUserId(Long userId);
}
