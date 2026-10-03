package pl.lucki.furniture_api.domain.component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.util.BoardNameEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.component.gasLift.LiftComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeCalculator;
import pl.lucki.furniture_api.domain.component.hinge.HingeModelResolver;
import pl.lucki.furniture_api.domain.component.lift.LiftCalculationInput;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.component.lift.LiftMechanismResolver;
import pl.lucki.furniture_api.domain.component.lift.LiftMechanismStrategy;
import pl.lucki.furniture_api.infrastructure.service.component.ComponentCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.support.TallScenario;

/**
 * Okucia klapy w segmencie słupka (T9): podnośnik dobierany dla frontu segmentu z wysokością segmentu jako wysokością
 * korpusu; klasyczne zawiasy klapy (GTV) na krawędzi szerokości, Aventos bez klasycznych zawiasów; zwykłe drzwi
 * segmentów — zawiasy na krawędzi wysokości jak dotąd.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ComponentService — klapa do góry w segmencie słupka")
class ComponentServiceSegmentFlapTest {

    @Mock
    private PriceCatalogFacade priceCatalogFacade;
    @Mock
    private HingeCalculator hingeCalculator;
    @Mock
    private LiftMechanismResolver liftMechanismResolver;
    @Mock
    private LiftMechanismStrategy liftMechanismStrategy;
    @Mock
    private ComponentCatalogService componentCatalogService;

    private ComponentService componentService;

    @BeforeEach
    void setUp() {
        componentService = new ComponentService(hingeCalculator, liftMechanismResolver, componentCatalogService,
                new CabinetCalculationProfileResolver(), new HingeModelResolver());
        lenient().when(hingeCalculator.hingeQuantityCalc(anyInt(), anyInt(), anyInt(), anyString())).thenReturn(2);
    }

    private CabinetRequest tallWithFlap(LiftMechanismTypeEnum mechanism) {
        CabinetRequest request = TallScenario.tall(600, 2000, 560)
                .flapUp(600, mechanism, 1)
                .door(1400, FrontTypeEnum.ONE_DOOR, 3)
                .request();
        request.setCabinetType(CabinetTypeEnum.STANDARD);
        return request;
    }

    private static BoardDto flapFront() {
        return BoardDto.builder().boardName(BoardNameEnum.FRONT_NAME.name())
                .sideX(592).sideY(594).boardThickness(18).material("MDF").quantity(1).segmentIndex(0).build();
    }

    private static BoardDto doorFront() {
        return BoardDto.builder().boardName(BoardNameEnum.FRONT_NAME.name())
                .sideX(1392).sideY(594).boardThickness(18).material("MDF").quantity(1).build();
    }

    @Test
    @DisplayName("GTV: podnośnik dla frontu klapy (wysokość korpusu = wysokość segmentu), zawiasy klapy na szerokości")
    void gasLiftFlapWithClassicHinges() {
        BoardDto flap = flapFront();
        BoardDto door = doorFront();
        when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.GAS_GTV)).thenReturn(liftMechanismStrategy);
        when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(true);
        when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of(
                LiftComponent.builder().category(ComponentCategoryEnum.LIFT.name()).model("GTV_80N").quantity(2)
                        .build()));

        Set<ComponentDto> components = componentService.getAllComponents(
                tallWithFlap(LiftMechanismTypeEnum.GAS_GTV), Set.of(flap, door), new ArrayList<>(), priceCatalogFacade);

        ArgumentCaptor<LiftCalculationInput> input = ArgumentCaptor.forClass(LiftCalculationInput.class);
        verify(liftMechanismStrategy).calculateLift(input.capture());
        assertThat(input.getValue().frontHeightMm()).isEqualTo(592);
        assertThat(input.getValue().frontWidthMm()).isEqualTo(594);
        assertThat(input.getValue().cabinetHeightMm()).isEqualTo(600);
        assertThat(components).anyMatch(LiftComponent.class::isInstance);
        assertThat(flap.getHingeEdgeLengthMm()).isEqualTo(594);
        assertThat(door.getHingeEdgeLengthMm()).isEqualTo(1392);
    }

    @Test
    @DisplayName("Aventos HK top: podnośnik dla klapy, klapa bez klasycznych zawiasów; drzwi poniżej z zawiasami")
    void aventosFlapWithoutClassicHinges() {
        BoardDto flap = flapFront();
        BoardDto door = doorFront();
        when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.AVENTOS_HK_TOP)).thenReturn(liftMechanismStrategy);
        when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);
        when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());

        componentService.getAllComponents(tallWithFlap(LiftMechanismTypeEnum.AVENTOS_HK_TOP), Set.of(flap, door),
                new ArrayList<>(), priceCatalogFacade);

        assertThat(flap.getHingeCountPerPiece()).isNull();
        assertThat(door.getHingeCountPerPiece()).isEqualTo(2);
    }

    @Test
    @DisplayName("klapa w dół (T13): siłowniki odwrócone przez GTV mimo innego podnośnika, zawiasy na szerokości")
    void dropDownFlapUsesReverseGasStrutsAndClassicHinges() {
        BoardDto flap = BoardDto.builder().boardName(BoardNameEnum.FRONT_NAME.name())
                .sideX(592).sideY(594).boardThickness(18).material("MDF").quantity(1).segmentIndex(1).build();
        when(liftMechanismResolver.resolve(LiftMechanismTypeEnum.GAS_GTV)).thenReturn(liftMechanismStrategy);
        lenient().when(liftMechanismStrategy.requiresClassicHinges()).thenReturn(false);
        when(liftMechanismStrategy.calculateLift(any(LiftCalculationInput.class))).thenReturn(List.of());
        CabinetRequest request = TallScenario.tall(600, 2200, 560)
                .door(800, FrontTypeEnum.ONE_DOOR, 1)
                .flapDown(600, LiftMechanismTypeEnum.AVENTOS_HK_TOP, 1)
                .drawers(800, 3)
                .request();
        request.setCabinetType(CabinetTypeEnum.STANDARD);

        componentService.getAllComponents(request, Set.of(flap), new ArrayList<>(), priceCatalogFacade);

        ArgumentCaptor<LiftCalculationInput> input = ArgumentCaptor.forClass(LiftCalculationInput.class);
        verify(liftMechanismStrategy).calculateLift(input.capture());
        assertThat(input.getValue().dropDown()).isTrue();
        assertThat(input.getValue().cabinetHeightMm()).isEqualTo(600);
        assertThat(flap.getHingeEdgeLengthMm()).isEqualTo(594);
        assertThat(flap.getHingeCountPerPiece()).isEqualTo(2);
    }

    @Test
    @DisplayName("słupek bez klapy nie dobiera podnośników")
    void noFlapNoLift() {
        CabinetRequest request = TallScenario.t1DoorAndDrawers().request();
        request.setCabinetType(CabinetTypeEnum.STANDARD);

        componentService.getAllComponents(request, Set.of(doorFront()), new ArrayList<>(), priceCatalogFacade);

        verifyNoInteractions(liftMechanismResolver);
    }
}
