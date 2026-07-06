package pl.lucki.furniture_api.infrastructure.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.LoggerFactory;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.domain.validation.DimensionValidationException;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

class GeneralRestExceptionHandlerTest {

    private MockMvc mockMvc;
    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();

        Logger logger = (Logger) LoggerFactory.getLogger(GeneralRestExceptionHandler.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        logger.addAppender(logAppender);
    }

    @RestController
    static class ThrowingController {

        @GetMapping("/test/exceptions/validation-text")
        void validationText() {
            throw new BaseValidationException("must be greater than or equal to 10",
                    "must be greater than or equal to 10");
        }

        @GetMapping("/test/exceptions/validation-codes")
        void validationCodes() {
            throw new BaseValidationException("ex.wall.height.min; ex.wall.width.max", "validation codes payload");
        }

        @GetMapping("/test/exceptions/dimension-validation")
        void dimensionValidation() {
            throw new DimensionValidationException(ErrorCode.DIMENSION_TOO_SMALL, Map.of("min", String.valueOf(100)));
        }

        @GetMapping("/test/exceptions/kitchen-validation")
        void kitchenValidation() {
            throw new KitchenServiceValidationException(
                    java.util.List.of("ex.cabinets.overlap", "ex.cabinet.position.invalid"));
        }

        @GetMapping("/test/exceptions/kitchen-validation-with-arguments")
        void kitchenValidationWithArguments() {
            throw new KitchenServiceValidationException(
                    java.util.List.of("ex.segment.height.mismatch|actual=1500|expected=2000|tolerance=5"));
        }

        @GetMapping("/test/exceptions/not-found-code")
        void notFoundCode() {
            throw new BaseNotFoundException("ex.project.not.found", "Project with id 1 not found");
        }

        @GetMapping("/test/exceptions/not-found-text")
        void notFoundText() {
            throw new BaseNotFoundException("ex.resource.not.found", "Project with id 1 not found");
        }

        @GetMapping("/test/exceptions/calculation")
        void calculation() {
            throw new BaseCalculationException("ex.calculation.error", "Calculation failed");
        }

        @GetMapping("/test/exceptions/unhandled")
        void unhandled() {
            throw new IllegalStateException("unexpected.failure");
        }

        @GetMapping("/test/exceptions/auth-detailed")
        void authDetailed() {
            throw new AuthenticationException(
                    "ex.auth.invalid.credentials",
                    "Login failed: password mismatch");
        }

        @GetMapping("/test/exceptions/forbidden")
        void forbidden() {
            throw new ForbiddenException(
                    "ex.auth.board.variant.access.denied",
                    "Board variant does not belong to the current user");
        }
    }

    @Nested
    class ValidationHandling {

