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
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.board.structure.SegmentCalculator;
import pl.lucki.furniture_api.domain.cabinet.CabinetConstraints;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.ResolvedCabinetProfile;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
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
            CabinetTypeEnum.BOTTOM_ON_FLOOR);
    private static final Set<pl.lucki.furniture_api.domain.board.front.FrontTypeEnum> INSET_FRONT_TYPES = Set.of(
            pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.ONE_DOOR,
            pl.lucki.furniture_api.domain.board.front.FrontTypeEnum.TWO_DOORS,
            DRAWER);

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

        validateFrontMounting(request);
    }

    private void validateFrontMounting(CabinetRequest request) {
        ResolvedCabinetProfile profile = profileResolver.resolve(request);
        if (profile.frontMountingType() != FrontMountingTypeEnum.INSET) {
            return;
        }
        if (!INSET_CARCASS_TYPES.contains(profile.carcassType())) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.carcass.unsupported",
                    "INSET is supported only for STANDARD and BOTTOM_ON_FLOOR carcass profiles in stage F1");
        }
        if (SegmentCalculator.hasSegments(request)) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.segments.unsupported",
                    "INSET is not supported for segmented cabinets in iteration 1");
        }
        if (!INSET_FRONT_TYPES.contains(request.getFrontType())) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.front.type.unsupported",
                    "INSET supports only ONE_DOOR, TWO_DOORS and DRAWER in iteration 1");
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
        DrawerRequest drawer = request.getDrawerRequest();
        boolean customDetailsPresent = drawer != null
                && drawer.getDrawerFrontDetails() != null
                && !drawer.getDrawerFrontDetails().isEmpty();
        if (request.getDrawerLayoutType() == DrawerLayoutTypeEnum.CUSTOM || customDetailsPresent) {
            throw new BoardServiceException(
                    "ex.cabinet.front.mounting.drawer.custom.unsupported",
                    "CUSTOM drawer fronts are not supported for INSET in iteration 1");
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
