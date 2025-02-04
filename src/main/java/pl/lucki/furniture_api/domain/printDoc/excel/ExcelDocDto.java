package pl.lucki.furniture_api.domain.printDoc.excel;


import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExcelDocDto {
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