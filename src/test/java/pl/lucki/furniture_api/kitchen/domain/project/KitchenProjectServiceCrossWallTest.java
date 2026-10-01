package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.domain.board.merge.BoardMergeService;
import pl.lucki.furniture_api.domain.job.JobService;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerCountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerCalculationService;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthCalculationService;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFootprintFactory;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerIssueDetector;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerOwnershipResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerRunTrimResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallPlacementValidator;
import pl.lucki.furniture_api.kitchen.domain.project.corner.WallTopologyResolver;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Kolejność walidacji projektu wielościennego: ściany pojedynczo, potem narożniki — przed kalkulacją szafek.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenProjectService — walidacja narożników")
class KitchenProjectServiceCrossWallTest {

    @Mock
    private PlacementValidator placementValidator;
    @Mock
    private KitchenService kitchenService;
    @Mock
    private CountertopCalculationService countertopService;
    @Mock
    private PlinthCalculationService plinthService;
    @Mock
    private FillerPanelCalculationService fillerPanelService;
    @Mock
    private EnclosureCalculationService enclosureService;
    @Mock
    private UpperFillerCalculationService upperFillerService;
    @Mock
    private UserSettingsService userSettingsService;
    @Mock
    private BoardMergeService boardMergeService;
    @Mock
    private OptimalCuttingCalculator optimalCuttingCalculator;
    @Mock
    private JobService jobService;
    @Mock
    private PriceCatalogFacade priceCatalogFacade;
    @Mock
    private WallConnectionValidator wallConnectionValidator;
    @Mock
    private CornerCountertopCalculationService cornerCountertopService;
    @Mock
    private IslandApplianceWarningService islandApplianceWarningService;
    @Mock
    private IslandClearanceValidator islandClearanceValidator;
    @Spy
    private CrossWallPlacementValidator crossWallPlacementValidator = new CrossWallPlacementValidator(
            new WallTopologyResolver(),
            new CornerIssueDetector(new CornerFootprintFactory(), new CornerOwnershipResolver()));
    @Spy
    private CornerRunTrimResolver cornerRunTrimResolver = new CornerRunTrimResolver(
            new CornerFootprintFactory(), new CornerOwnershipResolver());

    @InjectMocks
    private KitchenProjectService service;

    @BeforeEach
    void setUp() {
        lenient().when(userSettingsService.getSettings()).thenReturn(UserSettingsResponse.builder()
                .defaultFillerWidthMm(50)
                .defaultFrontBoardThickness(18)
                .build());
    }

    private static ProjectWallRequest wall(WallTypeEnum type, int widthMm, int cabinetX) {
        return ProjectWallRequest.builder()
                .wallType(type)
                .widthMm(widthMm)
                .heightMm(2600)
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId(type.name().toLowerCase() + "-1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .positionX(cabinetX)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(560)
                        .build()))
                .build();
    }

    @Test
    @DisplayName("kolizja w narożniku przerywa kalkulację przed liczeniem szafek, po walidacji ścian")
    void crossWallCollisionStopsCalculationBeforeCabinets() {
        MultiWallCalculateRequest request = MultiWallCalculateRequest.builder()
                .walls(List.of(wall(WallTypeEnum.MAIN, 3000, 0), wall(WallTypeEnum.LEFT, 2400, 1800)))
                .build();

        assertThatThrownBy(() -> service.calculateMultiWall(request))
                .isInstanceOfSatisfying(KitchenLayoutException.class, exception ->
                        assertThat(exception.getCode())
                                .isEqualTo("ex.cabinets.overlap.cross.wall"));

        InOrder order = inOrder(placementValidator, crossWallPlacementValidator);
        order.verify(placementValidator, times(2)).validateForWall(any(ProjectWallRequest.class));
        order.verify(crossWallPlacementValidator).validate(any(), any(), any());
        verifyNoInteractions(kitchenService);
    }
}
