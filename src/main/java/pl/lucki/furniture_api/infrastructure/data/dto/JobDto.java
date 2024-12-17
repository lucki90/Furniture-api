package pl.lucki.furniture_api.infrastructure.data.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode
@SuperBuilder
public abstract class JobDto {
    private String name;
    private String quantityUnit;
    private BigDecimal pricePerUnit;
    @EqualsAndHashCode.Exclude
    private int quantity;
    @EqualsAndHashCode.Exclude
    private BigDecimal totalPrice;

}
