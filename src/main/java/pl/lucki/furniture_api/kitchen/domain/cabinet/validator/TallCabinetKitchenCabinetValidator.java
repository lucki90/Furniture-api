package pl.lucki.furniture_api.kitchen.domain.cabinet.validator;

import java.util.List;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.structure.SegmentCalculator;
import pl.lucki.furniture_api.domain.board.structure.SegmentLayout;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.TallCabinetKitchenCabinetPreparer;
import pl.lucki.furniture_api.kitchen.domain.cabinet.tall.ApplianceNicheSpec;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

/**
 * Validator for tall kitchen cabinet (słupek) with multiple segments.
 *
 * <p>Validates:</p>
 * <ul>
 *   <li>Height: 1700-2500mm (corpus height, without plinth)</li>
 *   <li>Width: 300-900mm; single door only up to 600mm</li>
 *   <li>Depth: 500-600mm</li>
 *   <li>At least one segment required</li>
 *   <li>Sum of segment heights must equal net cabinet height (±5mm tolerance)</li>
 *   <li>Each segment has valid configuration</li>
 *   <li>Appliance niches (OVEN, MICROWAVE) checked against the segment opening ({@link SegmentLayout}) and
 *       {@link ApplianceNicheSpec} — not against the segment height</li>
 * </ul>
 */
@Component
public class TallCabinetKitchenCabinetValidator implements KitchenCabinetValidator {

    // Wysokość korpusu (użytkownik podaje bezpośrednio, bez cokołu)
    private static final int HEIGHT_MIN = 1700;
    private static final int HEIGHT_MAX = 2500;

    // Width constraints
    private static final int WIDTH_MIN = 300;
    private static final int WIDTH_MAX = 900;
    /** Najszersze pojedyncze drzwi segmentu; szerszy słupek wymaga dwojga drzwi. */
    private static final int SINGLE_DOOR_WIDTH_MAX = 600;

    // Depth constraints
    private static final int DEPTH_MIN = 500;
    private static final int DEPTH_MAX = 600;

    // Segment constraints
    private static final int SEGMENT_MIN_HEIGHT = 100;
    private static final int HEIGHT_TOLERANCE = 5; // mm tolerance for segment height sum

    // Drawer constraints per segment
    private static final int DRAWER_Q_MIN = 1;
    private static final int DRAWER_Q_MAX = 6;

    // Shelf constraints per segment
    private static final int SHELF_Q_MAX = 6;

