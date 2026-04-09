package pl.lucki.furniture_api.domain.job.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

class JobServiceExceptionTest {

    private static final String CODE = "ex.validation.failed";

    @Nested
    class Constructor {

        @Test
        void shouldCreateExceptionWithMessage() {
            // given
            String logMessage = "Test error message";

            // when
            JobServiceException exception = new JobServiceException(CODE, logMessage);

            // then
            assertThat(exception).extracting(JobServiceException::getCode, JobServiceException::getLogMessage)
                    .containsExactly(CODE, logMessage);
        }

        @Test
        void shouldCreateExceptionWithMessageAndCause() {
            // given
            String logMessage = "Test error message";
            Exception cause = new RuntimeException("Original cause");

            // when
            JobServiceException exception = new JobServiceException(CODE, logMessage, cause);

            // then
            assertThat(exception)
                    .extracting(JobServiceException::getCode, JobServiceException::getLogMessage, Throwable::getCause)
                    .containsExactly(CODE, logMessage, cause);
        }

        @Test
        void shouldCreateExceptionWithNullMessage() {
            // when
            JobServiceException exception = new JobServiceException(CODE, null);

            // then
            assertThat(exception.getLogMessage()).isEqualTo(CODE);
        }

        @Test
        void shouldCreateExceptionWithEmptyMessage() {
            // when
            JobServiceException exception = new JobServiceException(CODE, "");

            // then
            assertThat(exception.getLogMessage()).isEqualTo(CODE);
        }
    }

    @Nested
    class Inheritance {

        @Test
        void shouldExtendBaseValidationException() {
            // given
            JobServiceException exception = new JobServiceException(CODE, "test");

            // then
            assertThat(exception).isInstanceOf(BaseValidationException.class);
        }

        @Test
        void shouldExtendRuntimeException() {
            // given
            JobServiceException exception = new JobServiceException(CODE, "test");

            // then
            assertThat(exception).isInstanceOf(RuntimeException.class);
        }

        @Test
        void shouldBeThrowable() {
            // given
            JobServiceException exception = new JobServiceException(CODE, "test");

            // then
            assertThat(exception).isInstanceOf(Throwable.class);
        }
    }

    @Nested
    class ExceptionBehavior {

        @Test
        void shouldBeThrowableAndCatchable() {
            // given
            String logMessage = "Job processing failed";

            // when/then
            try {
                throw new JobServiceException(CODE, logMessage);
            } catch (JobServiceException e) {
                assertThat(e).extracting(JobServiceException::getCode, JobServiceException::getLogMessage)
                        .containsExactly(CODE, logMessage);
            }
        }

        @Test
        void shouldPreserveCauseStackTrace() {
            // given
            Exception cause = new IllegalArgumentException("Invalid argument");
            JobServiceException exception = new JobServiceException(CODE, "Wrapper exception", cause);

            // then
            assertThat(exception.getCause()).isEqualTo(cause);
            assertThat(exception.getCause().getMessage()).isEqualTo("Invalid argument");
        }

        @Test
        void shouldHaveStackTrace() {
            // given
            JobServiceException exception = new JobServiceException(CODE, "test");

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
            JobServiceException exception = new JobServiceException(CODE, polishMessage);

            // then
            assertThat(exception.getLogMessage()).isEqualTo(polishMessage);
        }

        @Test
        void shouldSupportSpecialCharactersInMessage() {
            // given
            String specialMessage = "Error: value=100, unit='mm', ratio=1.5";

            // when
            JobServiceException exception = new JobServiceException(CODE, specialMessage);

            // then
            assertThat(exception.getLogMessage()).isEqualTo(specialMessage);
        }
    }
}
