package pl.lucki.furniture_api.api.cabinet.dto.request;


import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "drawerRequest")
public class DrawerRequest {

    @NotNull(message = "ex.drawer.model.required")
    private DrawerModelEnum drawerModel;

    @Min(value = CabinetConstraints.DRAWER_QUANTITY_MIN, message = "ex.drawer.quantity.min")
    @Max(value = CabinetConstraints.DRAWER_QUANTITY_MAX, message = "ex.drawer.quantity.max")
    private int drawerQuantity;

    private boolean drawerBaseHdf;
    private List<DrawerFrontDetail> drawerFrontDetails; //jak bedzie trzeba dodac dodatkowe informacje do szuflad to zmienic Integer na osobny DTO
}
