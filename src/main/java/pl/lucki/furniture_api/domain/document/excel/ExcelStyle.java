package pl.lucki.furniture_api.domain.document.excel;

import com.alibaba.excel.write.handler.RowWriteHandler;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteTableHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import java.util.HashMap;
import java.util.Map;
import lombok.experimental.UtilityClass;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;

@UtilityClass
public class ExcelStyle {

    private static final String FONT_NAME = "Arial";
    private static final short HEADER_HEIGHT = 36;
    private static final float CONTENT_HEIGHT = 22;
    private static final float CONTENT_LINE_HEIGHT = 14;
    private static final float CONTENT_VERTICAL_PADDING = 6;
    private static final float MAX_CONTENT_HEIGHT = 76;
    private static final int CELL_HORIZONTAL_PADDING_CHARS = 2;
    private static final BorderStyle INNER_BORDER = BorderStyle.THIN;
    private static final BorderStyle OUTER_BORDER = BorderStyle.MEDIUM;
    private static final short INNER_BORDER_COLOR = IndexedColors.GREY_40_PERCENT.getIndex();
    private static final short OUTER_BORDER_COLOR = IndexedColors.TEAL.getIndex();
    private static final int EDGE_TOP = 1;
    private static final int EDGE_BOTTOM = 2;
    private static final int EDGE_LEFT = 4;
    private static final int EDGE_RIGHT = 8;
    private static final int EDGE_STYLE_VARIANTS = 16;
    private static final byte[] HEADER_BACKGROUND_RGB = {
            (byte) 0x0F, (byte) 0x76, (byte) 0x6E
    };
    private static final byte[] ALTERNATE_ROW_BACKGROUND_RGB = {
            (byte) 0xE6, (byte) 0xF2, (byte) 0xF0
    };
    private static final int[] COLUMN_WIDTHS = {
            7, 12, 26, 13, 30, 24, 14, 24, 20, 28, 38, 30
    };

    /**
     * Tworzy czytelne style nagłówka i komórek dla tabeli zamówienia produkcyjnego.
     */
    public static HorizontalCellStyleStrategy createTableStyle() {
        WriteCellStyle headerStyle = new WriteCellStyle();
        WriteFont headerFont = new WriteFont();
        headerFont.setFontName(FONT_NAME);
        headerFont.setFontHeightInPoints((short) 10);
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setWriteFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());
        headerStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setWrapped(true);
        applyBorders(headerStyle, OUTER_BORDER, OUTER_BORDER_COLOR);

        WriteCellStyle contentStyle = new WriteCellStyle();
        WriteFont contentFont = new WriteFont();
        contentFont.setFontName(FONT_NAME);
        contentFont.setFontHeightInPoints((short) 10);
        contentFont.setColor(IndexedColors.BLACK.getIndex());
        contentStyle.setWriteFont(contentFont);
        contentStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        contentStyle.setWrapped(true);
        applyBorders(contentStyle, INNER_BORDER, INNER_BORDER_COLOR);

