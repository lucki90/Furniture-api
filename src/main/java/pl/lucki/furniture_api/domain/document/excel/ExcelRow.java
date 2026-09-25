package pl.lucki.furniture_api.domain.document.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.enums.poi.HorizontalAlignmentEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model for Excel row with EasyExcel annotations. Uses numeric index-based @ExcelProperty to decouple header
 * text from the model. Actual header labels are supplied dynamically by ExcelDocService (PL/EN via lang param).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExcelRow {

    @ExcelProperty(index = 0)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private int lp;

    @ExcelProperty(index = 1)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private int quantity;

    @ExcelProperty(index = 2)
    private String symbol;

    @ExcelProperty(index = 3)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private int thickness;

    @ExcelProperty(index = 4)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private int length;

    @ExcelProperty(index = 5)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private int lengthVeneer;

    @ExcelProperty(index = 6)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private int width;

    @ExcelProperty(index = 7)
    @ContentStyle(horizontalAlignment = HorizontalAlignmentEnum.CENTER)
    private int widthVeneer;

    @ExcelProperty(index = 8)
    private String veneerColor;

    @ExcelProperty(index = 9)
    private String sticker;

    @ExcelProperty(index = 10)
    private String remarks;

    @ExcelProperty(index = 11)
    private String veneerEdgeLabel;
}
