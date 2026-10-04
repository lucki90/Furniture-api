package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetCalculationResultResponse;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectCabinetCalculator.CalculationSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

@ExtendWith(MockitoExtension.class)
@DisplayName("CabinetBatchCalculationService")
class CabinetBatchCalculationServiceTest {

    @Mock
    private ProjectCabinetCalculator calculator;
    @InjectMocks
    private CabinetBatchCalculationService service;

    @Test
    @DisplayName("B1: wynik dla poprawnych szafek, błąd z kodem i argumentami dla błędnej; kolejność jak w żądaniu")
    void resultsAndErrorsPerCabinet() {
        CalculationSettings settings = new CalculationSettings(null, UserDimensionSettings.defaults());
        CabinetResponse calculated = new CabinetResponse();
        when(calculator.currentSettings()).thenReturn(settings);
        when(calculator.calculate(any(), eq(settings))).thenAnswer(invocation -> {
            ProjectCabinetRequest cabinet = invocation.getArgument(0);
            return switch (cabinet.getCabinetId()) {
                case "cab-2" -> throw new KitchenLayoutException("ex.cabinet.front.mounting.inset.unsupported",
                        "inset", Map.of("cabinetType", "BASE_SINK"));
                case "cab-3" -> throw new IllegalArgumentException("Unsupported combination");
                default -> calculated;
            };
        });

        List<CabinetCalculationResultResponse> results = service.calculate(List.of(
                cabinet("cab-1"), cabinet("cab-2"), cabinet("cab-3"), cabinet("cab-4")));

        assertThat(results).extracting(CabinetCalculationResultResponse::getCabinetId)
                .containsExactly("cab-1", "cab-2", "cab-3", "cab-4");
        assertThat(results.get(0).getResult()).isSameAs(calculated);
        assertThat(results.get(0).getErrors()).isNull();
        assertThat(results.get(1).getResult()).isNull();
        assertThat(results.get(1).getErrors()).singleElement().satisfies(error -> {
            assertThat(error.getCode()).isEqualTo("ex.cabinet.front.mounting.inset.unsupported");
            assertThat(error.getArguments()).containsEntry("cabinetType", "BASE_SINK");
        });
        assertThat(results.get(2).getErrors().get(0).getCode()).isEqualTo("ex.illegal.argument");
        assertThat(results.get(3).getResult()).isSameAs(calculated);
        verify(calculator, times(1)).currentSettings();
    }

    private static ProjectCabinetRequest cabinet(String id) {
        return ProjectCabinetRequest.builder().cabinetId(id).build();
    }
}
