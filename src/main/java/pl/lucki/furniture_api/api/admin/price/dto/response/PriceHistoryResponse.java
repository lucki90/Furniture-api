package pl.lucki.furniture_api.api.admin.price.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z historią cen dla danej pozycji cenowej.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceHistoryResponse {

    private Long priceEntryId;
    private String priceEntryName;
    private LocalDateTime from;
    private LocalDateTime to;
    private List<PriceHistoryItemResponse> history;
}
