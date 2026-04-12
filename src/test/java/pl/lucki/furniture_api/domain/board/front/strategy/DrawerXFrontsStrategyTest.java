package pl.lucki.furniture_api.domain.board.front.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
import pl.lucki.furniture_api.domain.pricing.key.BoardPriceKey;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

@ExtendWith(MockitoExtension.class)
@DisplayName("DrawerXFrontsStrategy")
class DrawerXFrontsStrategyTest {

    @Mock
    private CabinetTypeCalcFormulaInterface boardCalculator;

    @Mock
    private PriceCatalogFacade priceCatalogFacade;

    @Mock
    private ComponentCatalogService componentCatalogService;

    private DrawerXFrontsStrategy strategy;

    @BeforeEach
    void setUp() {
        strategy = new DrawerXFrontsStrategy();
    }

    @Test
    @DisplayName("Should throw when defined drawer fronts count does not match drawer quantity")
    void shouldThrowWhenDefinedDrawerFrontsCountDoesNotMatchQuantity() {
        // arrange
        CabinetRequest cabinetRequest = CabinetRequest.builder()
                .materialRequest(MaterialRequest.builder()
                        .frontMaterial("MDF")
                        .frontBoardThickness(18)
                        .frontColor("WHITE")
                        .build())
                .drawerRequest(DrawerRequest.builder()
                        .drawerQuantity(3)
                        .drawerFrontDetails(List.of(
                                DrawerFrontDetail.builder().height(120).build(),
                                DrawerFrontDetail.builder().height(140).build()))
                        .build())
                .build();
        BoardCalculationContext context = BoardCalculationContext.builder()
                .cabinetRequest(cabinetRequest)
                .resultBoardList(new ArrayList<>())
                .componentList(new ArrayList<>())
                .priceCatalogFacade(priceCatalogFacade)
                .boardCalculator(boardCalculator)
                .componentCatalogService(componentCatalogService)
                .build();
        when(boardCalculator.singleFrontWidth(cabinetRequest, 2)).thenReturn(500);
        when(priceCatalogFacade.getPrice(org.mockito.ArgumentMatchers.<BoardPriceKey>any()))
                .thenReturn(java.util.Optional.empty());

        // act
        BoardServiceException exception = assertThrows(BoardServiceException.class,
                () -> strategy.calcFronts(context));

        // assert
        assertEquals("ex.validation.failed", exception.getCode());
        assertEquals(
                "Drawer front details count must match drawer quantity (quantity=3, details=2)",
                exception.getLogMessage());
    }
}
