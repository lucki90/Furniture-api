package pl.lucki.furniture_api.domain.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.drawer.DrawerModelEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.domain.rest.dto.request.DrawerRequest;
import pl.lucki.furniture_api.kitchen.kitchenCabinet.KitchenCabinetTypeEnum;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonTypeName(value = "cabinet")
public class CabinetRequest {

  //only kitchen cabinets section
  private KitchenCabinetTypeEnum kitchenCabinetType;

  //universal section
  //todo dac komunikat zeby przy szafkach kuchennych zachowac 4 cm miejsca od sciany ?
  private CabinetTypeEnum cabinetType;//TODO jest bez sensu w ogole ...  nikt nie robi podwójnych płyt, lepiej dac zawias wpuszczany, wiec ma to sens ale mocn odo przerobienia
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

  /// wymmiary zewnetrzne
  private int height;
  private int width;
  private int depth;

  private int shelfQuantity;
  /// fronty
  private FrontTypeEnum frontType;
  private boolean varnishedFront;

  //TODO claode musi dopasowac front do tej zmiany
  /// szuflady
  private DrawerRequest drawerRequest;

  private boolean needBacks;
  private boolean isStandingOnFeet;

  private MaterialRequest materialRequest;

}
