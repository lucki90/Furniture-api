package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.material.MaterialCode;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for tall kitchen cabinet (słupek) with multiple segments.
 *
 * <p>Validates:</p>
 * <ul>
 *   <li>Height: 1800-2600mm (full height cabinet)</li>
 *   <li>Width: 300-600mm in 50mm steps</li>
 *   <li>Depth: 500-600mm</li>
 *   <li>At least one segment required</li>
 *   <li>Sum of segment heights must equal net cabinet height (±5mm tolerance)</li>
 *   <li>Each segment has valid configuration</li>
 * </ul>
 */
@Component
public class TallCabinetKitchenCabinetValidator implements KitchenCabinetValidator {

    // Height constraints for tall cabinet (including base)
    private static final int HEIGHT_MIN = 1800;
    private static final int HEIGHT_MAX = 2600;

    // Width constraints
    private static final int WIDTH_MIN = 300;
    private static final int WIDTH_MAX = 600;
    private static final int WIDTH_STEP = 50;

    // Depth constraints
    private static final int DEPTH_MIN = 500;
    private static final int DEPTH_MAX = 600;

    // Segment constraints
    private static final int SEGMENT_MIN_HEIGHT = 100;
    private static final int HEIGHT_TOLERANCE = 5; // mm tolerance for segment height sum
    private static final int PLINTH_HEIGHT = 100; // cokół

    // Drawer constraints per segment
    private static final int DRAWER_Q_MIN = 1;
    private static final int DRAWER_Q_MAX = 6;

    // Shelf constraints per segment
    private static final int SHELF_Q_MAX = 6;

    // Error messages
    private static final String REQ_NULL = "Request must not be null|request=null";
    private static final String MSG_HEIGHT = "Tall cabinet height must be in the range %d-%d mm|height=%s";
    private static final String MSG_WIDTH_RANGE = "Width must be between %d and %d mm|width=%s";
    private static final String MSG_WIDTH_STEP = "Width must increase in %d mm steps (e.g. 300, 350, 400)|width=%s";
    private static final String MSG_DEPTH = "Depth must be between %d and %d mm|depth=%s";
    private static final String MSG_NO_SEGMENTS = "Tall cabinet requires at least one segment|segments=empty";
    private static final String MSG_SEGMENT_HEIGHT_MISMATCH = "Sum of segment heights (%d mm) must equal net cabinet height (%d mm)|tolerance=%d mm";
    private static final String MSG_SEGMENT_MIN_HEIGHT = "Segment %d: minimum height is %d mm|segmentHeight=%d";
    private static final String MSG_SEGMENT_DRAWER_REQUEST_NULL = "Segment %d (DRAWER): drawer configuration required|drawerRequest=null";
    private static final String MSG_SEGMENT_DRAWER_MODEL_NULL = "Segment %d (DRAWER): drawer model must be specified|drawerModel=null";
    private static final String MSG_SEGMENT_DRAWER_QUANTITY = "Segment %d: drawer quantity must be between %d and %d|drawerQuantity=%d";
    private static final String MSG_SEGMENT_SHELF_QUANTITY = "Segment %d: shelf quantity must be between 0 and %d|shelfQuantity=%d";
    private static final String MSG_SEGMENT_INVALID_FRONT_TYPE = "Segment %d (%s): invalid front type %s";
    private static final String MSG_FRONT_MATERIAL_NULL = "Varnished front requires specifying front material (MDF)|frontMaterial=null";
    private static final String MSG_FRONT_MATERIAL_WRONG = "Varnished front must use MDF material|frontMaterial=%s";

    @Override
    public void validate(CabinetRequest request, List<String> errors) {
        if (request == null) {
            errors.add(REQ_NULL);
            throw new KitchenServiceValidationException(errors);
        }

        validateHeight(request, errors);
        validateWidth(request, errors);
        validateDepth(request, errors);
        validateSegments(request, errors);
        validateVarnishedFront(request, errors);

        if (!errors.isEmpty()) {
            throw new KitchenServiceValidationException(errors);
        }
    }

    private void validateSegments(CabinetRequest request, List<String> errors) {
        List<SegmentRequest> segments = request.getSegments();

        if (segments == null || segments.isEmpty()) {
            errors.add(MSG_NO_SEGMENTS);
            return;
        }

        // Calculate net cabinet height (minus plinth, no counter top for tall cabinet)
        int netCabinetHeight = request.getHeight() - PLINTH_HEIGHT;

        // Calculate sum of segment heights
        int totalSegmentHeight = segments.stream()
                .mapToInt(SegmentRequest::getHeight)
                .sum();

        // Validate segment height sum with tolerance
        if (Math.abs(totalSegmentHeight - netCabinetHeight) > HEIGHT_TOLERANCE) {
            errors.add(String.format(MSG_SEGMENT_HEIGHT_MISMATCH,
                    totalSegmentHeight, netCabinetHeight, HEIGHT_TOLERANCE));
        }

        // Validate each segment
        for (int i = 0; i < segments.size(); i++) {
            validateSegment(segments.get(i), i + 1, errors);
        }
    }

