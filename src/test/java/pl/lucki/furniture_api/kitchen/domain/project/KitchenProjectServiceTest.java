package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerFrontDetail;
import pl.lucki.furniture_api.api.cabinet.dto.request.DrawerRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.merge.BoardMergeService;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.JobService;
import pl.lucki.furniture_api.domain.job.cutting.CuttingCalculationResult;
import pl.lucki.furniture_api.domain.job.cutting.CuttingDto;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.job.cutting.SheetWasteDto;
import pl.lucki.furniture_api.domain.job.milling.MillingDto;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.WallConnectionRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.CornerCountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.FillerPanelResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.LayoutWarningResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrawerLayoutTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.DrainerFrontTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.cabinet.LiftMechanismTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerCountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopMaterialType;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopRunConstraints;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerJointType;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureType;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerResponse;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthCalculationService;
import pl.lucki.furniture_api.kitchen.domain.layout.RunTrim;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerFootprintFactory;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerIssueDetector;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerOwnershipResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerRunTrimResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallPlacementValidator;
import pl.lucki.furniture_api.kitchen.domain.project.corner.WallTopologyResolver;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.domain.board.grain.FrontGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.PanelGrainDirectionEnum;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;

@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenProjectService")
class KitchenProjectServiceTest {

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

    private KitchenProjectRequest request;

    @BeforeEach
    void setUp() {
        request = KitchenProjectRequest.builder()
                .wall(KitchenWallRequest.builder().length(3000).height(2600).build())
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId("C1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .positionX(0)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(560)
                        .build()))
                .build();

