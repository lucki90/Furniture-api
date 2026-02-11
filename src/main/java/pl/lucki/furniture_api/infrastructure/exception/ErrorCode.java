package pl.lucki.furniture_api.infrastructure.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Unified error codes with translation keys.
 * All error messages should reference these codes for consistent i18n support.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ============ GENERAL ERRORS ============
    VALIDATION_ERROR("ERROR.VALIDATION", "Validation error"),
    NOT_FOUND_ERROR("ERROR.NOT_FOUND", "Not found"),
    CALCULATION_ERROR("ERROR.CALCULATION", "Calculation error"),
    TRANSLATION_ERROR("ERROR.TRANSLATION", "Translation error"),
    INTERNAL_ERROR("ERROR.INTERNAL", "Internal server error"),
    BAD_REQUEST_ERROR("ERROR.BAD_REQUEST", "Bad request"),
    ACCESS_DENIED("ERROR.ACCESS_DENIED", "Access denied"),

    // ============ VALIDATION MESSAGES ============
    VALIDATION_FAILED("ERROR.VALIDATION_FAILED", "Request validation failed"),
    CONSTRAINT_VALIDATION_FAILED("ERROR.CONSTRAINT_VALIDATION_FAILED", "Constraint validation failed"),

    // ============ JSON PARSING ERRORS ============
    JSON_MALFORMED("ERROR.JSON_MALFORMED", "Malformed JSON request"),
    JSON_INVALID_VALUE("ERROR.JSON_INVALID_VALUE", "Invalid value type in JSON request"),
    JSON_UNEXPECTED_CHAR("ERROR.JSON_UNEXPECTED_CHAR", "Malformed JSON: unexpected character"),
    JSON_INCOMPLETE("ERROR.JSON_INCOMPLETE", "Malformed JSON: incomplete request body"),
    JSON_MISSING_FIELD("ERROR.JSON_MISSING_FIELD", "Missing required field"),
    JSON_INVALID_FORMAT("ERROR.JSON_INVALID_FORMAT", "Invalid JSON request format"),

    // ============ UNEXPECTED ERROR ============
    UNEXPECTED_ERROR("ERROR.UNEXPECTED", "An unexpected error occurred"),

    // ============ RESOURCE NOT FOUND ============
    USER_NOT_FOUND("ERROR.USER_NOT_FOUND", "User not found"),
    PROJECT_NOT_FOUND("ERROR.PROJECT_NOT_FOUND", "Project not found"),
    MATERIAL_NOT_FOUND("ERROR.MATERIAL_NOT_FOUND", "Material not found"),
    COMPONENT_NOT_FOUND("ERROR.COMPONENT_NOT_FOUND", "Component not found"),
    PRICE_NOT_FOUND("ERROR.PRICE_NOT_FOUND", "Price not found"),
    CONFIG_NOT_FOUND("ERROR.CONFIG_NOT_FOUND", "Configuration not found"),
    DRAWER_SYSTEM_NOT_FOUND("ERROR.DRAWER_SYSTEM_NOT_FOUND", "Drawer system not found"),

    // ============ KITCHEN PROJECT ERRORS ============
    CABINET_EXCEEDS_WALL_WIDTH("ERROR.CABINET_EXCEEDS_WALL_WIDTH", "Cabinet exceeds wall width"),
    CABINET_EXCEEDS_WALL_HEIGHT("ERROR.CABINET_EXCEEDS_WALL_HEIGHT", "Cabinet exceeds wall height"),
    CABINETS_OVERLAP("ERROR.CABINETS_OVERLAP", "Cabinets overlap on the wall"),
    INVALID_CABINET_POSITION("ERROR.INVALID_CABINET_POSITION", "Invalid cabinet position"),
    KITCHEN_CABINET_TYPE_REQUIRED("ERROR.KITCHEN_CABINET_TYPE_REQUIRED", "Kitchen cabinet type is required"),
    PROJECT_ACCESS_DENIED("ERROR.PROJECT_ACCESS_DENIED", "You don't own this project"),

    // ============ DIMENSION VALIDATION ============
    DIMENSION_TOO_SMALL("ERROR.DIMENSION_TOO_SMALL", "Dimension is too small"),
    DIMENSION_TOO_LARGE("ERROR.DIMENSION_TOO_LARGE", "Dimension is too large"),
    DIMENSION_EXCEEDS_SHEET("ERROR.DIMENSION_EXCEEDS_SHEET", "Dimension exceeds maximum sheet size"),
    HEIGHT_EXCEEDS_MAX("ERROR.HEIGHT_EXCEEDS_MAX", "Height exceeds maximum allowed"),
    WIDTH_EXCEEDS_MAX("ERROR.WIDTH_EXCEEDS_MAX", "Width exceeds maximum allowed"),
    DEPTH_EXCEEDS_MAX("ERROR.DEPTH_EXCEEDS_MAX", "Depth exceeds maximum allowed"),

    // ============ CALCULATION ERRORS ============
    HINGE_CALCULATION_ERROR("ERROR.HINGE_CALCULATION", "Error calculating hinges"),
    LIFT_CALCULATION_ERROR("ERROR.LIFT_CALCULATION", "Error calculating gas lifts"),
    DRAWER_CALCULATION_ERROR("ERROR.DRAWER_CALCULATION", "Error calculating drawer"),
    BOARD_CALCULATION_ERROR("ERROR.BOARD_CALCULATION", "Error calculating board"),
    FRONT_CALCULATION_ERROR("ERROR.FRONT_CALCULATION", "Error calculating front"),
    PRICE_CALCULATION_ERROR("ERROR.PRICE_CALCULATION", "Error calculating price"),

    // ============ PRICE ERRORS ============
    PRICE_NOT_AVAILABLE("ERROR.PRICE_NOT_AVAILABLE", "Price not available for this configuration"),
    PRICE_ENTRY_MISSING("ERROR.PRICE_ENTRY_MISSING", "Price entry is missing");

    private final String translationKey;
    private final String defaultMessage;

    /**
     * Returns the translation key for this error code.
     */
    public String getKey() {
        return translationKey;
    }

    /**
     * Returns the default English message (used as fallback).
     */
    public String getDefault() {
        return defaultMessage;
    }
}
