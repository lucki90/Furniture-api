package pl.lucki.furniture_api.infrastructure.data.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode
@SuperBuilder
public  class ComponentDto {
    @EqualsAndHashCode.Exclude
    private int quantity;
    private String name;
}
