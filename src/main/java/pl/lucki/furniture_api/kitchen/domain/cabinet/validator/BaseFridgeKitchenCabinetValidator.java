package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.front.strategy.FridgeTwoDoorsStrategy;
import pl.lucki.furniture_api.kitchen.domain.cabinet.FridgeSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for BASE_FRIDGE (built-in refrigerator enclosure cabinet).
 *
 * <p>Dimension constraints:</p>
 * <ul>
 *   <li>Width:  450–900mm (lodówka standardowa ~600mm, zabudowa może być szersza)</li>
 *   <li>Height: 1600–2600mm (szafka słupkowa na lodówkę)</li>
 *   <li>Depth:  450–700mm (standardowy gabaryty lodówki ~550–650mm + panel frontowy)</li>
 *   <li>lowerFrontHeightMm: 500–900mm (tylko gdy TWO_DOORS; front zamrażarki)</li>
 *   <li>Górny front sekcji lodówki, po odjęciu sekcji górnych i luzów, musi mieć min. 100mm</li>
 * </ul>
 */
@Service
public class BaseFridgeKitchenCabinetValidator implements KitchenCabinetValidator {

    private static final int WIDTH_MIN = 450;
    private static final int WIDTH_MAX = 900;

    private static final int HEIGHT_MIN = 1600;
    private static final int HEIGHT_MAX = 2600;

    private static final int DEPTH_MIN = 450;
    private static final int DEPTH_MAX = 700;

    private static final int LOWER_FRONT_MIN = 500;
    private static final int LOWER_FRONT_MAX = 900;

    /**
     * Minimum height left for the upper front (fridge compartment).
     */
    private static final int UPPER_FRONT_MIN = 100;

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add("Request must not be null|request=null");
            throw new KitchenServiceValidationException(errors);
        }

        int width = request.getWidth();
        int height = request.getHeight();
        int depth = request.getDepth();

        if (width < WIDTH_MIN || width > WIDTH_MAX) {
            errors.add(String.format(
                    "Szerokość szafki na lodówkę musi być między %d a %d mm", WIDTH_MIN, WIDTH_MAX));
        }

        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format(
                    "Wysokość szafki na lodówkę musi być między %d a %d mm", HEIGHT_MIN, HEIGHT_MAX));
        }

        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(
                    "Głębokość szafki na lodówkę musi być między %d a %d mm", DEPTH_MIN, DEPTH_MAX));
        }

        // Lower front validation — only for TWO_DOORS section type
        if (request.getFridgeSectionType() == FridgeSectionTypeEnum.TWO_DOORS) {
            int lowerFrontH = request.getLowerFrontHeightMm();

            if (lowerFrontH < LOWER_FRONT_MIN || lowerFrontH > LOWER_FRONT_MAX) {
                errors.add(String.format(
                        "Wysokość frontu zamrażarki musi być między %d a %d mm",
                        LOWER_FRONT_MIN, LOWER_FRONT_MAX));
            }

            // Ensure the upper front (fridge door) has at least UPPER_FRONT_MIN mm
            // Only validate this if dimension errors are not present (to avoid cascading errors)
            int upperSectionsHeight = request.getSegments() == null ? 0 : request.getSegments().stream()
                    .filter(segment -> segment.getSegmentType() != SegmentTypeEnum.FRIDGE_BUILT_IN)
                    .mapToInt(SegmentRequest::getHeight).sum();
            int fridgeSectionHeight = height - upperSectionsHeight;
            if (errors.isEmpty()
                    && FridgeTwoDoorsStrategy.upperFrontNominalHeight(fridgeSectionHeight, lowerFrontH) < UPPER_FRONT_MIN) {
                errors.add(String.format(
                        "Front zamrażarki za wysoki — front lodówki musiałby mieć mniej niż %dmm. "
                                + "Zmniejsz wysokość frontu zamrażarki lub zwiększ wysokość szafki.",
                        UPPER_FRONT_MIN));
            }
        }

        VarnishedFrontMaterialValidator.validate(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }
}
