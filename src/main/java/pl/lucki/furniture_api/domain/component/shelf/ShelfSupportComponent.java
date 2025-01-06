package pl.lucki.furniture_api.domain.component.shelf;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class ShelfSupportComponent extends ComponentDto {

}
