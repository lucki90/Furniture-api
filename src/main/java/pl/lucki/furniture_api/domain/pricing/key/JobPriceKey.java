package pl.lucki.furniture_api.domain.pricing.key;

import java.util.Objects;
import pl.lucki.furniture_api.domain.job.JobCategoryEnum;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

/**
 * Type-safe key for job prices. Category format: job category name (e.g., "BOARD_CUTTING", "MILLING") Variant format:
 * type name (e.g., "NORMAL_LESS_THAN_20", "HINGE_MILLING")
 */
public record JobPriceKey(
        JobCategoryEnum category,
        String type
) {

    public JobPriceKey {
        Objects.requireNonNull(category, "category cannot be null");
        Objects.requireNonNull(type, "type cannot be null");
        if (type.isBlank()) {
            throw new BaseValidationException(
                    "ex.validation.job.price.key.type.blank",
                    "type cannot be blank");
        }
    }

    public static JobPriceKey from(JobDto job) {
        Objects.requireNonNull(job, "job cannot be null");
        return new JobPriceKey(
                JobCategoryEnum.valueOf(job.getCategory()),
                job.getType()
        );
    }

    public static JobPriceKey of(JobCategoryEnum category, String type) {
        return new JobPriceKey(category, type);
    }

    public String toCategory() {
        return category.name();
    }

    public String toVariantKey() {
        return type;
    }
}
