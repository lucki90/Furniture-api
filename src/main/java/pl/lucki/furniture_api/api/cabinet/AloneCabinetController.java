package pl.lucki.furniture_api.api.cabinet;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.cabinet.AloneCabinetFacade;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;

@RestController
@RequestMapping("/alone")
@RequiredArgsConstructor
@Slf4j
@Validated
@LogExecutionTime(thresholdMs = 100)
public class AloneCabinetController {

    private final AloneCabinetFacade facade;

    @PostMapping(value = "/calculate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> calculate(@Valid @RequestBody CabinetRequest request) {
        log.info("Cabinet calculation requested|summary={}", summarizeRequest(request));
        CabinetResponse response = facade.calculate(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/calculate-many", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> calculateMany(@Valid @RequestBody List<CabinetRequest> requests) {
        log.info("Batch cabinet calculation requested|count={}|types={}", requests.size(),
                requests.stream()
                        .map(request -> request.getKitchenCabinetType() != null
                                ? request.getKitchenCabinetType().name()
                                : String.valueOf(request.getCabinetType()))
                        .distinct()
                        .toList());
        CabinetResponse response = facade.calculate(requests);
        return ResponseEntity.ok(response);
    }

    private String summarizeRequest(CabinetRequest request) {
        int segmentCount = request.getSegments() == null ? 0 : request.getSegments().size();
        return "type=" + request.getCabinetType()
                + ", kitchenType=" + request.getKitchenCabinetType()
                + ", width=" + request.getWidth()
                + ", height=" + request.getHeight()
                + ", depth=" + request.getDepth()
                + ", shelves=" + request.getShelfQuantity()
                + ", segments=" + segmentCount
                + ", frontType=" + request.getFrontType();
    }
}
