package pl.lucki.furniture_api.api.cabinet.dto.response;

import com.fasterxml.jackson.annotation.JsonTypeName;
import java.math.BigDecimal;
import java.util.Set;
import java.util.TreeSet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.model.JobDto;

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
