package pl.lucki.furniture_api.domain.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.exception.ErrorCode;

@DisplayName("DimensionValidationException")
class DimensionValidationExceptionTest {

    @Test
    void shouldExposeArgumentsThroughBaseValidationExceptionContract() {
        // arrange
        Map<String, String> arguments = Map.of("width", "50");

        // act
        DimensionValidationException exception = new DimensionValidationException(
                ErrorCode.DIMENSION_TOO_SMALL,
                "Width is too small",
                arguments
        );

        // assert
        assertThat(exception.getCode()).isEqualTo("ex.dimension.too.small");
        assertThat(exception.getLogMessage()).isEqualTo("Width is too small");
        assertThat(exception.getArguments()).containsExactlyEntriesOf(arguments);
    }
}
