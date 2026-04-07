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
                "must be greater than or equal to 10,field.min",
                "must be less than or equal to 10,field.max",
                "must not be null,field.required",
                "must not be blank,field.not.blank",
                "size must be between 1 and 2,field.size",
                "must be a valid email,field.email.invalid",
                "wall.height.min,wall.height.min"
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
                "project.not.found,project.not.found",
                "Project with id 1 not found,resource.not.found"
        })
        void shouldResolveNotFoundCodeWithFallback(String message, String expectedCode) {
            // arrange / act
            String actualCode = ValidationMessageCodeMapper.resolveNotFoundCode(message);

            // assert
            assertThat(actualCode).isEqualTo(expectedCode);
        }
    }
}

