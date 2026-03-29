package pl.lucki.furniture_api.api.prices.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Result of a CSV board price import operation.
 * Reports how many rows were added, updated, and which lines had errors.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsvImportResultResponse {

    private int added;
    private int updated;
    private List<CsvLineError> errors;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CsvLineError {
        private int lineNumber;
        private String line;
        private String message;
    }
}
