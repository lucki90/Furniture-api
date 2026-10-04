package pl.lucki.furniture_api.kitchen.domain.project;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.exception.BaseCalculationException;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;
import pl.lucki.furniture_api.infrastructure.exception.DomainErrorDetails;
import pl.lucki.furniture_api.infrastructure.exception.FieldErrorDetail;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetCalculationResultResponse;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectCabinetCalculator.CalculationSettings;

/**
 * Przelicza listę szafek z kontraktu projektu niezależnie od siebie: błąd jednej szafki nie przerywa pozostałych
 * i wraca w jej wyniku jako błąd domenowy. Kolejność wyników jak w żądaniu.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CabinetBatchCalculationService {

    private static final String ILLEGAL_ARGUMENT_CODE = "ex.illegal.argument";

    private final ProjectCabinetCalculator cabinetCalculator;

    public List<CabinetCalculationResultResponse> calculate(List<ProjectCabinetRequest> cabinets) {
        CalculationSettings settings = cabinetCalculator.currentSettings();
        List<CabinetCalculationResultResponse> results = cabinets.stream()
                .map(cabinet -> calculateOne(cabinet, settings))
                .toList();
        log.debug("Calculated {} cabinets, {} with errors", results.size(),
                results.stream().filter(result -> result.getErrors() != null).count());
        return results;
    }

    private CabinetCalculationResultResponse calculateOne(ProjectCabinetRequest cabinet,
            CalculationSettings settings) {
        try {
            return CabinetCalculationResultResponse.builder()
                    .cabinetId(cabinet.getCabinetId())
                    .result(cabinetCalculator.calculate(cabinet, settings))
                    .build();
        } catch (BaseValidationException ex) {
            return failure(cabinet, DomainErrorDetails.of(ex));
        } catch (BaseCalculationException ex) {
            return failure(cabinet, DomainErrorDetails.of(ex));
        } catch (IllegalArgumentException ex) {
            // Jak w GeneralRestExceptionHandler: nieobsługiwana kombinacja parametrów szafki.
            return failure(cabinet, DomainErrorDetails.of(
                    new BaseValidationException(ILLEGAL_ARGUMENT_CODE, ex.getMessage(), ex)));
        }
    }

    private static CabinetCalculationResultResponse failure(ProjectCabinetRequest cabinet,
            List<FieldErrorDetail> errors) {
        return CabinetCalculationResultResponse.builder()
                .cabinetId(cabinet.getCabinetId())
                .errors(errors)
                .build();
    }
}
