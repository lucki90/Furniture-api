package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

@Data
public class KitchenCabinetRequest {

    @NotBlank(message = "cabinet.id.required")
    private String cabinetId;

    @NotBlank(message = "cabinet.kitchenCabinetType.required")
    private String kitchenCabinetType;

    @Min(value = CabinetConstraints.WIDTH_MIN, message = "cabinet.width.min")
    @Max(value = CabinetConstraints.WIDTH_MAX, message = "cabinet.width.max")
    private int width;

    @Min(value = CabinetConstraints.HEIGHT_MIN, message = "cabinet.height.min")
    @Max(value = CabinetConstraints.HEIGHT_MAX, message = "cabinet.height.max")
    private int height;
}
