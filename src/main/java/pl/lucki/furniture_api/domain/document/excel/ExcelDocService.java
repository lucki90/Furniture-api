package pl.lucki.furniture_api.domain.document.excel;

import com.alibaba.excel.EasyExcelFactory;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.document.dto.ExcelRowRequest;

@Service
public class ExcelDocService {

    private static final List<String> HEADERS_PL = List.of(
            "Lp.",
            "Ilość (szt.)",
            "Symbol / dekor płyty",
            "Grubość (mm)",
            "Długość – kierunek słoja (mm)",
            "Okleina na długości (krawędzie)",
            "Szerokość (mm)",
            "Okleina na szerokości (krawędzie)",
            "Kolor okleiny",
            "Etykieta elementu",
            "Uwagi produkcyjne",
            "Okleinowane krawędzie"
    );

    private static final List<String> HEADERS_EN = List.of(
            "No.",
            "Quantity (pcs)",
            "Board code / decor",
            "Thickness (mm)",
            "Length – grain direction (mm)",
            "Edging on length (edges)",
            "Width (mm)",
            "Edging on width (edges)",
            "Edgeband color",
            "Part label",
            "Production notes",
            "Edgebanded edges"
    );

    private static final String SHEET_NAME_PL = "Zamówienie płyt";
    private static final String SHEET_NAME_EN = "Board order";

    /**
     * Generates an Excel file with board order data.
     *
     * @param requestData list of board rows to include
     * @param lang        language code or Accept-Language value; unsupported languages fall back to Polish
     * @return .xlsx file as byte array
     */
    public byte[] generateExcel(List<ExcelRowRequest> requestData, String lang) {
        Objects.requireNonNull(requestData, "requestData cannot be null");
        List<ExcelRow> excelRows = mapToExcelRows(requestData);

        ExcelLanguage language = ExcelLanguage.resolve(lang);
        List<String> headers = language == ExcelLanguage.EN ? HEADERS_EN : HEADERS_PL;
        String sheetName = language == ExcelLanguage.EN ? SHEET_NAME_EN : SHEET_NAME_PL;

        // EasyExcel expects List<List<String>> — each inner list is one column header (single-row header)
        List<List<String>> customHead = headers.stream()
                .map(List::of)
                .toList();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        EasyExcelFactory.write(outputStream, ExcelRow.class)
                .head(customHead)
                .registerWriteHandler(ExcelStyle.createTableStyle())
                .registerWriteHandler(ExcelStyle.createSheetLayout(excelRows.size()))
                .registerWriteHandler(ExcelStyle.createRowLayout(excelRows.size()))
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
        return IntStream.range(0, requests.size())
                .mapToObj(index -> mapToExcelRow(requests.get(index), index + 1))
                .toList();
    }

    private ExcelRow mapToExcelRow(ExcelRowRequest request, int rowNumber) {
        Objects.requireNonNull(request, "excel row request cannot be null");
        return ExcelRow.builder()
                .lp(rowNumber)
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

    private enum ExcelLanguage {
        PL,
        EN;

        private static ExcelLanguage resolve(String languageHeader) {
            if (languageHeader == null || languageHeader.isBlank()) {
                return PL;
            }

            String primaryLanguageTag = languageHeader
                    .split(",", 2)[0]
                    .split(";", 2)[0]
                    .trim()
                    .replace('_', '-')
                    .toLowerCase(Locale.ROOT);

            return primaryLanguageTag.equals("en") || primaryLanguageTag.startsWith("en-") ? EN : PL;
        }
    }
}
