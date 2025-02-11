package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public class CuttingDto extends JobDto {
    @Override
    public JobDto copy() {
        return this.toBuilder().build();
    }

    private String material;
    private String color;
    private int thickness;

}
