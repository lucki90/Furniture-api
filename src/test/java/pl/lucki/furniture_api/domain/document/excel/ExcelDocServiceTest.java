package pl.lucki.furniture_api.domain.document.excel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.PrintSetup;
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
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp.");
            assertThat(getCellValue(sheet, 0, 1)).isEqualTo("Ilość (szt.)");
            assertThat(getCellValue(sheet, 0, 2)).isEqualTo("Symbol / dekor płyty");
            assertThat(getCellValue(sheet, 0, 3)).isEqualTo("Grubość (mm)");
            assertThat(getCellValue(sheet, 0, 4)).isEqualTo("Długość – kierunek słoja (mm)");
            assertThat(getCellValue(sheet, 0, 5)).isEqualTo("Okleina na długości (krawędzie)");
            assertThat(getCellValue(sheet, 0, 6)).isEqualTo("Szerokość (mm)");
            assertThat(getCellValue(sheet, 0, 10)).isEqualTo("Uwagi produkcyjne");
            assertThat(getCellValue(sheet, 0, 11)).isEqualTo("Okleinowane krawędzie");
        }

        @Test
        void shouldUsePolishSheetName() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "pl");

            // act
            XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes));

            // assert
            assertThat(workbook.getSheetName(0)).isEqualTo("Zamówienie płyt");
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
            assertThat(getCellValue(sheet, 0, 1)).isEqualTo("Quantity (pcs)");
            assertThat(getCellValue(sheet, 0, 2)).isEqualTo("Board code / decor");
            assertThat(getCellValue(sheet, 0, 3)).isEqualTo("Thickness (mm)");
            assertThat(getCellValue(sheet, 0, 4)).isEqualTo("Length – grain direction (mm)");
            assertThat(getCellValue(sheet, 0, 5)).isEqualTo("Edging on length (edges)");
            assertThat(getCellValue(sheet, 0, 6)).isEqualTo("Width (mm)");
            assertThat(getCellValue(sheet, 0, 10)).isEqualTo("Production notes");
            assertThat(getCellValue(sheet, 0, 11)).isEqualTo("Edgebanded edges");
        }

        @Test
        void shouldUseEnglishSheetName() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "en");

            // act
            XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes));

            // assert
            assertThat(workbook.getSheetName(0)).isEqualTo("Board order");
        }

        @Test
        void shouldRecognizeEnglishAcceptLanguageHeader() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()), "en-US,en;q=0.9,pl;q=0.8");

            // act
            XSSFSheet sheet = readFirstSheet(bytes);

            // assert
            assertThat(getCellValue(sheet, 0, 1)).isEqualTo("Quantity (pcs)");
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
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp.");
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
        void shouldCreateSequentialPositionNumbersFromRowOrder() throws IOException {
            // arrange
            ExcelRowRequest first = sampleRow();
            ExcelRowRequest second = sampleRow();
            first.setLp(7);
            second.setLp(7);

            // act
            XSSFSheet sheet = readFirstSheet(service.generateExcel(List.of(first, second), "pl"));

            // assert
            assertThat(sheet.getRow(1).getCell(0).getNumericCellValue()).isEqualTo(1);
            assertThat(sheet.getRow(2).getCell(0).getNumericCellValue()).isEqualTo(2);
        }

        @Test
        void shouldPreserveMultilineProductionNotesAndExpandOnlyAffectedRow() throws IOException {
            // arrange
            ExcelRowRequest rowWithNotes = sampleRow();
            rowWithNotes.setRemarks("Naciąć pod rurę odpływową Ø50.\nNie oklejać tylnej krawędzi.");
            ExcelRowRequest rowWithoutNotes = sampleRow();

            // act
            try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(
                    service.generateExcel(List.of(rowWithNotes, rowWithoutNotes), "pl")))) {
                XSSFSheet sheet = workbook.getSheetAt(0);

                // assert
                assertThat(getCellValue(sheet, 1, 10))
                        .isEqualTo("Naciąć pod rurę odpływową Ø50.\nNie oklejać tylnej krawędzi.");
                assertThat(sheet.getRow(1).getCell(10).getCellStyle().getWrapText()).isTrue();
                assertThat(sheet.getRow(1).getHeightInPoints()).isGreaterThan(22);
                assertThat(sheet.getRow(2).getHeightInPoints()).isEqualTo(22);
            }
        }

        @Test
        void shouldApplyReadableTableAndPrintLayout() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow(), sampleRow()), "pl");

            // act
            try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
                XSSFSheet sheet = workbook.getSheetAt(0);
                var headerStyle = sheet.getRow(0).getCell(0).getCellStyle();
                var headerFont = workbook.getFontAt(headerStyle.getFontIndex());
                var innerCellStyle = sheet.getRow(1).getCell(5).getCellStyle();
                var bottomLeftStyle = sheet.getRow(2).getCell(0).getCellStyle();
                var bottomRightStyle = sheet.getRow(2).getCell(11).getCellStyle();

                // assert
                assertThat(sheet.isDisplayGridlines()).isFalse();
                assertThat(sheet.getPaneInformation()).isNotNull();
                assertThat(sheet.getPaneInformation().getHorizontalSplitPosition()).isEqualTo((short) 1);
                assertThat(sheet.getCTWorksheet().getAutoFilter().getRef()).isEqualTo("A1:L3");
                assertThat(sheet.getColumnWidth(4)).isEqualTo(30 * 256);
                assertThat(sheet.getRow(0).getHeightInPoints()).isEqualTo(36);
                assertThat(sheet.getRow(1).getHeightInPoints()).isEqualTo(22);
                assertThat(sheet.getRow(1).getCell(1).getCellStyle().getAlignment())
                        .isEqualTo(HorizontalAlignment.CENTER);
                assertThat(headerStyle.getFillForegroundXSSFColor().getARGBHex()).isEqualTo("FF0F766E");
                assertThat(headerFont.getBold()).isTrue();
                assertThat(headerFont.getColor()).isEqualTo(IndexedColors.WHITE.getIndex());
                assertThat(headerStyle.getBorderTop()).isEqualTo(BorderStyle.MEDIUM);
                assertThat(headerStyle.getBorderBottom()).isEqualTo(BorderStyle.MEDIUM);
                assertThat(headerStyle.getBorderLeft()).isEqualTo(BorderStyle.MEDIUM);
                assertThat(headerStyle.getBorderRight()).isEqualTo(BorderStyle.MEDIUM);
                assertThat(headerStyle.getTopBorderColor()).isEqualTo(IndexedColors.TEAL.getIndex());
                assertThat(innerCellStyle.getBorderTop()).isEqualTo(BorderStyle.THIN);
                assertThat(innerCellStyle.getBorderBottom()).isEqualTo(BorderStyle.THIN);
                assertThat(innerCellStyle.getBorderLeft()).isEqualTo(BorderStyle.THIN);
                assertThat(innerCellStyle.getBorderRight()).isEqualTo(BorderStyle.THIN);
                assertThat(innerCellStyle.getTopBorderColor()).isEqualTo(IndexedColors.GREY_40_PERCENT.getIndex());
                assertThat(bottomLeftStyle.getBorderBottom()).isEqualTo(BorderStyle.MEDIUM);
                assertThat(bottomLeftStyle.getBorderLeft()).isEqualTo(BorderStyle.MEDIUM);
                assertThat(bottomLeftStyle.getFillPattern()).isEqualTo(FillPatternType.SOLID_FOREGROUND);
                assertThat(bottomLeftStyle.getFillForegroundXSSFColor().getARGBHex()).isEqualTo("FFE6F2F0");
                assertThat(bottomRightStyle.getBorderBottom()).isEqualTo(BorderStyle.MEDIUM);
                assertThat(bottomRightStyle.getBorderRight()).isEqualTo(BorderStyle.MEDIUM);
                assertThat(bottomRightStyle.getFillPattern()).isEqualTo(FillPatternType.SOLID_FOREGROUND);
                assertThat(sheet.getPrintSetup().getLandscape()).isTrue();
                assertThat(sheet.getPrintSetup().getFitWidth()).isEqualTo((short) 1);
                assertThat(sheet.getPrintSetup().getPaperSize()).isEqualTo(PrintSetup.A4_PAPERSIZE);
            }
        }

        @Test
        void shouldDefaultToPolishForNoLangOverload() throws IOException {
            // arrange
            byte[] bytes = service.generateExcel(List.of(sampleRow()));

            // act
            XSSFSheet sheet = readFirstSheet(bytes);

            // assert
            assertThat(getCellValue(sheet, 0, 0)).isEqualTo("Lp.");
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
