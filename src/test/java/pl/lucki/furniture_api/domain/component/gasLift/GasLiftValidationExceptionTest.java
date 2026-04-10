package pl.lucki.furniture_api.domain.component.gasLift;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

class GasLiftValidationExceptionTest {

    @Nested
    class Constructor {

        @Test
        void shouldCreateExceptionWithMessage() {
            // given
            String message = "Front width is too short or too long!";

            // when
            GasLiftValidationException exception = new GasLiftValidationException(message);

            // then
            assertThat(exception.getCode()).isEqualTo("ex.validation.failed");
            assertThat(exception.getLogMessage()).isEqualTo(message);
        }

        @Test
        void shouldCreateExceptionWithNullMessage() {
            // when
            GasLiftValidationException exception = new GasLiftValidationException(null);

            // then — null logMessage is normalized to code value
            assertThat(exception.getCode()).isEqualTo("ex.validation.failed");
            assertThat(exception.getLogMessage()).isEqualTo("ex.validation.failed");
        }

        @Test
        void shouldCreateExceptionWithFormattedMessage() {
            // given
            String message = "There is no lift that fits. actualWidth=1300|actualHeight=700";

            // when
            GasLiftValidationException exception = new GasLiftValidationException(message);

            // then
            assertThat(exception.getLogMessage())
                    .contains("actualWidth=1300")
                    .contains("actualHeight=700");
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendCorrectBaseClasses() {
            // given
            GasLiftValidationException exception = new GasLiftValidationException("test");

            // then
            assertThat(exception)
                    .isInstanceOf(BaseValidationException.class)
                    .isInstanceOf(RuntimeException.class);
        }
    }

    @Nested
    class ExceptionBehavior {

        @Test
        void shouldBeThrowableAndCatchable() {
            // given
            String message = "Gas lift validation failed";

            // when
            GasLiftValidationException ex = assertThrows(GasLiftValidationException.class,
                    () -> {
                        throw new GasLiftValidationException(message);
                    });

            // then
            assertThat(ex.getCode()).isEqualTo("ex.validation.failed");
            assertThat(ex.getLogMessage()).isEqualTo(message);
        }

        @Test
        void shouldHaveStackTrace() {
            // given
            GasLiftValidationException exception = new GasLiftValidationException("test");

            // then
            assertThat(exception.getStackTrace()).isNotEmpty();
        }
    }
}
