package pl.lucki.furniture_api.domain.component.gasLift;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService.GasLiftResult;

/**
 * Klapa opadająca w segmencie słupka: siłowniki odwrócone (hamujące) GTV to inna część niż podnośnik klapy do góry,
 * więc mają własną macierz ({@code lift_type = GTV_DOWN}) i własne modele w katalogu.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GasLiftCalculator — siłowniki odwrócone klapy opadającej")
class GasLiftCalculatorDropDownTest {

    @Mock
    private DomainConfigService domainConfigService;
    @Mock
    private ComponentCatalogService componentCatalogService;

    private GasLiftCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new GasLiftCalculator(domainConfigService, componentCatalogService);
    }

    @Test
    @DisplayName("dobór z macierzy GTV_DOWN — model GTV_DOWN_<siła>N, nie zwykły GTV")
    void selectsReverseStrutFromDropDownMatrix() {
        when(domainConfigService.findGasLift("GTV_DOWN", 594, 592)).thenReturn(Optional.of(new GasLiftResult(2, 120)));

        LiftComponent lift = calculator.calcGtvDropDown(594, 592, "segment 2");

        assertThat(lift.getModel()).isEqualTo("GTV_DOWN_120N");
        assertThat(lift.getForce()).isEqualTo("120N");
        assertThat(lift.getQuantity()).isEqualTo(2);
        verify(domainConfigService, never()).findGasLift(eq("GTV"), anyInt(), anyInt());
    }

    @Test
    @DisplayName("front poza macierzą GTV_DOWN — błąd ex.validation.gas.lift.not.found")
    void frontOutsideDropDownMatrix() {
        when(domainConfigService.findGasLift("GTV_DOWN", 594, 792)).thenReturn(Optional.empty());

        GasLiftValidationException exception = catchThrowableOfType(
                () -> calculator.calcGtvDropDown(594, 792, null), GasLiftValidationException.class);

        assertThat(exception.getCode()).isEqualTo("ex.validation.gas.lift.not.found");
    }
}
