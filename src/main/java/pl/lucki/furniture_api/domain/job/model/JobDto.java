package pl.lucki.furniture_api.domain.job.model;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.util.StringListComparator;

@Data
@EqualsAndHashCode
@SuperBuilder(toBuilder = true)
public abstract class JobDto implements Comparable<JobDto> {

    private static final Comparator<JobDto> COMPARATOR = Comparator
            .comparing(JobDto::getCategory, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(JobDto::getType, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(JobDto::getAdditionalInfo, Comparator.nullsFirst(new StringListComparator()));

    private String category;
    private String type;
    private String translationKey;
    private List<String> additionalInfo;
    private PriceEntryDto priceEntry;

    @Builder.Default
    @EqualsAndHashCode.Exclude
    private double quantity = 0.0;

    @Builder.Default
    @EqualsAndHashCode.Exclude
    private BigDecimal totalPrice = BigDecimal.ZERO;

    public abstract JobDto copy();

    @Override
    public int compareTo(JobDto other) {
        if (other == null) {
            return 1;
        }
        return COMPARATOR.compare(this, other);
    }

}
