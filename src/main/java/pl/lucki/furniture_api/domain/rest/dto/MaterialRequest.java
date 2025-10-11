package pl.lucki.furniture_api.domain.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.util.MaterialTypeEnum;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class MaterialRequest {

    private MaterialTypeEnum boxMaterial;
    private int boxBoardThickness;
    private String boxColor;
    private String boxVeneerColor;

    private MaterialTypeEnum frontMaterial;
    private int frontBoardThickness;
    private String frontColor;
    private String frontVeneerColor;

}
