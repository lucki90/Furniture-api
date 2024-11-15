package pl.lucki.furniture_api.domain;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.dto.CabinetResponse;

@RestController
@RequestMapping("/free-standing")
@RequiredArgsConstructor
@Slf4j
public class FreeStandingCabinetController {

    private final FreeStandingCabinetFacade facade;

    @PostMapping(value = "/calculate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> calculate(@RequestBody CabinetRequest request) {
        return ResponseEntity.ok(facade.calculate(request));
    }

}
