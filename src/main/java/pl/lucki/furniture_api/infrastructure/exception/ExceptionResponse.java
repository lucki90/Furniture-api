package pl.lucki.furniture_api.infrastructure.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Standardowa odpowiedź błędu API. Zawiera szczegóły błędu oraz opcjonalne informacje o walidacji.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExceptionResponse {

    private String error;
    private String message;
    private String errorId;

    @Builder.Default
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp = LocalDateTime.now();

    private String path;
    private Integer status;

    /**
     * Lista ogólnych błędów walidacji (np. z @Valid).
     */
    private List<String> validationErrors;

    /**
     * Mapa błędów per pole (fieldName -> lista błędów). Używane przy @Valid z błędami na konkretnych polach.
     */
    private Map<String, List<String>> fieldErrors;
}