    private void validateSegment(SegmentRequest segment, int segmentNumber, List<String> errors) {
        // Validate minimum height
        if (segment.getHeight() < SEGMENT_MIN_HEIGHT) {
            errors.add(String.format(MSG_SEGMENT_MIN_HEIGHT,
                    segmentNumber, SEGMENT_MIN_HEIGHT, segment.getHeight()));
        }

        SegmentTypeEnum segmentType = segment.getSegmentType();
        if (segmentType == null) {
            return; // Will be handled by preparer setting default
        }

        switch (segmentType) {
            case DRAWER -> validateDrawerSegment(segment, segmentNumber, errors);
            case DOOR -> validateDoorSegment(segment, segmentNumber, errors);
            case OPEN_SHELF -> validateOpenShelfSegment(segment, segmentNumber, errors);
        }
    }

    private void validateDrawerSegment(SegmentRequest segment, int segmentNumber, List<String> errors) {
        DrawerRequest drawerRequest = segment.getDrawerRequest();

        if (drawerRequest == null) {
            errors.add(String.format(MSG_SEGMENT_DRAWER_REQUEST_NULL, segmentNumber));
            return;
        }

        if (drawerRequest.getDrawerModel() == null) {
            errors.add(String.format(MSG_SEGMENT_DRAWER_MODEL_NULL, segmentNumber));
        }

        int drawerQuantity = drawerRequest.getDrawerQuantity();
        if (drawerQuantity < DRAWER_Q_MIN || drawerQuantity > DRAWER_Q_MAX) {
            errors.add(String.format(MSG_SEGMENT_DRAWER_QUANTITY,
                    segmentNumber, DRAWER_Q_MIN, DRAWER_Q_MAX, drawerQuantity));
        }

        // Validate front type for drawer segment
        FrontTypeEnum frontType = segment.getFrontType();
        if (frontType != null && frontType != FrontTypeEnum.DRAWER) {
            errors.add(String.format(MSG_SEGMENT_INVALID_FRONT_TYPE,
                    segmentNumber, "DRAWER", frontType));
        }
    }

    private void validateDoorSegment(SegmentRequest segment, int segmentNumber, List<String> errors) {
        // Validate shelf quantity if specified
        Integer shelfQuantity = segment.getShelfQuantity();
        if (shelfQuantity != null && (shelfQuantity < 0 || shelfQuantity > SHELF_Q_MAX)) {
            errors.add(String.format(MSG_SEGMENT_SHELF_QUANTITY,
                    segmentNumber, SHELF_Q_MAX, shelfQuantity));
        }

        // Validate front type for door segment
        FrontTypeEnum frontType = segment.getFrontType();
        if (frontType != null && frontType != FrontTypeEnum.ONE_DOOR && frontType != FrontTypeEnum.TWO_DOORS) {
            errors.add(String.format(MSG_SEGMENT_INVALID_FRONT_TYPE,
                    segmentNumber, "DOOR", frontType));
        }
    }

    private void validateOpenShelfSegment(SegmentRequest segment, int segmentNumber, List<String> errors) {
        // Validate shelf quantity if specified
        Integer shelfQuantity = segment.getShelfQuantity();
        if (shelfQuantity != null && (shelfQuantity < 0 || shelfQuantity > SHELF_Q_MAX)) {
            errors.add(String.format(MSG_SEGMENT_SHELF_QUANTITY,
                    segmentNumber, SHELF_Q_MAX, shelfQuantity));
        }

        // Validate front type for open shelf segment
        FrontTypeEnum frontType = segment.getFrontType();
        if (frontType != null && frontType != FrontTypeEnum.OPEN) {
            errors.add(String.format(MSG_SEGMENT_INVALID_FRONT_TYPE,
                    segmentNumber, "OPEN_SHELF", frontType));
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

    private static void validateDepth(CabinetRequest request, List<String> errors) {
        int depth = request.getDepth();
        if (depth < DEPTH_MIN || depth > DEPTH_MAX) {
            errors.add(String.format(MSG_DEPTH, DEPTH_MIN, DEPTH_MAX, depth));
        }
    }

    private static void validateWidth(CabinetRequest request, List<String> errors) {
        int width = request.getWidth();
        if (width < WIDTH_MIN || width > WIDTH_MAX) {
            errors.add(String.format(MSG_WIDTH_RANGE, WIDTH_MIN, WIDTH_MAX, width));
        } else if ((width - WIDTH_MIN) % WIDTH_STEP != 0) {
            errors.add(String.format(MSG_WIDTH_STEP, WIDTH_STEP, width));
        }
    }

    private static void validateHeight(CabinetRequest request, List<String> errors) {
        int height = request.getHeight();
        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format(MSG_HEIGHT, HEIGHT_MIN, HEIGHT_MAX, height));
        }
    }
}
