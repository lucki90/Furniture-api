package pl.lucki.furniture_api.infrastructure.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standardowa odpowiedź błędu API (wersja z kodami dla i18n).
 * <p>
 * Frontend otrzymuje kody błędów i argumenty, a następnie sam tłumaczy komunikaty na podstawie aktualnego języka
 * użytkownika.
 * <p>
 * Przykładowa odpowiedź: { "title": "VALIDATION_ERROR", "status": 400, "path":
 * "/api/furniture/kitchen/project/calculate-all", "errorId": "FA-XMT9IOLI", "timestamp": "2026-02-19T19:35:44Z",
 * "errors": [ { "field": "walls[7].heightMm", "code": "ex.wall.height.min", "arguments": { "min": 1500 } } ] }
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiErrorResponse {

    /**
     * Typ błędu (kod główny, np. VALIDATION_ERROR, NOT_FOUND, INTERNAL_ERROR).
     */
    private String title;

    /**
     * Kod HTTP statusu.
     */
    private Integer status;

    /**
     * Ścieżka żądania.
     */
    private String path;

    /**
     * Unikalny identyfikator błędu (do logów i supportu).
     */
    private String errorId;

    /**
     * Timestamp w formacie ISO 8601.
     */
    @Builder.Default
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime timestamp = OffsetDateTime.now();

    /**
     * Lista szczegółowych błędów (dla walidacji i innych błędów). Każdy błąd zawiera kod i opcjonalne argumenty do
     * interpolacji.
     */
    private List<FieldErrorDetail> errors;

    /**
     * Pojedynczy kod błędu (dla prostych błędów bez pól). Używane gdy nie ma wielu błędów walidacji.
     */
    private String code;

    /**
     * Fallbackowy komunikat błędu po angielsku (gdy tłumaczenie po code jest niedostępne).
     */
    private String message;

    /**
     * Argumenty dla pojedynczego kodu błędu.
     */
    private java.util.Map<String, Object> arguments;
}
