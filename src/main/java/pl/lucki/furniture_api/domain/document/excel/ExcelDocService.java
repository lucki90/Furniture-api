package pl.lucki.furniture_api.domain.document.excel;

import com.alibaba.excel.EasyExcelFactory;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.document.dto.ExcelRowRequest;

@Service
public class ExcelDocService {

    public byte[] generateExcel(List<ExcelRowRequest> requestData) {
        List<ExcelRow> excelRows = mapToExcelRows(requestData);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        // TODO i18n — nazwa arkusza "Płyty_meblowe_zamowienie" hardcoded PL.
        // Po implementacji dynamicznych nagłówków (patrz ExcelRow.java TODO):
        // przyjmij String lang jako parametr, pobierz tłumaczenie klucza EXCEL_HEADER.SHEET_NAME.
        EasyExcelFactory.write(outputStream, ExcelRow.class)
                .registerWriteHandler(ExcelStyle.createArialStyle())
                .sheet("Płyty_meblowe_zamowienie")
                .doWrite(excelRows);

        return outputStream.toByteArray();
    }

    private List<ExcelRow> mapToExcelRows(List<ExcelRowRequest> requests) {
        return requests.stream()
                .map(this::mapToExcelRow)
                .toList();
    }

    private ExcelRow mapToExcelRow(ExcelRowRequest request) {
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
                .build();
    }
}