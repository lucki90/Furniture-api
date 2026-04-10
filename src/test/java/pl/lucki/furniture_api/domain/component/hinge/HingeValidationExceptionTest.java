package pl.lucki.furniture_api.domain.component.hinge;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
            assertThat(exception.getCode()).isEqualTo("ex.validation.failed");
            assertThat(exception.getLogMessage()).isEqualTo(message);
        }

        @Test
        void shouldCreateExceptionWithNullMessage() {
            // when
            HingeValidationException exception = new HingeValidationException(null);

            // then — null logMessage is normalized to code value
            assertThat(exception.getCode()).isEqualTo("ex.validation.failed");
            assertThat(exception.getLogMessage()).isEqualTo("ex.validation.failed");
        }

        @Test
        void shouldCreateExceptionWithFormattedMessage() {
            // given
            String message = "Door too heavy: weight=15kg, height=2000mm";

            // when
            HingeValidationException exception = new HingeValidationException(message);

            // then
            assertThat(exception.getLogMessage())
                    .contains("weight=15kg")
                    .contains("height=2000mm");
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendCorrectBaseClasses() {
            // given
            HingeValidationException exception = new HingeValidationException("test");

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
            String message = "Hinge validation failed";

            // when
            HingeValidationException ex = assertThrows(HingeValidationException.class,
                    () -> {
                        throw new HingeValidationException(message);
                    });

            // then
            assertThat(ex.getCode()).isEqualTo("ex.validation.failed");
            assertThat(ex.getLogMessage()).isEqualTo(message);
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
