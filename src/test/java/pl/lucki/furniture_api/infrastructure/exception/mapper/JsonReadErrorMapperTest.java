package pl.lucki.furniture_api.infrastructure.exception.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;

class JsonReadErrorMapperTest {

    private HttpInputMessage emptyInputMessage() {
        return new HttpInputMessage() {
            @Override
            public @NonNull InputStream getBody() {
                return new ByteArrayInputStream(new byte[0]);
            }

            @Override
            public @NonNull HttpHeaders getHeaders() {
                return HttpHeaders.EMPTY;
            }
        };
    }

    @Nested
    class ExtractJsonErrorCode {

        @ParameterizedTest
        @CsvSource({
                "Cannot deserialize value of type,ex.json.invalid.value",
                "Unexpected character ('x'),ex.json.unexpected.char",
                "Unexpected end-of-input,ex.json.incomplete",
                "Missing required creator property 'widthMm',ex.json.missing.field",
                "Some other parser problem,ex.json.invalid.format"
        })
        void shouldMapJsonReadMessageToCode(String message, String expectedCode) {
            // arrange
            HttpMessageNotReadableException ex = new HttpMessageNotReadableException(message, emptyInputMessage());

            // act
            String actualCode = JsonReadErrorMapper.extractJsonErrorCode(ex);

            // assert
            assertThat(actualCode).isEqualTo(expectedCode);
        }
    }

    @Nested
    class ExtractMissingFieldName {

        @ParameterizedTest
        @CsvSource({
                "Missing required creator property 'widthMm',widthMm",
                "Missing required creator property 'height',height"
        })
        void shouldExtractFieldNameFromJsonMessage(String message, String expectedField) {
            // arrange
            HttpMessageNotReadableException ex = new HttpMessageNotReadableException(message, emptyInputMessage());

            // act
            String actualField = JsonReadErrorMapper.extractMissingFieldName(ex);

            // assert
            assertThat(actualField).isEqualTo(expectedField);
        }
    }
}

