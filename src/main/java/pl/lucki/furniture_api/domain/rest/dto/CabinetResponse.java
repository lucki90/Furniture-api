package pl.lucki.furniture_api.domain.rest.dto;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;

import java.math.BigDecimal;
import java.util.Set;
import java.util.TreeSet;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "cabinet")
public class CabinetResponse {

    private Set<BoardDto> boards = new TreeSet<>();
    private BigDecimal boardTotalCost;
    private Set<ComponentDto> components = new TreeSet<>();
    private BigDecimal componentTotalCost;
    private Set<JobDto> jobs = new TreeSet<>();
    private BigDecimal jobTotalCost;
    private BigDecimal summaryCosts;

}
