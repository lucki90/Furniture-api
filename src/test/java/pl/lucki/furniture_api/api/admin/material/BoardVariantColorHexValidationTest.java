package pl.lucki.furniture_api.api.admin.material;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import pl.lucki.furniture_api.api.admin.material.dto.request.BoardVariantCreateRequest;
import pl.lucki.furniture_api.api.admin.material.dto.request.BoardVariantUpdateRequest;
import pl.lucki.furniture_api.api.prices.dto.request.CreateBoardPriceRequest;

@DisplayName("Admin board variant colorHex — walidacja formatu #RRGGBB")
class BoardVariantColorHexValidationTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private static BoardVariantCreateRequest create(String colorHex) {
        return BoardVariantCreateRequest.builder()
                .materialId(1L)
                .thicknessMm(18)
                .colorCode("WHITE")
                .currentPrice(new BigDecimal("45.00"))
                .colorHex(colorHex)
                .build();
    }

    private static BoardVariantUpdateRequest update(String colorHex) {
        return BoardVariantUpdateRequest.builder().colorHex(colorHex).build();
    }

    private static boolean hasColorHexViolation(Set<? extends ConstraintViolation<?>> violations) {
        return violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("colorHex"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"#GGGGGG", "red", "#123", "ABCDEF", "", " ", "   ", "FFFFFF", "#12345",
            "#1234567", "#FFFFFFF", " #FFFFFF", "#FFFFFF ", "#FFFFFF\n", "#12345G", "#ABCDEFAA", "rgb(1,2,3)"})
    @DisplayName("Create i Update odrzucają nieprawidłowy colorHex")
    void invalidColorHex_isRejected(String value) {
        assertThat(hasColorHexViolation(VALIDATOR.validate(create(value)))).as("create '%s'", value).isTrue();
        assertThat(hasColorHexViolation(VALIDATOR.validate(update(value)))).as("update '%s'", value).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"#000000", "#FFFFFF", "#ffffff", "#aBcDeF", "#A1b2C3", "#123456"})
    @NullSource
    @DisplayName("Create i Update akceptują #RRGGBB (dowolna wielkość liter) oraz null")
    void validOrNullColorHex_isAccepted(String value) {
        assertThat(VALIDATOR.validate(create(value))).isEmpty();
        assertThat(VALIDATOR.validate(update(value))).isEmpty();
    }

    @Test
    @DisplayName("Kontrola: ten sam kontrakt co API użytkownika (CreateBoardPriceRequest)")
    void matchesUserApiContract() {
        for (String value : new String[]{"#GGGGGG", "red", "#123", "ABCDEF", "", " #FFFFFF"}) {
            CreateBoardPriceRequest user = CreateBoardPriceRequest.builder()
                    .materialCode("CHIPBOARD")
                    .thicknessMm(18)
                    .colorCode("WHITE")
                    .pricePerM2(new BigDecimal("45.00"))
                    .colorHex(value)
                    .build();
            assertThat(hasColorHexViolation(VALIDATOR.validate(user))).as("user '%s'", value).isTrue();
            assertThat(hasColorHexViolation(VALIDATOR.validate(create(value)))).as("admin '%s'", value).isTrue();
        }
    }
}
