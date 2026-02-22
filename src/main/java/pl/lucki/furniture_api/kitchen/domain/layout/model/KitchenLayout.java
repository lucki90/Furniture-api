package pl.lucki.furniture_api.kitchen.domain.layout.model;

import java.util.List;
import lombok.Data;

@Data
public class KitchenLayout {

    private KitchenWall wall;
    private List<KitchenCabinetPlacement> cabinets;

    // wynik
    private int usedWidth;
    private int remainingWidth;
    private boolean fits;
}
