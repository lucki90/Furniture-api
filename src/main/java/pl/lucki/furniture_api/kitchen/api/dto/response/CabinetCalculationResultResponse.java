package pl.lucki.furniture_api.kitchen.api.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.infrastructure.exception.FieldErrorDetail;

/**
 * Wynik przeliczenia jednej szafki z listy: {@code result} albo {@code errors} w kontrakcie błędu domenowego
 * (kod, komunikat zapasowy, argumenty — jak {@code errors[]} odpowiedzi błędu).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CabinetCalculationResultResponse {

    private String cabinetId;
    private CabinetResponse result;
    private List<FieldErrorDetail> errors;
}
