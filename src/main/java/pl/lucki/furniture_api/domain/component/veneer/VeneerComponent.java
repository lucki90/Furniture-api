package pl.lucki.furniture_api.domain.component.veneer;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class VeneerComponent extends ComponentDto {
    @Override
    public ComponentDto copy() {
        return this.toBuilder().build();
    }
}


