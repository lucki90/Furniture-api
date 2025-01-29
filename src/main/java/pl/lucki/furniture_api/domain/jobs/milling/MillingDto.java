package pl.lucki.furniture_api.domain.jobs.milling;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;

@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class MillingDto extends JobDto {

}
