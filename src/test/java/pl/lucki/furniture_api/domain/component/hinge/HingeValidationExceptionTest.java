package pl.lucki.furniture_api.domain.component.hinge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

class HingeValidationExceptionTest {

    @Nested
    class Constructor {

        @Test
        void shouldCreateExceptionWithMessage() {
            // given
            String message = "Front door is too heavy!";

            // when
            HingeValidationException exception = new HingeValidationException(message);

            // then
            assertThat(exception.getMessage()).isEqualTo(message);
        }

        @Test
        void shouldCreateExceptionWithNullMessage() {
            // when
            HingeValidationException exception = new HingeValidationException(null);

            // then
            assertThat(exception.getMessage()).isNull();
        }

        @Test
        void shouldCreateExceptionWithFormattedMessage() {
            // given
            String message = "Door too heavy: weight=15kg, height=2000mm";

            // when
            HingeValidationException exception = new HingeValidationException(message);

            // then
            assertThat(exception.getMessage()).contains("weight=15kg");
            assertThat(exception.getMessage()).contains("height=2000mm");
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendBaseValidationException() {
            // given
            HingeValidationException exception = new HingeValidationException("test");

            // then
            assertThat(exception).isInstanceOf(BaseValidationException.class);
        }

        @Test
        void shouldExtendRuntimeException() {
            // given
            HingeValidationException exception = new HingeValidationException("test");

            // then
            assertThat(exception).isInstanceOf(RuntimeException.class);
        }
    }

    @Nested
    class ExceptionBehavior {

        @Test
        void shouldBeThrowableAndCatchable() {
            // given
            String message = "Hinge validation failed";

            // when/then
            try {
                throw new HingeValidationException(message);
            } catch (HingeValidationException e) {
                assertEquals("ex.validation.failed", e.getCode());
                assertEquals("Hinge validation failed", e.getLogMessage());
            }
        }

        @Test
        void shouldHaveStackTrace() {
            // given
            HingeValidationException exception = new HingeValidationException("test");

            // then
            assertThat(exception.getStackTrace()).isNotEmpty();
        }
    }
}