        return new HorizontalCellStyleStrategy(headerStyle, contentStyle);
    }

    /**
     * Konfiguruje nawigację, filtrowanie i wydruk bez automatycznego dopasowania szerokości kolumn.
     */
    public static SheetWriteHandler createSheetLayout(int dataRowCount) {
        return new SheetWriteHandler() {
            @Override
            public void afterSheetCreate(
                    WriteWorkbookHolder writeWorkbookHolder,
                    WriteSheetHolder writeSheetHolder) {
                Sheet sheet = writeSheetHolder.getSheet();

                sheet.setDisplayGridlines(false);
                sheet.createFreezePane(0, 1);
                sheet.setZoom(90);
                sheet.setAutobreaks(true);
                sheet.setFitToPage(true);
                sheet.setHorizontallyCenter(true);
                sheet.setRepeatingRows(CellRangeAddress.valueOf("1:1"));
                sheet.setAutoFilter(new CellRangeAddress(
                        0,
                        Math.max(0, dataRowCount),
                        0,
                        COLUMN_WIDTHS.length - 1));

                for (int columnIndex = 0; columnIndex < COLUMN_WIDTHS.length; columnIndex++) {
                    sheet.setColumnWidth(columnIndex, COLUMN_WIDTHS[columnIndex] * 256);
                }

                PrintSetup printSetup = sheet.getPrintSetup();
                printSetup.setLandscape(true);
                printSetup.setFitWidth((short) 1);
                printSetup.setFitHeight((short) 0);
                printSetup.setPaperSize(PrintSetup.A4_PAPERSIZE);
            }
        };
    }

    /**
     * Ustawia wysokości wierszy oraz końcowe obramowanie tabeli.
     */
    public static RowWriteHandler createRowLayout(int dataRowCount) {
        return new RowWriteHandler() {
            private final Map<Integer, CellStyle> alternateRowStyles = new HashMap<>();

            @Override
            public void afterRowDispose(
                    WriteSheetHolder writeSheetHolder,
                    WriteTableHolder writeTableHolder,
                    Row row,
                    Integer relativeRowIndex,
                    Boolean isHead) {
                if (Boolean.TRUE.equals(isHead)) {
                    row.setHeightInPoints(HEADER_HEIGHT);
                    applyExactHeaderBackground(row);
                } else {
                    row.setHeightInPoints(resolveContentHeight(row));
                    if (row.getRowNum() % 2 == 0) {
                        applyAlternateRowBackground(writeSheetHolder.getSheet(), row, alternateRowStyles);
                    }
                }

                if (row.getRowNum() == dataRowCount) {
                    applyOuterTableBorder(writeSheetHolder.getSheet(), dataRowCount);
                }
            }
        };
    }

    private static void applyBorders(WriteCellStyle style, BorderStyle borderStyle, short borderColor) {
        style.setBorderTop(borderStyle);
        style.setBorderBottom(borderStyle);
        style.setBorderLeft(borderStyle);
        style.setBorderRight(borderStyle);
        style.setTopBorderColor(borderColor);
        style.setBottomBorderColor(borderColor);
        style.setLeftBorderColor(borderColor);
        style.setRightBorderColor(borderColor);
    }

    private static float resolveContentHeight(Row row) {
        int requiredLines = 1;
        for (Cell cell : row) {
            if (cell.getCellType() != CellType.STRING || cell.getColumnIndex() >= COLUMN_WIDTHS.length) {
                continue;
            }
            requiredLines = Math.max(requiredLines, estimateLineCount(
                    cell.getStringCellValue(),
                    COLUMN_WIDTHS[cell.getColumnIndex()]));
        }

        float estimatedHeight = requiredLines * CONTENT_LINE_HEIGHT + CONTENT_VERTICAL_PADDING;
        return Math.min(MAX_CONTENT_HEIGHT, Math.max(CONTENT_HEIGHT, estimatedHeight));
    }

    private static int estimateLineCount(String value, int columnWidth) {
        if (value == null || value.isBlank()) {
            return 1;
        }

        int usableCharacters = Math.max(1, columnWidth - CELL_HORIZONTAL_PADDING_CHARS);
        int lineCount = 0;
        for (String line : value.split("\\R", -1)) {
            int characterCount = line.codePointCount(0, line.length());
            lineCount += Math.max(1, (characterCount + usableCharacters - 1) / usableCharacters);
        }
        return lineCount;
    }

    private static void applyAlternateRowBackground(
            Sheet sheet,
            Row row,
            Map<Integer, CellStyle> alternateRowStyles) {
        for (Cell cell : row) {
            CellStyle baseStyle = cell.getCellStyle();
            int baseStyleIndex = Short.toUnsignedInt(baseStyle.getIndex());
            CellStyle alternateStyle = alternateRowStyles.computeIfAbsent(baseStyleIndex, ignored -> {
                XSSFCellStyle style = (XSSFCellStyle) sheet.getWorkbook().createCellStyle();
                style.cloneStyleFrom(baseStyle);
                style.setFillForegroundColor(new XSSFColor(
                        ALTERNATE_ROW_BACKGROUND_RGB,
                        new DefaultIndexedColorMap()));
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                return style;
            });
            cell.setCellStyle(alternateStyle);
        }
    }

    private static void applyExactHeaderBackground(Row row) {
        if (row.getFirstCellNum() < 0) {
            return;
        }

        XSSFCellStyle headerStyle = (XSSFCellStyle) row.getCell(row.getFirstCellNum()).getCellStyle();
        headerStyle.setFillForegroundColor(new XSSFColor(
                HEADER_BACKGROUND_RGB,
                new DefaultIndexedColorMap()));
    }

    private static void applyOuterTableBorder(Sheet sheet, int dataRowCount) {
        Map<Integer, CellStyle> borderStyles = new HashMap<>();
        int lastColumnIndex = COLUMN_WIDTHS.length - 1;

        for (int rowIndex = 0; rowIndex <= dataRowCount; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                continue;
            }

            for (int columnIndex = 0; columnIndex <= lastColumnIndex; columnIndex++) {
                int edgeMask = createEdgeMask(rowIndex, columnIndex, dataRowCount, lastColumnIndex);
                if (edgeMask == 0) {
                    continue;
                }

                Cell cell = row.getCell(columnIndex);
                if (cell == null) {
                    continue;
                }

                cell.setCellStyle(resolveBorderStyle(sheet, borderStyles, cell.getCellStyle(), edgeMask));
            }
        }
    }

    private static CellStyle resolveBorderStyle(
            Sheet sheet,
            Map<Integer, CellStyle> borderStyles,
            CellStyle baseStyle,
            int edgeMask) {
        int styleKey = Short.toUnsignedInt(baseStyle.getIndex()) * EDGE_STYLE_VARIANTS + edgeMask;
        CellStyle borderStyle = borderStyles.get(styleKey);
        if (borderStyle == null) {
            borderStyle = sheet.getWorkbook().createCellStyle();
            borderStyle.cloneStyleFrom(baseStyle);
            applyOuterEdges(borderStyle, edgeMask);
            borderStyles.put(styleKey, borderStyle);
        }
        return borderStyle;
    }

    private static int createEdgeMask(
            int rowIndex,
            int columnIndex,
            int lastRowIndex,
            int lastColumnIndex) {
        int edgeMask = 0;
        edgeMask |= rowIndex == 0 ? EDGE_TOP : 0;
        edgeMask |= rowIndex == lastRowIndex ? EDGE_BOTTOM : 0;
        edgeMask |= columnIndex == 0 ? EDGE_LEFT : 0;
        edgeMask |= columnIndex == lastColumnIndex ? EDGE_RIGHT : 0;
        return edgeMask;
    }

    private static void applyOuterEdges(CellStyle style, int edgeMask) {
        if ((edgeMask & EDGE_TOP) != 0) {
            style.setBorderTop(OUTER_BORDER);
            style.setTopBorderColor(OUTER_BORDER_COLOR);
        }
        if ((edgeMask & EDGE_BOTTOM) != 0) {
            style.setBorderBottom(OUTER_BORDER);
            style.setBottomBorderColor(OUTER_BORDER_COLOR);
        }
        if ((edgeMask & EDGE_LEFT) != 0) {
            style.setBorderLeft(OUTER_BORDER);
            style.setLeftBorderColor(OUTER_BORDER_COLOR);
        }
        if ((edgeMask & EDGE_RIGHT) != 0) {
            style.setBorderRight(OUTER_BORDER);
            style.setRightBorderColor(OUTER_BORDER_COLOR);
        }
    }
}
