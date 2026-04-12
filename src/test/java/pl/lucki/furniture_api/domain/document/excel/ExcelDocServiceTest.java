package pl.lucki.furniture_api.domain.document.excel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.document.dto.ExcelRowRequest;

/**
 * Unit tests for ExcelDocService.
 */
@DisplayName("ExcelDocService")
class ExcelDocServiceTest {

    private final ExcelDocService service = new ExcelDocService();

    private ExcelRowRequest sampleRow() {
        return ExcelRowRequest.builder()
                .lp(1)
                .quantity(2)
                .symbol("RAL 9016")
                .thickness(18)
                .length(700)
                .lengthVeneer(1)
                .width(560)
                .widthVeneer(0)
                .veneerColor("Bialy")
                .sticker("Bok L")
                .remarks("")
                .veneerEdgeLabel("przod, gora, dol")
                .build();
    }

    private XSSFSheet readFirstSheet(byte[] bytes) throws IOException {
        return new XSSFWorkbook(new ByteArrayInputStream(bytes)).getSheetAt(0);
    }

    private String getCellValue(XSSFSheet sheet, int row, int col) {
        var cell = sheet.getRow(row).getCell(col);
        return cell == null ? "" : cell.getStringCellValue();
    }

    @Nested
    @DisplayName("Headers PL")
    class PlHeadersTests {

        @Test
        void shouldUsePolishHeaders() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "pl");

            // act
            XSSFSheet sheet = readFirstSheet(bytes);

            // assert
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp");
            assertThat(getCellValue(sheet, 0, 1)).isEqualTo("Ilość");
            assertThat(getCellValue(sheet, 0, 2)).isEqualTo("Symbol płyty laminowanej");
            assertThat(getCellValue(sheet, 0, 3)).isEqualTo("Grubość mm");
            assertThat(getCellValue(sheet, 0, 10)).isEqualTo("Uwagi");
            assertThat(getCellValue(sheet, 0, 11)).isEqualTo("Krawędzie okleiny");
        }

        @Test
        void shouldUsePolishSheetName() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "pl");

            // act
            XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes));

            // assert
            assertThat(workbook.getSheetName(0)).isEqualTo("Plyty_meblowe_zamowienie");
        }
    }

    @Nested
    @DisplayName("Headers EN")
    class EnHeadersTests {

        @Test
        void shouldUseEnglishHeaders() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "en");

            // act
            XSSFSheet sheet = readFirstSheet(bytes);

            // assert
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("No.");
            assertThat(getCellValue(sheet, 0, 1)).isEqualTo("Qty");
            assertThat(getCellValue(sheet, 0, 2)).isEqualTo("Board symbol");
            assertThat(getCellValue(sheet, 0, 3)).isEqualTo("Thickness mm");
            assertThat(getCellValue(sheet, 0, 10)).isEqualTo("Remarks");
            assertThat(getCellValue(sheet, 0, 11)).isEqualTo("Veneered edges");
        }

        @Test
        void shouldUseEnglishSheetName() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "en");

            // act
            XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes));

            // assert
            assertThat(workbook.getSheetName(0)).isEqualTo("Board_order");
        }
    }

    @Nested
    @DisplayName("Fallback and data")
    class FallbackAndDataTests {

        @Test
        void shouldFallbackToPolishForUnknownLanguage() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "fr");

            // act
            XSSFSheet sheet = readFirstSheet(bytes);

            // assert
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp");
        }

        @Test
        void shouldGenerateOnlyHeaderRowForEmptyList() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(), "pl");

            // act
            XSSFSheet sheet = readFirstSheet(bytes);

            // assert
            assertThat(sheet.getLastRowNum()).isZero();
        }

        @Test
        void shouldWriteDataToSecondRow() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "pl");

            // act
            XSSFSheet sheet = readFirstSheet(bytes);

            // assert
            assertThat(sheet.getLastRowNum()).isEqualTo(1);
            assertThat(getCellValue(sheet, 1, 2)).isEqualTo("RAL 9016");
        }

        @Test
        void shouldDefaultToPolishForNoLangOverload() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()));

            // act
            XSSFSheet sheet = readFirstSheet(bytes);

            // assert
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp");
        }

        @Test
        void shouldThrowMeaningfulExceptionForNullRequestData() {
            // act
            NullPointerException exception = assertThrows(
                    NullPointerException.class,
                    () -> service.generateExcel(null, "pl")
            );

            // assert
            assertThat(exception.getMessage()).isEqualTo("requestData cannot be null");
        }
    }
}
