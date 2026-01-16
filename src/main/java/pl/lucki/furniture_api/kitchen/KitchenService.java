package pl.lucki.furniture_api.kitchen;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.AloneCabinetFacade;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.rest.dto.CabinetResponse;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;
import pl.lucki.furniture_api.kitchen.preparer.KitchenCabinetPreparerFactory;
import pl.lucki.furniture_api.kitchen.validator.KitchenValidatorFactory;

@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenService {

  private final AloneCabinetFacade aloneCabinetFacade;

  public CabinetResponse calculate(CabinetRequest cabinetRequest) {
    validate(cabinetRequest);

    CabinetRequest validatedRequest =
        KitchenCabinetPreparerFactory.createStrategy(cabinetRequest.getKitchenCabinetType())
            .prepare(cabinetRequest);

    return aloneCabinetFacade.calculate(validatedRequest);

  }

  private static void validate(CabinetRequest cabinetRequest) {
    if (cabinetRequest.getKitchenCabinetType() == null) {
      throw new KitchenServiceValidationException("Kitchen cabinet type must be provided");
    }
    List<String> errors = new ArrayList<>();
    KitchenValidatorFactory.createStrategy(cabinetRequest.getKitchenCabinetType())
        .validate(cabinetRequest, errors);
    if (!errors.isEmpty()) {
      throw new KitchenServiceValidationException(errors);
    }
  }

}
