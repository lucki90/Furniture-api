package pl.lucki.furniture_api.domain.validation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.infrastructure.exception.ErrorCode;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;

/**
 * Validates cabinet and board dimensions against physical constraints. Uses sheet configuration from database for
 * maximum sizes.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DimensionValidator {

    // Minimum dimensions in mm
    private static final int MIN_WIDTH = 100;
    private static final int MIN_HEIGHT = 100;
    private static final int MIN_DEPTH = 100;

    // Maximum cabinet dimensions (can be larger than sheet if built from multiple boards)
    private static final int MAX_CABINET_HEIGHT = 2600;
    private static final int MAX_CABINET_WIDTH = 2400;
    private static final int MAX_CABINET_DEPTH = 800;

    private final SheetConfigProvider sheetConfigProvider;

    /**
     * Validates cabinet dimensions.
     *
     * @param width  width in mm
     * @param height height in mm
     * @param depth  depth in mm
     * @throws DimensionValidationException if any dimension is invalid
     */
    public void validateCabinetDimensions(int width, int height, int depth) {
        validateMinDimensions(width, height, depth);
        validateMaxCabinetDimensions(width, height, depth);
    }

    /**
     * Validates board dimensions against maximum sheet size.
     *
     * @param width  width in mm
     * @param height height in mm
     * @throws DimensionValidationException if dimensions exceed sheet size
     */
    public void validateBoardDimensions(int width, int height) {
        validatePositiveBoardDimensions(width, height);
        int maxLength = sheetConfigProvider.getMaxSheetLength();
        int maxWidth = sheetConfigProvider.getMaxSheetWidth();

        // Board can be cut in either orientation
        boolean fitsNormally = width <= maxWidth && height <= maxLength;
        boolean fitsRotated = width <= maxLength && height <= maxWidth;

        if (!fitsNormally && !fitsRotated) {
            log.warn("Board dimensions exceed sheet size: {}x{} mm, max sheet: {}x{} mm",
                    width, height, maxWidth, maxLength);
            throw new DimensionValidationException(
                    ErrorCode.DIMENSION_EXCEEDS_SHEET,
                    String.format("Board dimensions %dx%d mm exceed maximum sheet size %dx%d mm",
                            width, height, maxWidth, maxLength)
            );
        }
    }

    /**
     * Validates single dimension value.
     *
     * @param dimensionName name for error message
     * @param value         dimension value in mm
     * @param min           minimum allowed value
     * @param max           maximum allowed value
     * @throws DimensionValidationException if dimension is out of range
     */
    public void validateDimension(String dimensionName, int value, int min, int max) {
        if (value < min) {
            throw new DimensionValidationException(
                    ErrorCode.DIMENSION_TOO_SMALL,
                    String.format("%s (%d mm) is below minimum (%d mm)", dimensionName, value, min)
            );
        }
        if (value > max) {
            throw new DimensionValidationException(
                    ErrorCode.DIMENSION_TOO_LARGE,
                    String.format("%s (%d mm) exceeds maximum (%d mm)", dimensionName, value, max)
            );
        }
    }

    /**
     * Checks if dimensions fit on a sheet (without throwing exception).
     *
     * @param width  width in mm
     * @param height height in mm
     * @return true if dimensions fit on available sheet
     */
    public boolean canFitOnSheet(int width, int height) {
        if (width <= 0 || height <= 0) {
            return false;
        }
        int maxLength = sheetConfigProvider.getMaxSheetLength();
        int maxWidth = sheetConfigProvider.getMaxSheetWidth();

        boolean fitsNormally = width <= maxWidth && height <= maxLength;
        boolean fitsRotated = width <= maxLength && height <= maxWidth;

        return fitsNormally || fitsRotated;
    }

    /**
     * Gets the maximum sheet length from configuration.
     */
    public int getMaxSheetLength() {
        return sheetConfigProvider.getMaxSheetLength();
    }

    /**
     * Gets the maximum sheet width from configuration.
     */
    public int getMaxSheetWidth() {
        return sheetConfigProvider.getMaxSheetWidth();
    }

    // ============ Private methods ============

    private void validateMinDimensions(int width, int height, int depth) {
        if (width < MIN_WIDTH) {
            throw new DimensionValidationException(
                    ErrorCode.DIMENSION_TOO_SMALL,
                    String.format("Width (%d mm) is below minimum (%d mm)", width, MIN_WIDTH)
            );
        }
        if (height < MIN_HEIGHT) {
            throw new DimensionValidationException(
                    ErrorCode.DIMENSION_TOO_SMALL,
                    String.format("Height (%d mm) is below minimum (%d mm)", height, MIN_HEIGHT)
            );
        }
        if (depth < MIN_DEPTH) {
            throw new DimensionValidationException(
                    ErrorCode.DIMENSION_TOO_SMALL,
                    String.format("Depth (%d mm) is below minimum (%d mm)", depth, MIN_DEPTH)
            );
        }
    }

    private void validatePositiveBoardDimensions(int width, int height) {
        if (width <= 0) {
            throw new DimensionValidationException(
                    ErrorCode.DIMENSION_TOO_SMALL,
                    String.format("Width (%d mm) is below minimum (1 mm)", width)
            );
        }
        if (height <= 0) {
            throw new DimensionValidationException(
                    ErrorCode.DIMENSION_TOO_SMALL,
                    String.format("Height (%d mm) is below minimum (1 mm)", height)
            );
        }
    }

    private void validateMaxCabinetDimensions(int width, int height, int depth) {
        if (height > MAX_CABINET_HEIGHT) {
            throw new DimensionValidationException(
                    ErrorCode.HEIGHT_EXCEEDS_MAX,
                    String.format("Height (%d mm) exceeds maximum cabinet height (%d mm)", height, MAX_CABINET_HEIGHT)
            );
        }
        if (width > MAX_CABINET_WIDTH) {
            throw new DimensionValidationException(
                    ErrorCode.WIDTH_EXCEEDS_MAX,
                    String.format("Width (%d mm) exceeds maximum cabinet width (%d mm)", width, MAX_CABINET_WIDTH)
            );
        }
        if (depth > MAX_CABINET_DEPTH) {
            throw new DimensionValidationException(
                    ErrorCode.DEPTH_EXCEEDS_MAX,
                    String.format("Depth (%d mm) exceeds maximum cabinet depth (%d mm)", depth, MAX_CABINET_DEPTH)
            );
        }
    }
}