        @Test
        void shouldMapTextValidationMessageToStandardCode() throws Exception {
            // arrange / act / assert
            mockMvc.perform(get("/test/exceptions/validation-text"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.field.min"));
        }

        @Test
        void shouldKeepValidationCodesWhenMessageContainsCodes() throws Exception {
            // arrange / act / assert
            mockMvc.perform(get("/test/exceptions/validation-codes"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].code").value("ex.wall.height.min"))
                    .andExpect(jsonPath("$.errors[1].code").value("ex.wall.width.max"));
        }

        @Test
        void shouldReturnDimensionValidationArguments() throws Exception {
            // arrange / act / assert
            mockMvc.perform(get("/test/exceptions/dimension-validation"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].code").value("ex.dimension.too.small"))
                    .andExpect(jsonPath("$.errors[0].arguments.min").value(100));
        }

        @Test
        void shouldReturnDetailedKitchenValidationErrors() throws Exception {
            // arrange / act / assert
            mockMvc.perform(get("/test/exceptions/kitchen-validation"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].code").value("ex.cabinets.overlap"))
                    .andExpect(jsonPath("$.errors[1].code").value("ex.cabinet.position.invalid"));
        }

        @Test
        void shouldReturnKitchenValidationErrorArgumentsFromPipeMessage() throws Exception {
            // arrange / act / assert
            mockMvc.perform(get("/test/exceptions/kitchen-validation-with-arguments"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].code").value("ex.segment.height.mismatch"))
                    .andExpect(jsonPath("$.errors[0].message")
                            .value("Sum of segment heights does not match cabinet height."))
                    .andExpect(jsonPath("$.errors[0].arguments.actual").value("1500"))
                    .andExpect(jsonPath("$.errors[0].arguments.expected").value("2000"))
                    .andExpect(jsonPath("$.errors[0].arguments.tolerance").value("5"));
        }
    }

    @Nested
    class NotFoundHandling {

        @ParameterizedTest
        @CsvSource({
                "/test/exceptions/not-found-code,ex.project.not.found",
                "/test/exceptions/not-found-text,ex.resource.not.found"
        })
        void shouldUseExpectedNotFoundCode(String endpoint, String expectedCode) throws Exception {
            // arrange / act / assert
            mockMvc.perform(get(endpoint))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.title").value("NOT_FOUND"))
                    .andExpect(jsonPath("$.code").value(expectedCode));
        }
    }

    @Nested
    class ForbiddenHandling {

        @Test
        void shouldReturn403WithForbiddenTitle() throws Exception {
            mockMvc.perform(get("/test/exceptions/forbidden"))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.title").value("FORBIDDEN"))
                    .andExpect(jsonPath("$.status").value(403))
                    .andExpect(jsonPath("$.code").value("ex.auth.board.variant.access.denied"));
        }
    }

    @Nested
    class LoggingLevels {

        private static Stream<org.junit.jupiter.params.provider.Arguments> loggingCases() {
            return Stream.of(
                    org.junit.jupiter.params.provider.Arguments.of(
                            "/test/exceptions/not-found-text",
                            404,
                            "404 NOT_FOUND",
                            Level.WARN,
                            false),
                    org.junit.jupiter.params.provider.Arguments.of(
                            "/test/exceptions/calculation",
                            500,
                            "500 INTERNAL_SERVER_ERROR",
                            Level.ERROR,
                            true),
                    org.junit.jupiter.params.provider.Arguments.of(
                            "/test/exceptions/unhandled",
                            500,
                            "500 INTERNAL_SERVER_ERROR",
                            Level.ERROR,
                            true));
        }

        @Test
        void shouldLogAuthenticationLogMessageAndReturnCode() throws Exception {
            // arrange / act
            mockMvc.perform(get("/test/exceptions/auth-detailed"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("ex.auth.invalid.credentials"));

            // assert
            ILoggingEvent matchingEvent = logAppender.list.stream()
                    .filter(event -> event.getFormattedMessage().contains("Login failed: password mismatch"))
                    .findFirst()
                    .orElseThrow();

            org.assertj.core.api.Assertions.assertThat(matchingEvent.getLevel())
                    .isEqualTo(Level.WARN);
        }

        @Test
        void shouldLogCalculationErrorWithCorrectErrorMessageField() throws Exception {
            // arrange / act
            mockMvc.perform(get("/test/exceptions/calculation"))
                    .andExpect(status().isInternalServerError());

            // assert
            ILoggingEvent matchingEvent = logAppender.list.stream()
                    .filter(event -> event.getFormattedMessage().contains("Calculation failed"))
                    .findFirst()
                    .orElseThrow();

            org.assertj.core.api.Assertions.assertThat(matchingEvent.getFormattedMessage())
                    .contains("errorMessage=ex.calculation.error")
                    .doesNotContain("errorId=ex.calculation.error");
        }

        @ParameterizedTest
        @MethodSource("loggingCases")
        void shouldUseExpectedLogLevelForStatus(
                String endpoint,
                int expectedStatus,
                String expectedHttpStatusFragment,
                Level expectedLevel,
                boolean shouldContainThrowable) throws Exception {
            // arrange / act
            mockMvc.perform(get(endpoint))
                    .andExpect(status().is(expectedStatus));

            // assert
            ILoggingEvent matchingEvent = logAppender.list.stream()
                    .filter(event -> event.getFormattedMessage().contains(expectedHttpStatusFragment))
                    .findFirst()
                    .orElseThrow();

            org.assertj.core.api.Assertions.assertThat(matchingEvent)
                    .extracting(ILoggingEvent::getLevel)
                    .isEqualTo(expectedLevel);

            org.assertj.core.api.Assertions.assertThat(matchingEvent.getThrowableProxy() != null)
                    .isEqualTo(shouldContainThrowable);
        }
    }
}

