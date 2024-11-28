package pl.lucki.furniture_api.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.util.MaterialTypeEnum;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class MaterialRequest {

    private MaterialTypeEnum boxMaterial;
    private int boxBoardThickness;
    private String boxColor;

    private MaterialTypeEnum frontMaterial;
    private int frontBoardThickness;
    private String frontColor;

}
