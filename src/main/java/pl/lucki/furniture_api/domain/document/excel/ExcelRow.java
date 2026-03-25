package pl.lucki.furniture_api.domain.document.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Domain model for Excel row with EasyExcel annotations. Used internally for Excel file generation.
 *
 * <p>TODO i18n — nagłówki kolumn (@ExcelProperty) są hardcoded PL.
 * EasyExcel nie obsługuje dynamicznych nagłówków przez adnotacje (compile-time constants).
 * Plan migracji:
 * <ol>
 *   <li>Zastąpić @ExcelProperty(index=N) — numeryczne indeksy zamiast string-nagłówków.</li>
 *   <li>W ExcelDocService.generateExcel(List, String lang): zbudować List&lt;List&lt;String&gt;&gt;
 *       jako customHead i przekazać do .head(customHead) na EasyExcelFactory.write().</li>
 *   <li>Klucze tłumaczeń nagłówków (dodać do migration SQL):
 *       EXCEL_HEADER.LP, EXCEL_HEADER.QUANTITY, EXCEL_HEADER.SYMBOL,
 *       EXCEL_HEADER.THICKNESS, EXCEL_HEADER.LENGTH, EXCEL_HEADER.LENGTH_VENEER,
 *       EXCEL_HEADER.WIDTH, EXCEL_HEADER.WIDTH_VENEER, EXCEL_HEADER.VENEER_COLOR,
 *       EXCEL_HEADER.STICKER, EXCEL_HEADER.REMARKS</li>
 *   <li>ExcelRowRequest (DTO) i PrintDocController przyjmują dodatkowe pole String lang.</li>
 *   <li>ExcelService (Angular) wysyła lang w body requestu.</li>
 * </ol>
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
