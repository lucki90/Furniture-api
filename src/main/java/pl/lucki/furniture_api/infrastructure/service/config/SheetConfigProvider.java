package pl.lucki.furniture_api.infrastructure.service.config;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.job.cutting.WasteSheetSizeMode;

/**
 * Provides sheet configuration loaded from database. Caches values at startup for fast access.
 *
 * <p>Configuration keys in sheet_config table:</p>
 * <ul>
 *   <li>MAX_SHEET_LENGTH - maximum sheet length in mm (e.g., 2800)</li>
 *   <li>MAX_SHEET_WIDTH - maximum sheet width in mm (e.g., 2070)</li>
 *   <li>HALF_SHEET_LENGTH - half sheet length in mm (e.g., 1400)</li>
 *   <li>HALF_SHEET_WIDTH - half sheet width in mm (e.g., 1035)</li>
 *   <li>MM_IN_METER - millimeters in meter, always 1000</li>
 *   <li>CUTTING_LENGTH_FACTOR - factor for cutting length estimation (e.g., 0.55)</li>
 *   <li>CUTTING_THICKNESS_THRESHOLD - board thickness threshold for cutting type (e.g., 20mm)</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SheetConfigProvider {

    private static final String KEY_MAX_SHEET_LENGTH = "MAX_SHEET_LENGTH";
    private static final String KEY_MAX_SHEET_WIDTH = "MAX_SHEET_WIDTH";
    private static final String KEY_HALF_SHEET_LENGTH = "HALF_SHEET_LENGTH";
    private static final String KEY_HALF_SHEET_WIDTH = "HALF_SHEET_WIDTH";
    private static final String KEY_MM_IN_METER = "MM_IN_METER";
    private static final String KEY_CUTTING_LENGTH_FACTOR = "CUTTING_LENGTH_FACTOR";
    private static final String KEY_CUTTING_THICKNESS_THRESHOLD = "CUTTING_THICKNESS_THRESHOLD";

    // Fallback values if DB is not available
    private static final int DEFAULT_MAX_SHEET_LENGTH = 2800;
    private static final int DEFAULT_MAX_SHEET_WIDTH = 2070;
    private static final int DEFAULT_HALF_SHEET_LENGTH = 1400;
    private static final int DEFAULT_HALF_SHEET_WIDTH = 1035;
    private static final int DEFAULT_MM_IN_METER = 1000;
    private static final double DEFAULT_CUTTING_LENGTH_FACTOR = 0.55;
    private static final int DEFAULT_CUTTING_THICKNESS_THRESHOLD = 20;

    private final DomainConfigService domainConfigService;

    // Cached values
    @Getter
    private int maxSheetLength;
    @Getter
    private int maxSheetWidth;
    @Getter
    private int halfSheetLength;
    @Getter
    private int halfSheetWidth;
    @Getter
    private int mmInMeter;
    @Getter
    private double cuttingLengthFactor;
    @Getter
    private int cuttingThicknessThreshold;
    @Getter
    private int[][] availableSheetSizes;

    @PostConstruct
    public void loadConfig() {
        maxSheetLength = domainConfigService.getSheetConfigIntOrDefault(KEY_MAX_SHEET_LENGTH, DEFAULT_MAX_SHEET_LENGTH);
        maxSheetWidth = domainConfigService.getSheetConfigIntOrDefault(KEY_MAX_SHEET_WIDTH, DEFAULT_MAX_SHEET_WIDTH);
        halfSheetLength = domainConfigService.getSheetConfigIntOrDefault(KEY_HALF_SHEET_LENGTH,
                DEFAULT_HALF_SHEET_LENGTH);
        halfSheetWidth = domainConfigService.getSheetConfigIntOrDefault(KEY_HALF_SHEET_WIDTH, DEFAULT_HALF_SHEET_WIDTH);
        mmInMeter = domainConfigService.getSheetConfigIntOrDefault(KEY_MM_IN_METER, DEFAULT_MM_IN_METER);

        try {
            BigDecimal factor = domainConfigService.getSheetConfigDecimal(KEY_CUTTING_LENGTH_FACTOR);
            cuttingLengthFactor = factor.doubleValue();
        } catch (DomainConfigService.ConfigNotFoundException e) {
            cuttingLengthFactor = DEFAULT_CUTTING_LENGTH_FACTOR;
            log.warn("Using default cutting length factor: {}", cuttingLengthFactor);
        }

        cuttingThicknessThreshold = domainConfigService.getSheetConfigIntOrDefault(
                KEY_CUTTING_THICKNESS_THRESHOLD, DEFAULT_CUTTING_THICKNESS_THRESHOLD);

        // Build available sheet sizes array (ordered from largest to smallest)
        availableSheetSizes = new int[][]{
                {maxSheetWidth, maxSheetLength},
                {halfSheetWidth, maxSheetLength},
                {maxSheetWidth, halfSheetLength},
                {halfSheetWidth, halfSheetLength}
        };

        log.info("SheetConfigProvider: Loaded config - maxSheet={}x{}, halfSheet={}x{}, factor={}",
                maxSheetWidth, maxSheetLength, halfSheetWidth, halfSheetLength, cuttingLengthFactor);
    }

    /**
     * Refreshes configuration from database.
     */
    public void refresh() {
        loadConfig();
    }

    /**
     * Returns the maximum sheet width for the given size mode.
     * FULL and QUARTER keep full width; HALF uses half width.
     */
    public int getMaxSheetWidth(WasteSheetSizeMode mode) {
        return (mode == WasteSheetSizeMode.FULL) ? maxSheetWidth : halfSheetWidth;
    }

    /**
     * Returns the maximum sheet length for the given size mode.
     * FULL and HALF keep full length; QUARTER uses half length.
     */
    public int getMaxSheetLength(WasteSheetSizeMode mode) {
        return (mode == WasteSheetSizeMode.QUARTER) ? halfSheetLength : maxSheetLength;
    }

    /**
     * Returns the available sheet sizes for the given size mode.
     * The calculator uses these to find the smallest sheet that fits each group.
     */
    public int[][] getAvailableSheetSizes(WasteSheetSizeMode mode) {
        return switch (mode) {
            case FULL -> availableSheetSizes;
            case HALF -> new int[][]{{halfSheetWidth, maxSheetLength}, {halfSheetWidth, halfSheetLength}};
            case QUARTER -> new int[][]{{halfSheetWidth, halfSheetLength}};
        };
    }
}
