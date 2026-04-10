package pl.lucki.furniture_api.domain.board.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.material.MaterialService;

/**
 * Calculates the weight of a board based on its dimensions and material density. Material density is fetched from
 * database via MaterialService.
 */
@Component
@RequiredArgsConstructor
public class BoardWeightCalculator {

    private static final BigDecimal MILLIMETERS_IN_DECIMETERS = BigDecimal.valueOf(100);
    private static final int SCALE = 6;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final int OUTPUT_SCALE = 3;

    private static final String ERR_NULL_MATERIAL = "materialCode|null";
    private static final String ERR_NON_POSITIVE_DIMENSION = "dimension|<=0";
    private static final String ERR_NULL_DENSITY = "density|null";

    private final MaterialService materialService;

    /**
     * Calculates the weight of a board in kilograms.
     *
     * @param height       board height in mm
     * @param width        board width in mm
     * @param thickness    board thickness in mm
     * @param materialCode material code (e.g., "CHIPBOARD", "MDF", "HDF")
     * @return weight in kg, rounded to 3 decimal places
     */
    public BigDecimal calcWeight(int height, int width, int thickness, String materialCode) {
        Objects.requireNonNull(materialCode, ERR_NULL_MATERIAL);
        if (height <= 0 || width <= 0 || thickness <= 0) {
            throw new BoardServiceException(
                    "ex.validation.board.dimensions.positive",
                    ERR_NON_POSITIVE_DIMENSION,
                    Map.of("height", String.valueOf(height), "width", String.valueOf(width),
                            "thickness", String.valueOf(thickness)));
        }

        BigDecimal thicknessDm = BigDecimal.valueOf(thickness).divide(MILLIMETERS_IN_DECIMETERS, SCALE, ROUNDING);
        BigDecimal widthDm = BigDecimal.valueOf(width).divide(MILLIMETERS_IN_DECIMETERS, SCALE, ROUNDING);
        BigDecimal heightDm = BigDecimal.valueOf(height).divide(MILLIMETERS_IN_DECIMETERS, SCALE, ROUNDING);
        BigDecimal volume = thicknessDm.multiply(widthDm).multiply(heightDm);
        BigDecimal density = materialService.getBoardVariantDensity(materialCode);

        Objects.requireNonNull(density, ERR_NULL_DENSITY);

        return volume.multiply(density).setScale(OUTPUT_SCALE, ROUNDING);
    }
}
