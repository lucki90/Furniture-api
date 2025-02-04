package pl.lucki.furniture_api.domain.printDoc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.domain.printDoc.excel.ExcelDocDto;
import pl.lucki.furniture_api.domain.printDoc.excel.ExcelDocService;

import java.util.List;

@RestController
@RequestMapping("/download")
public class PrintDocController {

    @Autowired
    private ExcelDocService docService;

    @PostMapping("/excel")
    public ResponseEntity<ByteArrayResource> downloadExcel(@RequestBody List<ExcelDocDto> data) {
        byte[] excelBytes = docService.generateExcel(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=szafka.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new ByteArrayResource(excelBytes));
    }
}