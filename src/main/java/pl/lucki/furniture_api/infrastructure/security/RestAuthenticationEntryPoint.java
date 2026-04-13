package pl.lucki.furniture_api.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.infrastructure.exception.ApiErrorResponse;
import pl.lucki.furniture_api.infrastructure.exception.ErrorCode;
import pl.lucki.furniture_api.infrastructure.exception.SecurityErrorResponseWriter;

/**
 * Zwraca ustandaryzowaną odpowiedź JSON dla nieautoryzowanych żądań (401).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final String LOG_ERROR_PATTERN = "errorId={}|message={}|httpStatus={}";

    private final SecurityErrorResponseWriter securityErrorResponseWriter;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {

        ApiErrorResponse errorResponse = securityErrorResponseWriter.build(
                request,
                HttpStatus.UNAUTHORIZED,
                "AUTHENTICATION_ERROR",
                ErrorCode.AUTHENTICATION_REQUIRED.getCode());

        log.warn(LOG_ERROR_PATTERN, errorResponse.getErrorId(), authException.getMessage(), HttpStatus.UNAUTHORIZED);
        securityErrorResponseWriter.write(response, errorResponse);
    }
}

