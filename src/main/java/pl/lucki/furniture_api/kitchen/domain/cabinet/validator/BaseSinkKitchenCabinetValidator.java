package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.domain.cabinet.SinkFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for BASE_SINK kitchen cabinet.
 *
 * <p>Validated constraints (per book "Jak zrobić meble kuchenne na wymiar" T. Wasiak v.2.3 str. 41):</p>
 * <ul>
 *   <li>Height: 680–760mm (corpus height around 720mm, without plinth/countertop)</li>
 *   <li>Width per front-type:
 *     <ul>
 *       <li>ONE_DOOR:  450–600mm</li>
 *       <li>TWO_DOORS: 600–1000mm</li>
 *       <li>DRAWER:    450–900mm (Blum Antaro limit pod zlewem)</li>
 *       <li>null/unknown: fallback union 450–1000mm</li>
 *     </ul>
 *   </li>
 *   <li>Depth: 500–620mm (around standard 510mm)</li>
 *   <li>Apron height: 80–200mm (only when sinkApronEnabled)</li>
 *   <li>Varnished front requires MDF material</li>
 * </ul>
 */
@Component
public class BaseSinkKitchenCabinetValidator implements KitchenCabinetValidator {

    // Height: corpus height (user provides directly, without plinth and countertop)
    private static final int HEIGHT_MIN = 680;
    private static final int HEIGHT_MAX = 760;

    // Width ranges per front-type (book str. 41)
    private static final int WIDTH_ONE_DOOR_MIN = 450;
    private static final int WIDTH_ONE_DOOR_MAX = 600;
    private static final int WIDTH_TWO_DOORS_MIN = 600;
    private static final int WIDTH_TWO_DOORS_MAX = 1000;
    private static final int WIDTH_DRAWER_MIN = 450;
    private static final int WIDTH_DRAWER_MAX = 900;
    // Fallback union (450–1000) for unknown/null sinkFrontType
    private static final int WIDTH_FALLBACK_MIN = 450;
    private static final int WIDTH_FALLBACK_MAX = 1000;

    private static final int DEPTH_MIN = 500;
    private static final int DEPTH_MAX = 620;

    private static final int APRON_HEIGHT_MIN = 80;
    private static final int APRON_HEIGHT_MAX = 200;

    // error messages
    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Height must be in the range %d-%d mm|height=%s";
    private static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm (sinkFrontType=%s)|width=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";
    private static final String MSG_APRON_HEIGHT = "Sink apron height must be between %d and %d mm|sinkApronHeightMm=%s";
    private static final String MSG_FRONT_MATERIAL_NULL = "Varnished front requires specifying front material (MDF)|frontMaterial=null";
    private static final String MSG_FRONT_MATERIAL_WRONG = "Varnished front must use MDF material|frontMaterial=%s";

    private static void validateHeight(CabinetRequest request, List<String> errors) {
        int height = request.getHeight();
        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format(MSG_HEIGHT, HEIGHT_MIN, HEIGHT_MAX, height));
        }
    }

    private static void validateWidth(CabinetRequest request, List<String> errors) {
        int width = request.getWidth();
        SinkFrontTypeEnum frontType = request.getSinkFrontType();
        int min;
        int max;
        if (frontType == null) {
            min = WIDTH_FALLBACK_MIN;
            max = WIDTH_FALLBACK_MAX;
        } else {
            switch (frontType) {
                case ONE_DOOR -> {
                    min = WIDTH_ONE_DOOR_MIN;
                    max = WIDTH_ONE_DOOR_MAX;
                }
                case TWO_DOORS -> {
                    min = WIDTH_TWO_DOORS_MIN;
                    max = WIDTH_TWO_DOORS_MAX;
                }
                case DRAWER -> {
                    min = WIDTH_DRAWER_MIN;
                    max = WIDTH_DRAWER_MAX;
                }
                default -> {
                    min = WIDTH_FALLBACK_MIN;
                    max = WIDTH_FALLBACK_MAX;
                }
            }
        }
        if (width < min || width > max) {
            errors.add(String.format(MSG_WIDTH_RANGE, min, max, frontType, width));
        }
    }

    private static void validateDepth(CabinetRequest request, List<String> errors) {
        int depth = request.getDepth();
        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(MSG_DEPTH, DEPTH_MIN, DEPTH_MAX, depth));
        }
    }

    private static void validateApronHeight(CabinetRequest request, List<String> errors) {
        if (request.isSinkApronEnabled()) {
            int apronH = request.getSinkApronHeightMm();
            if (apronH < APRON_HEIGHT_MIN || apronH > APRON_HEIGHT_MAX) {
                errors.add(String.format(MSG_APRON_HEIGHT, APRON_HEIGHT_MIN, APRON_HEIGHT_MAX, apronH));
            }
        }
    }

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add(REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        validateHeight(request, errors);
        validateWidth(request, errors);
        validateDepth(request, errors);
        validateApronHeight(request, errors);
        validateVarnishedFront(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    private void validateVarnishedFront(CabinetRequest request, List<String> errors) {
        if (request.isVarnishedFront()) {
            if (request.getMaterialRequest() == null || request.getMaterialRequest().getFrontMaterial() == null) {
                errors.add(MSG_FRONT_MATERIAL_NULL);
            } else if (!Objects.equals(request.getMaterialRequest().getFrontMaterial(), MaterialCode.BOARD_MDF)) {
                errors.add(String.format(MSG_FRONT_MATERIAL_WRONG, request.getMaterialRequest().getFrontMaterial()));
            }
        }
    }
}
