package pl.lucki.furniture_api.kitchen.api.dto.request;

import java.util.List;
import lombok.Data;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenWall;

@Data
public class KitchenLayoutRequest {

    private KitchenWall wall;

    private List<KitchenCabinetRequest> cabinets;
}
