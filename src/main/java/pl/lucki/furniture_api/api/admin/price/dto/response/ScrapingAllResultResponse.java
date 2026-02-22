package pl.lucki.furniture_api.api.admin.price.dto.response;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response z wynikiem scrapingu wszystkich cen.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScrapingAllResultResponse {

    private int totalPriceEntries;
    private int successfulScrapes;
    private int failedScrapes;
    private int skippedNoUrl;
    private List<ScrapingResultResponse> results;
}
