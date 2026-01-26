package pl.lucki.furniture_api.kitchen.kitchenWall.request;

import java.util.List;
import lombok.Data;
import pl.lucki.furniture_api.kitchen.kitchenWall.KitchenWall;

@Data
public class KitchenLayoutRequest {

  private KitchenWall wall;

  private List<KitchenCabinetRequest> cabinets;
}
