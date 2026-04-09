package pl.lucki.furniture_api.kitchen.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenWall;

@Data
public class KitchenLayoutRequest {

    @NotNull(message = "ex.layout.wall.required")
    private KitchenWall wall;

    @Valid
    private List<KitchenCabinetRequest> cabinets;
}
