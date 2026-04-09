package pl.lucki.furniture_api.infrastructure.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

/**
 * Buduje i zapisuje ustandaryzowaną odpowiedź błędu dla wyjątków obsługiwanych w warstwie security.
 */
@Component
@RequiredArgsConstructor
public class SecurityErrorResponseWriter {

    private final ObjectMapper objectMapper;

    public ApiErrorResponse build(HttpServletRequest request, HttpStatus status, String title, String code) {
        return ApiErrorResponse.builder()
                .title(title)
                .errorId(ExceptionIdGenerator.newId())
                .status(status.value())
                .path(request.getRequestURI())
                .code(code)
                .message(ErrorMessageCatalog.resolve(code))
                .build();
    }

    public void write(HttpServletResponse response, ApiErrorResponse errorResponse) throws IOException {
        response.setStatus(errorResponse.getStatus());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }
}

