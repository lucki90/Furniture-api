package pl.lucki.furniture_api.api.document;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.document.dto.ExcelRowRequest;
import pl.lucki.furniture_api.domain.document.excel.ExcelDocService;

@RestController
@RequestMapping("/download")
@RequiredArgsConstructor
public class PrintDocController {

    private final ExcelDocService docService;

    @PostMapping("/excel")
    public ResponseEntity<ByteArrayResource> downloadExcel(@RequestBody List<ExcelRowRequest> data) {
        byte[] excelBytes = docService.generateExcel(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=szafka.xlsx")
                .contentType(
                        MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new ByteArrayResource(excelBytes));
    }
}