package pl.lucki.furniture_api.kitchen.domain.project.history;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.Builder;

/**
 * Podsumowanie zdarzenia na osi czasu — kody i liczby, bez tekstu (etykiety: tłumaczenia {@code PROJECT_EVENT.*},
 * {@code PROJECT_FIELD.*} i typów szafek). Wypełnione są tylko pola dotyczące danego typu zdarzenia.
 *
 * @param addedByType   liczba szafek dodanych według typu szafki
 * @param removedByType liczba szafek usuniętych według typu szafki
 * @param changedFields zmienione pola projektu albo wyceny (kody {@code PROJECT_FIELD.*})
 */
@Builder(toBuilder = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProjectEventSummary(
        Integer wallsBefore,
        Integer wallsAfter,
        Integer cabinetsBefore,
        Integer cabinetsAfter,
        Map<String, Integer> addedByType,
        Map<String, Integer> removedByType,
        BigDecimal totalCostBefore,
        BigDecimal totalCostAfter,
        List<String> changedFields,
        String statusFrom,
        String statusTo,
        BigDecimal offerPrice,
        Long sourceProjectId,
        Integer sourceVersion,
        Integer restoredFromVersion) {
}
