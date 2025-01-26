package pl.lucki.furniture_api.domain.dto;

import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "cabinet")
public class CabinetRequest {

    private CabinetTypeEnum cabinetType;
    private int height;
    private int width;
    private int depth;
    private int shelfQuantity;
    private FrontTypeEnum frontType;
    private boolean varnishedFront;
    private int drawerQuantity;
    private boolean needBacks;

    private MaterialRequest materialRequest;

}
