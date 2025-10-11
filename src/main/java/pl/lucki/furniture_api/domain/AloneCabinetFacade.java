package pl.lucki.furniture_api.domain;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.rest.dto.CabinetResponse;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AloneCabinetFacade {

    private final AloneStandingCabinetService service;

    public CabinetResponse calculate(CabinetRequest request) {

        return service.calculate(request);
    }

    public CabinetResponse calculate(List<CabinetRequest> requests) {

        return service.calculate(requests);
    }

}
