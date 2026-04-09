package pl.lucki.furniture_api.infrastructure.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Szczegóły błędu walidacji dla pojedynczego pola.
 * <p>
 * Przykład: { "field": "walls[7].heightMm", "code": "ex.wall.height.min", "arguments": { "min": 1500 } }
 * <p>
 * Frontend używa kodu do znalezienia tłumaczenia, np.: - PL: "Wysokość ściany musi mieć co najmniej {{min}} mm" - EN:
 * "Wall height must be at least {{min}} mm"
 * <p>
 * Następnie podstawia argumenty (min=1500) i wyświetla: - PL: "Wysokość ściany musi mieć co najmniej 1500 mm"
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FieldErrorDetail {

    /**
     * Nazwa pola (ścieżka), którego dotyczy błąd. Np. "walls[7].heightMm", "cabinets[0].width", "email"
     */
    private String field;

    /**
     * Kod błędu do tłumaczenia. Np. "ex.wall.height.min", "ex.cabinet.width.max", "ex.field.email.invalid"
     */
    private String code;

    /**
     * Fallbackowy komunikat błędu po angielsku (gdy tłumaczenie po code jest niedostępne).
     */
    private String message;

    /**
     * Argumenty do interpolacji w komunikacie. Np. { "min": 1500, "max": 3000 }
     */
    private Map<String, String> arguments;

    /**
     * Factory method dla prostego błędu bez argumentów.
     */
    public static FieldErrorDetail of(String field, String code) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(code)
                .message(ErrorMessageCatalog.resolve(code))
                .build();
    }

    /**
     * Factory method dla błędu z jednym argumentem.
     */
    public static FieldErrorDetail of(String field, String code, String argName, String argValue) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(code)
                .message(ErrorMessageCatalog.resolve(code))
                .arguments(Map.of(argName, argValue))
                .build();
    }

    /**
     * Factory method dla błędu z wieloma argumentami.
     */
    public static FieldErrorDetail of(String field, String code, Map<String, String> arguments) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(code)
                .message(ErrorMessageCatalog.resolve(code))
                .arguments(arguments)
                .build();
    }
}
