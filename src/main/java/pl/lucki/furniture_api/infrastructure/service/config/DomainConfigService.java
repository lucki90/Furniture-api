package pl.lucki.furniture_api.infrastructure.service.config;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.exception.BaseNotFoundException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.config.DrawerSlideMappingEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.config.DrawerSystemEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.config.GasLiftMatrixEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.config.DrawerSystemRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.config.GasLiftMatrixRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.config.HingeThresholdRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.config.SheetConfigRepository;

/**
 * Service for domain configuration data used by calculators. Loads hinge thresholds, gas lift matrix, drawer systems,
 * and sheet constants at startup. Uses ConcurrentHashMap caches for thread-safe O(1) access.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@SuppressWarnings("java:S110") // S110: exception hierarchy intentionally deep
public class DomainConfigService {

    private final HingeThresholdRepository hingeThresholdRepository;
    private final GasLiftMatrixRepository gasLiftMatrixRepository;
    private final DrawerSystemRepository drawerSystemRepository;
    private final SheetConfigRepository sheetConfigRepository;

    // Caches
    private final AtomicReference<List<HingeThresholdDto>> hingeThresholds =
            new AtomicReference<>(Collections.emptyList());
    private final Map<String, List<GasLiftMatrixEntry>> gasLiftCache = new ConcurrentHashMap<>();
    private final Map<String, DrawerSystemDto> drawerSystemCache = new ConcurrentHashMap<>();
    private final Map<String, SheetConfigValue> sheetConfigCache = new ConcurrentHashMap<>();

    @PostConstruct
    public synchronized void loadCaches() {
        loadHingeThresholds();
        loadGasLiftMatrix();
        loadDrawerSystems();
        loadSheetConfig();
        log.info("DomainConfigService: All caches loaded successfully");
    }

    // ============ HINGE THRESHOLDS ============

    /**
     * Returns ordered list of hinge thresholds for calculating required hinge count.
     */
    public List<HingeThresholdDto> getHingeThresholds() {
        return hingeThresholds.get();
    }

    // ============ GAS LIFT MATRIX ============

    /**
     * Finds the matching gas lift entry for given dimensions. Uses ceiling-key logic (finds the smallest entry that
     * fits the given dimensions).
     */
    public Optional<GasLiftResult> findGasLift(String liftType, int width, int height) {
        List<GasLiftMatrixEntry> matrix = gasLiftCache.get(liftType);
        if (matrix == null) {
            return Optional.empty();
        }

        return matrix.stream()
                .filter(e -> width <= e.maxWidthMm() && height <= e.maxHeightMm())
                .filter(GasLiftMatrixEntry::isAvailable)
                .filter(e -> e.quantity() != null && e.forceNewtons() != null)
                .findFirst()
                .map(e -> new GasLiftResult(e.quantity(), e.forceNewtons()));
    }

    /**
     * Returns all distinct width breakpoints for a lift type (for validation).
     */
    public List<Integer> getGasLiftWidthBreakpoints(String liftType) {
        List<GasLiftMatrixEntry> matrix = gasLiftCache.get(liftType);
        if (matrix == null) {
            return Collections.emptyList();
        }
        return matrix.stream()
                .map(GasLiftMatrixEntry::maxWidthMm)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Returns all distinct height breakpoints for a lift type (for validation).
     */
    public List<Integer> getGasLiftHeightBreakpoints(String liftType) {
        List<GasLiftMatrixEntry> matrix = gasLiftCache.get(liftType);
        if (matrix == null) {
            return Collections.emptyList();
        }
        return matrix.stream()
                .map(GasLiftMatrixEntry::maxHeightMm)
                .distinct()
                .sorted()
                .toList();
    }

    // ============ DRAWER SYSTEMS ============

    /**
     * Returns drawer system by code (ANTARO, SEVROLL_BALL).
     */
    public Optional<DrawerSystemDto> getDrawerSystem(String systemCode) {
        return Optional.ofNullable(drawerSystemCache.get(systemCode));
    }

    /**
     * Returns the slide length map for a drawer system. Keys are max depth values, values are slide lengths.
     */
    public NavigableMap<Integer, Integer> getSlideLengthMap(String systemCode) {
        DrawerSystemDto system = drawerSystemCache.get(systemCode);
        if (system == null) {
            throw new ConfigNotFoundException(
                    "ex.config.drawer.system.not.found",
                    "Drawer system not found: " + systemCode);
        }
        return system.slideLengthMap();
    }

    // ============ SHEET CONFIG ============

    /**
     * Returns integer config value by key.
     */
    public int getSheetConfigInt(String key) {
        SheetConfigValue value = sheetConfigCache.get(key);
        if (value == null || value.intValue() == null) {
            throw new ConfigNotFoundException(
                    "ex.config.sheet.not.found",
                    "Sheet config not found: " + key);
        }
        return value.intValue();
    }

    /**
     * Returns decimal config value by key.
     */
    public BigDecimal getSheetConfigDecimal(String key) {
        SheetConfigValue value = sheetConfigCache.get(key);
        if (value == null || value.decimalValue() == null) {
            throw new ConfigNotFoundException(
                    "ex.config.sheet.not.found",
                    "Sheet config not found: " + key);
        }
        return value.decimalValue();
    }

    /**
     * Returns integer config value by key with fallback.
     */
    public int getSheetConfigIntOrDefault(String key, int defaultValue) {
        SheetConfigValue value = sheetConfigCache.get(key);
        return (value != null && value.intValue() != null) ? value.intValue() : defaultValue;
    }

    // ============ CACHE REFRESH ============

    public synchronized void refreshCaches() {
        loadCaches();
    }

    // ============ PRIVATE METHODS ============

    private void loadHingeThresholds() {
        List<HingeThresholdDto> loaded = hingeThresholdRepository.findAllActiveOrdered().stream()
                .map(e -> new HingeThresholdDto(e.getMaxHeightMm(), e.getMaxWeightKg(), e.getHingeCount()))
                .toList();
        hingeThresholds.set(loaded);
        log.info("DomainConfigService: Loaded {} hinge thresholds", loaded.size());
    }

    private void loadGasLiftMatrix() {
        Map<String, List<GasLiftMatrixEntry>> newCache = new ConcurrentHashMap<>();
        gasLiftMatrixRepository.findAll().stream()
                .sorted(Comparator.comparing(GasLiftMatrixEntity::getMaxWidthMm)
                        .thenComparing(GasLiftMatrixEntity::getMaxHeightMm))
                .forEach(e -> newCache
                        .computeIfAbsent(e.getLiftType(), k -> new ArrayList<>())
                        .add(new GasLiftMatrixEntry(
                                e.getMaxWidthMm(), e.getMaxHeightMm(),
                                e.getQuantity(), e.getForceNewtons(),
                                Boolean.TRUE.equals(e.getIsAvailable())
                        )));
        gasLiftCache.clear();
        gasLiftCache.putAll(newCache);
        log.info("DomainConfigService: Loaded gas lift matrix for {} lift types (total {} entries)",
                gasLiftCache.size(),
                gasLiftCache.values().stream().mapToInt(List::size).sum());
    }

    private void loadDrawerSystems() {
        drawerSystemCache.clear();
        for (DrawerSystemEntity system : drawerSystemRepository.findAllActive()) {
            drawerSystemRepository.findBySystemCodeWithMappings(system.getSystemCode())
                    .ifPresent(fullSystem -> {
                        NavigableMap<Integer, Integer> slideMap = new TreeMap<>();
                        for (DrawerSlideMappingEntity mapping : fullSystem.getSlideMappings()) {
                            int key = Boolean.TRUE.equals(mapping.getIsMaxValue())
                                    ? Integer.MAX_VALUE
                                    : mapping.getMaxDepthMm();
                            slideMap.put(key, mapping.getSlideLengthMm());
                        }

                        drawerSystemCache.put(system.getSystemCode(), new DrawerSystemDto(
                                system.getSystemCode(),
                                system.getBoardThicknessMm(),
                                system.getMinSlideAdjustedDepth(),
                                Collections.unmodifiableNavigableMap(slideMap)
                        ));
                    });
        }
        log.info("DomainConfigService: Loaded {} drawer systems", drawerSystemCache.size());
    }

    private void loadSheetConfig() {
        Map<String, SheetConfigValue> newCache = new ConcurrentHashMap<>();
        sheetConfigRepository.findAllActive().forEach(e ->
                newCache.put(e.getConfigKey(), new SheetConfigValue(
                        e.getValueInt(), e.getValueDecimal(), e.getValueText()
                )));
        sheetConfigCache.clear();
        sheetConfigCache.putAll(newCache);
        log.info("DomainConfigService: Loaded {} sheet config entries", newCache.size());
    }

    // ============ DTOs ============

    public record HingeThresholdDto(int maxHeightMm, BigDecimal maxWeightKg, int hingeCount) {

        public boolean matches(int height, BigDecimal weight) {
            return height <= maxHeightMm && weight.compareTo(maxWeightKg) <= 0;
        }
    }

    public record GasLiftResult(int quantity, int forceNewtons) {

    }

    public record DrawerSystemDto(
            String systemCode,
            int boardThicknessMm,
            int minSlideAdjustedDepth,
            NavigableMap<Integer, Integer> slideLengthMap
    ) {

    }

    private record GasLiftMatrixEntry(
            int maxWidthMm,
            int maxHeightMm,
            Integer quantity,
            Integer forceNewtons,
            boolean isAvailable
    ) {

    }

    private record SheetConfigValue(
            Integer intValue,
            BigDecimal decimalValue,
            String textValue
    ) {

    }

    public static class ConfigNotFoundException extends BaseNotFoundException {

        public ConfigNotFoundException(String code, String logMessage) {
            super(code, logMessage);
        }
    }
}
