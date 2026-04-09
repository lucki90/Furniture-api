package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Zunifikowane kody błędów dla API.
 * <p>
 * Kody są przekazywane do frontendu, który sam tłumaczy je na odpowiedni język. Format kodu: kategoria.element.typ (np.
 * "wall.height.min")
 * <p>
 * Tłumaczenia są przechowywane w tabeli 'translation' z kluczem = kod błędu.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ============ OGÓLNE BŁĘDY (tytuły) ============
    VALIDATION_ERROR("validation.error"),
    NOT_FOUND("not.found"),
    INTERNAL_ERROR("internal.error"),
    BAD_REQUEST("bad.request"),
    AUTHENTICATION_REQUIRED("authentication.required"),
    ACCESS_DENIED("access.denied"),
    CALCULATION_ERROR("calculation.error"),

    // ============ WALIDACJA - ŚCIANY ============
    WALL_TYPE_REQUIRED("wall.type.required"),
    WALL_WIDTH_MIN("wall.width.min"),
    WALL_WIDTH_MAX("wall.width.max"),
    WALL_HEIGHT_MIN("wall.height.min"),
    WALL_HEIGHT_MAX("wall.height.max"),

    // ============ WALIDACJA - SZAFKI ============
    CABINET_TYPE_REQUIRED("cabinet.type.required"),
    CABINET_WIDTH_MIN("cabinet.width.min"),
    CABINET_WIDTH_MAX("cabinet.width.max"),
    CABINET_HEIGHT_MIN("cabinet.height.min"),
    CABINET_HEIGHT_MAX("cabinet.height.max"),
    CABINET_DEPTH_MIN("cabinet.depth.min"),
    CABINET_DEPTH_MAX("cabinet.depth.max"),
    CABINET_EXCEEDS_WALL_WIDTH("cabinet.exceeds.wall.width"),
    CABINET_EXCEEDS_WALL_HEIGHT("cabinet.exceeds.wall.height"),
    CABINETS_OVERLAP("cabinets.overlap"),
    INVALID_CABINET_POSITION("cabinet.position.invalid"),

    // ============ WALIDACJA - OGÓLNE POLA ============
    FIELD_REQUIRED("field.required"),
    FIELD_NOT_BLANK("field.not.blank"),
    FIELD_MIN("field.min"),
    FIELD_MAX("field.max"),
    FIELD_SIZE("field.size"),
    FIELD_EMAIL_INVALID("field.email.invalid"),

    // ============ BŁĘDY JSON ============
    JSON_MALFORMED("json.malformed"),
    JSON_INVALID_VALUE("json.invalid.value"),
    JSON_UNEXPECTED_CHAR("json.unexpected.char"),
    JSON_INCOMPLETE("json.incomplete"),
    JSON_MISSING_FIELD("json.missing.field"),
    JSON_INVALID_FORMAT("json.invalid.format"),

    // ============ ZASOBY NIE ZNALEZIONE ============
    USER_NOT_FOUND("user.not.found"),
    PROJECT_NOT_FOUND("project.not.found"),
    MATERIAL_NOT_FOUND("material.not.found"),
    COMPONENT_NOT_FOUND("component.not.found"),
    PRICE_NOT_FOUND("price.not.found"),
    CONFIG_NOT_FOUND("config.not.found"),
    DRAWER_SYSTEM_NOT_FOUND("drawer.system.not.found"),
    TRANSLATION_NOT_FOUND("translation.not.found"),

    // ============ BŁĘDY OBLICZEŃ ============
    HINGE_CALCULATION_ERROR("hinge.calculation.error"),
    LIFT_CALCULATION_ERROR("lift.calculation.error"),
    DRAWER_CALCULATION_ERROR("drawer.calculation.error"),
    BOARD_CALCULATION_ERROR("board.calculation.error"),
    FRONT_CALCULATION_ERROR("front.calculation.error"),
    PRICE_CALCULATION_ERROR("price.calculation.error"),

    // ============ BŁĘDY CEN ============
    PRICE_NOT_AVAILABLE("price.not.available"),
    PRICE_ENTRY_MISSING("price.entry.missing"),

    // ============ WYMIARY ============
    DIMENSION_TOO_SMALL("dimension.too.small"),
    DIMENSION_TOO_LARGE("dimension.too.large"),
    DIMENSION_EXCEEDS_SHEET("dimension.exceeds.sheet"),
    HEIGHT_EXCEEDS_MAX("dimension.height.exceeds.max"),
    WIDTH_EXCEEDS_MAX("dimension.width.exceeds.max"),
    DEPTH_EXCEEDS_MAX("dimension.depth.exceeds.max"),

    // ============ DOSTĘP ============
    PROJECT_ACCESS_DENIED("project.access.denied"),

    // ============ PLIKI (upload/import) ============
    FILE_SIZE_EXCEEDS_LIMIT("file.size.exceeds.limit"),
    FILE_TYPE_NOT_ALLOWED("file.type.not.allowed"),

    // ============ AUTENTYKACJA ============
    AUTH_DUPLICATE_EMAIL("auth.duplicate.email"),
    AUTH_INVALID_CREDENTIALS("auth.invalid.credentials"),
    AUTH_ACCOUNT_DEACTIVATED("auth.account.deactivated"),
    AUTH_INVALID_REFRESH_TOKEN("auth.invalid.refresh.token"),
    AUTH_USER_NOT_FOUND("auth.user.not.found");

    /**
     * Kod błędu używany jako klucz tłumaczenia. Format: kategoria.element.typ (np. "wall.height.min")
     */
    private final String code;

    /**
     * Tworzy FieldErrorDetail bez pola (dla błędów globalnych).
     */
    public FieldErrorDetail toError() {
        return FieldErrorDetail.builder()
                .code(this.code)
                .build();
    }

    /**
     * Tworzy FieldErrorDetail z nazwą pola.
     */
    public FieldErrorDetail toError(String field) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(this.code)
                .build();
    }

    /**
     * Tworzy FieldErrorDetail z nazwą pola i jednym argumentem.
     */
    public FieldErrorDetail toError(String field, String argName, Object argValue) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(this.code)
                .arguments(Map.of(argName, argValue))
                .build();
    }

    /**
     * Tworzy FieldErrorDetail z nazwą pola i wieloma argumentami.
     */
    public FieldErrorDetail toError(String field, Map<String, Object> arguments) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(this.code)
                .arguments(arguments)
                .build();
    }

    /**
     * Tworzy FieldErrorDetail bez pola ale z argumentami.
     */
    public FieldErrorDetail toErrorWithArgs(Map<String, Object> arguments) {
        return FieldErrorDetail.builder()
                .code(this.code)
                .arguments(arguments)
                .build();
    }

    /**
     * Tworzy FieldErrorDetail bez pola ale z jednym argumentem.
     */
    public FieldErrorDetail toErrorWithArgs(String argName, Object argValue) {
        return FieldErrorDetail.builder()
                .code(this.code)
                .arguments(Map.of(argName, argValue))
                .build();
    }

    @Override
    public String toString() {
        return this.code;
    }
}
