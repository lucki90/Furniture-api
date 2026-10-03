package pl.lucki.furniture_api.domain.board.validation;

import static pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.DRAWER;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.SegmentTypeEnum;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.structure.SegmentCalculator;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.ResolvedCabinetProfile;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;

/**
 * Validates CabinetRequest before board calculations. Collects all validation errors and throws a single exception with
 * all issues.
 */
@Slf4j
@Component
public class CabinetRequestValidator {

    private static final int MIN_DIMENSION = CabinetConstraints.HEIGHT_MIN;
    private static final int MAX_SHELF_QUANTITY = CabinetConstraints.SHELF_QUANTITY_MAX;
    private static final int MAX_DRAWER_QUANTITY = CabinetConstraints.DRAWER_QUANTITY_MAX;
    private static final int MIN_INSET_SIDE_GAP_MM = 2;
    private static final int MIN_INSET_FRONT_THICKNESS_MM = 16;
    private static final int MAX_INSET_FRONT_THICKNESS_MM = 20;
    private static final Set<CabinetTypeEnum> INSET_CARCASS_TYPES = Set.of(
            CabinetTypeEnum.STANDARD,
            CabinetTypeEnum.BOTTOM_ON_FLOOR,
            CabinetTypeEnum.SINK,
            CabinetTypeEnum.SINK_ON_FLOOR,
            CabinetTypeEnum.CARGO,
            CabinetTypeEnum.BASE_OVEN);
    private static final Set<FrontTypeEnum> SIMPLE_INSET_FRONT_TYPES = Set.of(
            FrontTypeEnum.ONE_DOOR,
            FrontTypeEnum.TWO_DOORS,
            DRAWER);
    private static final Set<FrontTypeEnum> SINK_INSET_FRONT_TYPES = Set.of(
            FrontTypeEnum.ONE_DOOR,
            FrontTypeEnum.TWO_DOORS,
            FrontTypeEnum.SINK_ONE_DOOR,
            FrontTypeEnum.SINK_TWO_DOORS);

    private final CabinetCalculationProfileResolver profileResolver;

    public CabinetRequestValidator() {
        this(new CabinetCalculationProfileResolver());
    }

    @Autowired
    public CabinetRequestValidator(CabinetCalculationProfileResolver profileResolver) {
        this.profileResolver = profileResolver;
    }

    /**
     * Validates the cabinet request and throws an exception if validation fails.
     *
     * @param request the request to validate
     * @throws BoardServiceException if validation fails
     */
    public void validate(CabinetRequest request) {
        Objects.requireNonNull(request, "CabinetRequest cannot be null");

        List<String> errors = new ArrayList<>();

        validateBasicFields(request, errors);
        validateDimensions(request, errors);
        validateMaterialRequest(request.getMaterialRequest(), errors);
        validateShelfQuantity(request.getShelfQuantity(), errors);
        validateDrawerRequest(request, errors);

        if (!errors.isEmpty()) {
            String errorMessage = String.join("; ", errors);
            log.warn("Validation failed for CabinetRequest: {}", errorMessage);
            throw new BoardServiceException("ex.validation.failed", "Validation failed: " + errorMessage);
        }

        validateSegmentOnlyFrontType(request);
        validateFrontMounting(request);
    }

    /**
     * Klapa w dół jest okuciem segmentu słupka; front całej szafki nie ma dla niej doboru okuć.
     */
    private void validateSegmentOnlyFrontType(CabinetRequest request) {
        if (request.getFrontType() == FrontTypeEnum.DOWNWARDS) {
            throw new BoardServiceException(
                    "ex.front.type.downwards.segment.only",
                    "DOWNWARDS front is supported only in a tall cabinet DOOR segment");
        }
    }

