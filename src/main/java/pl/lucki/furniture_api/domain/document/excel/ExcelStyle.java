package pl.lucki.furniture_api.domain.document.excel;

import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import lombok.experimental.UtilityClass;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.IndexedColors;

//TODO ostylowac i dorobic przekazywanie uwag do formularza excel
@UtilityClass
public class ExcelStyle {

    public static HorizontalCellStyleStrategy createArialStyle() {
        // Styl dla nagłówków
        WriteCellStyle headerStyle = new WriteCellStyle();
        WriteFont headerFont = new WriteFont();
        headerFont.setFontName("Arial"); // Ustawienie czcionki Arial
        headerFont.setFontHeightInPoints((short) 12); // Rozmiar czcionki
        headerFont.setBold(true); // Pogrubienie
        headerStyle.setWriteFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex()); // Kolor tła nagłówka
        headerStyle.setBorderBottom(BorderStyle.THIN); // Obramowanie dolne
        headerStyle.setBorderTop(BorderStyle.THIN); // Obramowanie górne
        headerStyle.setBorderLeft(BorderStyle.THIN); // Obramowanie lewe
        headerStyle.setBorderRight(BorderStyle.THIN); // Obramowanie prawe

        // Styl dla komórek danych
        WriteCellStyle contentStyle = new WriteCellStyle();
        WriteFont contentFont = new WriteFont();
        contentFont.setFontName("Arial"); // Ustawienie czcionki Arial
        contentFont.setFontHeightInPoints((short) 11); // Rozmiar czcionki
        contentStyle.setWriteFont(contentFont);
        contentStyle.setBorderBottom(BorderStyle.THIN); // Obramowanie dolne
        contentStyle.setBorderTop(BorderStyle.THIN); // Obramowanie górne
        contentStyle.setBorderLeft(BorderStyle.THIN); // Obramowanie lewe
        contentStyle.setBorderRight(BorderStyle.THIN); // Obramowanie prawe

        // Zwróć strategię stylu
        return new HorizontalCellStyleStrategy(headerStyle, contentStyle);
    }

}