        // lenient: validate() used by calculateProject (single-wall), validateForWall(...) by calculateMultiWall
        lenient().doNothing().when(placementValidator).validate(any(), anyList());
        lenient().doNothing().when(placementValidator).validateForWall(any(ProjectWallRequest.class));
        lenient().doNothing().when(placementValidator).validateForWall(any(), anyInt(), anyInt(), anyList());
        when(userSettingsService.getDimensionSettings()).thenReturn(UserDimensionSettings.defaults());
        lenient().when(userSettingsService.getSettings()).thenReturn(UserSettingsResponse.builder()
                .defaultPlinthHeightMm(100)
                .defaultFillerWidthMm(50)
                .defaultUpperFillerHeightMm(100)
                .wasteChipboardEnabled(true)
                .wasteHdfEnabled(true)
                .wasteMdfEnabled(true)
                .grainContinuityEnabled(false)
                .defaultSheetSizeMode("FULL")
                .build());
        lenient().when(enclosureService.calculateOuterWidthMm(any(), anyInt())).thenReturn(0);
        when(kitchenService.calculate(any())).thenReturn(CabinetResponse.builder()
                .boardTotalCost(new BigDecimal("100.00"))
                .componentTotalCost(new BigDecimal("50.00"))
                .wasteTotalCost(new BigDecimal("10.00"))
                .jobTotalCost(new BigDecimal("25.00"))
                .summaryCosts(new BigDecimal("185.00"))
                .boards(new TreeSet<>())
                .components(new TreeSet<>())
                .jobs(new TreeSet<>())
                .build());
        lenient().when(countertopService.calculateCountertop(anyList(), any(), anyInt(), anyInt(), any(CountertopRunConstraints.class), anyInt()))
                .thenReturn(CountertopResponse.builder()
                        .enabled(true)
                        .totalCost(new BigDecimal("40.00"))
                        .build());
        lenient().when(plinthService.calculatePlinth(anyList(), any(), any(RunTrim.class))).thenReturn(PlinthResponse.builder()
                .enabled(true)
                .totalCost(new BigDecimal("20.00"))
                .build());
        lenient().when(
                        countertopService.calculateIslandCountertop(any(ProjectWallRequest.class), anyList(), any(), anyInt(), anyInt()))
                .thenReturn(CountertopResponse.builder()
                        .enabled(true)
                        .totalCost(new BigDecimal("40.00"))
                        .build());
        lenient().when(plinthService.calculatePlinth(any(ProjectWallRequest.class), anyList(), any()))
                .thenReturn(PlinthResponse.builder()
                        .enabled(true)
                        .totalCost(new BigDecimal("20.00"))
                        .build());
        lenient().when(fillerPanelService.calculateFillerPanels(any())).thenReturn(List.of(
                FillerPanelResponse.builder().totalCost(new BigDecimal("15.00")).build()));
        lenient().when(enclosureService.calculateEnclosures(
                org.mockito.ArgumentMatchers.nullable(ProjectWallRequest.class), anyList(), any())).thenReturn(List.of(
                EnclosureResponse.builder().totalCost(new BigDecimal("30.00")).build()));
        lenient().when(upperFillerService.calculateUpperFiller(anyList(), anyInt()))
                .thenReturn(UpperFillerResponse.builder()
                        .enabled(true)
                        .totalCost(new BigDecimal("12.00"))
                        .build());
        lenient().when(islandApplianceWarningService.collectWarnings(any())).thenReturn(List.of());
        lenient().when(islandClearanceValidator.collectWarnings(any(), any(), any())).thenReturn(List.of());
        // lenient: only needed by calculateMultiWall, not calculateProject
        lenient().when(boardMergeService.sumDuplicates(anySet(), anySet())).thenAnswer(invocation -> {
            Set<BoardDto> source = invocation.getArgument(0);
            Set<BoardDto> existing = invocation.getArgument(1);
            Set<BoardDto> target = new TreeSet<>();
            target.addAll(existing);
            target.addAll(source);
            return target;
        });
    }

    @Test
    void shouldIncludeAdditionalKitchenElementsInSingleWallProjectCalculation() {
        // arrange / act
        KitchenProjectResponse result = service.calculateProject(request);

        // assert
        assertThat(result)
                .extracting(
                        KitchenProjectResponse::getTotalBoardCost,
                        KitchenProjectResponse::getTotalComponentCost,
                        KitchenProjectResponse::getTotalJobCost,
                        KitchenProjectResponse::getTotalWasteCost,
                        KitchenProjectResponse::getTotalCountertopCost,
                        KitchenProjectResponse::getTotalPlinthCost,
                        KitchenProjectResponse::getTotalFillerPanelsCost,
                        KitchenProjectResponse::getTotalEnclosuresCost,
                        KitchenProjectResponse::getTotalUpperFillerCost,
                        KitchenProjectResponse::getTotalProjectCost)
                .containsExactly(
                        new BigDecimal("100.00"),
                        new BigDecimal("50.00"),
                        new BigDecimal("25.00"),
                        new BigDecimal("10.00"),
                        new BigDecimal("40.00"),
                        new BigDecimal("20.00"),
                        new BigDecimal("15.00"),
                        new BigDecimal("30.00"),
                        new BigDecimal("12.00"),
                        new BigDecimal("302.00"));

        assertThat(result.getCountertop()).isNotNull();
        assertThat(result.getPlinth()).isNotNull();
        assertThat(result.getFillerPanels()).hasSize(1);
        assertThat(result.getEnclosures()).hasSize(1);
        assertThat(result.getUpperFiller()).isNotNull();
    }

    @Test
    void shouldAggregateWasteAndCuttingGloballyForWholeProjectInMultiWallCalculation() {
        // arrange
        MultiWallCalculateRequest multiWallRequest = MultiWallCalculateRequest.builder()
                .walls(List.of(createWallRequest("cabinet-1", "cabinet-2")))
                .build();

        when(kitchenService.calculate(any())).thenReturn(
                createCabinetResponse("LEFT"),
                createCabinetResponse("RIGHT"));
        when(optimalCuttingCalculator.calculate(anySet(), any())).thenReturn(new CuttingCalculationResult(
                List.of(CuttingDto.builder()
                        .category("BOARD_CUTTING")
                        .type("NORMAL_LESS_THAN_20")
                        .quantity(8)
                        .material("CHIPBOARD")
                        .color("WHITE")
                        .thickness(18)
                        .build()),
                List.of(SheetWasteDto.builder()
                        .category("SHEET_WASTE")
                        .model("MATERIAL.CHIPBOARD")
                        .additionalInfo(List.of("18 mm", "COLOR.WHITE"))
                        .quantity(1.04)
                        .totalPrice(new BigDecimal("50.00"))
                        .build()),
                List.of()));
        doAnswer(invocation -> {
            Set<?> jobs = invocation.getArgument(0);
            jobs.stream()
                    .filter(CuttingDto.class::isInstance)
                    .map(CuttingDto.class::cast)
                    .forEach(job -> job.setTotalPrice(new BigDecimal("21.00")));
            return null;
        }).when(jobService).assignPriceInfoToJobs(anySet(), any());

        // act
        MultiWallCalculateResponse result = service.calculateMultiWall(multiWallRequest);

        // assert
        assertThat(result)
                .extracting(
                        MultiWallCalculateResponse::getTotalBoardCost,
                        MultiWallCalculateResponse::getTotalComponentCost,
                        MultiWallCalculateResponse::getTotalWasteCost,
                        MultiWallCalculateResponse::getTotalJobCost,
                        MultiWallCalculateResponse::getTotalProjectCost)
                .containsExactly(
                        new BigDecimal("200.00"),
                        new BigDecimal("100.00"),
                        new BigDecimal("50.00"),
                        new BigDecimal("61.00"),
                        // wallTotalCost(457) + globalWaste(50) + globalCutting(21)
                        // wallTotalCost = cabinets(340) + countertop(40) + plinth(20) + fillerPanels(15) + enclosures(30) + upperFiller(12)
                        new BigDecimal("528.00"));

        assertThat(result.getGlobalWasteComponents())
                .singleElement()
                .extracting(ComponentDto::getCategory, ComponentDto::getTotalPrice)
                .containsExactly("SHEET_WASTE", new BigDecimal("50.00"));
        assertThat(result.getGlobalCuttingJobs())
                .singleElement()
                .extracting(JobDto::getCategory, JobDto::getTotalPrice)
                .containsExactly("BOARD_CUTTING", new BigDecimal("21.00"));
        assertThat(result.getWalls())
                .singleElement()
                .satisfies(wall -> {
                    assertThat(wall)
                            .extracting(
                                    WallCalculationSummary::getWasteCost,
                                    WallCalculationSummary::getJobCost,
                                    WallCalculationSummary::getWallTotalCost)
                            .containsExactly(
                                    BigDecimal.ZERO,
                                    new BigDecimal("40.00"),
                                    // cabinets(340) + countertop(40) + plinth(20) + fillerPanels(15) + enclosures(30) + upperFiller(12)
                                    new BigDecimal("457.00"));
                    assertThat(wall.getCabinets()).hasSize(2);
                    assertThat(wall.getCabinets())
                            .allSatisfy(cabinet -> {
                                assertThat(cabinet)
                                        .extracting(
                                                CabinetSummary::getWasteCost,
                                                CabinetSummary::getJobCost,
                                                CabinetSummary::getTotalCost)
                                        .containsExactly(
                                                BigDecimal.ZERO,
                                                new BigDecimal("20.00"),
                                                new BigDecimal("170.00"));
                                assertThat(cabinet.getComponents())
                                        .noneMatch(SheetWasteDto.class::isInstance);
                                assertThat(cabinet.getJobs())
                                        .noneMatch(CuttingDto.class::isInstance);
                            });
                });
    }

    @Test
    void shouldUseIslandCountertopAndPlinthPathsForIslandWall() {
        MultiWallCalculateRequest multiWallRequest = MultiWallCalculateRequest.builder()
                .walls(List.of(ProjectWallRequest.builder()
                        .wallType(WallTypeEnum.ISLAND)
                        .widthMm(2400)
                        .heightMm(1500)
                        .islandDepthMm(900)
                        .cabinets(List.of(ProjectCabinetRequest.builder()
                                .cabinetId("island-base-1")
                                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                                .positionX(0)
                                .positionY(0)
                                .width(600)
                                .height(720)
                                .depth(560)
                                .build()))
                        .build()))
                .build();

        when(countertopService.calculateIslandCountertop(any(), anyList(), any(), anyInt(), anyInt())).thenReturn(
                CountertopResponse.builder()
                        .enabled(true)
                        .totalCost(new BigDecimal("55.00"))
                        .build());
        when(plinthService.calculatePlinth(any(ProjectWallRequest.class), anyList(), any())).thenReturn(
                PlinthResponse.builder()
                        .enabled(true)
                        .totalCost(new BigDecimal("25.00"))
                        .build());

        MultiWallCalculateResponse result = service.calculateMultiWall(multiWallRequest);

        assertThat(result.getWalls()).singleElement().satisfies(wall -> {
            assertThat(wall.getCountertop().getTotalCost()).isEqualByComparingTo("55.00");
            assertThat(wall.getPlinth().getTotalCost()).isEqualByComparingTo("25.00");
        });
    }

    @Test
    void shouldUseWallPlinthHeightForComputedCountertopHeightInsteadOfProjectDefault() {
        MultiWallCalculateRequest multiWallRequest = MultiWallCalculateRequest.builder()
                .walls(List.of(ProjectWallRequest.builder()
                        .wallType(WallTypeEnum.MAIN)
                        .widthMm(2400)
                        .heightMm(2600)
                        .plinth(pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest.builder()
                                .enabled(true)
                                .heightMm(120)
                                .build())
                        .cabinets(List.of(ProjectCabinetRequest.builder()
                                .cabinetId("base-1")
                                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                                .positionX(0)
                                .positionY(0)
                                .width(600)
                                .height(720)
                                .depth(560)
                                .build()))
                        .build()))
                .build();

        service.calculateMultiWall(multiWallRequest);

        org.mockito.Mockito.verify(countertopService)
                .calculateCountertop(anyList(), any(), anyInt(), anyInt(), any(CountertopRunConstraints.class), anyInt());
        org.mockito.Mockito.verify(countertopService)
                .calculateCountertop(anyList(), any(), anyInt(), org.mockito.ArgumentMatchers.eq(120), any(CountertopRunConstraints.class), anyInt());
    }

    @Test
    void shouldAggregateIslandWarningsIntoMultiWallResponse() {
        ProjectWallRequest islandWall = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.ISLAND)
                .widthMm(2400)
                .heightMm(1500)
                .islandDepthMm(900)
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId("sink")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_SINK)
                        .positionX(0)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(560)
                        .build()))
                .build();

        when(islandApplianceWarningService.collectWarnings(islandWall))
                .thenReturn(List.of("warning.island.sink.plumbing"));
        when(islandClearanceValidator.collectWarnings(4000, 3000, islandWall))
                .thenReturn(List.of("warning.island.clearance.insufficient"));

        MultiWallCalculateResponse result = service.calculateMultiWall(MultiWallCalculateRequest.builder()
                .walls(List.of(islandWall))
                .roomWidthMm(4000)
                .roomDepthMm(3000)
                .build());

        assertThat(result.getIslandWarnings())
                .containsExactly(
                        "warning.island.sink.plumbing",
                        "warning.island.clearance.insufficient");
    }

    @Test
    void shouldReturnTwoCornerCountertopsAndIncludeBothCostsForUShapedProject() {
        ProjectWallRequest mainWall = createWallRequest("main-1", "main-2");
        ProjectWallRequest leftWall = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.LEFT)
                .widthMm(2200)
                .heightMm(2600)
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId("left-1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .positionX(0)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(500)
                        .build()))
                .build();
        ProjectWallRequest rightWall = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.RIGHT)
                .widthMm(2000)
                .heightMm(2600)
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId("right-1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .positionX(0)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(500)
                        .build()))
                .build();

        MultiWallCalculateRequest request = MultiWallCalculateRequest.builder()
                .walls(List.of(mainWall, leftWall, rightWall))
                .connections(List.of(
                        WallConnectionRequest.builder()
                                .wallIndexA(0)
                                .wallIndexB(1)
                                .connectionType(WallConnectionType.L_CORNER_LEFT)
                                .build(),
                        WallConnectionRequest.builder()
                                .wallIndexA(0)
                                .wallIndexB(2)
                                .connectionType(WallConnectionType.L_CORNER_RIGHT)
                                .build()))
                .build();

        when(cornerCountertopService.calculateCornerCountertop(any(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(
                        CornerCountertopResponse.builder()
                                .wallAIndex(0)
                                .wallBIndex(1)
                                .cornerWidthMm(600)
                                .cornerDepthMm(600)
                                .thicknessMm(38)
                                .jointType(CornerJointType.LYZWA)
                                .materialCost(new BigDecimal("120.00"))
                                .jointCost(new BigDecimal("15.00"))
                                .totalCost(new BigDecimal("135.00"))
                                .components(List.of())
                                .pricingComplete(true)
                                .missingPriceEntries(List.of())
                                .build(),
                        CornerCountertopResponse.builder()
                                .wallAIndex(0)
                                .wallBIndex(2)
                                .cornerWidthMm(620)
                                .cornerDepthMm(600)
                                .thicknessMm(38)
                                .jointType(CornerJointType.LYZWA)
                                .materialCost(new BigDecimal("130.00"))
                                .jointCost(new BigDecimal("20.00"))
                                .totalCost(new BigDecimal("150.00"))
                                .components(List.of())
                                .pricingComplete(true)
                                .missingPriceEntries(List.of())
                                .build());

        MultiWallCalculateResponse result = service.calculateMultiWall(request);

        assertThat(result.getCornerCountertops()).hasSize(2);
        assertThat(result.getTotalCornerCountertopCost()).isEqualByComparingTo("285.00");
        assertThat(result.getTotalProjectCost()).isEqualByComparingTo("1236.00");
    }

    @Test
    void shouldExposeCornerWarningsAsLayoutWarnings() {
        // MAIN: szafki 400 mm o głębokości 500 (zasięg 518) od narożnika; LEFT: szafka 2 mm za zasięgiem MAIN.
        ProjectWallRequest leftWall = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.LEFT)
                .widthMm(2200)
                .heightMm(2600)
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId("left-1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .positionX(2200 - 520 - 600)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(500)
                        .build()))
                .build();
        lenient().when(cornerCountertopService.calculateCornerCountertop(any(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(CornerCountertopResponse.builder().totalCost(BigDecimal.ZERO).pricingComplete(true).build());

        MultiWallCalculateResponse result = service.calculateMultiWall(MultiWallCalculateRequest.builder()
                .walls(List.of(createWallRequest("main-1", "main-2"), leftWall))
                .build());

        // Obie szafki MAIN (0–400 i 400–800) leżą w pasie boku szafki LEFT (zasięg 518 mm) — oba fronty zasłonięte.
        assertThat(result.getLayoutWarnings())
                .extracting(LayoutWarningResponse::getCode)
                .containsExactly(
                        "warning.corner.clearance.too.small",
                        "warning.corner.front.blocked",
                        "warning.corner.front.blocked");
        assertThat(result.getLayoutWarnings().get(1).getArguments())
                .containsEntry("cabinetId", "main-1")
                .containsEntry("blockingCabinetId", "left-1");
        assertThat(result.getLayoutWarnings().get(2).getArguments()).containsEntry("cabinetId", "main-2");
    }

    @Test
    void shouldAppendCountertopJointWarningsAfterCornerWarnings() {
        // Jak wyżej, ale blat LEFT jest kamienny — blaty łączone w narożniku różnią się materiałem.
        ProjectWallRequest leftWall = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.LEFT)
                .widthMm(2200)
                .heightMm(2600)
                .countertop(CountertopRequest.builder().materialType(CountertopMaterialType.STONE).build())
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId("left-1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .positionX(2200 - 520 - 600)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(500)
                        .build()))
                .build();
        lenient().when(cornerCountertopService.calculateCornerCountertop(any(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(CornerCountertopResponse.builder().totalCost(BigDecimal.ZERO).pricingComplete(true).build());

        MultiWallCalculateResponse result = service.calculateMultiWall(MultiWallCalculateRequest.builder()
                .walls(List.of(createWallRequest("main-1", "main-2"), leftWall))
                .build());

        assertThat(result.getLayoutWarnings())
                .extracting(LayoutWarningResponse::getCode)
                .endsWith("warning.countertop.joint.material.mismatch");
    }

    @Test
    void shouldLeaveLayoutWarningsNullWithoutCorners() {
        MultiWallCalculateResponse result = service.calculateMultiWall(MultiWallCalculateRequest.builder()
                .walls(List.of(createWallRequest("main-1", "main-2")))
                .build());

        assertThat(result.getLayoutWarnings()).isNull();
    }

    @Test
    void shouldDeriveCornerFromWallTypesWhenWallsAreSortedByTypeAndConnectionsAreMissing() {
        // Po ponownym wczytaniu projekt wraca ze ścianami posortowanymi po typie (LEFT < MAIN), bez connections.
        ProjectWallRequest leftWall = ProjectWallRequest.builder()
                .wallType(WallTypeEnum.LEFT)
                .widthMm(2200)
                .heightMm(2600)
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId("left-1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .positionX(0)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(500)
                        .build()))
                .build();
        ProjectWallRequest mainWall = createWallRequest("main-1", "main-2");

        when(cornerCountertopService.calculateCornerCountertop(any(), any(), any(), anyInt(), anyInt(), any()))
                .thenReturn(CornerCountertopResponse.builder()
                        .totalCost(new BigDecimal("100.00"))
                        .pricingComplete(true)
                        .build());

        MultiWallCalculateResponse result = service.calculateMultiWall(MultiWallCalculateRequest.builder()
                .walls(List.of(leftWall, mainWall))
                .build());

        // Bez connections i bez ustawienia na ścianie LEFT: domyślna łyżwa.
        verify(cornerCountertopService).calculateCornerCountertop(
                any(), any(), eq(CornerJointType.LYZWA), eq(1), eq(0), any());
        assertThat(result.getCornerCountertops()).hasSize(1);
    }

    @Test
    void shouldExposeEnclosureOuterWidthsInCabinetSummary() {
        ProjectCabinetRequest cabinetRequest = ProjectCabinetRequest.builder()
                .cabinetId("enc-1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .positionX(0)
                .positionY(0)
                .width(600)
                .height(720)
                .depth(500)
                .leftEnclosure(pl.lucki.furniture_api.kitchen.api.dto.request.EnclosureConfig.builder()
                        .type(EnclosureType.SIDE_PLATE_TO_FLOOR)
                        .build())
                .rightEnclosure(pl.lucki.furniture_api.kitchen.api.dto.request.EnclosureConfig.builder()
                        .type(EnclosureType.PARALLEL_FILLER_STRIP)
                        .build())
                .build();

        when(enclosureService.calculateOuterWidthMm(cabinetRequest.getLeftEnclosure(), 50)).thenReturn(18);
        when(enclosureService.calculateOuterWidthMm(cabinetRequest.getRightEnclosure(), 50)).thenReturn(50);

        MultiWallCalculateResponse response = service.calculateMultiWall(MultiWallCalculateRequest.builder()
                .walls(List.of(ProjectWallRequest.builder()
                        .wallType(WallTypeEnum.MAIN)
                        .widthMm(3000)
                        .heightMm(2600)
                        .cabinets(List.of(cabinetRequest))
                        .build()))
                .build());
        CabinetSummary result = response.getWalls().get(0).getCabinets().get(0);

        assertThat(result.getEnclosureLeftOuterWidthMm()).isEqualTo(18);
        assertThat(result.getEnclosureRightOuterWidthMm()).isEqualTo(50);
    }

    @Test
    void shouldReadUserSettingsOncePerSingleWallProjectCalculation() {
        service.calculateProject(request);

        org.mockito.Mockito.verify(userSettingsService, times(1)).getSettings();
    }

    @Test
    void shouldMapWallPlinthSettingsIntoPantryPassageCabinetRequest() {
        ProjectCabinetRequest pantryPassage = ProjectCabinetRequest.builder()
                .cabinetId("passage-1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.PANTRY_PASSAGE)
                .pantryPassageFrontType(FrontTypeEnum.ONE_DOOR)
                .positionX(0)
                .positionY(0)
                .width(900)
                .height(2200)
                .depth(120)
                .build();

        MultiWallCalculateRequest multiWallRequest = MultiWallCalculateRequest.builder()
                .walls(List.of(ProjectWallRequest.builder()
                        .wallType(WallTypeEnum.MAIN)
                        .widthMm(3000)
                        .heightMm(2600)
                        .plinth(pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest.builder()
                                .enabled(true)
                                .heightMm(120)
                                .setbackMm(55)
                                .build())
                        .cabinets(List.of(pantryPassage))
                        .build()))
                .build();

        service.calculateMultiWall(multiWallRequest);

        ArgumentCaptor<pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest> captor =
                ArgumentCaptor.forClass(pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest.class);
        verify(kitchenService).calculate(captor.capture());
        assertThat(captor.getValue().getAttachedPlinthHeightMm()).isEqualTo(120);
        assertThat(captor.getValue().getAttachedPlinthSetbackMm()).isEqualTo(55);
        assertThat(captor.getValue().getFrontType()).isEqualTo(FrontTypeEnum.ONE_DOOR);
    }

    @Test
    void shouldMapFrontMountingTypeIntoCalculationCabinetRequest() {
        request.getCabinets().get(0).setFrontMountingType(FrontMountingTypeEnum.INSET);

        service.calculateProject(request);

        ArgumentCaptor<pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest> captor =
                ArgumentCaptor.forClass(pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest.class);
        verify(kitchenService).calculate(captor.capture());
        assertThat(captor.getValue().getFrontMountingType()).isEqualTo(FrontMountingTypeEnum.INSET);
    }

    @Test
    void shouldPassProjectGrainDirectionsToEveryCabinetCalculation() {
        GrainDirections projectGrain = new GrainDirections(
                FrontGrainDirectionEnum.ALONG_WIDTH, null, PanelGrainDirectionEnum.ANY);
        ProjectCabinetRequest cabinet = ProjectCabinetRequest.builder()
                .cabinetId("cabinet-1")
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                .positionX(0)
                .positionY(0)
                .width(600)
                .height(720)
                .depth(560)
                .build();
        MultiWallCalculateRequest multiWallRequest = MultiWallCalculateRequest.builder()
                .grainDirections(projectGrain)
                .walls(List.of(ProjectWallRequest.builder()
                        .wallType(WallTypeEnum.MAIN)
                        .widthMm(3000)
                        .heightMm(2600)
                        .cabinets(List.of(cabinet))
                        .build()))
                .build();

        service.calculateMultiWall(multiWallRequest);

        ArgumentCaptor<CabinetRequest> captor = ArgumentCaptor.forClass(CabinetRequest.class);
        verify(kitchenService).calculate(captor.capture());
        assertThat(captor.getValue().getGrainDirections()).isEqualTo(projectGrain);
    }

    @Test
    void shouldMapDrawerLayoutAndDrainerFrontIntoCalculationRequests() {
        ProjectCabinetRequest drawers = ProjectCabinetRequest.builder()
                .cabinetId("drawers-custom")
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS)
                .drawerLayoutType(DrawerLayoutTypeEnum.CUSTOM)
                .drawerRequest(DrawerRequest.builder()
                        .drawerQuantity(3)
                        .drawerFrontDetails(List.of(
                                DrawerFrontDetail.builder().height(140).build(),
                                DrawerFrontDetail.builder().height(220).build(),
                                DrawerFrontDetail.builder().height(348).build()))
                        .build())
                .positionX(0)
                .positionY(0)
                .width(600)
                .height(720)
                .depth(560)
                .build();
        ProjectCabinetRequest drainer = ProjectCabinetRequest.builder()
                .cabinetId("drainer-doors")
                .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_DRAINER)
                .drainerFrontType(DrainerFrontTypeEnum.TWO_DOORS)
                .positionX(0)
                .positionY(1500)
                .width(800)
                .height(720)
                .depth(320)
                .build();
        MultiWallCalculateRequest multiWallRequest = MultiWallCalculateRequest.builder()
                .walls(List.of(ProjectWallRequest.builder()
                        .wallType(WallTypeEnum.MAIN)
                        .widthMm(3000)
                        .heightMm(2600)
                        .cabinets(List.of(drawers, drainer))
                        .build()))
                .build();

        service.calculateMultiWall(multiWallRequest);

        ArgumentCaptor<CabinetRequest> captor = ArgumentCaptor.forClass(CabinetRequest.class);
        verify(kitchenService, times(2)).calculate(captor.capture());
        CabinetRequest mappedDrawers = captor.getAllValues().stream()
                .filter(value -> value.getKitchenCabinetType() == KitchenCabinetTypeEnum.BASE_WITH_DRAWERS)
                .findFirst()
                .orElseThrow();
        CabinetRequest mappedDrainer = captor.getAllValues().stream()
                .filter(value -> value.getKitchenCabinetType() == KitchenCabinetTypeEnum.UPPER_DRAINER)
                .findFirst()
                .orElseThrow();
        assertThat(mappedDrawers.getDrawerLayoutType()).isEqualTo(DrawerLayoutTypeEnum.CUSTOM);
        assertThat(mappedDrawers.getDrawerRequest().getDrawerFrontDetails())
                .extracting(DrawerFrontDetail::getHeight)
                .containsExactly(140, 220, 348);
        assertThat(mappedDrainer.getDrainerFrontType()).isEqualTo(DrainerFrontTypeEnum.TWO_DOORS);
    }

    @Test
    void shouldMapLiftMechanismFieldsIntoCalculationCabinetRequest() {
        ProjectCabinetRequest liftUpCabinet = ProjectCabinetRequest.builder()
                .cabinetId("lift-hks")
                .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_LIFT_UP)
                .liftUp(true)
                .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HK_S)
                .allowThirdLiftMechanism(true)
                .positionX(0)
                .positionY(1200)
                .width(900)
                .height(500)
                .depth(340)
                .shelfQuantity(1)
                .build();

        MultiWallCalculateRequest multiWallRequest = MultiWallCalculateRequest.builder()
                .walls(List.of(ProjectWallRequest.builder()
                        .wallType(WallTypeEnum.MAIN)
                        .widthMm(3000)
                        .heightMm(2600)
                        .cabinets(List.of(liftUpCabinet))
                        .build()))
                .build();

        service.calculateMultiWall(multiWallRequest);

        ArgumentCaptor<pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest> captor =
                ArgumentCaptor.forClass(pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest.class);
        verify(kitchenService).calculate(captor.capture());
        assertThat(captor.getValue().isLiftUp()).isTrue();
        assertThat(captor.getValue().getLiftMechanismType()).isEqualTo(LiftMechanismTypeEnum.AVENTOS_HK_S);
        assertThat(captor.getValue().isAllowThirdLiftMechanism()).isTrue();
    }

    @Test
    void shouldMapHfUpperFrontHeightIntoCalculationCabinetRequest() {
        ProjectCabinetRequest hfAsymmetricCabinet = ProjectCabinetRequest.builder()
                .cabinetId("lift-hf-asym")
                .kitchenCabinetType(KitchenCabinetTypeEnum.UPPER_LIFT_UP)
                .liftUp(true)
                .liftMechanismType(LiftMechanismTypeEnum.AVENTOS_HF_TOP)
                .hfUpperFrontHeightMm(550)
                .positionX(0)
                .positionY(1200)
                .width(600)
                .height(700)
                .depth(340)
                .shelfQuantity(1)
                .build();

        MultiWallCalculateRequest multiWallRequest = MultiWallCalculateRequest.builder()
                .walls(List.of(ProjectWallRequest.builder()
                        .wallType(WallTypeEnum.MAIN)
                        .widthMm(3000)
                        .heightMm(2600)
                        .cabinets(List.of(hfAsymmetricCabinet))
                        .build()))
                .build();

        service.calculateMultiWall(multiWallRequest);

        ArgumentCaptor<pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest> captor =
                ArgumentCaptor.forClass(pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest.class);
        verify(kitchenService).calculate(captor.capture());
        assertThat(captor.getValue().getLiftMechanismType()).isEqualTo(LiftMechanismTypeEnum.AVENTOS_HF_TOP);
        assertThat(captor.getValue().getHfUpperFrontHeightMm()).isEqualTo(550);
    }

    private CabinetResponse createCabinetResponse(String boardName) {
        return CabinetResponse.builder()
                .boardTotalCost(new BigDecimal("100.00"))
                .componentTotalCost(new BigDecimal("50.00"))
                .wasteTotalCost(new BigDecimal("10.00"))
                .jobTotalCost(new BigDecimal("25.00"))
                .summaryCosts(new BigDecimal("185.00"))
                .boards(new TreeSet<>(Set.of(BoardDto.builder()
                        .boardName(boardName)
                        .sideX(720)
                        .sideY(500)
                        .boardThickness(18)
                        .veneerX(0)
                        .veneerY(0)
                        .color("WHITE")
                        .veneerColor("WHITE")
                        .material("CHIPBOARD")
                        .quantity(1)
                        .build())))
                .components(new TreeSet<>(Set.of(
                        HingeComponent.builder()
                                .category("HINGE")
                                .model("BLUM_STANDARD_QUIET")
                                .quantity(2)
                                .totalPrice(new BigDecimal("50.00"))
                                .build(),
                        SheetWasteDto.builder()
                                .category("SHEET_WASTE")
                                .model("MATERIAL.CHIPBOARD")
                                .additionalInfo(List.of("18 mm", "COLOR.WHITE"))
                                .quantity(1.53)
                                .totalPrice(new BigDecimal("10.00"))
                                .build())))
                .jobs(new TreeSet<>(Set.of(
                        MillingDto.builder()
                                .category("MILLING")
                                .type("HINGE_MILLING")
                                .quantity(10)
                                .totalPrice(new BigDecimal("20.00"))
                                .build(),
                        CuttingDto.builder()
                                .category("BOARD_CUTTING")
                                .type("NORMAL_LESS_THAN_20")
                                .quantity(7)
                                .material("CHIPBOARD")
                                .color("WHITE")
                                .thickness(18)
                                .totalPrice(new BigDecimal("5.00"))
                                .build())))
                .build();
    }

    private ProjectWallRequest createWallRequest(String firstCabinetId, String secondCabinetId) {
        return ProjectWallRequest.builder()
                .wallType(WallTypeEnum.MAIN)
                .widthMm(3600)
                .heightMm(2600)
                .cabinets(List.of(
                        ProjectCabinetRequest.builder()
                                .cabinetId(firstCabinetId)
                                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                                .positionX(0)
                                .positionY(0)
                                .width(400)
                                .height(720)
                                .depth(500)
                                .build(),
                        ProjectCabinetRequest.builder()
                                .cabinetId(secondCabinetId)
                                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                                .positionX(400)
                                .positionY(0)
                                .width(400)
                                .height(720)
                                .depth(500)
                                .build()))
                .build();
    }
}
