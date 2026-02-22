package pl.lucki.furniture_api.domain.job.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

class JobServiceExceptionTest {

    @Nested
    class Constructor {

        @Test
        void shouldCreateExceptionWithMessage() {
            // given
            String message = "Test error message";

            // when
            JobServiceException exception = new JobServiceException(message);

            // then
            assertThat(exception.getMessage()).isEqualTo(message);
        }

        @Test
        void shouldCreateExceptionWithMessageAndCause() {
            // given
            String message = "Test error message";
            Exception cause = new RuntimeException("Original cause");

            // when
            JobServiceException exception = new JobServiceException(message, cause);

            // then
            assertThat(exception.getMessage()).isEqualTo(message);
            assertThat(exception.getCause()).isEqualTo(cause);
        }

        @Test
        void shouldCreateExceptionWithNullMessage() {
            // when
            JobServiceException exception = new JobServiceException(null);

            // then
            assertThat(exception.getMessage()).isNull();
        }

        @Test
        void shouldCreateExceptionWithEmptyMessage() {
            // when
            JobServiceException exception = new JobServiceException("");

            // then
            assertThat(exception.getMessage()).isEmpty();
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendBaseValidationException() {
            // given
            JobServiceException exception = new JobServiceException("test");

            // then
            assertThat(exception).isInstanceOf(BaseValidationException.class);
        }

        @Test
        void shouldExtendRuntimeException() {
            // given
            JobServiceException exception = new JobServiceException("test");

            // then
            assertThat(exception).isInstanceOf(RuntimeException.class);
        }

        @Test
        void shouldBeThrowable() {
            // given
            JobServiceException exception = new JobServiceException("test");

            // then
            assertThat(exception).isInstanceOf(Throwable.class);
        }
    }

    @Nested
    class ExceptionBehavior {

        @Test
        void shouldBeThrowableAndCatchable() {
            // given
            String message = "Job processing failed";

            // when/then
            try {
                throw new JobServiceException(message);
            } catch (JobServiceException e) {
                assertThat(e.getMessage()).isEqualTo(message);
            }
        }

        @Test
        void shouldPreserveCauseStackTrace() {
            // given
            Exception cause = new IllegalArgumentException("Invalid argument");
            JobServiceException exception = new JobServiceException("Wrapper exception", cause);

            // then
            assertThat(exception.getCause()).isEqualTo(cause);
            assertThat(exception.getCause().getMessage()).isEqualTo("Invalid argument");
        }

        @Test
        void shouldHaveStackTrace() {
            // given
            JobServiceException exception = new JobServiceException("test");

            // then
            assertThat(exception.getStackTrace()).isNotEmpty();
        }
    }

    @Nested
    class ExceptionMessages {

        @Test
        void shouldSupportPolishCharactersInMessage() {
            // given
            String polishMessage = "Błąd podczas przetwarzania zadania cięcia";

            // when
            JobServiceException exception = new JobServiceException(polishMessage);

            // then
            assertThat(exception.getMessage()).isEqualTo(polishMessage);
        }

        @Test
        void shouldSupportSpecialCharactersInMessage() {
            // given
            String specialMessage = "Error: value=100, unit='mm', ratio=1.5";

            // when
            JobServiceException exception = new JobServiceException(specialMessage);

            // then
            assertThat(exception.getMessage()).isEqualTo(specialMessage);
        }
    }
}
