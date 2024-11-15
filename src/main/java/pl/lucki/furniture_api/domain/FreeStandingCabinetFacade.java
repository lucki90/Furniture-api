package pl.lucki.furniture_api.domain;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.CabinetResponse;

@Service
@RequiredArgsConstructor
public class FreeStandingCabinetFacade {

    private final FreeStandingCabinetService service;

    public CabinetResponse calculate(CabinetRequest request) {

        return service.calculateInternal(request);
    }
}
