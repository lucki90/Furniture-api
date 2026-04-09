package pl.lucki.furniture_api.infrastructure.exception.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ValidationMessageCodeMapperTest {

    @Nested
    class ExtractCodeFromMessage {

        @ParameterizedTest
        @CsvSource({
                "must be greater than or equal to 10,ex.field.min",
                "must be less than or equal to 10,ex.field.max",
                "must not be null,ex.field.required",
                "must not be blank,ex.field.not.blank",
                "size must be between 1 and 2,ex.field.size",
                "must be a valid email,ex.field.email.invalid",
                "ex.wall.height.min,ex.wall.height.min"
        })
        void shouldMapMessageToExpectedCode(String message, String expectedCode) {
            // arrange / act
            String actualCode = ValidationMessageCodeMapper.extractCodeFromMessage(message);

            // assert
            assertThat(actualCode).isEqualTo(expectedCode);
        }
    }

    @Nested
    class ResolveNotFoundCode {

        @ParameterizedTest
        @CsvSource({
                "ex.project.not.found,ex.project.not.found",
                "Project with id 1 not found,ex.resource.not.found"
        })
        void shouldResolveNotFoundCodeWithFallback(String message, String expectedCode) {
            // arrange / act
            String actualCode = ValidationMessageCodeMapper.resolveNotFoundCode(message);

            // assert
            assertThat(actualCode).isEqualTo(expectedCode);
        }
    }
}

