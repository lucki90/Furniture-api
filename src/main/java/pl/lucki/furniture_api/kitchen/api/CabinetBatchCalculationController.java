package pl.lucki.furniture_api.kitchen.api;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.kitchen.api.dto.request.CalculateCabinetsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetCalculationResultResponse;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetBatchCalculationService;

/**
 * Przeliczenie listy szafek z kontraktu projektu (masowa zmiana szafek): wynik albo błąd dla każdej szafki.
 */
@RestController
@RequestMapping("/kitchen/cabinets")
@RequiredArgsConstructor
public class CabinetBatchCalculationController {

    private final CabinetBatchCalculationService batchCalculationService;

    @PostMapping("/calculate")
    public ResponseEntity<List<CabinetCalculationResultResponse>> calculate(
            @Valid @RequestBody CalculateCabinetsRequest request) {
        return ResponseEntity.ok(batchCalculationService.calculate(request.getCabinets()));
    }
}
