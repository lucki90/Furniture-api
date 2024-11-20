package pl.lucki.furniture_api.domain.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FurnitureComponent {

    private String componentName;
    private int quantity;
}
