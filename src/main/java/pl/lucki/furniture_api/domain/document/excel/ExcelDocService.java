package pl.lucki.furniture_api.domain.document.excel;

import com.alibaba.excel.EasyExcelFactory;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.document.dto.ExcelRowRequest;

@Service
public class ExcelDocService {

    /**
     * Polish column headers (index order: 0-11).
     */
    private static final List<String> HEADERS_PL = List.of(
            "Lp",
            "Ilość",
            "Symbol płyty laminowanej",
            "Grubość mm",
            "Długość (kierunek słoja)",
            "Okleina długość",
            "Szerokość",
            "Okleina szerokość",
            "Kolor okleiny",
            "Naklejka na płycie",
            "Uwagi",
            "Krawędzie okleiny"
    );

    /**
     * English column headers (index order: 0-11).
     */
    private static final List<String> HEADERS_EN = List.of(
            "No.",
            "Qty",
            "Board symbol",
            "Thickness mm",
            "Length (grain dir.)",
            "Edge length",
            "Width",
            "Edge width",
            "Edge color",
            "Label",
            "Remarks",
            "Veneered edges"
    );

    /**
     * Sheet name translations.
     */
    private static final Map<String, String> SHEET_NAME = Map.of(
            "en", "Board_order",
            "pl", "Plyty_meblowe_zamowienie"
    );

    /**
     * Generates an Excel file with board order data.
     *
     * @param requestData list of board rows to include
     * @param lang        language code — "en" for English headers, anything else for Polish (default)
     * @return .xlsx file as byte array
     */
    public byte[] generateExcel(List<ExcelRowRequest> requestData, String lang) {
        Objects.requireNonNull(requestData, "requestData cannot be null");
        List<ExcelRow> excelRows = mapToExcelRows(requestData);

        boolean isEnglish = "en".equalsIgnoreCase(lang);
        List<String> headers = isEnglish ? HEADERS_EN : HEADERS_PL;
        String sheetName = isEnglish ? SHEET_NAME.get("en") : SHEET_NAME.get("pl");

        // EasyExcel expects List<List<String>> — each inner list is one column header (single-row header)
        List<List<String>> customHead = headers.stream()
                .map(h -> List.of(h))
                .toList();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        EasyExcelFactory.write(outputStream, ExcelRow.class)
                .head(customHead)
                .registerWriteHandler(ExcelStyle.createArialStyle())
                .sheet(sheetName)
                .doWrite(excelRows);

        return outputStream.toByteArray();
    }

    /**
     * Overload without lang — defaults to Polish for backward compatibility.
     */
    public byte[] generateExcel(List<ExcelRowRequest> requestData) {
        return generateExcel(requestData, "pl");
    }

    private List<ExcelRow> mapToExcelRows(List<ExcelRowRequest> requests) {
        return requests.stream()
                .map(this::mapToExcelRow)
                .toList();
    }

    private ExcelRow mapToExcelRow(ExcelRowRequest request) {
        Objects.requireNonNull(request, "excel row request cannot be null");
        return ExcelRow.builder()
                .lp(request.getLp())
                .quantity(request.getQuantity())
                .symbol(request.getSymbol())
                .thickness(request.getThickness())
                .length(request.getLength())
                .lengthVeneer(request.getLengthVeneer())
                .width(request.getWidth())
                .widthVeneer(request.getWidthVeneer())
                .veneerColor(request.getVeneerColor())
                .sticker(request.getSticker())
                .remarks(request.getRemarks())
                .veneerEdgeLabel(request.getVeneerEdgeLabel())
                .build();
    }
}
