package pl.lucki.furniture_api.api.admin.price;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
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
import pl.lucki.furniture_api.api.admin.price.dto.request.PriceEntryCreateRequest;
import pl.lucki.furniture_api.api.admin.price.dto.request.PriceEntryUpdateRequest;
import pl.lucki.furniture_api.api.admin.price.dto.response.PriceEntryAdminResponse;
import pl.lucki.furniture_api.api.admin.price.dto.response.PriceHistoryItemResponse;
import pl.lucki.furniture_api.api.admin.price.dto.response.PriceHistoryResponse;
import pl.lucki.furniture_api.api.admin.price.dto.response.ScrapingAllResultResponse;
import pl.lucki.furniture_api.api.admin.price.dto.response.ScrapingResultResponse;
import pl.lucki.furniture_api.api.prices.UserBoardPriceService;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.history.PriceHistoryEntity;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.PriceHistoryService;
import pl.lucki.furniture_api.infrastructure.service.pricing.scraping.PriceScrapingFacade;

/**
 * REST Controller dla zarządzania cenami w panelu administracyjnym. Obsługuje CRUD cen, import z CSV/Excel, scraping i
 * historię zmian.
 */
@RestController
@RequestMapping("/admin/prices")
@RequiredArgsConstructor
@Slf4j
@Validated
@LogExecutionTime(thresholdMs = 100)
public class PriceAdminController {

    private static final String PRICE_ENTRY_NOT_FOUND_MSG = "Price entry not found: ";
    private static final String EX_PRICE_ENTRY_NOT_FOUND_CODE = "ex.price.entry.not.found";
    private final PriceCatalogService priceCatalogService;
    private final PriceScrapingFacade scrapingFacade;
    private final PriceHistoryService historyService;
    private final UserBoardPriceService boardPriceService;

    // ============ CRUD Operations ============

