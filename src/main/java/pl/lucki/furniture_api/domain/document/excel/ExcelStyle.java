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
    private static final short CONTENT_HEIGHT = 22;
    private static final BorderStyle INNER_BORDER = BorderStyle.THIN;
    private static final BorderStyle OUTER_BORDER = BorderStyle.MEDIUM;
    private static final short BORDER_COLOR = IndexedColors.BLACK.getIndex();
    private static final int EDGE_TOP = 1;
    private static final int EDGE_BOTTOM = 2;
    private static final int EDGE_LEFT = 4;
    private static final int EDGE_RIGHT = 8;
    private static final int EDGE_STYLE_VARIANTS = 16;
    private static final byte[] HEADER_BACKGROUND_RGB = {
            (byte) 0xA6, (byte) 0xA6, (byte) 0xA6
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
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        headerStyle.setWriteFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_40_PERCENT.getIndex());
        headerStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setWrapped(true);
        applyBorders(headerStyle, OUTER_BORDER);

        WriteCellStyle contentStyle = new WriteCellStyle();
        WriteFont contentFont = new WriteFont();
        contentFont.setFontName(FONT_NAME);
        contentFont.setFontHeightInPoints((short) 10);
        contentFont.setColor(IndexedColors.BLACK.getIndex());
        contentStyle.setWriteFont(contentFont);
        contentStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        contentStyle.setWrapped(true);
        applyBorders(contentStyle, INNER_BORDER);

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
            @Override
            public void afterRowDispose(
                    WriteSheetHolder writeSheetHolder,
                    WriteTableHolder writeTableHolder,
                    Row row,
                    Integer relativeRowIndex,
                    Boolean isHead) {
                row.setHeightInPoints(Boolean.TRUE.equals(isHead) ? HEADER_HEIGHT : CONTENT_HEIGHT);

                if (Boolean.TRUE.equals(isHead)) {
                    applyExactHeaderBackground(row);
                }

                if (row.getRowNum() == dataRowCount) {
                    applyOuterTableBorder(writeSheetHolder.getSheet(), dataRowCount);
                }
            }
        };
    }

    private static void applyBorders(WriteCellStyle style, BorderStyle borderStyle) {
        style.setBorderTop(borderStyle);
        style.setBorderBottom(borderStyle);
        style.setBorderLeft(borderStyle);
        style.setBorderRight(borderStyle);
        style.setTopBorderColor(BORDER_COLOR);
        style.setBottomBorderColor(BORDER_COLOR);
        style.setLeftBorderColor(BORDER_COLOR);
        style.setRightBorderColor(BORDER_COLOR);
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
            style.setTopBorderColor(BORDER_COLOR);
        }
        if ((edgeMask & EDGE_BOTTOM) != 0) {
            style.setBorderBottom(OUTER_BORDER);
            style.setBottomBorderColor(BORDER_COLOR);
        }
        if ((edgeMask & EDGE_LEFT) != 0) {
            style.setBorderLeft(OUTER_BORDER);
            style.setLeftBorderColor(BORDER_COLOR);
        }
        if ((edgeMask & EDGE_RIGHT) != 0) {
            style.setBorderRight(OUTER_BORDER);
            style.setRightBorderColor(BORDER_COLOR);
        }
    }
}
