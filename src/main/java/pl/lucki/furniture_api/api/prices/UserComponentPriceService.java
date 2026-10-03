package pl.lucki.furniture_api.api.prices;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.lang.annotation.Annotation;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pl.lucki.furniture_api.api.prices.dto.request.UpdateComponentPriceRequest;
import pl.lucki.furniture_api.api.prices.dto.response.ComponentPriceResponse;
import pl.lucki.furniture_api.api.prices.dto.response.CsvImportResultResponse;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.pricing.catalog.PriceEntryEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentVariantRepository;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogService;

/**
 * User-facing service for viewing, updating and bulk-importing component variant prices.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserComponentPriceService {

    static final String CSV_HEADER = "componentCode;modelCode;pricePerUnit";

    private final ComponentVariantRepository componentVariantRepository;
    private final ComponentRepository componentRepository;
    private final PriceCatalogService priceCatalogService;
    private final Validator validator;

    private static boolean isHeaderLine(String line) {
        return line.equalsIgnoreCase(CSV_HEADER);
    }

    private static CsvImportResultResponse.CsvLineError error(int lineNumber, String line, String message) {
        return CsvImportResultResponse.CsvLineError.builder()
                .lineNumber(lineNumber)
                .line(line)
                .message(message)
                .build();
    }

    /**
     * Returns all component variants visible to the user, sorted by category → component code → model code.
     */
    public List<ComponentPriceResponse> listAll() {
        List<ComponentVariantEntity> variants = componentVariantRepository.findAllWithComponent();

        List<Long> priceIds = variants.stream()
                .map(ComponentVariantEntity::getPriceEntryId)
                .distinct()
                .toList();
        Map<Long, PriceEntryDto> priceMap = priceCatalogService.findPricesBatch(priceIds);

        return variants.stream()
                .map(v -> toResponse(v, priceMap))
                .toList();
    }

    /**
     * Updates the price of an existing component variant.
     */
    @Transactional
    public ComponentPriceResponse update(Long variantId, UpdateComponentPriceRequest request) {
        ComponentVariantEntity entity = componentVariantRepository.findById(variantId)
                .orElseThrow(() -> new BaseNotFoundException(
                        "ex.component.variant.not.found",
                        "Component variant not found: " + variantId));

        PriceEntryEntity updatedPrice = priceCatalogService.updatePrice(
                entity.getPriceEntryId(), request.getPricePerUnit());

        log.info("Updated component price|variantId={}|component={}|model={}|newPrice={}",
                variantId, entity.getComponent().getCode(), entity.getModelCode(), request.getPricePerUnit());

        return toResponse(entity, Map.of(updatedPrice.getId(), PriceEntryDto.fromEntity(updatedPrice)));
    }

    /**
     * Returns CSV template bytes (UTF-8, semicolon-separated).
     */
    public byte[] getCsvTemplate() {
        String template = CSV_HEADER + "\n"
                + "HINGE;GTV_STANDARD_QUIET;8.50\n"
                + "LIFT;GTV_80N;26.00\n";
        return template.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Imports component prices from CSV in update-only mode.
     */
    @Transactional
    public CsvImportResultResponse importCsv(MultipartFile file) {
        return importCsvInternal(file, false);
    }

    /**
     * Imports component prices from CSV.
     *
     * <p>When {@code createMissingVariants} is {@code false}, only existing variants are updated. When it is
     * {@code true}, missing variants are created as part of the import.</p>
     */
    @Transactional
    public CsvImportResultResponse importCsv(MultipartFile file, boolean createMissingVariants) {
        return importCsvInternal(file, createMissingVariants);
    }

    private CsvImportResultResponse importCsvInternal(MultipartFile file, boolean createMissingVariants) {
        List<CsvImportResultResponse.CsvLineError> errors = new ArrayList<>();
        ImportStats stats = new ImportStats();

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            String[] lines = content.split("\r?\n");

            for (int i = 0; i < lines.length; i++) {
                int lineNumber = i + 1;
                processCsvLine(lines[i], lineNumber, createMissingVariants, errors, stats);
            }
        } catch (Exception exception) {
            log.error("Component CSV import failed", exception);
            errors.add(error(0, "", "Błąd odczytu pliku: " + exception.getMessage()));
        }

        log.info("CSV component price import complete|mode={}|added={}|updated={}|errors={}",
                createMissingVariants ? "admin-upsert" : "update-only", stats.added, stats.updated, errors.size());

        return CsvImportResultResponse.builder()
                .added(stats.added)
                .updated(stats.updated)
                .errors(errors)
                .build();
    }

    private void processCsvLine(String rawLine, int lineNumber, boolean createMissingVariants,
            List<CsvImportResultResponse.CsvLineError> errors, ImportStats stats) {
        String line = rawLine.trim();
        if (line.isEmpty() || isHeaderLine(line)) {
            return;
        }

        try {
            CsvRow row = parseCsvRow(line, lineNumber);
            ComponentEntity component = findComponent(row.componentCode(), line, lineNumber, errors);
            if (component == null) {
                return;
            }
            upsertVariant(row, component, createMissingVariants, line, lineNumber, errors, stats);
        } catch (NumberFormatException exception) {
            errors.add(error(lineNumber, line, "Błąd parsowania liczby: " + exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            errors.add(error(lineNumber, line, exception.getMessage()));
        } catch (Exception exception) {
            log.warn("Component CSV import error at line {}|error={}", lineNumber, exception.getMessage());
            errors.add(error(lineNumber, line, exception.getMessage()));
        }
    }

    private CsvRow parseCsvRow(String line, int lineNumber) {
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Oczekiwano 3 kolumn, znaleziono: " + parts.length);
        }

        String componentCode = parts[0].trim();
        String modelCode = parts[1].trim();
        BigDecimal price = new BigDecimal(parts[2].trim().replace(",", "."));

        if (componentCode.isEmpty() || modelCode.isEmpty()) {
            throw new IllegalArgumentException("componentCode i modelCode są wymagane");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Cena musi być większa od 0");
        }
        String contractViolations = describeContractViolations(price);
        if (contractViolations != null) {
            throw new IllegalArgumentException(contractViolations);
        }

        return new CsvRow(componentCode, modelCode, price, lineNumber);
    }

    /**
     * Sprawdza cenę z CSV tymi samymi ograniczeniami co REST {@code PUT /prices/components/{id}} (adnotacje
     * {@link UpdateComponentPriceRequest}). Wywoływane przy parsowaniu, więc obejmuje tryb update-only i admin-upsert
     * oraz odrzuca wiersz przed jakimkolwiek zapisem.
     *
     * @return polski opis naruszeń albo null, gdy cena spełnia kontrakt
     */
    private String describeContractViolations(BigDecimal price) {
        UpdateComponentPriceRequest request = UpdateComponentPriceRequest.builder()
                .pricePerUnit(price)
                .build();
        Set<ConstraintViolation<UpdateComponentPriceRequest>> violations = validator.validate(request);
        if (violations.isEmpty()) {
            return null;
        }
        return "Nieprawidłowe dane wiersza — " + violations.stream()
                .map(UserComponentPriceService::describeViolation)
                .sorted()
                .collect(Collectors.joining("; "));
    }

    /**
     * Buduje polski komunikat niezależny od locale JVM. Limity są odczytywane z adnotacji DTO, a nie powielane tutaj.
     */
    private static String describeViolation(ConstraintViolation<?> violation) {
        Annotation constraint = violation.getConstraintDescriptor().getAnnotation();
        String description;
        if (constraint instanceof DecimalMin decimalMin) {
            description = (decimalMin.inclusive()
                    ? "wartość musi wynosić co najmniej "
                    : "wartość musi być większa niż ") + decimalMin.value();
        } else if (constraint instanceof DecimalMax decimalMax) {
            description = (decimalMax.inclusive()
                    ? "wartość może wynosić maksymalnie "
                    : "wartość musi być mniejsza niż ") + decimalMax.value();
        } else {
            description = "nieprawidłowa wartość";
        }
        return violation.getPropertyPath() + ": " + description;
    }

    private ComponentEntity findComponent(String componentCode, String line, int lineNumber,
            List<CsvImportResultResponse.CsvLineError> errors) {
        ComponentEntity component = componentRepository.findByCode(componentCode).orElse(null);
        if (component == null) {
            errors.add(error(lineNumber, line, "Nieznany componentCode: " + componentCode));
        }
        return component;
    }

    private void upsertVariant(CsvRow row, ComponentEntity component, boolean createMissingVariants,
            String line, int lineNumber, List<CsvImportResultResponse.CsvLineError> errors, ImportStats stats) {
        Optional<ComponentVariantEntity> existing = componentVariantRepository
                .findByComponentCodeAndModelCode(row.componentCode(), row.modelCode());

        if (existing.isPresent()) {
            priceCatalogService.updatePrice(existing.get().getPriceEntryId(), row.price());
            stats.updated++;
            return;
        }

        if (!createMissingVariants) {
            errors.add(error(lineNumber, line,
                    "Component variant not found for update: " + row.componentCode() + " / " + row.modelCode()));
            return;
        }

        PriceEntryEntity savedPrice = priceCatalogService
                .save(buildPriceEntry(row.componentCode(), row.modelCode(), row.price()));

        ComponentVariantEntity entity = new ComponentVariantEntity();
        entity.setComponent(component);
        entity.setModelCode(row.modelCode());
        entity.setPriceEntryId(savedPrice.getId());
        entity.setIsActive(true);
        componentVariantRepository.save(entity);
        stats.added++;
    }

    private PriceEntryEntity buildPriceEntry(String componentCode, String modelCode, BigDecimal price) {
        return PriceEntryEntity.builder()
                .name(componentCode + " " + modelCode)
                .unit("szt")
                .currentPrice(price)
                .build();
    }

    private ComponentPriceResponse toResponse(ComponentVariantEntity entity, Map<Long, PriceEntryDto> priceMap) {
        PriceEntryDto price = priceMap.get(entity.getPriceEntryId());
        BigDecimal priceValue = price != null ? price.getPrice() : null;
        String unit = price != null ? price.getUnit() : null;

        return ComponentPriceResponse.builder()
                .id(entity.getId())
                .componentId(entity.getComponent().getId())
                .componentCode(entity.getComponent().getCode())
                .componentName(entity.getComponent().getTranslationKey())
                .category(entity.getComponent().getCategory())
                .modelCode(entity.getModelCode())
                .additionalInfo(entity.getAdditionalInfo())
                .unit(unit)
                .pricePerUnit(priceValue)
                .priceConfigured(price != null && price.hasPrice())
                .componentActive(Boolean.TRUE.equals(entity.getComponent().getIsActive()))
                .variantActive(Boolean.TRUE.equals(entity.getIsActive()))
                .priceEntryId(entity.getPriceEntryId())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private record CsvRow(String componentCode, String modelCode, BigDecimal price, int lineNumber) {

    }

    private static class ImportStats {

        private int added;
        private int updated;
    }
}
