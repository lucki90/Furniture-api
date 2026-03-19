package pl.lucki.furniture_api.domain.job.edgebanding;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.domain.job.model.JobDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class EdgeBandingDto extends JobDto {

    @Override
    public JobDto copy() {
        return this.toBuilder().build();
    }
}
