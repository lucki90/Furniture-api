package pl.lucki.furniture_api.api.admin.material;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import pl.lucki.furniture_api.api.admin.material.dto.request.BoardVariantCreateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.BoardVariantUpdateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.BulkPriceUpdateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.ComponentVariantCreateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.ComponentVariantUpdateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.JobVariantCreateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.JobVariantUpdateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.response.BoardColorOptionResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.BoardVariantAdminResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.BulkPriceUpdateResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.ComponentOptionResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.ComponentVariantAdminResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.JobOptionResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.JobVariantAdminResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.MaterialOptionResponse;
import pl.lucki.furniture_api.api.prices.UserComponentPriceService;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.exception.FileValidationException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.history.PriceHistoryService;

/**
 * REST Controller dla zarządzania materiałami w panelu administracyjnym. Obsługuje CRUD dla BoardVariant,
 * ComponentVariant, JobVariant oraz bulk operations.
 */
@RestController
@RequestMapping("/admin/materials")
@RequiredArgsConstructor
@Slf4j
@Validated
@LogExecutionTime(thresholdMs = 100)
public class MaterialAdminController {

    private static final String JOB_VARIANT_NOT_FOUND_MSG = "Job variant not found: ";
    private static final String BOARD_VARIANT_NOT_FOUND_MSG = "Board variant not found: ";
    private static final String COMPONENT_VARIANT_NOT_FOUND_MSG = "Component variant not found: ";
    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB
    private final BoardVariantRepository boardVariantRepository;
    private final ComponentVariantRepository componentVariantRepository;
    private final JobVariantRepository jobVariantRepository;
    private final MaterialRepository materialRepository;
    private final ComponentRepository componentRepository;
    private final JobRepository jobRepository;
    private final PriceCatalogService priceCatalogService;
    private final PriceHistoryService priceHistoryService;
    private final UserComponentPriceService userComponentPriceService;

    // ============ MATERIALS ============

    @GetMapping("/materials")
    public ResponseEntity<List<MaterialOptionResponse>> listAllMaterials() {
        List<MaterialOptionResponse> materials = materialRepository.findAll().stream()
                .map(m -> MaterialOptionResponse.builder()
                        .id(m.getId())
                        .code(m.getCode())
                        .translationKey(m.getTranslationKey())
                        .active(m.isActive())
                        .build())
                .toList();
        return ResponseEntity.ok(materials);
    }

