package pl.lucki.furniture_api.domain.jobs.milling;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class MillingDto extends JobDto {
    @Override
    public JobDto copy() {
        return this.toBuilder().build();
    }
}
