package pl.lucki.furniture_api.domain.board.drawer.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class DrawerComponent extends ComponentDto {

    @Override
    public ComponentDto copy() {
        return this.toBuilder().build();
    }
}
