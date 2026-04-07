package pl.lucki.furniture_api.domain.document.excel;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.List;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.document.dto.ExcelRowRequest;

/**
 * Unit tests for ExcelDocService — generowanie nagłówków PL/EN i danych. Używa Apache POI do odczytu wygenerowanych
 * bajtów .xlsx.
 */
@DisplayName("ExcelDocService")
class ExcelDocServiceTest {

    private final ExcelDocService service = new ExcelDocService();

    private ExcelRowRequest sampleRow() {
        return ExcelRowRequest.builder()
                .lp(1).quantity(2).symbol("RAL 9016").thickness(18)
                .length(700).lengthVeneer(1).width(560).widthVeneer(0)
                .veneerColor("Biały").sticker("Bok L").remarks("")
                .veneerEdgeLabel("przód, góra, dół")
                .build();
    }

    private XSSFSheet readFirstSheet(byte[] bytes) throws IOException {
        return new XSSFWorkbook(new java.io.ByteArrayInputStream(bytes)).getSheetAt(0);
    }

    private String getCellValue(XSSFSheet sheet, int row, int col) {
        var cell = sheet.getRow(row).getCell(col);
        return cell == null ? "" : cell.getStringCellValue();
    }

    // ── Nagłówki PL ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Nagłówki PL (lang=pl)")
    class PlHeadersTests {

        @Test
        @DisplayName("Pierwszy nagłówek = 'Lp'")
        void firstHeader_isLp() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "pl");
            XSSFSheet sheet = readFirstSheet(bytes);
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp");
        }

        @Test
        @DisplayName("Nagłówki kolumn zgodne z PL")
        void allHeaders_matchPl() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "pl");
            XSSFSheet sheet = readFirstSheet(bytes);

            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp");
            assertThat(getCellValue(sheet, 0, 1)).isEqualTo("Ilość");
            assertThat(getCellValue(sheet, 0, 2)).isEqualTo("Symbol płyty laminowanej");
            assertThat(getCellValue(sheet, 0, 3)).isEqualTo("Grubość mm");
            assertThat(getCellValue(sheet, 0, 10)).isEqualTo("Uwagi");
            assertThat(getCellValue(sheet, 0, 11)).isEqualTo("Krawędzie okleiny");
        }

        @Test
        @DisplayName("Nazwa arkusza = 'Plyty_meblowe_zamowienie'")
        void sheetName_isPl() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "pl");
            XSSFWorkbook wb = new XSSFWorkbook(new java.io.ByteArrayInputStream(bytes));
            assertThat(wb.getSheetName(0)).isEqualTo("Plyty_meblowe_zamowienie");
        }
    }

    // ── Nagłówki EN ──────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Nagłówki EN (lang=en)")
    class EnHeadersTests {

        @Test
        @DisplayName("Pierwszy nagłówek = 'No.'")
        void firstHeader_isNo() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "en");
            XSSFSheet sheet = readFirstSheet(bytes);
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("No.");
        }

        @Test
        @DisplayName("Nagłówki kolumn zgodne z EN")
        void allHeaders_matchEn() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "en");
            XSSFSheet sheet = readFirstSheet(bytes);

            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("No.");
            assertThat(getCellValue(sheet, 0, 1)).isEqualTo("Qty");
            assertThat(getCellValue(sheet, 0, 2)).isEqualTo("Board symbol");
            assertThat(getCellValue(sheet, 0, 3)).isEqualTo("Thickness mm");
            assertThat(getCellValue(sheet, 0, 10)).isEqualTo("Remarks");
            assertThat(getCellValue(sheet, 0, 11)).isEqualTo("Veneered edges");
        }

        @Test
        @DisplayName("Nazwa arkusza = 'Board_order'")
        void sheetName_isEn() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "en");
            XSSFWorkbook wb = new XSSFWorkbook(new java.io.ByteArrayInputStream(bytes));
            assertThat(wb.getSheetName(0)).isEqualTo("Board_order");
        }
    }

    // ── Fallback i dane ───────────────────────────────────────────────────────

    @Nested
    @DisplayName("Fallback i dane")
    class FallbackAndDataTests {

        @Test
        @DisplayName("Nieznany język (fr) fallbackuje do PL")
        void unknownLang_fallbacksToPl() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "fr");
            XSSFSheet sheet = readFirstSheet(bytes);
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp");
        }

        @Test
        @DisplayName("Pusta lista — plik z samymi nagłówkami, 1 wiersz")
        void emptyList_onlyHeaderRow() throws IOException {
            byte[] bytes = service.generateExcel(List.of(), "pl");
            XSSFSheet sheet = readFirstSheet(bytes);
            // Wiersz 0 = nagłówek, wiersz 1 nie istnieje (lastRowNum=0 dla samych nagłówków)
            assertThat(sheet.getLastRowNum()).isZero();
        }

        @Test
        @DisplayName("Dane z wiersza trafiają na drugą linię arkusza")
        void dataRow_isAtRowIndex1() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "pl");
            XSSFSheet sheet = readFirstSheet(bytes);
            // Wiersz 0 = nagłówek, wiersz 1 = dane
            assertThat(sheet.getLastRowNum()).isEqualTo(1);
            // Kolumna 2 = symbol
            assertThat(getCellValue(sheet, 1, 2)).isEqualTo("RAL 9016");
        }

        @Test
        @DisplayName("generateExcel bez lang — domyślnie PL")
        void noLangOverload_defaultsToPl() throws IOException {
            byte[] bytes = service.generateExcel(List.of(sampleRow()));
            XSSFSheet sheet = readFirstSheet(bytes);
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp");
        }
    }
}
