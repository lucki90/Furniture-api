package pl.lucki.furniture_api.api.cabinet.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class MaterialRequest {

    @NotBlank(message = "ex.material.boxMaterial.required")
    private String boxMaterial;

    @Min(value = CabinetConstraints.BOARD_THICKNESS_MIN, message = "ex.material.boxBoardThickness.min")
    @Max(value = CabinetConstraints.BOARD_THICKNESS_MAX, message = "ex.material.boxBoardThickness.max")
    private int boxBoardThickness;

    @NotBlank(message = "ex.material.boxColor.required")
    private String boxColor;

    private String boxVeneerColor;

    private String frontMaterial;

    @Min(value = CabinetConstraints.BOARD_THICKNESS_MIN, message = "ex.material.frontBoardThickness.min")
    @Max(value = CabinetConstraints.BOARD_THICKNESS_MAX, message = "ex.material.frontBoardThickness.max")
    private int frontBoardThickness;

    private String frontColor;
    private String frontVeneerColor;

}
