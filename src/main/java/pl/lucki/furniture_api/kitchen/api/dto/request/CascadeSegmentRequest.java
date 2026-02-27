package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

/**
 * DTO dla pojedynczego segmentu szafki kaskadowej (UPPER_CASCADE).
 * Szafka kaskadowa składa się z dokładnie 2 segmentów o różnych głębokościach.
 * Segment dolny (orderIndex=0) jest głębszy, górny (orderIndex=1) płytszy.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CascadeSegmentRequest {

    /**
     * Kolejność segmentu: 0 = dolny (głębszy), 1 = górny (płytszy).
     */
    @Min(value = 0, message = "cascade.segment.orderIndex.min")
    @Max(value = 1, message = "cascade.segment.orderIndex.max")
    private int orderIndex;

    /**
     * Wysokość segmentu w mm (100-900).
     */
    @Min(value = 100, message = "cascade.segment.height.min")
    @Max(value = 900, message = "cascade.segment.height.max")
    private int height;

    /**
     * Głębokość segmentu w mm.
     * Dolny segment: 300-560mm, górny segment: 250-400mm.
     */
    @Min(value = 250, message = "cascade.segment.depth.min")
    @Max(value = 560, message = "cascade.segment.depth.max")
    private int depth;

    /**
     * Typ frontu segmentu: ONE_DOOR lub OPEN.
     */
    @NotNull(message = "cascade.segment.frontType.required")
    private FrontTypeEnum frontType;

    /**
     * Liczba półek wewnątrz segmentu (0-4).
     */
    @Min(value = 0, message = "cascade.segment.shelfQuantity.min")
    @Max(value = 4, message = "cascade.segment.shelfQuantity.max")
    private int shelfQuantity;
}
