package pl.lucki.furniture_api.kitchen.kitchenCabinet.validator;

import java.util.List;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;

public interface KitchenCabinetValidator {

  /**
   * Dokłada błędy do przekazanej listy (nie rzuca bezpośrednio wyjątku).
   */
  void validate(CabinetRequest request, List<String> errors);

}
