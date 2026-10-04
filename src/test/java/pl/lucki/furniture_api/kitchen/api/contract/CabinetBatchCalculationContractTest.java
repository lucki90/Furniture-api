package pl.lucki.furniture_api.kitchen.api.contract;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetCalculationResultResponse;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetBatchCalculationService;

/** B1/B2 na kalkulacji złożonej jak w kontraktach: poprawne szafki liczą się, błędna wraca z kodem domenowym. */
@DisplayName("Przeliczenie listy szafek — kontrakt")
class CabinetBatchCalculationContractTest {

    private static final KitchenContractTestSupport SUPPORT = new KitchenContractTestSupport();

    @Test
    @DisplayName("B1: jedna szafka za wąska — błąd z kodem domenowym, pozostałe (także z frontem wpuszczanym) przeliczone")
    void oneInvalidCabinet() {
        CabinetBatchCalculationService service = new CabinetBatchCalculationService(SUPPORT.projectCabinetCalculator());

        List<CabinetCalculationResultResponse> results = service.calculate(List.of(
                cabinet("cab-1", KitchenCabinetTypeEnum.BASE_ONE_DOOR, FrontMountingTypeEnum.INSET, 600),
                cabinet("cab-2", KitchenCabinetTypeEnum.BASE_ONE_DOOR, FrontMountingTypeEnum.OVERLAY, 50),
                cabinet("cab-3", KitchenCabinetTypeEnum.UPPER_ONE_DOOR, FrontMountingTypeEnum.OVERLAY, 600)));

        assertThat(results.get(0).getErrors()).isNull();
        assertThat(results.get(0).getResult().getBoards()).isNotEmpty();
        assertThat(results.get(1).getResult()).isNull();
        assertThat(results.get(1).getErrors()).isNotEmpty()
                .allSatisfy(error -> assertThat(error.getCode()).startsWith("ex."));
        assertThat(results.get(2).getResult().getBoards()).isNotEmpty();
    }

    private static ProjectCabinetRequest cabinet(String id, KitchenCabinetTypeEnum type,
            FrontMountingTypeEnum mounting, int width) {
        boolean upper = type.name().startsWith("UPPER");
        return ProjectCabinetRequest.builder()
                .cabinetId(id)
                .kitchenCabinetType(type)
                .openingType(OpeningModelEnum.HANDLE)
                .width(width)
                .height(720)
                .depth(upper ? 340 : 500)
                .shelfQuantity(1)
                .frontMountingType(mounting)
                .build();
    }
}
