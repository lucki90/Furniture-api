package pl.lucki.furniture_api.infrastructure.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;
import pl.lucki.furniture_api.kitchen.exception.KitchenServiceValidationException;

@DisplayName("DomainErrorDetails")
class DomainErrorDetailsTest {

    @Test
    @DisplayName("kod domenowy z argumentami — jeden błąd z komunikatem zapasowym")
    void singleCodeWithArguments() {
        List<FieldErrorDetail> errors = DomainErrorDetails.of(
                new KitchenLayoutException("ex.project.version.not.found", "x", Map.of("version", "3")));

        assertThat(errors).singleElement().satisfies(error -> {
            assertThat(error.getCode()).isEqualTo("ex.project.version.not.found");
            assertThat(error.getMessage()).isEqualTo("This version of the project was not found.");
            assertThat(error.getArguments()).containsEntry("version", "3");
        });
    }

    @Test
    @DisplayName("lista błędów walidacji kuchni — osobny błąd dla każdej pozycji z argumentami z tokenów")
    void kitchenValidationErrors() {
        List<FieldErrorDetail> errors = DomainErrorDetails.of(new KitchenServiceValidationException(List.of(
                "ex.cabinet.exceeds.wall.width|cabinetId=cab-1", "ex.validation.failed")));

        assertThat(errors).extracting(FieldErrorDetail::getCode)
                .containsExactly("ex.cabinet.exceeds.wall.width", "ex.validation.failed");
        assertThat(errors.get(0).getArguments()).containsEntry("cabinetId", "cab-1");
    }

    @Test
    @DisplayName("wyjątek kalkulacji — kod i argumenty")
    void calculationException() {
        List<FieldErrorDetail> errors = DomainErrorDetails.of(
                new BaseCalculationException("ex.calculation.failed", "x", Map.of("cabinetId", "cab-2")));

        assertThat(errors).singleElement().satisfies(error -> {
            assertThat(error.getCode()).isEqualTo("ex.calculation.failed");
            assertThat(error.getArguments()).containsEntry("cabinetId", "cab-2");
        });
    }
}
