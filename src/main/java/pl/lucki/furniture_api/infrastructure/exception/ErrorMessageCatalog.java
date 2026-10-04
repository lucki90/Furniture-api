package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Centrala fallbackowych komunikatow EN mapowanych po code. Frontend nadal powinien preferowac tlumaczenie po code, a
 * message traktowac jako fallback.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ErrorMessageCatalog {

    private static final String DEFAULT_VALIDATION_MESSAGE = "Validation failed.";
    private static final String DEFAULT_NOT_FOUND_MESSAGE = "Resource not found.";
    private static final String DEFAULT_AUTH_MESSAGE = "Authentication failed.";
    private static final String DEFAULT_CONFLICT_MESSAGE = "Request conflicts with current resource state.";
    private static final String DEFAULT_SERVER_MESSAGE = "Unexpected server error.";

    private static final Map<String, String> MESSAGES = Map.ofEntries(
            // --- validation (generic) ---
            Map.entry("ex.validation.failed", DEFAULT_VALIDATION_MESSAGE),
            Map.entry("ex.validation.error", DEFAULT_VALIDATION_MESSAGE),
            Map.entry("ex.field.required", "This field is required."),
            Map.entry("ex.field.not.blank", "This field cannot be blank."),
            Map.entry("ex.field.min", "Value is below minimum allowed."),
            Map.entry("ex.field.max", "Value exceeds maximum allowed."),
            Map.entry("ex.field.size", "Field size is out of allowed range."),
            Map.entry("ex.field.email.invalid", "Email format is invalid."),
            Map.entry("ex.board.variant.color.hex.invalid", "Color hex must be in #RRGGBB format."),
            Map.entry("ex.board.variant.color.code.blank", "Color code cannot be blank."),
            Map.entry("ex.component.variant.model.code.blank", "Model code cannot be blank."),
            // --- not found ---
            Map.entry("ex.resource.not.found", DEFAULT_NOT_FOUND_MESSAGE),
            Map.entry("ex.translation.not.found", "Translation key was not found."),
            // --- authentication ---
            Map.entry("ex.auth.duplicate.email", "Email is already in use."),
            Map.entry("ex.auth.invalid.credentials", "Invalid email or password."),
            Map.entry("ex.auth.account.deactivated", "Account is inactive."),
            Map.entry("ex.auth.invalid.refresh.token", "Invalid token."),
            Map.entry("ex.auth.user.not.found", "User not found."),
            Map.entry("ex.auth.not.authenticated", "Authentication is required."),
            Map.entry("ex.auth.board.variant.access.denied", "Access denied."),
            // --- access ---
            Map.entry("ex.access.denied", "You do not have permission to perform this action."),
            Map.entry("ex.project.access.denied", "You do not have access to this project."),
            // --- JSON ---
            Map.entry("ex.json.malformed", "Malformed JSON request."),
            Map.entry("ex.json.invalid.value", "JSON contains invalid value."),
            Map.entry("ex.json.unexpected.char", "JSON contains an unexpected character."),
            Map.entry("ex.json.incomplete", "JSON is incomplete."),
            Map.entry("ex.json.missing.field", "JSON is missing a required field."),
            Map.entry("ex.json.invalid.format", "JSON has invalid format."),
            // --- general HTTP ---
            Map.entry("ex.bad.request", "Invalid request."),
            Map.entry("ex.illegal.argument", "Invalid request argument."),
            Map.entry("ex.internal.error", DEFAULT_SERVER_MESSAGE),
            // --- files ---
            Map.entry("ex.file.type.not.allowed", "File content type is invalid."),
            Map.entry("ex.file.size.exceeds.limit", "File size exceeds allowed limit."),
            // --- calculation (generic) ---
            Map.entry("ex.calculation.error", "Calculation failed."),
            Map.entry("ex.calculation.failed", "Calculation failed."),
            Map.entry("ex.calculation.job.board.metadata.missing", "Board metadata is missing for job calculation."),
            Map.entry("ex.calculation.job.rectangle.too.large", "Board dimension exceeds maximum allowed size."),
            // --- calculation (drawers) ---
            Map.entry("ex.calculation.drawer.slide.depth.too.small",
                    "Drawer slide depth is too small. Increase cabinet depth or choose a different drawer system."),
            Map.entry("ex.calculation.drawer.slide.length.not.found",
                    "No drawer slide length available for given depth."),
            Map.entry("ex.calculation.drawer.back.height.too.small",
                    "Drawer back height is too small. Increase cabinet height."),
            Map.entry("ex.calculation.drawer.value.not.found", "Required drawer configuration value was not found."),
            Map.entry("ex.calculation.drawer.unsupported", "Unsupported drawer type."),
            // --- calculation (domain-specific) ---
            Map.entry("ex.board.calculation.error", "Board calculation failed."),
            Map.entry("ex.hinge.calculation.error", "Hinge calculation failed."),
            Map.entry("ex.lift.calculation.error", "Gas lift calculation failed."),
            Map.entry("ex.drawer.calculation.error", "Drawer calculation failed."),
            Map.entry("ex.front.calculation.error", "Front calculation failed."),
            Map.entry("ex.price.calculation.error", "Price calculation failed."),
            Map.entry("ex.job.price.lookup.failed", "Job price lookup failed."),
            // --- pricing ---
            Map.entry("ex.price.not.available", "Price is not available."),
            Map.entry("ex.price.entry.missing", "Price entry is missing from catalog."),
            Map.entry("ex.price.entry.unit.blank", "Unit cannot be blank."),
            Map.entry("ex.price.extraction.failed", "Failed to extract price."),
            Map.entry("ex.price.scraping.failed", "Price scraping failed."),
            // --- wall validation ---
            Map.entry("ex.wall.type.required", "Wall type is required."),
            Map.entry("ex.wall.width.min", "Wall width is below minimum allowed."),
            Map.entry("ex.wall.width.max", "Wall width exceeds maximum allowed."),
            Map.entry("ex.wall.height.min", "Wall height is below minimum allowed."),
            Map.entry("ex.wall.height.max", "Wall height exceeds maximum allowed."),
            Map.entry("ex.wall.connection.index.out.of.range", "Wall connection index is out of range."),
            Map.entry("ex.wall.connection.self.loop", "Wall cannot be connected to itself."),
            Map.entry("ex.wall.connection.duplicate", "Duplicate wall connection detected."),
            Map.entry("ex.wall.connection.incompatible.types",
                    "Wall connection type is incompatible with selected wall types."),
            Map.entry("ex.wall.connection.too.many", "Too many wall connections were provided for this project."),
            Map.entry("ex.wall.connection.wall.reused",
                    "One of the walls is reused in an invalid wall connection topology."),
            Map.entry("ex.layout.wall.required", "Wall configuration is required."),
            // --- cabinet validation ---
            Map.entry("ex.cabinet.type.required", "Cabinet type is required."),
            Map.entry("ex.cabinet.width.min", "Cabinet width is below minimum allowed."),
            Map.entry("ex.cabinet.width.max", "Cabinet width exceeds maximum allowed."),
            Map.entry("ex.cabinet.height.min", "Cabinet height is below minimum allowed."),
            Map.entry("ex.cabinet.height.max", "Cabinet height exceeds maximum allowed."),
            Map.entry("ex.cabinet.depth.min", "Cabinet depth is below minimum allowed."),
            Map.entry("ex.cabinet.depth.max", "Cabinet depth exceeds maximum allowed."),
            Map.entry("ex.cabinet.exceeds.wall.width", "Cabinet width exceeds available wall width."),
            Map.entry("ex.cabinet.exceeds.wall.height", "Cabinet height exceeds wall height."),
            Map.entry("ex.cabinets.overlap", "Cabinets overlap each other."),
            Map.entry("ex.cabinets.overlap.cross.wall", "Cabinets on two connected walls overlap in the corner."),
            Map.entry("ex.corner.cabinet.duplicate", "Two corner cabinets are placed in the same corner."),
            Map.entry("ex.cabinet.position.invalid", "Cabinet position is invalid."),
            Map.entry("ex.cabinet.id.required", "Cabinet ID is required."),
            Map.entry("ex.cabinet.front.mounting.legacy.conflict",
                    "Legacy INTERNAL type cannot be combined with overlay mounting."),
            Map.entry("ex.cabinet.front.mounting.carcass.unsupported",
                    "Inset mounting is not supported for this carcass profile."),
            Map.entry("ex.cabinet.front.mounting.segments.unsupported",
                    "This segment configuration is not supported for inset mounting."),
            Map.entry("ex.cabinet.front.mounting.front.type.unsupported",
                    "This front configuration is not supported for inset mounting."),
            Map.entry("ex.cabinet.front.mounting.lift.unsupported",
                    "This lift mechanism requires dedicated inset mounting blocks that are not part of the BOM."),
            Map.entry("ex.cabinet.front.mounting.extended.unsupported",
                    "An inset front cannot also be an extended front."),
            Map.entry("ex.cabinet.front.mounting.gap.too.small",
                    "The side-to-front gap for inset mounting must be at least 2 mm."),
            Map.entry("ex.cabinet.front.mounting.thickness.unsupported",
                    "An inset front must be between 16 and 20 mm thick."),
            Map.entry("ex.cabinet.front.mounting.drawer.custom.unsupported",
                    "Custom drawer-front heights are not yet supported for inset mounting."),
            Map.entry("ex.cabinet.front.dimension.not.positive",
                    "The inset-front dimension must remain positive after gaps and veneer correction."),
            // --- tall cabinet validation ---
            Map.entry("ex.tall.request.required", "Tall cabinet request is required."),
            Map.entry("ex.tall.height.range", "Tall cabinet height is out of allowed range."),
            Map.entry("ex.tall.width.range", "Tall cabinet width is out of allowed range."),
            Map.entry("ex.tall.depth.range", "Tall cabinet depth is out of allowed range."),
            Map.entry("ex.front.material.required", "Varnished front requires front material."),
            Map.entry("ex.front.type.downwards.segment.only",
                    "A drop-down flap is available only in a tall cabinet door segment."),
            Map.entry("ex.front.material.mdf.required", "Varnished front must use MDF material."),
            // --- drawer validation ---
            Map.entry("ex.drawer.model.required", "Drawer model is required."),
            Map.entry("ex.drawer.quantity.min", "Drawer quantity is below minimum allowed."),
            Map.entry("ex.drawer.quantity.max", "Drawer quantity exceeds maximum allowed."),
            Map.entry("ex.drawer.request.required", "Drawer configuration is required."),
            // --- cascade segment validation ---
            Map.entry("ex.cascade.segment.depth.min", "Cascade segment depth is below minimum allowed."),
            Map.entry("ex.cascade.segment.depth.max", "Cascade segment depth exceeds maximum allowed."),
            Map.entry("ex.cascade.segment.height.min", "Cascade segment height is below minimum allowed."),
            Map.entry("ex.cascade.segment.height.max", "Cascade segment height exceeds maximum allowed."),
            // --- segment validation ---
            Map.entry("ex.segment.height.min", "Segment height is below minimum allowed."),
            Map.entry("ex.segment.height.max", "Segment height exceeds maximum allowed."),
            Map.entry("ex.segment.type.required", "Segment type is required."),
            Map.entry("ex.segment.no.segments", "Tall cabinet requires at least one segment."),
            Map.entry("ex.segment.height.mismatch", "Sum of segment heights does not match cabinet height."),
            Map.entry("ex.segment.drawer.request.required", "Segment drawer configuration is required."),
            Map.entry("ex.segment.drawer.model.required", "Segment drawer model is required."),
            Map.entry("ex.segment.drawer.quantity", "Segment drawer quantity is out of allowed range."),
            Map.entry("ex.segment.shelf.quantity", "Segment shelf quantity is out of allowed range."),
            Map.entry("ex.segment.appliance.shelves", "Appliance segment cannot have shelves."),
            Map.entry("ex.segment.drawer.not.allowed", "Drawer configuration is not allowed for this segment."),
            Map.entry("ex.segment.invalid.front.type", "Segment front type is invalid."),
            Map.entry("ex.segment.fridge.built.in.not.allowed",
                    "Built-in fridge segment is not allowed in a tall cabinet."),
            Map.entry("ex.segment.oven.height.too.small", "Oven segment height is below required oven slot height."),
            Map.entry("ex.segment.appliance.niche.too.low", "Appliance niche is too low for the selected appliance."),
            Map.entry("ex.segment.appliance.niche.too.narrow",
                    "Tall cabinet is too narrow inside for the selected appliance."),
            Map.entry("ex.segment.door.too.wide", "Single door is too wide; use two doors."),
            Map.entry("ex.segment.appliance.niche.too.high", "Appliance niche is too high for the selected appliance."),
            Map.entry("ex.segment.appliance.niche.too.wide", "Tall cabinet is too wide inside for the selected appliance."),
            Map.entry("ex.segment.lift.not.top", "A lift-up flap is allowed only in the top segment."),
            Map.entry("ex.segment.lift.mechanism.unsupported", "This lift mechanism is not available in a segment."),
            // --- corner validation ---
            Map.entry("ex.corner.mechanism.required", "Corner cabinet mechanism is required."),
            // --- dimension validation ---
            Map.entry("ex.dimension.too.small", "Dimension is below minimum allowed."),
            Map.entry("ex.dimension.too.large", "Dimension exceeds maximum allowed."),
            Map.entry("ex.dimension.exceeds.sheet", "Dimension exceeds maximum board sheet size."),
            Map.entry("ex.dimension.height.exceeds.max", "Height exceeds maximum allowed."),
            Map.entry("ex.dimension.width.exceeds.max", "Width exceeds maximum allowed."),
            Map.entry("ex.dimension.depth.exceeds.max", "Depth exceeds maximum allowed."),
            // --- workspace ---
            Map.entry("ex.workspace.gap.too.small", "Workspace gap is below the minimum allowed value."),
            // --- gas lift / hinge ---
            Map.entry("ex.validation.sheet.size.mode.invalid", "Sheet size mode must be FULL, HALF or QUARTER."),
            Map.entry("ex.validation.gas.lift.width.out.of.range", "Gas lift width is out of allowed range."),
            Map.entry("ex.validation.gas.lift.height.out.of.range", "Gas lift height is out of allowed range."),
            Map.entry("ex.validation.gas.lift.not.found", "No gas lift matches the provided dimensions."),
            Map.entry("ex.validation.hinge.not.found", "No hinge configuration matches provided dimensions/weight."),
            // --- project ---
            Map.entry("ex.project.status.transition.invalid", "Invalid project status transition."),
            Map.entry("ex.project.offer.pdf.not.found", "No offer PDF has been saved for this project."),
            Map.entry("ex.project.version.not.found", "This version of the project was not found."),
            Map.entry("ex.project.version.conflict", "The project was saved elsewhere in the meantime."),
            Map.entry("ex.cabinet.preset.not.found", "Cabinet preset not found."),
            Map.entry("ex.cabinet.preset.system.readonly", "A built-in preset cannot be changed or deleted."),
            Map.entry("ex.offer.views.too.many", "The offer has too many project views."),
            Map.entry("ex.offer.view.invalid", "Project view is not a valid PNG image."),
            // --- user ---
            Map.entry("ex.user.role.invalid", "User role is invalid."),
            // --- material ---
            Map.entry("ex.material.density.not.configured", "Material density is not configured."),
            // --- upper above tall ---
            Map.entry("ex.upper.above.tall.overlap",
                    "Upper cabinet overlaps the tall cabinet below it. Adjust position or reduce height."),
            Map.entry("ex.upper.above.tall.exceeds.ceiling",
                    "Upper cabinet above tall cabinet exceeds the wall ceiling. Reduce height or gap."),
            Map.entry("ex.upper.above.tall.gap.too.small",
                    "Upper cabinet is too close to the tall cabinet below it. The actual gap is smaller than the required minimum."),
            Map.entry("ex.upper.above.blocked",
                    "Upper cabinet placement is blocked above this element. Move the upper cabinet beside it."),
            // --- island validation / warnings ---
            Map.entry("ex.island.width.min", "Island width is below minimum allowed."),
            Map.entry("ex.island.width.max", "Island width exceeds maximum allowed."),
            Map.entry("ex.island.depth.min", "Island depth is below minimum allowed."),
            Map.entry("ex.island.depth.min.oneSided", "One-sided island depth is below minimum allowed."),
            Map.entry("ex.island.depth.min.twoSided", "Two-sided island depth is below minimum allowed."),
            Map.entry("ex.island.depth.max", "Island depth exceeds maximum allowed."),
            Map.entry("ex.island.height.min", "Island height is below minimum allowed."),
            Map.entry("ex.island.height.max", "Island height exceeds maximum allowed."),
            Map.entry("ex.island.sides.depthExceedsIsland",
                    "Front + back cabinet depths exceed island depth — cabinets would overlap."),
            Map.entry("ex.island.adjacent.invalid",
                    "Island adjacent-to-wall side is invalid for the given wall configuration."),
            Map.entry("ex.cabinetSide.invalidForWallType",
                    "Cabinet side FRONT/BACK can only be used on an island wall."),
            Map.entry("ex.wallType.upperNotAllowed.island",
                    "Upper cabinets are not allowed on kitchen islands."),
            Map.entry("warning.island.sink.plumbing",
                    "Island with sink requires planning plumbing and drain routing."),
            Map.entry("warning.island.cooktop.hood",
                    "Island cooktop requires planning hood and ventilation routing."),
            Map.entry("warning.island.dishwasher.plumbing",
                    "Island dishwasher requires planning water and drain routing."),
            Map.entry("warning.island.clearance.insufficient",
                    "Island clearance to surrounding walls is below the recommended minimum."),
            Map.entry("warning.corner.cabinet.not.at.corner", "Corner cabinet is not placed at a wall end."),
            Map.entry("warning.corner.blind.part.too.short",
                    "Blind part of the corner cabinet is shorter than the neighbouring cabinet needs."),
            Map.entry("warning.corner.blind.uncovered",
                    "No cabinet of the neighbouring wall covers the blind part of the corner cabinet."),
            Map.entry("warning.corner.front.blocked",
                    "Cabinet front is blocked by a cabinet of the neighbouring wall."),
            Map.entry("warning.corner.clearance.too.small",
                    "Cabinet of the neighbouring wall stands closer than the corner clearance."),
            Map.entry("warning.corner.handedness.mismatch",
                    "Corner mechanism handedness does not match the corner side."),
            Map.entry("warning.countertop.joint.material.mismatch",
                    "Countertops joined in the corner differ in material, thickness or colour."),
            Map.entry("warning.countertop.joint.depth.mismatch",
                    "45 degree mitre joint with different countertop depths."),
            // --- cabinet anchor gap ---
            Map.entry("cabinet.gapFromAnchorMm.min", "Gap from anchor cannot be negative."),
            Map.entry("cabinet.gapFromAnchorMm.max", "Gap from anchor cannot exceed 500mm.")
    );

    public static String resolve(String code) {
        if (code == null || code.isBlank()) {
            return DEFAULT_SERVER_MESSAGE;
        }

        String normalizedCode = ErrorCodeNormalizer.normalize(code);
        String predefined = MESSAGES.get(normalizedCode);
        if (predefined != null) {
            return predefined;
        }

        if (normalizedCode.startsWith("ex.auth.")) {
            return DEFAULT_AUTH_MESSAGE;
        }
        if (normalizedCode.startsWith("ex.json.")
                || normalizedCode.startsWith("ex.field.")
                || normalizedCode.startsWith("ex.validation.")) {
            return DEFAULT_VALIDATION_MESSAGE;
        }
        if (normalizedCode.endsWith(".not.found")) {
            return DEFAULT_NOT_FOUND_MESSAGE;
        }
        if (normalizedCode.contains("duplicate") || normalizedCode.contains("taken") || normalizedCode.contains(
                "conflict")) {
            return DEFAULT_CONFLICT_MESSAGE;
        }

        return DEFAULT_SERVER_MESSAGE;
    }
}