    private void validateFrontMounting(CabinetRequest request) {
        ResolvedCabinetProfile profile = profileResolver.resolve(request);
        if (profile.frontMountingType() != FrontMountingTypeEnum.INSET) {
            return;
        }
        if (!INSET_CARCASS_TYPES.contains(profile.carcassType())) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.carcass.unsupported",
                    "INSET is not supported for carcass profile: " + profile.carcassType());
        }
        if (SegmentCalculator.hasSegments(request)) {
            validateInsetSegments(request, profile.carcassType());
        } else if (!supportsInsetFront(request, profile.carcassType())) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.front.type.unsupported",
                    "INSET is not supported for front " + request.getFrontType()
                            + " and carcass " + profile.carcassType());
        }
        if (request.isFrontExtended()) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.extended.unsupported",
                    "Extended front cannot be combined with INSET mounting");
        }
        validateInsetGap(request);
        validateInsetFrontThickness(request);
        validateInsetDrawerLayout(request);
    }

    private boolean supportsInsetFront(CabinetRequest request, CabinetTypeEnum carcassType) {
        FrontTypeEnum frontType = request.getFrontType();
        return switch (carcassType) {
            case STANDARD -> SIMPLE_INSET_FRONT_TYPES.contains(frontType) || supportsInsetLift(request);
            case BOTTOM_ON_FLOOR -> SIMPLE_INSET_FRONT_TYPES.contains(frontType);
            case SINK, SINK_ON_FLOOR -> SINK_INSET_FRONT_TYPES.contains(frontType);
            case CARGO -> frontType == FrontTypeEnum.ONE_DOOR || frontType == FrontTypeEnum.CARGO_DRAWERS;
            case BASE_OVEN -> supportsInsetOvenLowerSection(request, frontType);
            default -> false;
        };
    }

    private boolean supportsInsetLift(CabinetRequest request) {
        if (request.getFrontType() != FrontTypeEnum.UPWARDS) {
            return false;
        }
        LiftMechanismTypeEnum mechanism = request.getLiftMechanismType() != null
                ? request.getLiftMechanismType()
                : LiftMechanismTypeEnum.defaultMechanism();
        if (mechanism != LiftMechanismTypeEnum.GAS_GTV) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.lift.unsupported",
                    "INSET lift-up fronts currently support GAS_GTV only; mechanism requires dedicated inset blocks: "
                            + mechanism);
        }
        return true;
    }

    private boolean supportsInsetOvenLowerSection(CabinetRequest request, FrontTypeEnum frontType) {
        OvenLowerSectionTypeEnum sectionType = request.getOvenLowerSectionType();
        if (sectionType == OvenLowerSectionTypeEnum.LOW_DRAWER) {
            return frontType == FrontTypeEnum.OPEN;
        }
        if (sectionType == OvenLowerSectionTypeEnum.HINGED_DOOR) {
            return frontType == FrontTypeEnum.ONE_DOOR;
        }
        return false;
    }

    private void validateInsetSegments(CabinetRequest request, CabinetTypeEnum carcassType) {
        if (carcassType != CabinetTypeEnum.STANDARD) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.segments.unsupported",
                    "INSET segments require a STANDARD carcass profile");
        }
        for (SegmentRequest segment : request.getSegments()) {
            if (segment.getSegmentType() == SegmentTypeEnum.DOOR
                    && segment.getFrontType() != FrontTypeEnum.ONE_DOOR
                    && segment.getFrontType() != FrontTypeEnum.TWO_DOORS) {
                throw unsupportedInsetSegment(segment);
            }
            if (segment.getSegmentType() == SegmentTypeEnum.DRAWER) {
                if (segment.getFrontType() != FrontTypeEnum.DRAWER) {
                    throw unsupportedInsetSegment(segment);
                }
                validateInsetDrawerLayout(segment.getDrawerRequest());
            }
        }
    }

    private BoardServiceException unsupportedInsetSegment(SegmentRequest segment) {
        return new BoardServiceException(
                "ex.cabinet.front.mounting.segments.unsupported",
                "Unsupported INSET segment front at orderIndex=" + segment.getOrderIndex()
                        + ": segmentType=" + segment.getSegmentType()
                        + ", frontType=" + segment.getFrontType());
    }

    private void validateInsetGap(CabinetRequest request) {
        UserDimensionSettings settings = request.getDimensionSettings() != null
                ? request.getDimensionSettings()
                : UserDimensionSettings.defaults();
        if (settings.getSpaceBetweenSideAndFrontMm() < MIN_INSET_SIDE_GAP_MM) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.gap.too.small",
                    "INSET side gap must be at least " + MIN_INSET_SIDE_GAP_MM + " mm");
        }
    }

    private void validateInsetFrontThickness(CabinetRequest request) {
        MaterialRequest material = request.getMaterialRequest();
        if (material == null) {
            return;
        }
        int thickness = material.getFrontBoardThickness();
        if (thickness < MIN_INSET_FRONT_THICKNESS_MM || thickness > MAX_INSET_FRONT_THICKNESS_MM) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.thickness.unsupported",
                    "INSET front thickness must be between 16 and 20 mm in iteration 1");
        }
    }

    private void validateInsetDrawerLayout(CabinetRequest request) {
        validateInsetDrawerLayout(request.getDrawerRequest());
        if (request.getDrawerLayoutType() == DrawerLayoutTypeEnum.CUSTOM) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.drawer.custom.unsupported",
                    "CUSTOM drawer fronts are not supported for INSET");
        }
    }

    private void validateInsetDrawerLayout(DrawerRequest drawer) {
        boolean customDetailsPresent = drawer != null
                && drawer.getDrawerFrontDetails() != null
                && !drawer.getDrawerFrontDetails().isEmpty();
        if (customDetailsPresent) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.drawer.custom.unsupported",
                    "CUSTOM drawer fronts are not supported for INSET");
        }
    }

    private void validateBasicFields(CabinetRequest request, List<String> errors) {
        if (request.getCabinetType() == null) {
            errors.add("CabinetType is required");
        }
        // Dla szafek z segmentami frontType jest null - fronty są definiowane per segment
        if (request.getFrontType() == null && !SegmentCalculator.hasSegments(request)) {
            errors.add("FrontType is required");
        }
        // Walidacja segmentów jeśli są obecne
        validateSegments(request, errors);
    }

    private void validateSegments(CabinetRequest request, List<String> errors) {
        List<SegmentRequest> segments = request.getSegments();
        if (segments == null || segments.isEmpty()) {
            return; // Brak segmentów - standardowa szafka
        }

        // Każdy segment musi mieć typ i wysokość
        for (int i = 0; i < segments.size(); i++) {
            SegmentRequest segment = segments.get(i);
            if (segment.getSegmentType() == null) {
                errors.add(String.format("Segment %d: segmentType is required", i));
            }
            if (segment.getHeight() < MIN_DIMENSION) {
                errors.add(String.format("Segment %d: height must be at least %d mm", i, MIN_DIMENSION));
            }
        }
    }

    private void validateDimensions(CabinetRequest request, List<String> errors) {
        validateDimension("Width", request.getWidth(), CabinetConstraints.WIDTH_MIN, CabinetConstraints.WIDTH_MAX,
                errors);
        validateDimension("Height", request.getHeight(), CabinetConstraints.HEIGHT_MIN, CabinetConstraints.HEIGHT_MAX,
                errors);
        validateDimension("Depth", request.getDepth(), CabinetConstraints.DEPTH_MIN, CabinetConstraints.DEPTH_MAX,
                errors);
    }

    private void validateDimension(String name, int value, int minValue, int maxValue, List<String> errors) {
        if (value < minValue) {
            errors.add(String.format("%s must be at least %d mm (was %d)", name, minValue, value));
        }
        if (value > maxValue) {
            errors.add(String.format("%s must be at most %d mm (was %d)", name, maxValue, value));
        }
    }

    private void validateMaterialRequest(MaterialRequest material, List<String> errors) {
        if (material == null) {
            errors.add("MaterialRequest is required");
            return;
        }
        if (material.getBoxMaterial() == null) {
            errors.add("Box material is required");
        }
        if (material.getFrontMaterial() == null) {
            errors.add("Front material is required");
        }
        if (material.getBoxBoardThickness() <= 0) {
            errors.add("Box board thickness must be positive");
        }
        if (material.getFrontBoardThickness() <= 0) {
            errors.add("Front board thickness must be positive");
        }
    }

    private void validateShelfQuantity(int shelfQuantity, List<String> errors) {
        if (shelfQuantity < 0) {
            errors.add("Shelf quantity cannot be negative");
        }
        if (shelfQuantity > MAX_SHELF_QUANTITY) {
            errors.add(String.format("Shelf quantity cannot exceed %d (was %d)", MAX_SHELF_QUANTITY, shelfQuantity));
        }
    }

    private void validateDrawerRequest(CabinetRequest request, List<String> errors) {
        DrawerRequest drawerRequest = request.getDrawerRequest();
        if (drawerRequest == null) {
            return;
        }

        int drawerQuantity = drawerRequest.getDrawerQuantity();
        if (drawerQuantity < 1 && DRAWER.equals(request.getFrontType())) {
            errors.add("Drawer quantity has to be at least 1 when front type is DRAWER");
        }
        if (drawerQuantity > MAX_DRAWER_QUANTITY) {
            errors.add(String.format("Drawer quantity cannot exceed %d (was %d)", MAX_DRAWER_QUANTITY, drawerQuantity));
        }

        validateDrawerFrontDetailCount(drawerRequest, errors);
        validateDrawerFrontDetails(drawerRequest.getDrawerFrontDetails(), errors);
    }

    private void validateDrawerFrontDetailCount(DrawerRequest drawerRequest, List<String> errors) {
        List<DrawerFrontDetail> frontDetails = drawerRequest.getDrawerFrontDetails();
        if (frontDetails == null || frontDetails.isEmpty()) {
            return;
        }

        int drawerQuantity = drawerRequest.getDrawerQuantity();
        if (drawerQuantity != frontDetails.size()) {
            errors.add(String.format(
                    "Drawer front details count must match drawer quantity (quantity=%d, details=%d)",
                    drawerQuantity,
                    frontDetails.size()));
        }
    }

    private void validateDrawerFrontDetails(List<DrawerFrontDetail> frontDetails, List<String> errors) {
        if (frontDetails == null || frontDetails.isEmpty()) {
            return;
        }

        for (int i = 0; i < frontDetails.size(); i++) {
            DrawerFrontDetail detail = frontDetails.get(i);
            if (detail == null) {
                errors.add(String.format("DrawerFrontDetail at index %d cannot be null", i));
                continue;
            }
            int height = detail.getHeight();
            if (height < MIN_DIMENSION) {
                errors.add(String.format("Drawer front height at index %d must be at least %d mm (was %d)",
                        i, MIN_DIMENSION, height));
            }
            if (height > CabinetConstraints.HEIGHT_MAX) {
                errors.add(String.format("Drawer front height at index %d must be at most %d mm (was %d)",
                        i, CabinetConstraints.HEIGHT_MAX, height));
            }
        }
    }
}
