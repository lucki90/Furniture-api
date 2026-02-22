package pl.lucki.furniture_api.api.admin.material.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z wynikiem masowej aktualizacji cen.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkPriceUpdateResponse {

    private int totalRequested;
    private int successfulUpdates;
    private int failedUpdates;
    private List<UpdateError> errors;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateError {

        private Long priceEntryId;
        private String message;
    }
}