    @PutMapping("/materials/{id}/toggle-active")
    public ResponseEntity<MaterialOptionResponse> toggleMaterialActive(@PathVariable Long id) {
        MaterialEntity material = materialRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.material.not.found",
                        "Material not found: " + id));

        material.setActive(!material.isActive());
        MaterialEntity saved = materialRepository.save(material);
        log.info("Toggled material active|id={}|code={}|active={}", saved.getId(), saved.getCode(), saved.isActive());

        return ResponseEntity.ok(MaterialOptionResponse.builder()
                .id(saved.getId())
                .code(saved.getCode())
                .translationKey(saved.getTranslationKey())
                .active(saved.isActive())
                .build());
    }

    // ============ OPTIONS - dla dropdownów ============

    /**
     * Returns available board colors for a given material — used by settings UI for color dropdowns. Accessible to all
     * authenticated users (not admin-only) — read-only.
     *
     * @param materialCode filter by material code (e.g. "CHIPBOARD", "MDF_LAMINATED")
     */
    @GetMapping("/options/board-colors")
    public ResponseEntity<List<BoardColorOptionResponse>> getBoardColorOptions(
            @RequestParam String materialCode) {
        List<BoardColorOptionResponse> options = boardVariantRepository
                .searchByMaterialCode(materialCode, org.springframework.data.domain.Pageable.unpaged())
                .getContent().stream()
                .filter(BoardVariantEntity::isActive)
                .map(v -> new BoardColorOptionResponse(
                        v.getColorCode(),
                        v.getColorName(),
                        v.getColorHex(),
                        v.isVarnished()))
                .distinct()
                .sorted(java.util.Comparator.comparing(BoardColorOptionResponse::colorName,
                        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())))
                .toList();
        return ResponseEntity.ok(options);
    }

    @GetMapping("/options/materials")
    public ResponseEntity<List<MaterialOptionResponse>> getMaterialOptions() {
        List<MaterialOptionResponse> options = materialRepository.findAllActive().stream()
                .map(m -> MaterialOptionResponse.builder()
                        .id(m.getId())
                        .code(m.getCode())
                        .translationKey(m.getTranslationKey())
                        .active(true)
                        .build())
                .toList();
        return ResponseEntity.ok(options);
    }

    @GetMapping("/options/components")
    public ResponseEntity<List<ComponentOptionResponse>> getComponentOptions() {
        List<ComponentOptionResponse> options = componentRepository.findAllActive().stream()
                .map(c -> ComponentOptionResponse.builder()
                        .id(c.getId())
                        .code(c.getCode())
                        .category(c.getCategory())
                        .translationKey(c.getTranslationKey())
                        .build())
                .toList();
        return ResponseEntity.ok(options);
    }

    @GetMapping("/options/jobs")
    public ResponseEntity<List<JobOptionResponse>> getJobOptions() {
        List<JobOptionResponse> options = jobRepository.findAllActive().stream()
                .map(j -> JobOptionResponse.builder()
                        .id(j.getId())
                        .code(j.getCode())
                        .category(j.getCategory())
                        .translationKey(j.getTranslationKey())
                        .build())
                .toList();
        return ResponseEntity.ok(options);
    }

    // ============ BOARD VARIANTS ============

    @GetMapping("/board-variants")
    public ResponseEntity<Page<BoardVariantAdminResponse>> listBoardVariants(
            @RequestParam(required = false) String materialCode,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly,
            Pageable pageable) {

        Page<BoardVariantEntity> page;
        if (materialCode != null && !materialCode.isBlank()) {
            page = boardVariantRepository.searchByMaterialCode(materialCode, pageable);
        } else if (activeOnly) {
            page = boardVariantRepository.findAllActivePaged(pageable);
        } else {
            page = boardVariantRepository.findAllPaged(pageable);
        }

        // Pobierz ceny dla wszystkich wariantów
        List<Long> priceEntryIds = page.getContent().stream()
                .map(BoardVariantEntity::getPriceEntryId)
                .distinct()
                .toList();
        Map<Long, PriceEntryDto> priceMap = priceCatalogService.findPricesBatch(priceEntryIds);

        return ResponseEntity.ok(page.map(e -> toBoardVariantResponse(e, priceMap)));
    }

    @GetMapping("/board-variants/{id}")
    public ResponseEntity<BoardVariantAdminResponse> getBoardVariant(@PathVariable Long id) {
        BoardVariantEntity entity = boardVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.board.variant.not.found",
                        BOARD_VARIANT_NOT_FOUND_MSG + id));

        PriceEntryDto priceDto = priceCatalogService.getById(entity.getPriceEntryId());
        return ResponseEntity.ok(toBoardVariantResponse(entity, Map.of(entity.getPriceEntryId(), priceDto)));
    }

    @PostMapping(value = "/board-variants", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BoardVariantAdminResponse> createBoardVariant(
            @Valid @RequestBody BoardVariantCreateRequest request) {

        MaterialEntity material = materialRepository.findById(request.getMaterialId())
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.material.not.found",
                        "Material not found: " + request.getMaterialId()));

        Long priceEntryId = createPriceEntry(request, material);

        BoardVariantEntity entity = BoardVariantEntity.builder()
                .material(material)
                .thicknessMm(request.getThicknessMm())
                .colorCode(request.getColorCode())
                .colorName(request.getColorName())
                .colorHex(request.getColorHex())
                .varnished(request.isVarnished())
                .priceEntryId(priceEntryId)
                .translationKey(request.getTranslationKey())
                .active(true)
                .build();

        BoardVariantEntity saved = boardVariantRepository.save(entity);
        log.info("Created board variant|id={}|material={}", saved.getId(), material.getCode());

        PriceEntryDto priceDto = priceCatalogService.getById(saved.getPriceEntryId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toBoardVariantResponse(saved, Map.of(saved.getPriceEntryId(), priceDto)));
    }

    @PutMapping(value = "/board-variants/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BoardVariantAdminResponse> updateBoardVariant(
            @PathVariable Long id,
            @Valid @RequestBody BoardVariantUpdateRequest request) {

        BoardVariantEntity entity = boardVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.board.variant.not.found",
                        BOARD_VARIANT_NOT_FOUND_MSG + id));

        if (request.getThicknessMm() != null) {
            entity.setThicknessMm(request.getThicknessMm());
        }
        if (request.getColorCode() != null) {
            entity.setColorCode(request.getColorCode());
        }
        if (request.getColorName() != null) {
            entity.setColorName(request.getColorName());
        }
        if (request.getColorHex() != null) {
            entity.setColorHex(request.getColorHex());
        }
        if (request.getVarnished() != null) {
            entity.setVarnished(request.getVarnished());
        }
        if (request.getCurrentPrice() != null) {
            priceCatalogService.updatePrice(entity.getPriceEntryId(), request.getCurrentPrice());
        }
        if (request.getTranslationKey() != null) {
            entity.setTranslationKey(request.getTranslationKey());
        }
        if (request.getActive() != null) {
            entity.setActive(request.getActive());
        }

        BoardVariantEntity saved = boardVariantRepository.save(entity);
        log.info("Updated board variant|id={}", saved.getId());

        PriceEntryDto priceDto = priceCatalogService.getById(saved.getPriceEntryId());
        return ResponseEntity.ok(toBoardVariantResponse(saved, Map.of(saved.getPriceEntryId(), priceDto)));
    }

    @DeleteMapping("/board-variants/{id}")
    public ResponseEntity<Void> deleteBoardVariant(@PathVariable Long id) {
        BoardVariantEntity entity = boardVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.board.variant.not.found",
                        BOARD_VARIANT_NOT_FOUND_MSG + id));

        entity.setActive(false);
        boardVariantRepository.save(entity);
        log.info("Deleted (soft) board variant|id={}", id);

        return ResponseEntity.noContent().build();
    }

    // ============ COMPONENT VARIANTS ============
    // TODO: Dodać import komponentów przez CSV (POST /admin/materials/components/import).
    //       Format: componentCode;model;pricePerUnit — upsert po (componentCode + model).
    //       Implementacja analogiczna do UserBoardPriceService.importCsv().
    //       Roboty (JOB VARIANTS) celowo pomijane w imporcie CSV — ceny robót zmieniamy
    //       wyłącznie ręcznie przez panel admina; logika wyceny jest zakodowana w aplikacji.

    @GetMapping("/component-variants")
    public ResponseEntity<Page<ComponentVariantAdminResponse>> listComponentVariants(
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly,
            Pageable pageable) {

        Page<ComponentVariantEntity> page;
        if (search != null && !search.isBlank()) {
            page = componentVariantRepository.searchByCodeOrModel(search, pageable);
        } else if (activeOnly) {
            page = componentVariantRepository.findAllActivePaged(pageable);
        } else {
            page = componentVariantRepository.findAllPaged(pageable);
        }

        List<Long> priceEntryIds = page.getContent().stream()
                .map(ComponentVariantEntity::getPriceEntryId)
                .distinct()
                .toList();
        Map<Long, PriceEntryDto> priceMap = priceCatalogService.findPricesBatch(priceEntryIds);

        return ResponseEntity.ok(page.map(e -> toComponentVariantResponse(e, priceMap)));
    }

    @GetMapping("/component-variants/{id}")
    public ResponseEntity<ComponentVariantAdminResponse> getComponentVariant(@PathVariable Long id) {
        ComponentVariantEntity entity = componentVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.component.variant.not.found",
                        COMPONENT_VARIANT_NOT_FOUND_MSG + id));

        PriceEntryDto priceDto = priceCatalogService.getById(entity.getPriceEntryId());
        return ResponseEntity.ok(toComponentVariantResponse(entity, Map.of(entity.getPriceEntryId(), priceDto)));
    }

    @PostMapping(value = "/component-variants", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ComponentVariantAdminResponse> createComponentVariant(
            @Valid @RequestBody ComponentVariantCreateRequest request) {

        ComponentEntity component = componentRepository.findById(request.getComponentId())
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.component.not.found",
                        "Component not found: " + request.getComponentId()));

        Long priceEntryId = createComponentPriceEntry(request, component);

        ComponentVariantEntity entity = new ComponentVariantEntity();
        entity.setComponent(component);
        entity.setModelCode(request.getModelCode());
        entity.setAdditionalInfo(request.getAdditionalInfo());
        entity.setPriceEntryId(priceEntryId);
        entity.setTranslationKey(request.getTranslationKey());
        entity.setIsActive(true);

        ComponentVariantEntity saved = componentVariantRepository.save(entity);
        log.info("Created component variant|id={}|component={}", saved.getId(), component.getCode());

        PriceEntryDto priceDto = priceCatalogService.getById(saved.getPriceEntryId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toComponentVariantResponse(saved, Map.of(saved.getPriceEntryId(), priceDto)));
    }

    @PutMapping(value = "/component-variants/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ComponentVariantAdminResponse> updateComponentVariant(
            @PathVariable Long id,
            @Valid @RequestBody ComponentVariantUpdateRequest request) {

        ComponentVariantEntity entity = componentVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.component.variant.not.found",
                        COMPONENT_VARIANT_NOT_FOUND_MSG + id));

        if (request.getModelCode() != null) {
            entity.setModelCode(request.getModelCode());
        }
        if (request.getAdditionalInfo() != null) {
            entity.setAdditionalInfo(request.getAdditionalInfo());
        }
        if (request.getCurrentPrice() != null) {
            priceCatalogService.updatePrice(entity.getPriceEntryId(), request.getCurrentPrice());
        }
        if (request.getTranslationKey() != null) {
            entity.setTranslationKey(request.getTranslationKey());
        }
        if (request.getActive() != null) {
            entity.setIsActive(request.getActive());
        }

        ComponentVariantEntity saved = componentVariantRepository.save(entity);
        log.info("Updated component variant|id={}", saved.getId());

        PriceEntryDto priceDto = priceCatalogService.getById(saved.getPriceEntryId());
        return ResponseEntity.ok(toComponentVariantResponse(saved, Map.of(saved.getPriceEntryId(), priceDto)));
    }

    @GetMapping("/components/template")
    public ResponseEntity<byte[]> getComponentCsvTemplate() {
        log.info("Admin component CSV template download requested");
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"component_prices_template.csv\"")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(userComponentPriceService.getCsvTemplate());
    }

    @PostMapping(value = "/components/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CsvImportResultResponse> importComponentCsv(
            @RequestParam("file") MultipartFile file) {
        log.info("Admin component CSV import requested|fileName={}|fileSize={}bytes",
                file.getOriginalFilename(), file.getSize());

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new FileValidationException(
                    "ex.file.size.exceeds.limit",
                    "Admin component CSV import rejected: file too large, bytes=" + file.getSize(),
                    Map.of(
                            "actualSize", String.valueOf(file.getSize()),
                            "maxSize", String.valueOf(MAX_FILE_SIZE_BYTES)));
        }

        return ResponseEntity.ok(userComponentPriceService.importCsv(file, true));
    }

    @DeleteMapping("/component-variants/{id}")
    public ResponseEntity<Void> deleteComponentVariant(@PathVariable Long id) {
        ComponentVariantEntity entity = componentVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.component.variant.not.found",
                        COMPONENT_VARIANT_NOT_FOUND_MSG + id));

        entity.setIsActive(false);
        componentVariantRepository.save(entity);
        log.info("Deleted (soft) component variant|id={}", id);

        return ResponseEntity.noContent().build();
    }

    // ============ JOB VARIANTS ============

    @GetMapping("/job-variants")
    public ResponseEntity<Page<JobVariantAdminResponse>> listJobVariants(
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly,
            Pageable pageable) {

        Page<JobVariantEntity> page;
        if (search != null && !search.isBlank()) {
            page = jobVariantRepository.searchByCodeOrVariant(search, pageable);
        } else if (activeOnly) {
            page = jobVariantRepository.findAllActivePaged(pageable);
        } else {
            page = jobVariantRepository.findAllPaged(pageable);
        }

        List<Long> priceEntryIds = page.getContent().stream()
                .map(JobVariantEntity::getPriceEntryId)
                .distinct()
                .toList();
        Map<Long, PriceEntryDto> priceMap = priceCatalogService.findPricesBatch(priceEntryIds);

        return ResponseEntity.ok(page.map(e -> toJobVariantResponse(e, priceMap)));
    }

    @GetMapping("/job-variants/{id}")
    public ResponseEntity<JobVariantAdminResponse> getJobVariant(@PathVariable Long id) {
        JobVariantEntity entity = jobVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.job.variant.not.found",
                        JOB_VARIANT_NOT_FOUND_MSG + id));

        PriceEntryDto priceDto = priceCatalogService.getById(entity.getPriceEntryId());
        return ResponseEntity.ok(toJobVariantResponse(entity, Map.of(entity.getPriceEntryId(), priceDto)));
    }

    @PostMapping(value = "/job-variants", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JobVariantAdminResponse> createJobVariant(
            @Valid @RequestBody JobVariantCreateRequest request) {

        JobEntity job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.job.not.found",
                        "Job not found: " + request.getJobId()));

        JobVariantEntity entity = new JobVariantEntity();
        entity.setJob(job);
        entity.setVariantCode(request.getVariantCode());
        entity.setUnit(request.getUnit());
        entity.setMaterialId(request.getMaterialId());
        entity.setThicknessThresholdMm(request.getThicknessThresholdMm());
        entity.setPriceEntryId(request.getPriceEntryId());
        entity.setTranslationKey(request.getTranslationKey());
        entity.setIsActive(true);

        JobVariantEntity saved = jobVariantRepository.save(entity);
        log.info("Created job variant|id={}|job={}", saved.getId(), job.getCode());

        PriceEntryDto priceDto = priceCatalogService.getById(saved.getPriceEntryId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toJobVariantResponse(saved, Map.of(saved.getPriceEntryId(), priceDto)));
    }

    @PutMapping(value = "/job-variants/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JobVariantAdminResponse> updateJobVariant(
            @PathVariable Long id,
            @Valid @RequestBody JobVariantUpdateRequest request) {

        JobVariantEntity entity = jobVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.job.variant.not.found",
                        JOB_VARIANT_NOT_FOUND_MSG + id));

        // Job variants: only price can be updated (other fields are tightly coupled to calculation logic)
        if (request.getCurrentPrice() != null) {
            priceCatalogService.updatePrice(entity.getPriceEntryId(), request.getCurrentPrice());
        }

        JobVariantEntity saved = jobVariantRepository.save(entity);
        log.info("Updated job variant|id={}", saved.getId());

        PriceEntryDto priceDto = priceCatalogService.getById(saved.getPriceEntryId());
        return ResponseEntity.ok(toJobVariantResponse(saved, Map.of(saved.getPriceEntryId(), priceDto)));
    }

    @DeleteMapping("/job-variants/{id}")
    public ResponseEntity<Void> deleteJobVariant(@PathVariable Long id) {
        JobVariantEntity entity = jobVariantRepository.findById(id)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.job.variant.not.found",
                        JOB_VARIANT_NOT_FOUND_MSG + id));

        entity.setIsActive(false);
        jobVariantRepository.save(entity);
        log.info("Deleted (soft) job variant|id={}", id);

        return ResponseEntity.noContent().build();
    }

    // ============ BULK OPERATIONS ============

    @PostMapping(value = "/bulk-price-update", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<BulkPriceUpdateResponse> bulkPriceUpdate(
            @Valid @RequestBody BulkPriceUpdateRequest request) {

        log.info("Starting bulk price update for {} entries", request.getUpdates().size());

        List<BulkPriceUpdateResponse.UpdateError> errors = new ArrayList<>();
        int successCount = 0;

        for (BulkPriceUpdateRequest.PriceUpdate update : request.getUpdates()) {
            try {
                PriceEntryEntity priceEntry = priceCatalogService.findEntity(update.getPriceEntryId())
                        .orElseThrow(() -> new BaseNotFoundException(
                                "ex.price.entry.not.found",
                                "Price entry not found: " + update.getPriceEntryId()));

                BigDecimal oldPrice = priceEntry.getCurrentPrice();
                priceEntry.setCurrentPrice(update.getNewPrice());
                PriceEntryEntity saved = priceCatalogService.save(priceEntry);

                // Zapisz zmianę w historii
                priceHistoryService.recordPriceChange(saved, PriceHistoryService.SOURCE_MANUAL);

                log.info("Updated price|id={}|old={}|new={}", update.getPriceEntryId(), oldPrice,
                        update.getNewPrice());
                successCount++;

            } catch (Exception e) {
                log.warn("Failed to update price|id={}|error={}", update.getPriceEntryId(), e.getMessage());
                errors.add(BulkPriceUpdateResponse.UpdateError.builder()
                        .priceEntryId(update.getPriceEntryId())
                        .message(e.getMessage())
                        .build());
            }
        }

        log.info("Bulk price update completed|success={}|failed={}", successCount, errors.size());

        return ResponseEntity.ok(BulkPriceUpdateResponse.builder()
                .totalRequested(request.getUpdates().size())
                .successfulUpdates(successCount)
                .failedUpdates(errors.size())
                .errors(errors.isEmpty() ? null : errors)
                .build());
    }

    // ============ HELPERS ============

    /**
     * Creates a new price_entry from the request's currentPrice.
     */
    private Long createPriceEntry(BoardVariantCreateRequest request, MaterialEntity material) {
        String name = material.getCode() + " " + request.getThicknessMm() + "mm " + request.getColorCode();
        PriceEntryEntity priceEntry = PriceEntryEntity.builder()
                .name(name)
                .unit("m2")
                .currentPrice(request.getCurrentPrice())
                .build();
        PriceEntryEntity saved = priceCatalogService.save(priceEntry);
        priceHistoryService.recordPriceChange(saved, PriceHistoryService.SOURCE_MANUAL);
        return saved.getId();
    }

    private Long createComponentPriceEntry(ComponentVariantCreateRequest request, ComponentEntity component) {
        String name = component.getCode() + " " + request.getModelCode();
        PriceEntryEntity priceEntry = PriceEntryEntity.builder()
                .name(name)
                .unit("szt")
                .currentPrice(request.getCurrentPrice())
                .build();
        PriceEntryEntity saved = priceCatalogService.save(priceEntry);
        priceHistoryService.recordPriceChange(saved, PriceHistoryService.SOURCE_MANUAL);
        return saved.getId();
    }

    // ============ MAPPERS ============

    private BoardVariantAdminResponse toBoardVariantResponse(BoardVariantEntity entity,
            Map<Long, PriceEntryDto> priceMap) {
        PriceEntryDto price = priceMap.get(entity.getPriceEntryId());
        return BoardVariantAdminResponse.builder()
                .id(entity.getId())
                .materialId(entity.getMaterial().getId())
                .materialCode(entity.getMaterial().getCode())
                .materialName(entity.getMaterial().getTranslationKey())
                .thicknessMm(entity.getThicknessMm())
                .colorCode(entity.getColorCode())
                .colorName(entity.getColorName())
                .colorHex(entity.getColorHex())
                .varnished(entity.isVarnished())
                .densityKgDm3(entity.getMaterial().getDensityKgDm3())
                .materialActive(entity.getMaterial().isActive())
                .priceEntryId(entity.getPriceEntryId())
                .currentPrice(price != null ? price.getPrice() : null)
                .translationKey(entity.getTranslationKey())
                .active(entity.isActive())
                .createdById(entity.getCreatedBy() != null ? entity.getCreatedBy().getId() : null)
                .createdByName(entity.getCreatedBy() != null ? entity.getCreatedBy().getEmail() : null)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private ComponentVariantAdminResponse toComponentVariantResponse(ComponentVariantEntity entity,
            Map<Long, PriceEntryDto> priceMap) {
        PriceEntryDto price = priceMap.get(entity.getPriceEntryId());
        return ComponentVariantAdminResponse.builder()
                .id(entity.getId())
                .componentId(entity.getComponent().getId())
                .componentCode(entity.getComponent().getCode())
                .componentCategory(entity.getComponent().getCategory())
                .modelCode(entity.getModelCode())
                .additionalInfo(entity.getAdditionalInfo())
                .priceEntryId(entity.getPriceEntryId())
                .currentPrice(price != null ? price.getPrice() : null)
                .translationKey(entity.getTranslationKey())
                .active(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private JobVariantAdminResponse toJobVariantResponse(JobVariantEntity entity, Map<Long, PriceEntryDto> priceMap) {
        PriceEntryDto price = priceMap.get(entity.getPriceEntryId());
        return JobVariantAdminResponse.builder()
                .id(entity.getId())
                .jobId(entity.getJob().getId())
                .jobCode(entity.getJob().getCode())
                .jobCategory(entity.getJob().getCategory())
                .variantCode(entity.getVariantCode())
                .unit(entity.getUnit())
                .materialId(entity.getMaterialId())
                .thicknessThresholdMm(entity.getThicknessThresholdMm())
                .priceEntryId(entity.getPriceEntryId())
                .currentPrice(price != null ? price.getPrice() : null)
                .translationKey(entity.getTranslationKey())
                .active(entity.getIsActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
