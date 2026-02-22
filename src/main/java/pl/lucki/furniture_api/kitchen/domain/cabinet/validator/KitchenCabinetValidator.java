package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;

public interface KitchenCabinetValidator {

    /**
     * Dokłada błędy do przekazanej listy (nie rzuca bezpośrednio wyjątku).
     */
    void validate(CabinetRequest request, List<String> errors);

}
