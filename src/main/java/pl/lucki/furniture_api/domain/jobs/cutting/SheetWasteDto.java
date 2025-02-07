package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class SheetWasteDto extends ComponentDto {


    @Override
    public ComponentDto copy() {
        return this.toBuilder().build();
    }
}
