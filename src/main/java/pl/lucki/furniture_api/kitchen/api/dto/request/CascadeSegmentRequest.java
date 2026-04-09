package pl.lucki.furniture_api.kitchen.api.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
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
    @Min(value = 0, message = "ex.cascade.segment.orderIndex.min")
    @Max(value = 1, message = "ex.cascade.segment.orderIndex.max")
    private int orderIndex;

    /**
     * Wysokość segmentu w mm (100-900).
     */
    @Min(value = 100, message = "ex.cascade.segment.height.min")
    @Max(value = 900, message = "ex.cascade.segment.height.max")
    private int height;

    /**
     * Głębokość segmentu w mm.
     * Dolny segment: 300-560mm, górny segment: 250-400mm.
     */
    @Min(value = 250, message = "ex.cascade.segment.depth.min")
    @Max(value = 560, message = "ex.cascade.segment.depth.max")
    private int depth;

    /**
     * Typ frontu segmentu: ONE_DOOR lub OPEN.
     * Nadpisywany przez isLiftUp=true → UPWARDS.
     */
    @NotNull(message = "ex.cascade.segment.frontType.required")
    private FrontTypeEnum frontType;

    /**
     * Liczba półek wewnątrz segmentu (0-4).
     */
    @Min(value = 0, message = "ex.cascade.segment.shelfQuantity.min")
    @Max(value = 4, message = "ex.cascade.segment.shelfQuantity.max")
    private int shelfQuantity;

    /**
     * True = front segmentu to klapa lift-up (UPWARDS), false = standardowe drzwi obrotowe.
     * Nadpisuje pole frontType (gdy true → zawsze UPWARDS).
     * Uwaga: @JsonProperty wymagany — Lombok getter to isLiftUp() → Jackson mapuje na "liftUp" bez adnotacji.
     */
    @JsonProperty("isLiftUp")
    private boolean liftUp;

    /**
     * True = front wychodzi ponad górny wieniec segmentu (isFrontExtended).
     * Zalecane tylko dla segmentu dolnego (orderIndex=0).
     * Uwaga: @JsonProperty wymagany — Lombok getter to isFrontExtended().
     */
    @JsonProperty("isFrontExtended")
    private boolean frontExtended;

    /**
     * Zwraca efektywny typ frontu z uwzględnieniem isLiftUp.
     * Gdy isLiftUp=true → UPWARDS, w przeciwnym razie używa frontType (domyślnie ONE_DOOR).
     */
    public FrontTypeEnum getEffectiveFrontType() {
        if (liftUp) {
            return FrontTypeEnum.UPWARDS;
        }
        return frontType != null ? frontType : FrontTypeEnum.ONE_DOOR;
    }
}
