package pl.lucki.furniture_api.api.cabinet.dto.request;


import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "drawerRequest")
public class DrawerRequest {

    private DrawerModelEnum drawerModel;
    private int drawerQuantity;
    private boolean drawerBaseHdf;
    private List<DrawerFrontDetail> drawerFrontDetails; //jak bedzie trzeba dodac dodatkowe informacje do szuflad to zmienic Integer na osobny DTO
}