    /**
     * Pobiera listę cen z paginacją.
     *
     * @param pageable parametry paginacji (page, size, sort)
     * @return strona z cenami
     */
    @GetMapping
    public ResponseEntity<Page<PriceEntryAdminResponse>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly,
            Pageable pageable) {

        log.info("Listing prices|name={}|activeOnly={}|page={}", name, activeOnly, pageable);

        Page<PriceEntryAdminResponse> result = priceCatalogService.findAllPaged(name, activeOnly, pageable)
                .map(this::toAdminResponse);

        return ResponseEntity.ok(result);
    }

    /**
     * Pobiera szczegóły pojedynczej pozycji cenowej.
     *
     * @param id ID pozycji cenowej
     * @return szczegóły pozycji
     */
    @GetMapping("/{id}")
    public ResponseEntity<PriceEntryAdminResponse> getById(@PathVariable Long id) {
        log.info("Getting price entry|id={}", id);

        PriceEntryEntity entity = priceCatalogService.findEntity(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        EX_PRICE_ENTRY_NOT_FOUND_CODE,
                        PRICE_ENTRY_NOT_FOUND_MSG + id));

        return ResponseEntity.ok(toAdminResponse(entity));
    }

    /**
     * Tworzy nową pozycję cenową.
     *
     * @param request dane nowej pozycji
     * @return utworzona pozycja
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PriceEntryAdminResponse> create(
            @Valid @RequestBody PriceEntryCreateRequest request) {

        log.info("Creating price entry|name={}|unit={}", request.getName(), request.getUnit());

        PriceEntryEntity entity = PriceEntryEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .unit(request.getUnit())
                .currency(request.getCurrency() != null ? request.getCurrency() : "PLN")
                .currentPrice(request.getCurrentPrice())
                .sourceUrl(request.getSourceUrl())
                .urlSelector(request.getUrlSelector())
                .isActive(true)
                .build();

        PriceEntryEntity saved = priceCatalogService.save(entity);

        // Zapisz pierwotną cenę w historii
        historyService.recordPriceChange(saved, PriceHistoryService.SOURCE_MANUAL);

        log.info("Created price entry|id={}|name={}", saved.getId(), saved.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(toAdminResponse(saved));
    }

    /**
     * Aktualizuje pozycję cenową.
     *
     * @param id      ID pozycji
     * @param request dane do aktualizacji
     * @return zaktualizowana pozycja
     */
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PriceEntryAdminResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PriceEntryUpdateRequest request) {

        log.info("Updating price entry|id={}", id);

        PriceEntryEntity entity = priceCatalogService.findEntity(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        EX_PRICE_ENTRY_NOT_FOUND_CODE,
                        PRICE_ENTRY_NOT_FOUND_MSG + id));

        boolean priceChanged = false;

        if (request.getName() != null) {
            entity.setName(request.getName());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        if (request.getUnit() != null) {
            entity.setUnit(request.getUnit());
        }
        if (request.getCurrency() != null) {
            entity.setCurrency(request.getCurrency());
        }
        if (request.getCurrentPrice() != null && (entity.getCurrentPrice() == null
                || request.getCurrentPrice().compareTo(entity.getCurrentPrice()) != 0)) {
            entity.setCurrentPrice(request.getCurrentPrice());
            priceChanged = true;
        }
        if (request.getSourceUrl() != null) {
            entity.setSourceUrl(request.getSourceUrl());
        }
        if (request.getUrlSelector() != null) {
            entity.setUrlSelector(request.getUrlSelector());
        }
        if (request.getIsActive() != null) {
            entity.setIsActive(request.getIsActive());
        }

        PriceEntryEntity saved = priceCatalogService.save(entity);

        // Zapisz zmianę ceny w historii
        if (priceChanged) {
            historyService.recordPriceChange(saved, PriceHistoryService.SOURCE_MANUAL);
        }

        log.info("Updated price entry|id={}|priceChanged={}", saved.getId(), priceChanged);

        return ResponseEntity.ok(toAdminResponse(saved));
    }

    /**
     * Usuwa pozycję cenową (soft delete).
     *
     * @param id ID pozycji
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("Deleting price entry (soft)|id={}", id);

        PriceEntryEntity entity = priceCatalogService.findEntity(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        EX_PRICE_ENTRY_NOT_FOUND_CODE,
                        PRICE_ENTRY_NOT_FOUND_MSG + id));

        entity.setIsActive(false);
        priceCatalogService.save(entity);

        log.info("Deleted price entry (soft)|id={}", id);

        return ResponseEntity.noContent().build();
    }

    // ============ Import Operations ============

    /**
     * Importuje ceny płyt z pliku CSV (UTF-8, separator: średnik). Format:
     * materialCode;thicknessMm;colorCode;colorName;colorHex;varnished;pricePerM2 Tryb upsert: istniejące warianty
     * (materialCode+thicknessMm+colorCode+varnished) aktualizowane, nowe tworzone.
     * <p>
     * Deleguje do {@link UserBoardPriceService#importCsv(MultipartFile)} — wspólna logika importu zarówno z panelu
     * admina jak i endpointu użytkownika (/prices/boards/import).
     *
     * @param file plik CSV (UTF-8, separator: ;)
     * @return wynik importu z liczbą dodanych/zaktualizowanych i listą błędów
     */
    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CsvImportResultResponse> importPrices(
            @RequestParam("file") MultipartFile file) {

        log.info("Admin importing board prices from CSV|filename={}|size={}",
                file.getOriginalFilename(), file.getSize());

        CsvImportResultResponse result = boardPriceService.importCsv(file);

        log.info("Admin import completed|added={}|updated={}|errors={}",
                result.getAdded(), result.getUpdated(),
                result.getErrors() != null ? result.getErrors().size() : 0);

        return ResponseEntity.ok(result);
    }

    // ============ Scraping Operations ============

    /**
     * Uruchamia scraping dla pojedynczej pozycji cenowej.
     *
     * @param id ID pozycji cenowej
     * @return wynik scrapingu
     */
    @PostMapping("/{id}/scrape")
    public ResponseEntity<ScrapingResultResponse> scrapeSingle(@PathVariable Long id) {
        log.info("Scraping single price|id={}", id);

        PriceEntryEntity entity = priceCatalogService.findEntity(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        EX_PRICE_ENTRY_NOT_FOUND_CODE,
                        PRICE_ENTRY_NOT_FOUND_MSG + id));

        ScrapingResultResponse result = scrapeSinglePrice(entity);

        return ResponseEntity.ok(result);
    }

    /**
     * Uruchamia scraping dla wszystkich pozycji cenowych z ustawionym URL.
     *
     * @return wynik scrapingu
     */
    @PostMapping("/scrape-all")
    public ResponseEntity<ScrapingAllResultResponse> scrapeAll() {
        log.info("Scraping all prices");

        List<PriceEntryEntity> entities = priceCatalogService.findAllEntities();
        List<ScrapingResultResponse> results = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        int skippedCount = 0;

        for (PriceEntryEntity entity : entities) {
            if (entity.getSourceUrl() == null || entity.getSourceUrl().isBlank()) {
                skippedCount++;
                continue;
            }

            ScrapingResultResponse result = scrapeSinglePrice(entity);
            results.add(result);

            if (result.isSuccess()) {
                successCount++;
            } else {
                failCount++;
            }
        }

        ScrapingAllResultResponse response = ScrapingAllResultResponse.builder()
                .totalPriceEntries(entities.size())
                .successfulScrapes(successCount)
                .failedScrapes(failCount)
                .skippedNoUrl(skippedCount)
                .results(results)
                .build();

        log.info("Scraping all completed|total={}|success={}|failed={}|skipped={}",
                entities.size(), successCount, failCount, skippedCount);

        return ResponseEntity.ok(response);
    }

    // ============ History Operations ============

    /**
     * Pobiera historię cen dla danej pozycji w określonym zakresie dat.
     *
     * @param id   ID pozycji cenowej
     * @param from data początkowa
     * @param to   data końcowa
     * @return historia cen
     */
    @GetMapping("/{id}/history")
    public ResponseEntity<PriceHistoryResponse> getHistory(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        log.info("Getting price history|id={}|from={}|to={}", id, from, to);

        PriceEntryEntity entity = priceCatalogService.findEntity(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        EX_PRICE_ENTRY_NOT_FOUND_CODE,
                        PRICE_ENTRY_NOT_FOUND_MSG + id));

        List<PriceHistoryEntity> historyEntities = historyService.getHistoryInDateRange(id, from, to);

        List<PriceHistoryItemResponse> historyItems = historyEntities.stream()
                .map(h -> PriceHistoryItemResponse.builder()
                        .id(h.getId())
                        .price(h.getPrice())
                        .source(h.getSource())
                        .recordedAt(h.getRecordedAt())
                        .build())
                .toList();

        PriceHistoryResponse response = PriceHistoryResponse.builder()
                .priceEntryId(id)
                .priceEntryName(entity.getName())
                .from(from)
                .to(to)
                .history(historyItems)
                .build();

        return ResponseEntity.ok(response);
    }

    // ============ Private helper methods ============

    private PriceEntryAdminResponse toAdminResponse(PriceEntryEntity entity) {
        return PriceEntryAdminResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .unit(entity.getUnit())
                .currency(entity.getCurrency())
                .currentPrice(entity.getCurrentPrice())
                .sourceUrl(entity.getSourceUrl())
                .urlSelector(entity.getUrlSelector())
                .isActive(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private ScrapingResultResponse scrapeSinglePrice(PriceEntryEntity entity) {
        var previousPrice = entity.getCurrentPrice();

        boolean success = scrapingFacade.updatePrice(entity.getId());

        // Pobierz zaktualizowaną cenę
        var updatedEntity = priceCatalogService.findEntity(entity.getId()).orElse(entity);
        var newPrice = updatedEntity.getCurrentPrice();

        return ScrapingResultResponse.builder()
                .priceEntryId(entity.getId())
                .priceEntryName(entity.getName())
                .success(success)
                .previousPrice(previousPrice)
                .newPrice(success ? newPrice : null)
                .priceDifference(success && previousPrice != null && newPrice != null
                        ? newPrice.subtract(previousPrice) : null)
                .errorMessage(success ? null : "Failed to scrape price from URL")
                .scrapedAt(LocalDateTime.now())
                .build();
    }
}
