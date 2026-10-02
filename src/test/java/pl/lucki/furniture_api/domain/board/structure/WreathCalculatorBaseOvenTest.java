package pl.lucki.furniture_api.domain.board.structure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.OvenCabinetCalcFormula;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.OvenLowerSectionTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.preparer.BaseOvenKitchenCabinetPreparer;

class WreathCalculatorBaseOvenTest {

    @ParameterizedTest
    @EnumSource(OvenLowerSectionTypeEnum.class)
    void shouldCalculateBottomWreathAndTwoTopStripsForPreparedOven(OvenLowerSectionTypeEnum lowerSection) {
        CabinetRequest request = new BaseOvenKitchenCabinetPreparer().prepare(CabinetRequest.builder()
                .width(600)
                .height(850)
                .depth(560)
                .ovenLowerSectionType(lowerSection)
                .materialRequest(MaterialRequest.builder().build())
                .build());
        List<BoardDto> boards = new ArrayList<>();
        BoardCalculationContext context = BoardCalculationContext.builder()
                .cabinetRequest(request)
                .resultBoardList(boards)
                .componentList(new ArrayList<>())
                .priceCatalogFacade(mock(PriceCatalogFacade.class))
                .componentCatalogService(mock(ComponentCatalogService.class))
                .boardCalculator(new OvenCabinetCalcFormula())
                .build();

        new WreathCalculator().calculate(context);

        assertThat(boards).hasSize(2);
        assertThat(boards)
                .filteredOn(board -> BoardNameEnum.TOP_WREATH_NAME.name().equals(board.getBoardName()))
                .singleElement()
                .satisfies(board -> {
                    assertThat(board.getQuantity()).isEqualTo(2);
                    assertThat(board.getSideX()).isEqualTo(100);
                    assertThat(board.getSideY()).isEqualTo(564);
                    assertThat(board.getBoardThickness()).isEqualTo(18);
                });
        assertThat(boards)
                .filteredOn(board -> BoardNameEnum.WREATH_NAME.name().equals(board.getBoardName()))
                .singleElement()
                .satisfies(board -> assertThat(board.getQuantity()).isEqualTo(1));
    }
}
