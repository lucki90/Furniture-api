package pl.lucki.furniture_api.domain.dto;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
@Builder
public class FurnitureComponent {

    private int quantity;
    private String componentName;
}
