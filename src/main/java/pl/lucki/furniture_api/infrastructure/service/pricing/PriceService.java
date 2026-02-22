package pl.lucki.furniture_api.infrastructure.service.pricing;

import java.math.BigDecimal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.UserPriceOverrideEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.pricing.catalog.UserPriceOverrideRepository;

/**
 * Central service for price retrieval with user-specific override support. Follows the chain: user_price_override →
 * price_entry.current_price
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceService {

    private final UserPriceOverrideRepository overrideRepository;

    /**
     * Returns the effective price for a given price entry. If the user has a custom price override, it takes precedence
     * over the default price.
     *
     * @param defaultPrice the default price from price_entry
     * @param priceEntryId the ID of the price entry
     * @param userId       the user ID (nullable - if null, returns default price)
     * @return effective price considering user override
     */
    public BigDecimal getEffectivePrice(BigDecimal defaultPrice, Long priceEntryId, Long userId) {
        if (userId == null || priceEntryId == null) {
            return defaultPrice;
        }

        Optional<UserPriceOverrideEntity> override =
                overrideRepository.findByUserIdAndPriceEntryId(userId, priceEntryId);

        if (override.isPresent()) {
            log.debug("Using user price override|userId={}|priceEntryId={}|customPrice={}",
                    userId, priceEntryId, override.get().getCustomPrice());
            return override.get().getCustomPrice();
        }

        return defaultPrice;
    }
}
