package pl.lucki.furniture_api.api.admin.price.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z wynikiem importu cen z pliku CSV/Excel.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceImportResultResponse {

    private int totalRows;
    private int successfulImports;
    private int failedImports;
    private List<ImportError> errors;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImportError {

        private int rowNumber;
        private String field;
        private String message;
    }
}
