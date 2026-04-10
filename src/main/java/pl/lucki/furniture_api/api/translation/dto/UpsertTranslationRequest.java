package pl.lucki.furniture_api.api.translation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Data;

/**
 * Request DTO for upserting translations. Supports bulk upsert for multiple languages.
 */
@Data
public class UpsertTranslationRequest {

    @NotBlank
    @Size(max = 255)
    private String key;

    private List<LangValue> entries;

    @Data
    public static class LangValue {

        @NotBlank
        @Size(max = 10)
        private String lang;

        @NotBlank
        @Size(max = 1000)
        private String value;
    }
}

