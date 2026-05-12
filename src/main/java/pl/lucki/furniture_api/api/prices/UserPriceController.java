package pl.lucki.furniture_api.api.prices;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pl.lucki.furniture_api.api.prices.dto.request.CreateBoardPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateBoardPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateComponentPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.BoardPriceResponse;
import pl.lucki.furniture_api.api.prices.dto.response.ComponentPriceResponse;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
import pl.lucki.furniture_api.api.prices.dto.response.JobPriceResponse;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.exception.FileValidationException;

/**
 * User-facing REST endpoints for price catalog management.
 */
@RestController
@RequestMapping("/prices")
@RequiredArgsConstructor
@Slf4j
@LogExecutionTime(thresholdMs = 100)
public class UserPriceController {

    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB

    private final UserBoardPriceService boardPriceService;
    private final UserComponentPriceService componentPriceService;
    private final UserJobPriceService jobPriceService;

    @GetMapping("/boards")
    public ResponseEntity<List<BoardPriceResponse>> listBoardPrices() {
        log.info("Board prices list requested");
        return ResponseEntity.ok(boardPriceService.listForUser());
    }

    @PostMapping(value = "/boards", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BoardPriceResponse> createBoardPrice(
            @Valid @RequestBody CreateBoardPriceRequest request) {
        log.info("Create board price requested|code={}|thickness={}mm|color={}|price={}",
                request.getMaterialCode(), request.getThicknessMm(), request.getColorCode(), request.getPricePerM2());
        return ResponseEntity.status(HttpStatus.CREATED).body(boardPriceService.create(request));
    }

    @PutMapping(value = "/boards/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BoardPriceResponse> updateBoardPrice(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBoardPriceRequest request) {
        log.info("Update board price requested|id={}|price={}|colorName={}|colorHex={}", id, request.getPricePerM2(),
                request.getColorName(), request.getColorHex());
        return ResponseEntity.ok(boardPriceService.update(id, request));
    }

    @DeleteMapping("/boards/{id}")
    public ResponseEntity<Void> deleteBoardPrice(@PathVariable Long id) {
        log.info("Delete board price requested|id={}", id);
        boardPriceService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/boards/deactivate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Integer>> deactivateBoardPricesBulk(@RequestBody List<Long> ids) {
        log.info("Bulk deactivate board prices requested|count={}", ids.size());
        int deactivated = boardPriceService.deactivateBulk(ids);
        return ResponseEntity.ok(Map.of("deactivated", deactivated));
    }

    @GetMapping("/boards/template")
    public ResponseEntity<byte[]> getBoardCsvTemplate() {
        log.info("Board CSV template download requested");
        return csvTemplateResponse("board_prices_template.csv", boardPriceService.getCsvTemplate());
    }

    @PostMapping(value = "/boards/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CsvImportResultResponse> importBoardCsv(
            @RequestParam("file") MultipartFile file) {
        log.info("Board CSV import requested|fileName={}|fileSize={}bytes", file.getOriginalFilename(), file.getSize());
        validateFileSize(file, "Board");
        return ResponseEntity.ok(boardPriceService.importCsv(file));
    }

    @GetMapping("/components")
    public ResponseEntity<List<ComponentPriceResponse>> listComponentPrices() {
        log.info("Component prices list requested");
        return ResponseEntity.ok(componentPriceService.listAll());
    }

    @PutMapping(value = "/components/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ComponentPriceResponse> updateComponentPrice(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComponentPriceRequest request) {
        log.info("Update component price requested|id={}|price={}", id, request.getPricePerUnit());
        return ResponseEntity.ok(componentPriceService.update(id, request));
    }

    @GetMapping("/components/template")
    public ResponseEntity<byte[]> getComponentCsvTemplate() {
        log.info("Component CSV template download requested");
        return csvTemplateResponse("component_prices_template.csv", componentPriceService.getCsvTemplate());
    }

    @PostMapping(value = "/components/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CsvImportResultResponse> importComponentCsv(
            @RequestParam("file") MultipartFile file) {
        log.info("Component CSV import requested|fileName={}|fileSize={}bytes", file.getOriginalFilename(),
                file.getSize());
        validateFileSize(file, "Component");
        return ResponseEntity.ok(componentPriceService.importCsv(file));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobPriceResponse>> listJobPrices() {
        log.info("Job prices list requested");
        return ResponseEntity.ok(jobPriceService.listAll());
    }

    @PutMapping(value = "/jobs/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JobPriceResponse> updateJobPrice(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComponentPriceRequest request) {
        log.info("Update job price requested|id={}|price={}", id, request.getPricePerUnit());
        return ResponseEntity.ok(jobPriceService.update(id, request));
    }

    private ResponseEntity<byte[]> csvTemplateResponse(String filename, byte[] template) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(template);
    }

    private void validateFileSize(MultipartFile file, String importKind) {
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            log.warn("{} CSV upload rejected - exceeds size limit|fileSize={}bytes|limit={}bytes",
                    importKind, file.getSize(), MAX_FILE_SIZE_BYTES);
            throw new FileValidationException(
                    "ex.file.size.exceeds.limit",
                    importKind + " CSV import rejected: file too large, bytes=" + file.getSize(),
                    Map.of(
                            "actualSize", String.valueOf(file.getSize()),
                            "maxSize", String.valueOf(MAX_FILE_SIZE_BYTES)));
        }
    }
}
