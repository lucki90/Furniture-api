package pl.lucki.furniture_api.kitchen.domain.layout;

import java.util.List;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenCabinetPlacement;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenLayout;
import pl.lucki.furniture_api.kitchen.domain.layout.model.KitchenWall;

@Service
public class KitchenLayoutCalculator {

    public KitchenLayout calculate(KitchenWall wall,
            List<KitchenCabinetPlacement> cabinets) {

        int currentX = 0;

        for (KitchenCabinetPlacement cabinet : cabinets) {
            cabinet.setX(currentX);
            cabinet.setY(0); // na razie zawsze podłoga
            currentX += cabinet.getWidth();
        }

        KitchenLayout layout = new KitchenLayout();
        layout.setWall(wall);
        layout.setCabinets(cabinets);
        layout.setUsedWidth(currentX);
        layout.setRemainingWidth(wall.getLength() - currentX);
        layout.setFits(currentX <= wall.getLength());

        return layout;
    }
}
