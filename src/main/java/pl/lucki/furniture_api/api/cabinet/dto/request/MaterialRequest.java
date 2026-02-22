package pl.lucki.furniture_api.api.cabinet.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class MaterialRequest {

    private String boxMaterial;
    private int boxBoardThickness;
    private String boxColor;
    private String boxVeneerColor;

    private String frontMaterial;
    private int frontBoardThickness;
    private String frontColor;
    private String frontVeneerColor;

}
