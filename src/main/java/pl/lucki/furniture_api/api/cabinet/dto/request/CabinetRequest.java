package pl.lucki.furniture_api.api.cabinet.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;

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

  /// wymiary zewnętrzne
  private int height;
  private int width;
  private int depth;

  private int shelfQuantity;
  /// fronty
  private FrontTypeEnum frontType;
  private boolean varnishedFront;
  @JsonProperty("isFrontExtended")
  private boolean isFrontExtended; //tylko w zwyklych szafkach, NIE W INTERNALACH

  /// szuflady
  private DrawerRequest drawerRequest;

  ///  materialy
  private MaterialRequest materialRequest;

  private boolean needBacks;
  private boolean isStandingOnFeet;
  @JsonProperty("isCoveredWithCounterTop")
  private boolean isCoveredWithCounterTop; //ta opcja tylko przy stojacych ?
  @JsonProperty("isHanging")
  private boolean isHanging;
  @JsonProperty("isHangingOnRail")
  private boolean isHangingOnRail; //jesli to na true
  @JsonProperty("isBackInGroove")
  private boolean isBackInGroove; // to automatycznie furmularz to tez zaznacza na true

  /**
   * Lista segmentów dla szafek wielosegmentowych (np. słupek TALL_CABINET).
   * Jeśli null lub pusta - szafka jest jednosegmentowa (kompatybilność wsteczna).
   * Suma wysokości segmentów musi być równa wysokości netto szafki.
   */
  private List<SegmentRequest> segments;

  /**
   * Konfiguracja szafki narożnej (CORNER_CABINET).
   * Zawiera wymiary na obu ścianach i typ mechanizmu organizacji wewnętrznej.
   * Jeśli null - szafka nie jest narożna.
   */
  private CornerCabinetRequest cornerRequest;

}
