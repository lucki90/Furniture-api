package pl.lucki.furniture_api.domain.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.front.strategy.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "cabinet")
public class CabinetRequest {

  //todo dac komunikat zeby przy szafkach kuchennych zachowac 4 cm miejsca od sciany ?
  private CabinetTypeEnum cabinetType;
  private OpeningModelEnum openingType;
  @JsonProperty("isCoveredWithCounterTop")
  private boolean isCoveredWithCounterTop; //ta opcja tylko przy stojacych ?
  @JsonProperty("isHanging")
  private boolean isHanging;
  @JsonProperty("isHangingOnRail")
  private boolean isHangingOnRail; //jesli to na true
  @JsonProperty("isBackInGroove")
  private boolean isBackInGroove; // to automatycznie furmularz to tez zaznacza na true
  @JsonProperty("isFrontExtended")
  private boolean isFrontExtended; //tylko w zwyklych szafkach, NIE W INTERNALACH

  private int height;
  private int width;
  private int depth;
  private int shelfQuantity;
  private FrontTypeEnum frontType;
  private boolean varnishedFront;
  private int drawerQuantity;
  private DrawerModelEnum drawerModel;
  private boolean drawerBaseHdf;

  private boolean needBacks;
  private boolean isStandingOnFeet;

  private MaterialRequest materialRequest;

}
