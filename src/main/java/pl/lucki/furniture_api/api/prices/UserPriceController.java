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
 * User-facing REST endpoints for personal board price catalog management.
 * <p>
 * Allows users to view global/system board prices and manage their own price overrides. CSV import supports bulk upsert
 * (merge mode).
 * </p>
 *
 * <p>TODO: Dodać import komponentów przez CSV analogicznie do płyt (POST /prices/components/import).
 * Format CSV: componentCode;model;pricePerUnit — upsert po (componentCode + model). Priorytet: niski — aktualnie
 * komponenty dodawane ręcznie przez panel admina (/admin/materials/components). Roboty (prace) NIE będą importowane
 * przez CSV — ich logika jest zakodowana w aplikacji; zmiana cen robót odbywa się wyłącznie przez panel admina.</p>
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

    /**
     * Returns all board variants visible to the current user: own + system/global. source=OWN for user's own prices,
     * source=GLOBAL for system prices.
     */
    @GetMapping("/boards")
    public ResponseEntity<List<BoardPriceResponse>> listBoardPrices() {
        log.info("Board prices list requested");
        List<BoardPriceResponse> prices = boardPriceService.listForUser();
        return ResponseEntity.ok(prices);
    }

    /**
     * Creates a new board price variant for the current user.
     */
    @PostMapping(value = "/boards", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BoardPriceResponse> createBoardPrice(
            @Valid @RequestBody CreateBoardPriceRequest request) {
        log.info("Create board price requested|code={}|thickness={}mm|color={}|price={}",
                request.getMaterialCode(), request.getThicknessMm(), request.getColorCode(), request.getPricePerM2());
        BoardPriceResponse response = boardPriceService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Updates price and optional color metadata of a user-owned board variant.
     */
    @PutMapping(value = "/boards/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BoardPriceResponse> updateBoardPrice(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBoardPriceRequest request) {
        log.info("Update board price requested|id={}|price={}|colorName={}|colorHex={}", id, request.getPricePerM2(),
                request.getColorName(), request.getColorHex());
        BoardPriceResponse response = boardPriceService.update(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Downloads CSV template for board price import (UTF-8, semicolon-separated).
     */
    @GetMapping("/boards/template")
    public ResponseEntity<byte[]> getBoardCsvTemplate() {
        log.info("CSV template download requested");
        byte[] template = boardPriceService.getCsvTemplate();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"board_prices_template.csv\"")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(template);
    }

    /**
     * Imports board prices from CSV file (UTF-8, semicolon-separated). Upsert mode: existing variants are updated, new
     * ones are created. Returns a report with added/updated counts and per-line errors. CSV imports can be large; limit
     * to 10MB to prevent DoS attacks
     */
    @PostMapping(value = "/boards/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CsvImportResultResponse> importBoardCsv(
            @RequestParam("file") MultipartFile file) {
        log.info("CSV import requested|fileName={}|fileSize={}bytes", file.getOriginalFilename(), file.getSize());

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            log.warn("CSV upload rejected - exceeds size limit|fileSize={}bytes|limit={}bytes",
                    file.getSize(), MAX_FILE_SIZE_BYTES);
            throw new FileValidationException(
                    "ex.file.size.exceeds.limit",
                    "Board CSV import rejected: file too large, bytes=" + file.getSize(),
                    Map.of(
                            "actualSize", String.valueOf(file.getSize()),
                            "maxSize", String.valueOf(MAX_FILE_SIZE_BYTES)));
        }

        CsvImportResultResponse result = boardPriceService.importCsv(file);
        return ResponseEntity.ok(result);
    }

    // ── Component prices ────────────────────────────────────────────────────

    /**
     * Returns all component variants with their current prices. Components are managed by admin; this endpoint allows
     * viewing and updating prices.
     */
    @GetMapping("/components")
    public ResponseEntity<List<ComponentPriceResponse>> listComponentPrices() {
        return ResponseEntity.ok(componentPriceService.listAll());
    }

    /**
     * Updates the price of a component variant.
     */
    @PutMapping(value = "/components/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ComponentPriceResponse> updateComponentPrice(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComponentPriceRequest request) {
        return ResponseEntity.status(HttpStatus.OK).body(componentPriceService.update(id, request));
    }

    // ── Job prices ───────────────────────────────────────────────────────────

    /**
     * Returns all job variants with their current prices. Job variants are managed by admin; this endpoint allows
     * viewing and updating prices only.
     */
    @GetMapping("/jobs")
    public ResponseEntity<List<JobPriceResponse>> listJobPrices() {
        log.info("Job prices list requested");
        List<JobPriceResponse> prices = jobPriceService.listAll();
        return ResponseEntity.ok(prices);
    }

    /**
     * Updates the price of a job variant. Reuses UpdateComponentPriceRequest — same structure (pricePerUnit only).
     */
    @PutMapping(value = "/jobs/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JobPriceResponse> updateJobPrice(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComponentPriceRequest request) {
        log.info("Update job price requested|id={}|price={}", id, request.getPricePerUnit());
        JobPriceResponse response = jobPriceService.update(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
