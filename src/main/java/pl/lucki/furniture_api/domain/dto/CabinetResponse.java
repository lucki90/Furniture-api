package pl.lucki.furniture_api.domain.dto;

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
import java.util.HashSet;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "cabinet")
public class CabinetResponse {

    private Set<BoardDto> boardList = new HashSet<>();
    private BigDecimal boardTotalCost;
    private Set<ComponentDto> componentList = new HashSet<>();
    private BigDecimal componentTotalCost;
    private Set<JobDto> jobsList = new HashSet<>();
    private BigDecimal jobTotalCost;
    private BigDecimal summaryCosts;

}
