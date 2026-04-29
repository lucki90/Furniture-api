package pl.lucki.furniture_api.kitchen.domain.cabinet.preparer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;

@DisplayName("BaseOpenKitchenCabinetPreparer Tests")
class BaseOpenKitchenCabinetPreparerTest {

    private BaseOpenKitchenCabinetPreparer preparer;

    @BeforeEach
    void setUp() {
        preparer = new BaseOpenKitchenCabinetPreparer();
    }

    @Test
    @DisplayName("should prepare open base cabinet with open front and standard base settings")
    void shouldPrepareOpenBaseCabinet() {
        CabinetRequest request = CabinetRequest.builder()
                .width(450)
                .height(720)
                .depth(530)
                .shelfQuantity(2)
                .materialRequest(MaterialRequest.builder().build())
                .build();

        CabinetRequest result = preparer.prepare(request);

        assertThat(result).isSameAs(request);
        assertThat(result.getCabinetType()).isEqualTo(CabinetTypeEnum.STANDARD);
        assertThat(result.getFrontType()).isEqualTo(FrontTypeEnum.OPEN);
        assertThat(result.isCoveredWithCounterTop()).isTrue();
        assertThat(result.isHanging()).isFalse();
        assertThat(result.isStandingOnFeet()).isTrue();
        assertThat(result.isNeedBacks()).isTrue();
        assertThat(result.getDrawerRequest()).isNotNull();
        assertThat(result.getDrawerRequest().getDrawerQuantity()).isZero();
        assertThat(result.getShelfQuantity()).isEqualTo(2);
    }
}
