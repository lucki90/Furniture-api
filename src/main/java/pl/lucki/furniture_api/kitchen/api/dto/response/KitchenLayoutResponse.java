package pl.lucki.furniture_api.kitchen.api.dto.response;

import java.util.List;
import lombok.Data;

@Data
public class KitchenLayoutResponse {

    private int wallLength;
    private int usedWidth;
    private int remainingWidth;
    private boolean fits;

    private List<CabinetPositionDto> cabinets;
}
