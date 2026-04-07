package pl.lucki.furniture_api.api.document.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for Excel row data received from frontend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExcelRowRequest {

    private int lp;
    private int quantity;
    private String symbol;
    private int thickness;
    private int length;
    private int lengthVeneer;
    private int width;
    private int widthVeneer;
    private String veneerColor;
    private String sticker;
    private String remarks;
    private String veneerEdgeLabel;
}