    // Error messages
    private static final String REQ_NULL = "ex.tall.request.required|request=null";
    private static final String MSG_HEIGHT = "ex.tall.height.range|min=%d|max=%d|height=%s";
    private static final String MSG_WIDTH_RANGE = "ex.tall.width.range|min=%d|max=%d|width=%s";
    private static final String MSG_DEPTH = "ex.tall.depth.range|min=%d|max=%d|depth=%s";
    private static final String MSG_NO_SEGMENTS = "ex.segment.no.segments|segments=empty";
    private static final String MSG_SEGMENT_HEIGHT_MISMATCH =
            "ex.segment.height.mismatch|actual=%d|expected=%d|tolerance=%d";
    private static final String MSG_SEGMENT_MIN_HEIGHT =
            "ex.segment.height.min|segmentNumber=%d|min=%d|segmentHeight=%d";
    private static final String MSG_SEGMENT_DRAWER_REQUEST_NULL =
            "ex.segment.drawer.request.required|segmentNumber=%d|drawerRequest=null";
    private static final String MSG_SEGMENT_DRAWER_MODEL_NULL =
            "ex.segment.drawer.model.required|segmentNumber=%d|drawerModel=null";
    private static final String MSG_SEGMENT_DRAWER_QUANTITY =
            "ex.segment.drawer.quantity|segmentNumber=%d|min=%d|max=%d|drawerQuantity=%d";
    private static final String MSG_SEGMENT_SHELF_QUANTITY =
            "ex.segment.shelf.quantity|segmentNumber=%d|min=0|max=%d|shelfQuantity=%d";
    private static final String MSG_SEGMENT_APPLIANCE_SHELVES =
            "ex.segment.appliance.shelves|segmentNumber=%d|segmentType=%s|shelfQuantity=%d";
    private static final String MSG_SEGMENT_DRAWER_NOT_ALLOWED =
            "ex.segment.drawer.not.allowed|segmentNumber=%d|segmentType=%s|drawerRequest=present";
    private static final String MSG_SEGMENT_INVALID_FRONT_TYPE =
            "ex.segment.invalid.front.type|segmentNumber=%d|segmentType=%s|frontType=%s";
    private static final String MSG_SEGMENT_FRIDGE_BUILT_IN_NOT_ALLOWED =
            "ex.segment.fridge.built.in.not.allowed|segmentNumber=%d|segmentType=FRIDGE_BUILT_IN";
    private static final String MSG_SEGMENT_NICHE_TOO_LOW =
            "ex.segment.appliance.niche.too.low|segmentNumber=%d|segmentType=%s|applianceType=%s"
                    + "|openingHeight=%d|minHeight=%d";
    private static final String MSG_SEGMENT_NICHE_TOO_NARROW =
            "ex.segment.appliance.niche.too.narrow|segmentNumber=%d|segmentType=%s|applianceType=%s"
                    + "|openingWidth=%d|minWidth=%d";
    private static final String MSG_SEGMENT_NICHE_TOO_HIGH =
            "ex.segment.appliance.niche.too.high|segmentNumber=%d|segmentType=%s|applianceType=%s"
                    + "|openingHeight=%d|maxHeight=%d";
    private static final String MSG_SEGMENT_NICHE_TOO_WIDE =
            "ex.segment.appliance.niche.too.wide|segmentNumber=%d|segmentType=%s|applianceType=%s"
                    + "|openingWidth=%d|maxWidth=%d";
    private static final String MSG_SEGMENT_LIFT_NOT_TOP = "ex.segment.lift.not.top|segmentNumber=%d";
    private static final String MSG_SEGMENT_LIFT_MECHANISM_UNSUPPORTED =
            "ex.segment.lift.mechanism.unsupported|segmentNumber=%d|liftMechanismType=%s";
    private static final String MSG_SEGMENT_DOOR_TOO_WIDE =
            "ex.segment.door.too.wide|segmentNumber=%d|width=%d|maxWidth=%d";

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
        }
    }

    private static void validateHeight(CabinetRequest request, List<String> errors) {
        int height = request.getHeight();
        if (height < HEIGHT_MIN || height > HEIGHT_MAX) {
            errors.add(String.format(MSG_HEIGHT, HEIGHT_MIN, HEIGHT_MAX, height));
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

        // Wysokość korpusu podawana bezpośrednio — to jest jednocześnie dostępna przestrzeń na segmenty
        int netCabinetHeight = request.getHeight();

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
            validateSegment(segments.get(i), i + 1, request.getWidth(), errors);
        }
        validateApplianceNiches(request, errors);
    }

    /**
     * Wnęki AGD sprawdzane światłem segmentu (wysokość minus płyty) i szerokością w świetle słupka.
     */
    private void validateApplianceNiches(CabinetRequest request, List<String> errors) {
        int boardThickness = TallCabinetKitchenCabinetPreparer.BOX_BOARD_THICKNESS_MM;
        List<SegmentRequest> sorted = SegmentCalculator.sortedSegments(request);
        SegmentLayout layout = SegmentLayout.of(sorted, boardThickness);
        int openingWidth = request.getWidth() - 2 * boardThickness;
        for (SegmentLayout.SegmentSlot slot : layout.slots()) {
            SegmentRequest segment = sorted.get(slot.index());
            ApplianceNicheSpec.forSegment(segment).ifPresent(spec -> {
                int segmentNumber = slot.index() + 1;
                if (slot.openingHeightMm() < spec.minOpeningHeightMm()) {
                    errors.add(String.format(MSG_SEGMENT_NICHE_TOO_LOW, segmentNumber, segment.getSegmentType(),
                            spec.applianceType(), slot.openingHeightMm(), spec.minOpeningHeightMm()));
                }
                if (spec.maxOpeningHeightMm() != null && slot.openingHeightMm() > spec.maxOpeningHeightMm()) {
                    errors.add(String.format(MSG_SEGMENT_NICHE_TOO_HIGH, segmentNumber, segment.getSegmentType(),
                            spec.applianceType(), slot.openingHeightMm(), spec.maxOpeningHeightMm()));
                }
                if (openingWidth < spec.minOpeningWidthMm()) {
                    errors.add(String.format(MSG_SEGMENT_NICHE_TOO_NARROW, segmentNumber, segment.getSegmentType(),
                            spec.applianceType(), openingWidth, spec.minOpeningWidthMm()));
                }
                if (spec.maxOpeningWidthMm() != null && openingWidth > spec.maxOpeningWidthMm()) {
                    errors.add(String.format(MSG_SEGMENT_NICHE_TOO_WIDE, segmentNumber, segment.getSegmentType(),
                            spec.applianceType(), openingWidth, spec.maxOpeningWidthMm()));
                }
            });
        }
    }

    private void validateSegment(SegmentRequest segment, int segmentNumber, int cabinetWidth, List<String> errors) {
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
            case DOOR -> validateDoorSegment(segment, segmentNumber, cabinetWidth, errors);
            case OPEN_SHELF -> validateOpenShelfSegment(segment, segmentNumber, errors);
            case OVEN -> validateApplianceSegment(segment, segmentNumber, segmentType.name(), FrontTypeEnum.OPEN,
                    errors);
            case MICROWAVE -> validateApplianceSegment(segment, segmentNumber, segmentType.name(), FrontTypeEnum.OPEN,
                    errors);
            case DISHWASHER -> validateApplianceSegment(segment, segmentNumber, segmentType.name(),
                    FrontTypeEnum.ONE_DOOR, errors);
            case FRIDGE_BUILT_IN -> rejectFridgeBuiltInSegment(segmentNumber, errors);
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

    private void validateDoorSegment(SegmentRequest segment, int segmentNumber, int cabinetWidth,
            List<String> errors) {
        // Validate shelf quantity if specified
        Integer shelfQuantity = segment.getShelfQuantity();
        if (shelfQuantity != null && (shelfQuantity < 0 || shelfQuantity > SHELF_Q_MAX)) {
            errors.add(String.format(MSG_SEGMENT_SHELF_QUANTITY,
                    segmentNumber, SHELF_Q_MAX, shelfQuantity));
        }

        // Validate front type for door segment
        FrontTypeEnum frontType = segment.getFrontType();
        if (frontType != null && frontType != FrontTypeEnum.ONE_DOOR && frontType != FrontTypeEnum.TWO_DOORS
                && frontType != FrontTypeEnum.UPWARDS && frontType != FrontTypeEnum.DOWNWARDS) {
            errors.add(String.format(MSG_SEGMENT_INVALID_FRONT_TYPE,
                    segmentNumber, "DOOR", frontType));
        }
        if (frontType == FrontTypeEnum.UPWARDS) {
            validateFlapSegment(segment, segmentNumber, errors);
        }
        if (frontType == FrontTypeEnum.DOWNWARDS) {
            validateDropDownFlapSegment(segment, segmentNumber, errors);
        }
        boolean singleDoor = frontType == null || frontType == FrontTypeEnum.ONE_DOOR;
        if (singleDoor && cabinetWidth > SINGLE_DOOR_WIDTH_MAX) {
            errors.add(String.format(MSG_SEGMENT_DOOR_TOO_WIDE, segmentNumber, cabinetWidth, SINGLE_DOOR_WIDTH_MAX));
        }
    }

    /**
     * Klapa do góry tylko w najwyższym segmencie (otwierana w górę zahaczyłaby o front powyżej) i tylko z podnośnikiem
     * dla pojedynczej klapy — front składany HF top wymaga dwóch skrzydeł, których segment słupka nie opisuje.
     */
    private void validateFlapSegment(SegmentRequest segment, int segmentNumber, List<String> errors) {
        if (segmentNumber != 1) {
            errors.add(String.format(MSG_SEGMENT_LIFT_NOT_TOP, segmentNumber));
        }
        LiftMechanismTypeEnum mechanism = segment.getLiftMechanismType();
        if (mechanism != null && mechanism.isFoldingFront()) {
            errors.add(String.format(MSG_SEGMENT_LIFT_MECHANISM_UNSUPPORTED, segmentNumber, mechanism));
        }
    }

    /**
     * Klapa w dół w dowolnym segmencie (otwiera się w dół, nie zahacza o front powyżej) — wyłącznie z siłownikami
     * odwróconymi GTV; brak podnośnika oznacza GTV.
     */
    private void validateDropDownFlapSegment(SegmentRequest segment, int segmentNumber, List<String> errors) {
        LiftMechanismTypeEnum mechanism = segment.getLiftMechanismType();
        if (mechanism != null && mechanism != LiftMechanismTypeEnum.GAS_GTV) {
            errors.add(String.format(MSG_SEGMENT_LIFT_MECHANISM_UNSUPPORTED, segmentNumber, mechanism));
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

    private void validateApplianceSegment(SegmentRequest segment, int segmentNumber, String segmentLabel,
            FrontTypeEnum expectedFrontType, List<String> errors) {
        Integer shelfQuantity = segment.getShelfQuantity();
        if (shelfQuantity != null && shelfQuantity != 0) {
            errors.add(String.format(MSG_SEGMENT_APPLIANCE_SHELVES, segmentNumber, segmentLabel, shelfQuantity));
        }

        if (segment.getDrawerRequest() != null) {
            errors.add(String.format(MSG_SEGMENT_DRAWER_NOT_ALLOWED, segmentNumber, segmentLabel));
        }

        FrontTypeEnum frontType = segment.getFrontType();
        if (expectedFrontType != null && frontType != null && frontType != expectedFrontType) {
            errors.add(String.format(MSG_SEGMENT_INVALID_FRONT_TYPE, segmentNumber, segmentLabel, frontType));
        }
    }

    /**
     * Odrzuca segment {@code FRIDGE_BUILT_IN} w szafce słupkowej. Sekcja lodówki w zabudowie jest wewnętrznym
     * artefaktem typu {@code BASE_FRIDGE} (generowanym automatycznie przez {@code BaseFridgeKitchenCabinetPreparer}
     * dla sekcji nad lodówką) i nie pojawia się w UI szafki słupkowej. Słupek nie ma własnej obsługi chłodzenia ani
     * dedykowanej konstrukcji korpusu lodówki, więc taki segment jest tu niedozwolony — użytkownik powinien wybrać
     * dedykowany typ „Lodówka w zabudowie" ({@code BASE_FRIDGE}).
     */
    private void rejectFridgeBuiltInSegment(int segmentNumber, List<String> errors) {
        errors.add(String.format(MSG_SEGMENT_FRIDGE_BUILT_IN_NOT_ALLOWED, segmentNumber));
    }

    private void validateVarnishedFront(CabinetRequest request, List<String> errors) {
        VarnishedFrontMaterialValidator.validate(request, errors);
    }
}
