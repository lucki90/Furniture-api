package pl.lucki.furniture_api.domain.component.model;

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
public abstract class ComponentDto implements Comparable<ComponentDto> {

    private static final Comparator<ComponentDto> COMPARATOR = Comparator
            .comparing(ComponentDto::getCategory, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(ComponentDto::getModel, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(ComponentDto::getInfo, Comparator.nullsFirst(Comparator.naturalOrder()))
            .thenComparing(ComponentDto::getAdditionalInfo, Comparator.nullsFirst(new StringListComparator()));

    private String category;
    private String model;
    private String info;
    private PriceEntryDto priceEntry;
    private String translationKey;
    private List<String> additionalInfo;

    @Builder.Default
    @EqualsAndHashCode.Exclude
    private double quantity = 0.0;

    @Builder.Default
    @EqualsAndHashCode.Exclude
    private BigDecimal totalPrice = BigDecimal.ZERO;

    public abstract ComponentDto copy();

    @Override
    public int compareTo(ComponentDto other) {
        if (other == null) {
            return 1;
        }
        return COMPARATOR.compare(this, other);
    }

}
