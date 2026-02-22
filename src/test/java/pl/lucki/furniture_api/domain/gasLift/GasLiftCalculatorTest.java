package pl.lucki.furniture_api.domain.gasLift;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.component.gasLift.GasLiftCalculator;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService;
import pl.lucki.furniture_api.infrastructure.service.config.DomainConfigService.GasLiftResult;

@ExtendWith(MockitoExtension.class)
class GasLiftCalculatorTest {

    @Mock
    private DomainConfigService domainConfigService;

    @Mock
    private ComponentCatalogService componentCatalogService;

    private GasLiftCalculator gasLiftCalculator;

    @BeforeEach
    void setUp() {
        gasLiftCalculator = new GasLiftCalculator(domainConfigService, componentCatalogService);
    }

    @Test
    void getGTVColumn() {
        int h = 400;
        int w = 400;

        when(domainConfigService.findGasLift("GTV", h, w))
                .thenReturn(Optional.of(new GasLiftResult(2, 50)));

        LiftComponent old = gasLiftCalculator.calcGTV(h, w);

        assertEquals("50N", old.getForce());
    }
}
