package pl.lucki.furniture_api.infrastructure.exception;

import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Zunifikowane kody błędów dla API.
 * <p>
 * Kody są przekazywane do frontendu, który sam tłumaczy je na odpowiedni język. Format kodu: ex.kategoria.element.typ
 * (np. "ex.wall.height.min")
 * <p>
 * Tłumaczenia są przechowywane w tabeli 'translation' z kluczem = kod błędu.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ============ OGÓLNE BŁĘDY (tytuły) ============
    VALIDATION_ERROR("ex.validation.error"),
    NOT_FOUND("ex.not.found"),
    INTERNAL_ERROR("ex.internal.error"),
    BAD_REQUEST("ex.bad.request"),
    AUTHENTICATION_REQUIRED("ex.authentication.required"),
    ACCESS_DENIED("ex.access.denied"),
    CALCULATION_ERROR("ex.calculation.error"),

    // ============ WALIDACJA - ŚCIANY ============
    WALL_TYPE_REQUIRED("ex.wall.type.required"),
    WALL_WIDTH_MIN("ex.wall.width.min"),
    WALL_WIDTH_MAX("ex.wall.width.max"),
    WALL_HEIGHT_MIN("ex.wall.height.min"),
    WALL_HEIGHT_MAX("ex.wall.height.max"),

    // ============ WALIDACJA - SZAFKI ============
    CABINET_TYPE_REQUIRED("ex.cabinet.type.required"),
    CABINET_WIDTH_MIN("ex.cabinet.width.min"),
    CABINET_WIDTH_MAX("ex.cabinet.width.max"),
    CABINET_HEIGHT_MIN("ex.cabinet.height.min"),
    CABINET_HEIGHT_MAX("ex.cabinet.height.max"),
    CABINET_DEPTH_MIN("ex.cabinet.depth.min"),
    CABINET_DEPTH_MAX("ex.cabinet.depth.max"),
    CABINET_EXCEEDS_WALL_WIDTH("ex.cabinet.exceeds.wall.width"),
    CABINET_EXCEEDS_WALL_HEIGHT("ex.cabinet.exceeds.wall.height"),
    CABINETS_OVERLAP("ex.cabinets.overlap"),
    INVALID_CABINET_POSITION("ex.cabinet.position.invalid"),

    // ============ WALIDACJA - OGÓLNE POLA ============
    FIELD_REQUIRED("ex.field.required"),
    FIELD_NOT_BLANK("ex.field.not.blank"),
    FIELD_MIN("ex.field.min"),
    FIELD_MAX("ex.field.max"),
    FIELD_SIZE("ex.field.size"),
    FIELD_EMAIL_INVALID("ex.field.email.invalid"),

    // ============ BŁĘDY JSON ============
    JSON_MALFORMED("ex.json.malformed"),
    JSON_INVALID_VALUE("ex.json.invalid.value"),
    JSON_UNEXPECTED_CHAR("ex.json.unexpected.char"),
    JSON_INCOMPLETE("ex.json.incomplete"),
    JSON_MISSING_FIELD("ex.json.missing.field"),
    JSON_INVALID_FORMAT("ex.json.invalid.format"),

    // ============ ZASOBY NIE ZNALEZIONE ============
    USER_NOT_FOUND("ex.user.not.found"),
    PROJECT_NOT_FOUND("ex.project.not.found"),
    MATERIAL_NOT_FOUND("ex.material.not.found"),
    COMPONENT_NOT_FOUND("ex.component.not.found"),
    PRICE_NOT_FOUND("ex.price.not.found"),
    CONFIG_NOT_FOUND("ex.config.not.found"),
    DRAWER_SYSTEM_NOT_FOUND("ex.drawer.system.not.found"),
    TRANSLATION_NOT_FOUND("ex.translation.not.found"),

    // ============ BŁĘDY OBLICZEŃ ============
    HINGE_CALCULATION_ERROR("ex.hinge.calculation.error"),
    LIFT_CALCULATION_ERROR("ex.lift.calculation.error"),
    DRAWER_CALCULATION_ERROR("ex.drawer.calculation.error"),
    BOARD_CALCULATION_ERROR("ex.board.calculation.error"),
    FRONT_CALCULATION_ERROR("ex.front.calculation.error"),
    PRICE_CALCULATION_ERROR("ex.price.calculation.error"),

    // ============ BŁĘDY CEN ============
    PRICE_NOT_AVAILABLE("ex.price.not.available"),
    PRICE_ENTRY_MISSING("ex.price.entry.missing"),

    // ============ WYMIARY ============
    DIMENSION_TOO_SMALL("ex.dimension.too.small"),
    DIMENSION_TOO_LARGE("ex.dimension.too.large"),
    DIMENSION_EXCEEDS_SHEET("ex.dimension.exceeds.sheet"),
    HEIGHT_EXCEEDS_MAX("ex.dimension.height.exceeds.max"),
    WIDTH_EXCEEDS_MAX("ex.dimension.width.exceeds.max"),
    DEPTH_EXCEEDS_MAX("ex.dimension.depth.exceeds.max"),

    // ============ DOSTĘP ============
    PROJECT_ACCESS_DENIED("ex.project.access.denied"),

    // ============ PLIKI (upload/import) ============
    FILE_SIZE_EXCEEDS_LIMIT("ex.file.size.exceeds.limit"),
    FILE_TYPE_NOT_ALLOWED("ex.file.type.not.allowed"),

    // ============ AUTENTYKACJA ============
    AUTH_DUPLICATE_EMAIL("ex.auth.duplicate.email"),
    AUTH_INVALID_CREDENTIALS("ex.auth.invalid.credentials"),
    AUTH_ACCOUNT_DEACTIVATED("ex.auth.account.deactivated"),
    AUTH_INVALID_REFRESH_TOKEN("ex.auth.invalid.refresh.token"),
    AUTH_USER_NOT_FOUND("ex.auth.user.not.found");

    /**
     * Kod błędu używany jako klucz tłumaczenia. Format: ex.kategoria.element.typ (np. "ex.wall.height.min")
     */
    private final String code;

    /**
     * Tworzy FieldErrorDetail bez pola (dla błędów globalnych).
     */
    public FieldErrorDetail toError() {
        return FieldErrorDetail.builder()
                .code(this.code)
                .message(ErrorMessageCatalog.resolve(this.code))
                .build();
    }

    /**
     * Tworzy FieldErrorDetail z nazwą pola.
     */
    public FieldErrorDetail toError(String field) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(this.code)
                .message(ErrorMessageCatalog.resolve(this.code))
                .build();
    }

    /**
     * Tworzy FieldErrorDetail z nazwą pola i jednym argumentem.
     */
    public FieldErrorDetail toError(String field, String argName, String argValue) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(this.code)
                .message(ErrorMessageCatalog.resolve(this.code))
                .arguments(Map.of(argName, argValue))
                .build();
    }

    /**
     * Tworzy FieldErrorDetail z nazwą pola i wieloma argumentami.
     */
    public FieldErrorDetail toError(String field, Map<String, String> arguments) {
        return FieldErrorDetail.builder()
                .field(field)
                .code(this.code)
                .message(ErrorMessageCatalog.resolve(this.code))
                .arguments(arguments)
                .build();
    }

    /**
     * Tworzy FieldErrorDetail bez pola ale z argumentami.
     */
    public FieldErrorDetail toErrorWithArgs(Map<String, String> arguments) {
        return FieldErrorDetail.builder()
                .code(this.code)
                .message(ErrorMessageCatalog.resolve(this.code))
                .arguments(arguments)
                .build();
    }

    /**
     * Tworzy FieldErrorDetail bez pola ale z jednym argumentem.
     */
    public FieldErrorDetail toErrorWithArgs(String argName, String argValue) {
        return FieldErrorDetail.builder()
                .code(this.code)
                .message(ErrorMessageCatalog.resolve(this.code))
                .arguments(Map.of(argName, argValue))
                .build();
    }

    @Override
    public String toString() {
        return this.code;
    }
}
