package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

@Data
public class KitchenCabinetRequest {

    @NotBlank(message = "ex.cabinet.id.required")
    private String cabinetId;

    @NotBlank(message = "ex.cabinet.kitchenCabinetType.required")
    private String kitchenCabinetType;

    @Min(value = CabinetConstraints.WIDTH_MIN, message = "ex.cabinet.width.min")
    @Max(value = CabinetConstraints.WIDTH_MAX, message = "ex.cabinet.width.max")
    private int width;

    @Min(value = CabinetConstraints.HEIGHT_MIN, message = "ex.cabinet.height.min")
    @Max(value = CabinetConstraints.HEIGHT_MAX, message = "ex.cabinet.height.max")
    private int height;
}
