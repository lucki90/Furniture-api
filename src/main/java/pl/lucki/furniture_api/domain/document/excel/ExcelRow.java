package pl.lucki.furniture_api.domain.document.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model for Excel row with EasyExcel annotations. Used internally for Excel file generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExcelRow {

    @ExcelProperty("Lp")
    private int lp;

    @ExcelProperty("Ilość")
    private int quantity;

    @ExcelProperty("Symbol płyty laminowanej")
    private String symbol;

    @ExcelProperty("Grubość mm")
    private int thickness;

    @ExcelProperty("Długość (kierunek słoja)")
    private int length;

    @ExcelProperty("Okleina długość")
    private int lengthVeneer;

    @ExcelProperty("Szerokość")
    private int width;

    @ExcelProperty("Okleina szerokość")
    private int widthVeneer;

    @ExcelProperty("Kolor okleiny")
    private String veneerColor;

    @ExcelProperty("Naklejka na płycie")
    private String sticker;

    @ExcelProperty("Uwagi")
    private String remarks;
}
