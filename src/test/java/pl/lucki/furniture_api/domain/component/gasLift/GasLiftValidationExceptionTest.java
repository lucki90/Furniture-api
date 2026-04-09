package pl.lucki.furniture_api.domain.component.gasLift;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
            assertThat(exception.getMessage()).isEqualTo(message);
        }

        @Test
        void shouldCreateExceptionWithNullMessage() {
            // when
            GasLiftValidationException exception = new GasLiftValidationException(null);

            // then
            assertThat(exception.getMessage()).isNull();
        }

        @Test
        void shouldCreateExceptionWithFormattedMessage() {
            // given
            String message = "There is no lift that fits. actualWidth=1300|actualHeight=700";

            // when
            GasLiftValidationException exception = new GasLiftValidationException(message);

            // then
            assertThat(exception.getMessage()).contains("actualWidth=1300");
            assertThat(exception.getMessage()).contains("actualHeight=700");
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendBaseValidationException() {
            // given
            GasLiftValidationException exception = new GasLiftValidationException("test");

            // then
            assertThat(exception).isInstanceOf(BaseValidationException.class);
        }

        @Test
        void shouldExtendRuntimeException() {
            // given
            GasLiftValidationException exception = new GasLiftValidationException("test");

            // then
            assertThat(exception).isInstanceOf(RuntimeException.class);
        }
    }

    @Nested
    class ExceptionBehavior {

        @Test
        void shouldBeThrowableAndCatchable() {
            // given
            String message = "Gas lift validation failed";

            // when/then
            try {
                throw new GasLiftValidationException(message);
            } catch (GasLiftValidationException e) {
                assertEquals("ex.validation.failed", e.getCode());
                assertEquals("Gas lift validation failed", e.getLogMessage());
            }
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
