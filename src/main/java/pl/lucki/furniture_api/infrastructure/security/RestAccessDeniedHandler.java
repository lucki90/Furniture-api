package pl.lucki.furniture_api.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.infrastructure.exception.ApiErrorResponse;
import pl.lucki.furniture_api.infrastructure.exception.ErrorCode;
import pl.lucki.furniture_api.infrastructure.exception.SecurityErrorResponseWriter;

/**
 * Zwraca ustandaryzowaną odpowiedź JSON dla żądań bez wymaganych uprawnień (403).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private static final String LOG_ERROR_PATTERN = "errorId={}|message={}|httpStatus={}";

    private final SecurityErrorResponseWriter securityErrorResponseWriter;

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException) throws IOException {

        ApiErrorResponse errorResponse = securityErrorResponseWriter.build(
                request,
                HttpStatus.FORBIDDEN,
                "ACCESS_DENIED",
                ErrorCode.ACCESS_DENIED.getCode());

        log.warn(LOG_ERROR_PATTERN, errorResponse.getErrorId(), accessDeniedException.getMessage(),
                HttpStatus.FORBIDDEN);
        securityErrorResponseWriter.write(response, errorResponse);
    }
}

