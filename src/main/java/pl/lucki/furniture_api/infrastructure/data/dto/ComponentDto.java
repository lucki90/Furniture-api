package pl.lucki.furniture_api.infrastructure.data.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode
@SuperBuilder
public abstract class ComponentDto {
    private String type;
    private String model;
    private String info;
    @EqualsAndHashCode.Exclude
    private int quantity;
}
