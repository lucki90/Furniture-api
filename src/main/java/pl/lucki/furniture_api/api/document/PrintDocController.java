package pl.lucki.furniture_api.api.document;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.document.dto.ExcelRowRequest;
import pl.lucki.furniture_api.domain.document.excel.ExcelDocService;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;

@RestController
@RequestMapping("/download")
@CrossOrigin(origins = "http://localhost:4200")
@RequiredArgsConstructor
@Validated
@LogExecutionTime(thresholdMs = 100)
public class PrintDocController {

    private final ExcelDocService docService;

    /**
     * Generates an Excel file with the board order list.
     *
     * @param data list of board rows
     * @param lang language from Accept-Language header — "en" for English, anything else = Polish (default)
     */
    @PostMapping("/excel")
    public ResponseEntity<ByteArrayResource> downloadExcel(
            @Valid @RequestBody List<ExcelRowRequest> data,
            @RequestHeader(value = HttpHeaders.ACCEPT_LANGUAGE, defaultValue = "pl") String lang) {

        byte[] excelBytes = docService.generateExcel(data, lang);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=szafka.xlsx")
                .contentType(
                        MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new ByteArrayResource(excelBytes));
    }
}
