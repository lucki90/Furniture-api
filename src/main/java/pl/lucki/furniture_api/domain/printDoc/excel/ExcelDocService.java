package pl.lucki.furniture_api.domain.printDoc.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.util.ListUtils;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class ExcelDocService {
    public byte[] generateExcel(List<ExcelDocDto> data) {

        // Tworzenie pliku Excel w pamięci
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        EasyExcel.write(outputStream, ExcelDocDto.class)
                .registerWriteHandler(ExcelStyle.createArialStyle()) // Zastosowanie stylu
                .sheet("Płyty_meblowe_zamowienie")
                .doWrite(data);

        return outputStream.toByteArray();
    }
}