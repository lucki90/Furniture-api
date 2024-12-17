package pl.lucki.furniture_api.domain.dto;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;

import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "cabinet")
public class CabinetResponse {

    Set<FurnitureBoard> boardList = new HashSet<>();
    Set<ComponentDto> componentList = new HashSet<>();
    Set<JobDto> jobsList = new HashSet<>();

}
