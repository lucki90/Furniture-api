package pl.lucki.furniture_api.api.prices;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.lang.annotation.Annotation;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pl.lucki.furniture_api.api.prices.dto.request.CreateBoardPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateBoardPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.BoardPriceResponse;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.exception.ForbiddenException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;
import pl.lucki.furniture_api.infrastructure.service.translation.TranslationService;

/**
 * User-facing service for managing personal board price catalog.
 * <p>
 * Each user can maintain their own board variant prices alongside the global (system) price catalog. System variants
 * are visible to all users as fallback prices.
 * </p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserBoardPriceService {

    static final Long SYSTEM_USER_ID = 1L;

    static final String CSV_HEADER = "materialCode;thicknessMm;colorCode;colorName;colorHex;varnished;pricePerM2";
    static final String CSV_HEADER_WITH_TRANSLATIONS =
            "materialCode;thicknessMm;colorCode;colorName;colorHex;varnished;pricePerM2;namePL;nameEN";
    private static final int CSV_COLUMNS = 7;
    private static final int CSV_COLUMNS_WITH_TRANSLATIONS = 9;
    private static final String TRANSLATION_KEY_PREFIX = "COLOR.";

    private final BoardVariantRepository boardVariantRepository;
    private final MaterialRepository materialRepository;
    private final AppUserRepository appUserRepository;
    private final PriceCatalogService priceCatalogService;
    private final TranslationService translationService;
    private final CurrentUserProvider currentUserProvider;
    private final Validator validator;

    /**
     * Checks if a CSV line is a header (either 7-column or 9-column format).
     */
    private static boolean isHeaderLine(String line) {
        return line.equalsIgnoreCase(CSV_HEADER) || line.equalsIgnoreCase(CSV_HEADER_WITH_TRANSLATIONS);
    }

    private static String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static CsvImportResultResponse.CsvLineError error(int lineNumber, String line, String message) {
        return CsvImportResultResponse.CsvLineError.builder()
                .lineNumber(lineNumber)
                .line(line)
                .message(message)
                .build();
    }

    /**
     * Returns all board variants visible to the current user: own + system/global.
     */
    public List<BoardPriceResponse> listForUser() {
        List<BoardVariantEntity> variants = boardVariantRepository.findAllForUser(
                currentUserProvider.getCurrentUserId(), SYSTEM_USER_ID);

        List<Long> priceIds = variants.stream()
                .map(BoardVariantEntity::getPriceEntryId)
                .distinct()
                .toList();
        Map<Long, PriceEntryDto> priceMap = priceCatalogService.findPricesBatch(priceIds);

        return variants.stream()
                .map(v -> toResponse(v, priceMap))
                .toList();
    }

    /**
     * Creates a new board price variant owned by the current user. Creates a new PriceEntry + BoardVariant in one
     * transaction.
     */
    @Transactional
    public BoardPriceResponse create(CreateBoardPriceRequest request) {
        MaterialEntity material = materialRepository.findByCode(request.getMaterialCode())
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.material.not.found",
                        "Material not found: " + request.getMaterialCode()));

        AppUserEntity currentUser = loadCurrentUser();

        PriceEntryEntity savedPrice = priceCatalogService.save(
                buildPriceEntry(material.getCode(), request.getThicknessMm(),
                        request.getColorCode(), request.getPricePerM2()));

        BoardVariantEntity entity = BoardVariantEntity.builder()
                .material(material)
                .thicknessMm(request.getThicknessMm())
                .colorCode(request.getColorCode())
                .colorName(request.getColorName())
                .colorHex(request.getColorHex())
                .varnished(request.isVarnished())
                .priceEntryId(savedPrice.getId())
                .active(true)
                .createdBy(currentUser)
                .build();

        BoardVariantEntity saved = boardVariantRepository.save(entity);
        log.info("Created user board price|id={}|material={}|color={}|price={}",
                saved.getId(), material.getCode(), request.getColorCode(), request.getPricePerM2());

        return toResponse(saved, Map.of(savedPrice.getId(), PriceEntryDto.fromEntity(savedPrice)));
    }

    /**
     * Updates price and optional color metadata of a board variant.
     * <p>
     * For OWN variants — updates the variant directly (ownership validated). For GLOBAL (system) variants — applies a
     * clone-on-write override: creates or updates an OWN variant for the current user with the same board signature,
     * then reactivates it so the user sees their personal price instead of the system one.
     * </p>
     */
    @Transactional
    public BoardPriceResponse update(Long variantId, UpdateBoardPriceRequest request) {
        BoardVariantEntity entity = boardVariantRepository.findById(variantId)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.board.variant.not.found",
                        "Board variant not found: " + variantId));

        if (isGlobalVariant(entity)) {
            return createOrUpdateUserOverride(entity, request);
        }

        validateOwnership(entity, variantId);

        PriceEntryEntity updatedPrice = priceCatalogService.updatePrice(
                entity.getPriceEntryId(), request.getPricePerM2());

        if (request.getColorName() != null) {
            entity.setColorName(request.getColorName());
        }
        if (request.getColorHex() != null) {
            entity.setColorHex(request.getColorHex());
        }
        BoardVariantEntity saved = boardVariantRepository.save(entity);

        log.info("Updated user board price|id={}|newPrice={}", variantId, request.getPricePerM2());
        return toResponse(saved, Map.of(updatedPrice.getId(), PriceEntryDto.fromEntity(updatedPrice)));
    }

    /**
     * Deactivates (soft-deletes) a board variant in the context of the current user.
     * <p>
     * For OWN variants — sets active=false directly. For GLOBAL (system) variants — creates a shadow OWN record with
     * active=false so the system board is hidden from this user's list without affecting other users.
     * </p>
     */
    @Transactional
    public void deactivate(Long variantId) {
        BoardVariantEntity entity = boardVariantRepository.findById(variantId)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.board.variant.not.found",
                        "Board variant not found: " + variantId));

        if (isGlobalVariant(entity)) {
            createGlobalShadow(entity);
            return;
        }

        validateOwnership(entity, variantId);
        entity.setActive(false);
        boardVariantRepository.save(entity);
        log.info("Deactivated user board variant|id={}", variantId);
    }

    /**
     * Deactivates (soft-deletes) multiple board variants in one transaction, in the context of the current user.
     * <p>
     * OWN variants are set to active=false. GLOBAL variants get shadow records created so they are hidden from this
     * user's list. Unknown IDs are silently skipped.
     * </p>
     *
     * @return number of variants actually deactivated (OWN soft-deleted + GLOBAL shadowed)
     */
    @Transactional
    public int deactivateBulk(List<Long> variantIds) {
        if (variantIds == null || variantIds.isEmpty()) {
            return 0;
        }
        Long currentUserId = currentUserProvider.getCurrentUserId();
        List<BoardVariantEntity> entities = boardVariantRepository.findAllById(variantIds);
        int count = 0;
        for (BoardVariantEntity entity : entities) {
            if (isGlobalVariant(entity)) {
                createGlobalShadow(entity);
                count++;
            } else if (entity.getCreatedBy() != null && currentUserId.equals(entity.getCreatedBy().getId())) {
                entity.setActive(false);
                boardVariantRepository.save(entity);
                count++;
            }
        }
        log.info("Bulk deactivated board variants|requested={}|deactivated={}", variantIds.size(), count);
        return count;
    }

    /**
     * Returns CSV template bytes (UTF-8, semicolon-separated). Download and fill in real prices, then import via POST
     * /boards/import.
     */
    public byte[] getCsvTemplate() {
        String template = CSV_HEADER + "\n"
                + "CHIPBOARD;18;WHITE;Biały;#F5F5F0;false;45.00\n"
                + "MDF;18;WHITE;Biały;#F5F5F0;false;55.00\n";
        return template.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Imports board prices from CSV file (UTF-8, semicolon-separated).
     * <p>
     * Supports two formats:
     * <ul>
     *   <li>7 columns (user): materialCode;thicknessMm;colorCode;colorName;colorHex;varnished;pricePerM2</li>
     *   <li>9 columns (admin): ...;namePL;nameEN — additionally creates/updates translations</li>
     * </ul>
     * Upsert mode: existing variants of the current user (matched by materialCode+thicknessMm+colorCode+varnished)
     * are updated — an inactive OWN or GLOBAL shadow is reactivated with its id and price entry preserved;
     * new variants are created. When namePL/nameEN are provided, translation entries are upserted
     * with auto-generated key COLOR.{colorCode}, and board_variant.translation_key is set.
     */
    @Transactional
    public CsvImportResultResponse importCsv(MultipartFile file) {
        List<CsvImportResultResponse.CsvLineError> errors = new ArrayList<>();
        ImportStats stats = new ImportStats();

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            String[] lines = content.split("\r?\n");
            for (int i = 0; i < lines.length; i++) {
                processCsvLine(lines[i], i + 1, errors, stats);
            }
        } catch (Exception e) {
            log.error("CSV import failed", e);
            errors.add(error(0, "", "Błąd odczytu pliku: " + e.getMessage()));
        }

        log.info("CSV board price import complete|added={}|updated={}|errors={}",
                stats.added, stats.updated, errors.size());
        return CsvImportResultResponse.builder()
                .added(stats.added)
                .updated(stats.updated)
                .errors(errors)
                .build();
    }

    private void processCsvLine(String rawLine, int lineNumber,
            List<CsvImportResultResponse.CsvLineError> errors, ImportStats stats) {
        String line = rawLine.trim();
        if (line.isEmpty() || isHeaderLine(line)) {
            return;
        }
        try {
            BoardCsvRow row = parseBoardCsvRow(line, lineNumber, errors);
            if (row == null) {
                return;
            }
            MaterialEntity material = materialRepository.findByCode(row.materialCode()).orElse(null);
            if (material == null) {
                errors.add(error(lineNumber, line, "Nieznany materialCode: " + row.materialCode()));
                return;
            }
            String translationKey = upsertTranslationsIfProvided(row.colorCode(), row.namePL(), row.nameEN());
            upsertBoardVariant(row, material, translationKey, stats);
        } catch (NumberFormatException e) {
            errors.add(error(lineNumber, line, "Błąd parsowania liczby: " + e.getMessage()));
        } catch (Exception e) {
            log.warn("CSV import error at line {}|error={}", lineNumber, e.getMessage());
            errors.add(error(lineNumber, line, e.getMessage()));
        }
    }

    private BoardCsvRow parseBoardCsvRow(String line, int lineNumber,
            List<CsvImportResultResponse.CsvLineError> errors) {
        String[] parts = line.split(";", -1);
        if (parts.length != CSV_COLUMNS && parts.length != CSV_COLUMNS_WITH_TRANSLATIONS) {
            errors.add(error(lineNumber, line,
                    "Oczekiwano " + CSV_COLUMNS + " lub " + CSV_COLUMNS_WITH_TRANSLATIONS
                            + " kolumn, znaleziono: " + parts.length));
            return null;
        }
        String materialCode = parts[0].trim();
        int thicknessMm = Integer.parseInt(parts[1].trim());
        String colorCode = parts[2].trim();
        String colorName = parts[3].trim().isEmpty() ? null : parts[3].trim();
        String colorHex = parts[4].trim().isEmpty() ? null : parts[4].trim();
        Boolean varnished = parseVarnished(parts[5]);
        if (varnished == null) {
            errors.add(error(lineNumber, line, "Nieprawidłowe dane wiersza — varnished: dozwolone wartości to "
                    + "true lub false (podano: \"" + parts[5].trim() + "\")"));
            return null;
        }
        BigDecimal price = new BigDecimal(parts[6].trim().replace(",", "."));
        String namePL = parts.length > 7 ? trimOrNull(parts[7]) : null;
        String nameEN = parts.length > 8 ? trimOrNull(parts[8]) : null;
        if (materialCode.isEmpty() || colorCode.isEmpty()) {
            errors.add(error(lineNumber, line, "materialCode i colorCode są wymagane"));
            return null;
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            errors.add(error(lineNumber, line, "Cena musi być większa od 0"));
            return null;
        }
        BoardCsvRow row = new BoardCsvRow(materialCode, thicknessMm, colorCode, colorName, colorHex,
                varnished, price, namePL, nameEN);
        String contractViolations = describeContractViolations(row);
        if (contractViolations != null) {
            errors.add(error(lineNumber, line, contractViolations));
            return null;
        }
        return row;
    }

    /**
     * Flaga varnished jest częścią sygnatury wariantu, więc akceptujemy tylko jawne true/false (po trim, bez
     * rozróżniania wielkości liter). Boolean.parseBoolean zamieniłby literówkę lub puste pole na false, czyli
     * skierował zapis do innej płyty.
     *
     * @return odczytana flaga albo null, gdy pole nie jest jawnym true/false
     */
    private static Boolean parseVarnished(String raw) {
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "true" -> Boolean.TRUE;
            case "false" -> Boolean.FALSE;
            default -> null;
        };
    }

    /**
     * Sprawdza wiersz CSV tymi samymi ograniczeniami co REST create/update (adnotacje {@link CreateBoardPriceRequest}).
     * Wiersz zawsze opisuje pełny wariant płyty, a pola aktualizowane przy upsercie (cena, colorName, colorHex) mają w
     * CreateBoardPriceRequest te same reguły co w {@link UpdateBoardPriceRequest} — jedna walidacja obejmuje więc
     * zarówno tworzenie, jak i aktualizację wariantu.
     *
     * @return polski opis naruszeń albo null, gdy wiersz spełnia kontrakt
     */
    private String describeContractViolations(BoardCsvRow row) {
        CreateBoardPriceRequest request = CreateBoardPriceRequest.builder()
                .materialCode(row.materialCode())
                .thicknessMm(row.thicknessMm())
                .colorCode(row.colorCode())
                .colorName(row.colorName())
                .colorHex(row.colorHex())
                .varnished(row.varnished())
                .pricePerM2(row.price())
                .build();
        Set<ConstraintViolation<CreateBoardPriceRequest>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            return null;
        }
        return "Nieprawidłowe dane wiersza — " + violations.stream()
                .map(UserBoardPriceService::describeViolation)
                .sorted()
                .collect(Collectors.joining("; "));
    }

    /**
     * Buduje polski komunikat niezależny od locale JVM. Limity są odczytywane z adnotacji DTO, a nie powielane tutaj.
     */
    private static String describeViolation(ConstraintViolation<?> violation) {
        String field = violation.getPropertyPath().toString();
        Annotation constraint = violation.getConstraintDescriptor().getAnnotation();
        String description;
        if (!violation.getMessageTemplate().startsWith("{")) {
            // Własny komunikat zdefiniowany w DTO (np. format colorHex)
            description = violation.getMessage();
        } else if (constraint instanceof NotBlank || constraint instanceof NotNull) {
            description = "pole jest wymagane";
        } else if (constraint instanceof Min min) {
            description = "wartość musi wynosić co najmniej " + min.value();
        } else if (constraint instanceof Max max) {
            description = "wartość może wynosić maksymalnie " + max.value();
        } else if (constraint instanceof DecimalMin decimalMin) {
            description = (decimalMin.inclusive()
                    ? "wartość musi wynosić co najmniej "
                    : "wartość musi być większa niż ") + decimalMin.value();
        } else if (constraint instanceof DecimalMax decimalMax) {
            description = (decimalMax.inclusive()
                    ? "wartość może wynosić maksymalnie "
                    : "wartość musi być mniejsza niż ") + decimalMax.value();
        } else if (constraint instanceof Size size) {
            description = size.min() > 0
                    ? "długość musi wynosić od " + size.min() + " do " + size.max() + " znaków"
                    : "długość może wynosić maksymalnie " + size.max() + " znaków";
        } else {
            description = "nieprawidłowa wartość";
        }
        return field + ": " + description;
    }

    // ── private helpers ──────────────────────────────────────────────────────

    /**
     * Returns true if the board variant belongs to the system (global) user, not an individual user.
     */
    private boolean isGlobalVariant(BoardVariantEntity entity) {
        return entity.getCreatedBy() == null || SYSTEM_USER_ID.equals(entity.getCreatedBy().getId());
    }

    /**
     * Clone-on-write: creates or updates the current user's personal override of a GLOBAL board variant. If an OWN
     * record already exists (even inactive), its price entry is updated and it is reactivated. Otherwise a new OWN
     * board variant is created, copying the board signature from the global source.
     */
    private BoardPriceResponse createOrUpdateUserOverride(BoardVariantEntity globalVariant,
            UpdateBoardPriceRequest request) {
        Long currentUserId = currentUserProvider.getCurrentUserId();
        String matCode = globalVariant.getMaterial().getCode();

        Optional<BoardVariantEntity> existingOwn = boardVariantRepository.findOwnByMaterialCodeAndParams(
                matCode, globalVariant.getThicknessMm(), globalVariant.getColorCode(),
                globalVariant.isVarnished(), currentUserId);

        if (existingOwn.isPresent()) {
            BoardVariantEntity own = existingOwn.get();
            PriceEntryEntity updatedPrice = priceCatalogService.updatePrice(
                    own.getPriceEntryId(), request.getPricePerM2());
            if (request.getColorName() != null) {
                own.setColorName(request.getColorName());
            }
            if (request.getColorHex() != null) {
                own.setColorHex(request.getColorHex());
            }
            own.setActive(true); // reactivate in case it was previously a shadow
            BoardVariantEntity saved = boardVariantRepository.save(own);
            log.info("Updated user override for global board|globalId={}|ownId={}", globalVariant.getId(),
                    saved.getId());
            return toResponse(saved, Map.of(updatedPrice.getId(), PriceEntryDto.fromEntity(updatedPrice)));
        }

        // Create a brand-new OWN variant cloned from the global board
        AppUserEntity currentUser = loadCurrentUser();
        PriceEntryEntity savedPrice = priceCatalogService.save(
                buildPriceEntry(matCode, globalVariant.getThicknessMm(),
                        globalVariant.getColorCode(), request.getPricePerM2()));
        BoardVariantEntity own = BoardVariantEntity.builder()
                .material(globalVariant.getMaterial())
                .thicknessMm(globalVariant.getThicknessMm())
                .colorCode(globalVariant.getColorCode())
                .colorName(request.getColorName() != null ? request.getColorName() : globalVariant.getColorName())
                .colorHex(request.getColorHex() != null ? request.getColorHex() : globalVariant.getColorHex())
                .varnished(globalVariant.isVarnished())
                .priceEntryId(savedPrice.getId())
                .active(true)
                .createdBy(currentUser)
                .build();
        BoardVariantEntity saved = boardVariantRepository.save(own);
        log.info("Created user override for global board|globalId={}|newId={}", globalVariant.getId(), saved.getId());
        return toResponse(saved, Map.of(savedPrice.getId(), PriceEntryDto.fromEntity(savedPrice)));
    }

    /**
     * Creates a shadow record (OWN variant with active=false) to hide a GLOBAL board from the current user. If an OWN
     * record already exists, it is deactivated in-place (preserving its own price entry). A new shadow always gets its
     * own price entry to avoid mutating the global price entry.
     */
    private void createGlobalShadow(BoardVariantEntity globalVariant) {
        Long currentUserId = currentUserProvider.getCurrentUserId();
        String matCode = globalVariant.getMaterial().getCode();

        Optional<BoardVariantEntity> existingOwn = boardVariantRepository.findOwnByMaterialCodeAndParams(
                matCode, globalVariant.getThicknessMm(), globalVariant.getColorCode(),
                globalVariant.isVarnished(), currentUserId);

        if (existingOwn.isPresent()) {
            BoardVariantEntity own = existingOwn.get();
            own.setActive(false);
            boardVariantRepository.save(own);
            log.info("Shadowed global board via existing OWN|globalId={}|ownId={}", globalVariant.getId(), own.getId());
            return;
        }

        // Create a new shadow record with a dedicated (dummy) price entry
        AppUserEntity currentUser = loadCurrentUser();
        PriceEntryEntity dummyPrice = priceCatalogService.save(
                buildPriceEntry(matCode, globalVariant.getThicknessMm(),
                        globalVariant.getColorCode(), BigDecimal.ZERO));
        BoardVariantEntity shadow = BoardVariantEntity.builder()
                .material(globalVariant.getMaterial())
                .thicknessMm(globalVariant.getThicknessMm())
                .colorCode(globalVariant.getColorCode())
                .colorName(globalVariant.getColorName())
                .colorHex(globalVariant.getColorHex())
                .varnished(globalVariant.isVarnished())
                .priceEntryId(dummyPrice.getId())
                .active(false)
                .createdBy(currentUser)
                .build();
        boardVariantRepository.save(shadow);
        log.info("Created shadow for global board|globalId={}", globalVariant.getId());
    }

    private void upsertBoardVariant(BoardCsvRow row, MaterialEntity material,
            String translationKey, ImportStats stats) {
        // Bez filtra active: nieaktywny OWN/shadow ma tę samą sygnaturę uq_board_variant — reaktywujemy go
        Optional<BoardVariantEntity> existing = boardVariantRepository
                .findOwnByMaterialCodeAndParams(row.materialCode(), row.thicknessMm(), row.colorCode(),
                        row.varnished(), currentUserProvider.getCurrentUserId());
        if (existing.isPresent()) {
            BoardVariantEntity bv = existing.get();
            priceCatalogService.updatePrice(bv.getPriceEntryId(), row.price());
            if (row.colorName() != null) {
                bv.setColorName(row.colorName());
            }
            if (row.colorHex() != null) {
                bv.setColorHex(row.colorHex());
            }
            if (translationKey != null) {
                bv.setTranslationKey(translationKey);
            }
            bv.setActive(true);
            boardVariantRepository.save(bv);
            stats.updated++;
        } else {
            AppUserEntity currentUser = loadCurrentUser();
            PriceEntryEntity savedPrice = priceCatalogService.save(
                    buildPriceEntry(row.materialCode(), row.thicknessMm(), row.colorCode(), row.price()));
            BoardVariantEntity bv = BoardVariantEntity.builder()
                    .material(material)
                    .thicknessMm(row.thicknessMm())
                    .colorCode(row.colorCode())
                    .colorName(row.colorName())
                    .colorHex(row.colorHex())
                    .varnished(row.varnished())
                    .priceEntryId(savedPrice.getId())
                    .translationKey(translationKey)
                    .active(true)
                    .createdBy(currentUser)
                    .build();
            boardVariantRepository.save(bv);
            stats.added++;
        }
    }

    private AppUserEntity loadCurrentUser() {
        return appUserRepository.findById(currentUserProvider.getCurrentUserId())
                .orElseThrow(() -> new IllegalStateException(
                        "Current user not found: " + currentUserProvider.getCurrentUserId()));
    }

    private PriceEntryEntity buildPriceEntry(String materialCode, int thicknessMm,
            String colorCode, BigDecimal price) {
        return PriceEntryEntity.builder()
                .name(materialCode + " " + thicknessMm + "mm " + colorCode)
                .unit("m2")
                .currentPrice(price)
                .build();
    }

    private void validateOwnership(BoardVariantEntity entity, Long variantId) {
        if (entity.getCreatedBy() == null || !currentUserProvider.getCurrentUserId()
                .equals(entity.getCreatedBy().getId())) {
            throw new ForbiddenException(
                    "ex.auth.board.variant.access.denied",
                    "Board variant " + variantId + " does not belong to the current user");
        }
    }

    private BoardPriceResponse toResponse(BoardVariantEntity entity, Map<Long, PriceEntryDto> priceMap) {
        PriceEntryDto price = priceMap.get(entity.getPriceEntryId());
        boolean isOwn = entity.getCreatedBy() != null
                && currentUserProvider.getCurrentUserId().equals(entity.getCreatedBy().getId());
        return BoardPriceResponse.builder()
                .id(entity.getId())
                .materialCode(entity.getMaterial().getCode())
                .materialName(entity.getMaterial().getTranslationKey())
                .thicknessMm(entity.getThicknessMm())
                .colorCode(entity.getColorCode())
                .colorName(resolveColorName(entity))
                .colorHex(entity.getColorHex())
                .varnished(entity.isVarnished())
                .materialActive(entity.getMaterial().isActive())
                .pricePerM2(price != null ? price.getPrice() : null)
                .priceConfigured(price != null && price.hasPrice())
                .source(isOwn ? "OWN" : "GLOBAL")
                .priceEntryId(entity.getPriceEntryId())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /**
     * Resolves the display name for a color variant with fallback chain: translate(translationKey) → colorName →
     * colorCode
     */
    private String resolveColorName(BoardVariantEntity entity) {
        if (entity.getTranslationKey() != null && !entity.getTranslationKey().isBlank()) {
            String translated = translationService.translate(entity.getTranslationKey());
            // TranslationService returns the key itself when not found — treat that as "no translation"
            if (!translated.equals(entity.getTranslationKey())) {
                return translated;
            }
        }
        return entity.getColorName() != null ? entity.getColorName() : entity.getColorCode();
    }

    /**
     * Upserts translation entries for a color code if namePL or nameEN are provided. Auto-generates translation key as
     * "COLOR.{colorCode}".
     *
     * @return the translation key if any translation was created, null otherwise
     */
    private String upsertTranslationsIfProvided(String colorCode, String namePL, String nameEN) {
        if (namePL == null && nameEN == null) {
            return null;
        }

        String translationKey = TRANSLATION_KEY_PREFIX + colorCode;

        if (namePL != null) {
            translationService.upsert(translationKey, "PL", namePL);
        }
        if (nameEN != null) {
            translationService.upsert(translationKey, "EN", nameEN);
        }

        return translationKey;
    }

    private record BoardCsvRow(String materialCode, int thicknessMm, String colorCode,
                               String colorName, String colorHex, boolean varnished, BigDecimal price,
                               String namePL, String nameEN) {

    }

    private static class ImportStats {

        private int added;
        private int updated;
    }
}
