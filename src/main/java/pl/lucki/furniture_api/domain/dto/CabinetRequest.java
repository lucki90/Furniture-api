package pl.lucki.furniture_api.domain.dto;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "cabinet")
public class CabinetRequest {

    private BigDecimal height;
    private BigDecimal width;
    private BigDecimal depth;
    private int shelfQuantity;
    private boolean oneFront;
    private boolean needBacks;

    private MaterialRequest materialRequest;

}
