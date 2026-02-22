package pl.lucki.furniture_api.infrastructure.service.pricing.imports;

import com.alibaba.excel.annotation.ExcelProperty;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model dla wiersza importu cen z Excel/CSV. Mapowanie kolumn z pliku na pola obiektu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PriceImportRow {

    @ExcelProperty(value = "name", index = 0)
    private String name;

    @ExcelProperty(value = "unit", index = 1)
    private String unit;

    @ExcelProperty(value = "currency", index = 2)
    private String currency;

    @ExcelProperty(value = "currentPrice", index = 3)
    private BigDecimal currentPrice;

    @ExcelProperty(value = "sourceUrl", index = 4)
    private String sourceUrl;

    @ExcelProperty(value = "urlSelector", index = 5)
    private String urlSelector;

    @ExcelProperty(value = "description", index = 6)
    private String description;

    /**
     * Waliduje podstawowe wymagane pola.
     *
     * @return true jeśli wiersz ma wymagane dane
     */
    public boolean isValid() {
        return unit != null && !unit.isBlank()
                && currentPrice != null
                && currentPrice.compareTo(BigDecimal.ZERO) >= 0;
    }
}
