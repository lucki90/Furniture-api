package pl.lucki.furniture_api.domain.jobs.cutting;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class CuttingDto extends JobDto {

    private String material;
    private String color;
    private int thickness;

}
