package pl.lucki.furniture_api.infrastructure.service.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.infrastructure.persistence.entity.config.GasLiftMatrixEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.config.DrawerSystemRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.config.GasLiftMatrixRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.config.HingeThresholdRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.config.SheetConfigRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("DomainConfigService")
class DomainConfigServiceTest {

    @Mock
    private HingeThresholdRepository hingeThresholdRepository;
    @Mock
    private GasLiftMatrixRepository gasLiftMatrixRepository;
    @Mock
    private DrawerSystemRepository drawerSystemRepository;
    @Mock
    private SheetConfigRepository sheetConfigRepository;

    private DomainConfigService service;

    @BeforeEach
    void setUp() {
        service = new DomainConfigService(
                hingeThresholdRepository,
                gasLiftMatrixRepository,
                drawerSystemRepository,
                sheetConfigRepository);
        when(hingeThresholdRepository.findAllActiveOrdered()).thenReturn(List.of());
        when(drawerSystemRepository.findAllActive()).thenReturn(List.of());
        when(sheetConfigRepository.findAllActive()).thenReturn(List.of());
    }

    private GasLiftMatrixEntity gasLift(String type, int maxWidth, int maxHeight,
            int quantity, int forceNewtons, boolean available) {
        GasLiftMatrixEntity entity = new GasLiftMatrixEntity();
        entity.setLiftType(type);
        entity.setMaxWidthMm(maxWidth);
        entity.setMaxHeightMm(maxHeight);
        entity.setQuantity(quantity);
        entity.setForceNewtons(forceNewtons);
        entity.setIsAvailable(available);
        return entity;
    }

    @Nested
    @DisplayName("findGasLift()")
    class FindGasLift {

        @Test
        @DisplayName("should ignore unavailable entries and return first available match")
        void shouldIgnoreUnavailableEntries() {
            // arrange
            when(gasLiftMatrixRepository.findAll()).thenReturn(List.of(
                    gasLift("GTV", 600, 350, 2, 80, false),
                    gasLift("GTV", 600, 350, 2, 100, true)));
            service.loadCaches();

            // act
            var result = service.findGasLift("GTV", 550, 300);

            // assert
            assertThat(result)
                    .isPresent()
                    .get()
                    .extracting(
                            DomainConfigService.GasLiftResult::quantity,
                            DomainConfigService.GasLiftResult::forceNewtons)
                    .containsExactly(2, 100);
        }

        @Test
        @DisplayName("should return empty when only unavailable matches exist")
        void shouldReturnEmptyWhenOnlyUnavailableMatchesExist() {
            // arrange
            when(gasLiftMatrixRepository.findAll()).thenReturn(List.of(
                    gasLift("GTV", 600, 350, 2, 80, false)));
            service.loadCaches();

            // act
            var result = service.findGasLift("GTV", 550, 300);

            // assert
            assertThat(result).isEmpty();
        }
    }
}
