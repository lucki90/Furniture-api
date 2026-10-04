package pl.lucki.furniture_api.api.admin.price.dto.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PriceEntryUpdateRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void init() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    private boolean hasUnitViolation(String unit) {
        return validator.validate(PriceEntryUpdateRequest.builder().unit(unit).build()).stream()
                .anyMatch(v -> "unit".equals(v.getPropertyPath().toString()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    @DisplayName("Should reject blank unit when provided")
    void shouldRejectBlankUnit(String unit) {
        assertTrue(hasUnitViolation(unit));
    }

    @ParameterizedTest
    @ValueSource(strings = {"m2", "piece", " m2 ", "mb/szt.", "sztuka zł"})
    @DisplayName("Should accept non-blank units without whitelist")
    void shouldAcceptNonBlankUnit(String unit) {
        assertFalse(hasUnitViolation(unit));
    }

    @Test
    @DisplayName("Should accept null unit (partial update)")
    void shouldAcceptNullUnit() {
        assertFalse(hasUnitViolation(null));
    }

    @Test
    @DisplayName("Should enforce max 50 characters")
    void shouldEnforceMaxLength() {
        assertFalse(hasUnitViolation("a".repeat(50)));
        assertTrue(hasUnitViolation("a".repeat(51)));
    }

    @Test
    @DisplayName("Blank unit violation carries stable domain code")
    void shouldUseStableCode() {
        String message = validator.validate(PriceEntryUpdateRequest.builder().unit(" ").build()).iterator().next()
                .getMessage();
        assertEquals("ex.price.entry.unit.blank", message);
    }
}
