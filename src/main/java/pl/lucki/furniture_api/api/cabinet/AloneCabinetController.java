package pl.lucki.furniture_api.api.cabinet;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.cabinet.AloneCabinetFacade;

@RestController
@RequestMapping("/alone")
@RequiredArgsConstructor
@Slf4j
public class AloneCabinetController {

    private final AloneCabinetFacade facade;

    @PostMapping(value = "/calculate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> calculate(@RequestBody CabinetRequest request) {
        return ResponseEntity.ok(facade.calculate(request));
    }

    @PostMapping(value = "/calculate-many", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> calculate(@RequestBody List<CabinetRequest> requests) {
        return ResponseEntity.ok(facade.calculate(requests));
    }

}
