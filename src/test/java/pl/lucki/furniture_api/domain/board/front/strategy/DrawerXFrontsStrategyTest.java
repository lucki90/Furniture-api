package pl.lucki.furniture_api.domain.board.front.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
import pl.lucki.furniture_api.domain.board.calculationFormula.StandardCabinetTypeCalcFormula;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.domain.board.context.BoardCalculationContext;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;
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
    void customFrontsShouldUseConfiguredGapsAndVeneerThickness() {
        StandardCabinetTypeCalcFormula formula = new StandardCabinetTypeCalcFormula();
        formula.setSettings(UserDimensionSettings.builder().spaceBetweenWreathAndFrontMm(4)
                .horizontallySpaceBetweenTwoFrontsMm(5).veneerMm(2).build());
        CabinetRequest request = CabinetRequest.builder().height(720).drawerLayoutType(DrawerLayoutTypeEnum.CUSTOM)
                .drawerRequest(DrawerRequest.builder().drawerQuantity(3).drawerFrontDetails(List.of(
                        DrawerFrontDetail.builder().height(234).build(),
                        DrawerFrontDetail.builder().height(234).build(),
                        DrawerFrontDetail.builder().height(234).build())).build()).build();
        BoardCalculationContext context = BoardCalculationContext.builder().cabinetRequest(request)
                .resultBoardList(new ArrayList<>()).componentList(new ArrayList<>())
                .priceCatalogFacade(priceCatalogFacade).boardCalculator(formula)
                .componentCatalogService(componentCatalogService).build();
        assertEquals(List.of(230,230,230), strategy.resolveFrontHeights(context));
        request.getDrawerRequest().getDrawerFrontDetails().get(0).setHeight(236);
        assertThrows(BoardServiceException.class, () -> strategy.resolveFrontHeights(context));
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
