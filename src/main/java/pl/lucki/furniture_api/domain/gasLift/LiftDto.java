package pl.lucki.furniture_api.domain.gasLift;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
@Builder
public class LiftDto {

    private String name;
    private int quantity;
    private String force;

}
