package pl.lucki.furniture_api.infrastructure.service.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SheetConfigProviderTest {

    @Mock
    private DomainConfigService domainConfigService;

    @Test
    void shouldUseOneAsFallbackCuttingLengthFactor() {
        when(domainConfigService.getSheetConfigDecimal("CUTTING_LENGTH_FACTOR"))
                .thenThrow(new DomainConfigService.ConfigNotFoundException("missing", "missing"));
        SheetConfigProvider provider = new SheetConfigProvider(domainConfigService);

        provider.loadConfig();

        assertThat(provider.getCuttingLengthFactor()).isEqualTo(1.0);
    }

    @Test
    void shouldUseConfiguredCuttingLengthFactor() {
        when(domainConfigService.getSheetConfigDecimal("CUTTING_LENGTH_FACTOR"))
                .thenReturn(new BigDecimal("0.75"));
        SheetConfigProvider provider = new SheetConfigProvider(domainConfigService);

        provider.loadConfig();

        assertThat(provider.getCuttingLengthFactor()).isEqualTo(0.75);
    }
}
