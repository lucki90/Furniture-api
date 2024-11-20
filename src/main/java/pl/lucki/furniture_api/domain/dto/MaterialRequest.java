package pl.lucki.furniture_api.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class MaterialRequest {

    private MaterialTypeEnum boxMaterial;
    private BigDecimal boxBoardThickness;
    private String boxColor;

    private MaterialTypeEnum frontMaterial;
    private BigDecimal frontBoardThickness;
    private String frontColor;

}
