package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.board.merge.BoardMergeService;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.JobService;
import pl.lucki.furniture_api.domain.job.cutting.CuttingCalculationResult;
import pl.lucki.furniture_api.domain.job.cutting.CuttingDto;
import pl.lucki.furniture_api.domain.job.cutting.CuttingSettings;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.job.cutting.OptimizationPriority;
import pl.lucki.furniture_api.domain.job.cutting.SheetWasteDto;
import pl.lucki.furniture_api.domain.job.cutting.WasteSheetSizeMode;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.FillerPanelRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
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
import pl.lucki.furniture_api.kitchen.api.dto.response.WallSummary;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.countertop.CornerCountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerResponse;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthCalculationService;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerGeometrySettings;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerRunTrimResolver;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CornerRunTrims;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CountertopJointValidator;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallPlacementValidator;
import pl.lucki.furniture_api.kitchen.domain.project.corner.CrossWallValidationResult;
import pl.lucki.furniture_api.kitchen.domain.project.corner.WallCorner;
import pl.lucki.furniture_api.kitchen.domain.project.corner.WallRunTrims;
import pl.lucki.furniture_api.kitchen.domain.project.corner.WallTopology;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;

/**
 * Serwis do kalkulacji calego projektu kuchni. Orchestruje walidacje placementu, kalkulacje poszczegolnych szafek,
 * blatow, cokolow i blend oraz agregacje wynikow.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KitchenProjectService {

    private static final int DEFAULT_FILLER_WIDTH_MM = 50;
    private static final int DEFAULT_PLINTH_HEIGHT_MM = 100;
    private static final int DEFAULT_PLINTH_SETBACK_MM = 40;
    private static final int DEFAULT_UPPER_FILLER_HEIGHT_MM = 0;
    private final PlacementValidator placementValidator;
    private final KitchenService kitchenService;
    private final CountertopCalculationService countertopService;
    private final PlinthCalculationService plinthService;
    private final FillerPanelCalculationService fillerPanelService;
    private final EnclosureCalculationService enclosureService;
    private final UpperFillerCalculationService upperFillerService;
    private final UserSettingsService userSettingsService;
    private final BoardMergeService boardMergeService;
    private final OptimalCuttingCalculator optimalCuttingCalculator;
    private final JobService jobService;
    private final PriceCatalogFacade priceCatalogFacade;
    private final WallConnectionValidator wallConnectionValidator;
    private final CornerCountertopCalculationService cornerCountertopService;
    private final IslandApplianceWarningService islandApplianceWarningService;
    private final IslandClearanceValidator islandClearanceValidator;
    private final CrossWallPlacementValidator crossWallPlacementValidator;
    private final CornerRunTrimResolver cornerRunTrimResolver;

    public KitchenProjectResponse calculateProject(KitchenProjectRequest request) {
        log.info("Starting kitchen project calculation for {} cabinets on wall {}x{}mm",
                request.getCabinets().size(),
                request.getWall().getLength(),
                request.getWall().getHeight());

        placementValidator.validate(request.getWall(), request.getCabinets());

        UserDimensionSettings dimSettings = userSettingsService.getDimensionSettings();
        UserSettingsResponse settings = userSettingsService.getSettings();
        int defaultFillerWidthMm = defaultFillerWidthMm(settings);
        int attachedPlinthHeightMm = defaultPlinthHeightMm(settings);
        int attachedPlinthSetbackMm = defaultPlinthSetbackMm(settings);
        List<CabinetSummary> cabinetSummaries = new ArrayList<>();
        for (ProjectCabinetRequest cabinetRequest : request.getCabinets()) {
            // Jednościenny KitchenProjectRequest nie ma nadpisania słoja — obowiązują ustawienia użytkownika.
            cabinetSummaries.add(calculateSingleCabinet(
                    cabinetRequest,
                    dimSettings,
                    defaultFillerWidthMm,
                    attachedPlinthHeightMm,
                    attachedPlinthSetbackMm,
                    null));
        }

        WallCalculationSummary wallSummary = calculateWallSummary(
                WallTypeEnum.MAIN,
                request.getWall().getLength(),
                request.getWall().getHeight(),
                settings,
                null,
                request.getCabinets(),
                cabinetSummaries,
                null,
                null,
                null,
                WallRunTrims.NONE);

        return buildProjectResponse(request.getWall(), wallSummary);
    }

    public CabinetSummary calculateSingleCabinetPublic(
            ProjectCabinetRequest cabinetRequest, GrainDirections projectGrainDirections) {
        UserSettingsResponse settings = userSettingsService.getSettings();
        return calculateSingleCabinet(
                cabinetRequest,
                userSettingsService.getDimensionSettings(),
                defaultFillerWidthMm(settings),
                defaultPlinthHeightMm(settings),
                defaultPlinthSetbackMm(settings),
                projectGrainDirections);
    }

    /**
     * W pojedynczej kalkulacji szafki koszty odpadu i ciecia pochodza z lokalnego wyniku kitchenService. Dla kalkulacji
     * wielosciennej sa one pozniej usuwane z poziomu szafki i agregowane globalnie dla calego projektu.
     */
    private CabinetSummary calculateSingleCabinet(
            ProjectCabinetRequest cabinetRequest,
            UserDimensionSettings dimensionSettings,
            int defaultFillerWidthMm,
            int attachedPlinthHeightMm,
            int attachedPlinthSetbackMm,
            GrainDirections projectGrainDirections) {
        log.debug("Calculating cabinet '{}' of type {}",
                cabinetRequest.getCabinetId(),
                cabinetRequest.getKitchenCabinetType());

        CabinetRequest request = mapToCabinetRequest(
                cabinetRequest,
                dimensionSettings,
                attachedPlinthHeightMm,
                attachedPlinthSetbackMm);
        request.setGrainDirections(projectGrainDirections);
        CabinetResponse response = kitchenService.calculate(request);

        return CabinetSummary.builder()
                .cabinetId(cabinetRequest.getCabinetId())
                .kitchenCabinetType(cabinetRequest.getKitchenCabinetType().name())
                .cornerMechanism(cabinetRequest.getCornerRequest() != null
                        && cabinetRequest.getCornerRequest().getMechanism() != null
                        ? cabinetRequest.getCornerRequest().getMechanism().name()
                        : null)
                .positionX(cabinetRequest.getPositionX())
                .positionY(cabinetRequest.getPositionY())
                .width(cabinetRequest.getWidth())
                .height(cabinetRequest.getHeight())
                .depth(cabinetRequest.getDepth())
                .enclosureLeftOuterWidthMm(enclosureService.calculateOuterWidthMm(
                        cabinetRequest.getLeftEnclosure(), defaultFillerWidthMm))
                .enclosureRightOuterWidthMm(enclosureService.calculateOuterWidthMm(
                        cabinetRequest.getRightEnclosure(), defaultFillerWidthMm))
                .boards(response.getBoards())
                .components(response.getComponents())
                .jobs(response.getJobs())
                .boardCost(response.getBoardTotalCost())
                .componentCost(response.getComponentTotalCost())
                .wasteCost(response.getWasteTotalCost())
                .jobCost(response.getJobTotalCost())
                .totalCost(response.getSummaryCosts())
                .build();
    }

    private CabinetRequest mapToCabinetRequest(
            ProjectCabinetRequest pcr,
            UserDimensionSettings dimensionSettings,
            int attachedPlinthHeightMm,
            int attachedPlinthSetbackMm) {
        return CabinetRequest.builder()
                .kitchenCabinetType(pcr.getKitchenCabinetType())
                .openingType(pcr.getOpeningType())
                .frontType(resolveProjectFrontType(pcr))
                .frontMountingType(pcr.getFrontMountingType())
                .height(pcr.getHeight())
                .width(pcr.getWidth())
                .depth(pcr.getDepth())
                .shelfQuantity(pcr.getShelfQuantity())
                .varnishedFront(pcr.isVarnishedFront())
                .materialRequest(pcr.getMaterialRequest())
                .drawerRequest(pcr.getDrawerRequest())
                .drawerLayoutType(pcr.getDrawerLayoutType())
                .cargoVariant(pcr.getCargoVariant())
                .cargoBrand(pcr.getCargoBrand())
                .segments(pcr.getSegments())
                .cornerRequest(pcr.getCornerRequest())
                .bottomWreathOnFloor(pcr.isBottomWreathOnFloor())
                .sinkFrontType(pcr.getSinkFrontType())
                .sinkApronEnabled(pcr.isSinkApronEnabled())
                .sinkApronHeightMm(pcr.getSinkApronHeightMm())
                .cooktopType(pcr.getCooktopType())
                .cooktopFrontType(pcr.getCooktopFrontType())
                .hoodFrontType(pcr.getHoodFrontType())
                .hoodScreenEnabled(pcr.isHoodScreenEnabled())
                .hoodScreenHeightMm(pcr.getHoodScreenHeightMm())
                .drainerFrontType(pcr.getDrainerFrontType())
                .ovenHeightType(pcr.getOvenHeightType())
                .ovenLowerSectionType(pcr.getOvenLowerSectionType())
                .ovenApronEnabled(pcr.isOvenApronEnabled())
                .ovenApronHeightMm(pcr.getOvenApronHeightMm())
                .fridgeSectionType(pcr.getFridgeSectionType())
                .lowerFrontHeightMm(pcr.getLowerFrontHeightMm())
                .fridgeFreestandingType(pcr.getFridgeFreestandingType())
                .liftUp(pcr.isLiftUp())
                .liftMechanismType(pcr.getLiftMechanismType())
                .allowThirdLiftMechanism(pcr.isAllowThirdLiftMechanism())
                .hfUpperFrontHeightMm(pcr.getHfUpperFrontHeightMm())
                .isFrontExtended(pcr.isFrontExtended())
                .cascadeSegments(pcr.getCascadeSegments())
                .attachedPlinthHeightMm(resolveAttachedPlinthHeightMm(
                        pcr.getKitchenCabinetType(),
                        attachedPlinthHeightMm))
                .attachedPlinthSetbackMm(resolveAttachedPlinthSetbackMm(
                        pcr.getKitchenCabinetType(),
                        attachedPlinthHeightMm,
                        attachedPlinthSetbackMm))
                .dimensionSettings(dimensionSettings)
                .build();
    }

    private FrontTypeEnum resolveProjectFrontType(ProjectCabinetRequest request) {
        if (request.getKitchenCabinetType() != KitchenCabinetTypeEnum.PANTRY_PASSAGE) {
            return null;
        }
        return request.getPantryPassageFrontType() != null
                ? request.getPantryPassageFrontType()
                : FrontTypeEnum.TWO_DOORS;
    }

    private KitchenProjectResponse buildProjectResponse(KitchenWallRequest wall, WallCalculationSummary wallSummary) {
        log.info("Kitchen project calculated: {} cabinets, total cost: {}, fits: {}",
                wallSummary.getCabinetCount(), wallSummary.getWallTotalCost(), wallSummary.isFits());

        return KitchenProjectResponse.builder()
                .wall(WallSummary.builder()
                        .length(wall.getLength())
                        .height(wall.getHeight())
                        .build())
                .cabinets(wallSummary.getCabinets())
                .countertop(wallSummary.getCountertop())
                .plinth(wallSummary.getPlinth())
                .fillerPanels(wallSummary.getFillerPanels())
                .enclosures(wallSummary.getEnclosures())
                .upperFiller(wallSummary.getUpperFiller())
                .usedWidthBottom(wallSummary.getUsedWidthBottom())
                .remainingWidthBottom(wallSummary.getRemainingWidthBottom())
                .usedWidthTop(wallSummary.getUsedWidthTop())
                .remainingWidthTop(wallSummary.getRemainingWidthTop())
                .fits(wallSummary.isFits())
                .totalBoardCost(wallSummary.getBoardCost())
                .totalComponentCost(wallSummary.getComponentCost())
                .totalJobCost(wallSummary.getJobCost())
                .totalWasteCost(wallSummary.getWasteCost())
                .totalCountertopCost(wallSummary.getCountertopCost())
                .totalPlinthCost(wallSummary.getPlinthCost())
                .totalFillerPanelsCost(wallSummary.getFillerPanelsCost())
                .totalEnclosuresCost(wallSummary.getEnclosuresCost())
                .totalUpperFillerCost(wallSummary.getUpperFillerCost())
                .totalProjectCost(wallSummary.getWallTotalCost())
                .build();
    }

    public MultiWallCalculateResponse calculateMultiWall(MultiWallCalculateRequest request) {
        log.info("Starting multi-wall kitchen calculation for {} walls, {} connections",
                request.getWalls().size(),
                request.getConnections() != null ? request.getConnections().size() : 0);

        // Waliduj przysłane połączenia ścian (13.0) — indeksy, typy, duplikaty. Geometria narożników
        // pochodzi jednak z typów ścian (WallTopologyResolver); połączenia są tylko podpowiedzią łączenia blatu.
        List<WallConnectionRequest> connections = request.getConnections();
        if (connections != null && !connections.isEmpty()) {
            wallConnectionValidator.validate(connections, request.getWalls());
        }

        // Najpierw walidacja każdej ściany (wymiary, nakładanie na ścianie), potem narożniki między ścianami —
        // przed kalkulacją szafek, bo preparery modyfikują requesty szafek.
        request.getWalls().forEach(placementValidator::validateForWall);
        CornerGeometrySettings cornerSettings = CornerGeometrySettings.from(userSettingsService.getSettings());
        CrossWallValidationResult crossWall = crossWallPlacementValidator.validate(
                request.getWalls(), connections, cornerSettings);
        WallTopology topology = crossWall.topology();
        // Blat i cokół w narożnikach: kwadrat narożny należy tylko do ściany-właściciela.
        CornerRunTrims runTrims = cornerRunTrimResolver.resolve(request.getWalls(), topology, cornerSettings);
        List<LayoutWarningResponse> layoutWarnings = new ArrayList<>(crossWall.warnings());
        layoutWarnings.addAll(CountertopJointValidator.validate(request.getWalls(), runTrims));

        List<WallCalculationSummary> wallSummaries = new ArrayList<>();
        BigDecimal totalBoardCost = BigDecimal.ZERO;
        BigDecimal totalComponentCost = BigDecimal.ZERO;
        BigDecimal totalWasteCost = BigDecimal.ZERO;
        BigDecimal totalJobCost = BigDecimal.ZERO;
        BigDecimal totalEnclosureCost = BigDecimal.ZERO;
        BigDecimal totalUpperFillerCost = BigDecimal.ZERO;
        BigDecimal totalProjectCost = BigDecimal.ZERO;
        int totalCabinetCount = 0;
        boolean allFit = true;

        for (int wallIndex = 0; wallIndex < request.getWalls().size(); wallIndex++) {
            ProjectWallRequest wallRequest = request.getWalls().get(wallIndex);
            WallCalculationSummary wallSummary = calculateSingleWall(
                    wallRequest, true, runTrims.trimsFor(wallIndex), request.getGrainDirections());
            wallSummaries.add(wallSummary);

            totalBoardCost = totalBoardCost.add(nullSafe(wallSummary.getBoardCost()));
            totalComponentCost = totalComponentCost.add(nullSafe(wallSummary.getComponentCost()));
            totalWasteCost = totalWasteCost.add(nullSafe(wallSummary.getWasteCost()));
            totalJobCost = totalJobCost.add(nullSafe(wallSummary.getJobCost()));
            totalEnclosureCost = totalEnclosureCost.add(nullSafe(wallSummary.getEnclosuresCost()));
            totalUpperFillerCost = totalUpperFillerCost.add(nullSafe(wallSummary.getUpperFillerCost()));
            totalProjectCost = totalProjectCost.add(nullSafe(wallSummary.getWallTotalCost()));
            totalCabinetCount += wallSummary.getCabinetCount();
            if (!wallSummary.isFits()) {
                allFit = false;
            }
        }

        ProjectCuttingAggregation projectCutting = calculateProjectCutting(wallSummaries);
        BigDecimal globalWasteCost = sumTotalPrices(projectCutting.wasteComponents().stream()
                .map(ComponentDto::getTotalPrice));
        BigDecimal globalCuttingCost = sumTotalPrices(projectCutting.cuttingJobs().stream()
                .map(JobDto::getTotalPrice));
        totalWasteCost = globalWasteCost;
        totalJobCost = totalJobCost.add(globalCuttingCost);
        totalProjectCost = totalProjectCost.add(globalWasteCost).add(globalCuttingCost);

        // 13.1: narożne segmenty blatu dla każdego narożnika projektu
        List<CornerCountertopResponse> cornerCountertops = calculateCornerCountertops(
                topology, runTrims, wallSummaries);
        BigDecimal totalCornerCountertopCost = cornerCountertops.stream()
                .map(CornerCountertopResponse::getTotalCost)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalProjectCost = totalProjectCost.add(totalCornerCountertopCost);

        log.info(
                "Multi-wall calculation completed: {} walls, {} cabinets, {} corner countertops, total cost: {}, all fit: {}",
                wallSummaries.size(), totalCabinetCount, cornerCountertops.size(), totalProjectCost, allFit);
        List<String> islandWarnings = collectIslandWarnings(request);

        return MultiWallCalculateResponse.builder()
                .walls(wallSummaries)
                .wallCount(wallSummaries.size())
                .totalCabinetCount(totalCabinetCount)
                .allFit(allFit)
                .totalBoardCost(totalBoardCost)
                .totalComponentCost(totalComponentCost)
                .totalWasteCost(totalWasteCost)
                .globalWasteComponents(projectCutting.wasteComponents())
                .totalJobCost(totalJobCost)
                .globalCuttingJobs(projectCutting.cuttingJobs())
                .totalEnclosureCost(totalEnclosureCost)
                .totalUpperFillerCost(totalUpperFillerCost)
                .totalProjectCost(totalProjectCost)
                .cornerCountertops(cornerCountertops.isEmpty() ? null : cornerCountertops)
                .totalCornerCountertopCost(totalCornerCountertopCost)
                .islandWarnings(islandWarnings.isEmpty() ? null : islandWarnings)
                .layoutWarnings(layoutWarnings.isEmpty() ? null : layoutWarnings)
                .build();
    }

    private WallCalculationSummary calculateSingleWall(ProjectWallRequest wallRequest,
            boolean projectLevelCuttingAggregation,
            WallRunTrims runTrims,
            GrainDirections projectGrainDirections) {
        log.debug("Calculating wall {} with {} cabinets",
                wallRequest.getWallType(),
                wallRequest.getCabinets() != null ? wallRequest.getCabinets().size() : 0);

        List<ProjectCabinetRequest> cabinets = wallRequest.getCabinets();
        if (cabinets == null) {
            cabinets = new ArrayList<>();
        }

        UserDimensionSettings dimSettings = userSettingsService.getDimensionSettings();
        UserSettingsResponse settings = userSettingsService.getSettings();
        int defaultFillerWidthMm = defaultFillerWidthMm(settings);
        int attachedPlinthHeightMm = resolveWallAttachedPlinthHeightMm(wallRequest.getPlinth(), settings);
        int attachedPlinthSetbackMm = resolveWallAttachedPlinthSetbackMm(wallRequest.getPlinth(), settings);
        List<CabinetSummary> cabinetSummaries = new ArrayList<>();
        for (ProjectCabinetRequest cabinetRequest : cabinets) {
            CabinetSummary summary = calculateSingleCabinet(
                    cabinetRequest,
                    dimSettings,
                    defaultFillerWidthMm,
                    attachedPlinthHeightMm,
                    attachedPlinthSetbackMm,
                    projectGrainDirections);
            cabinetSummaries.add(projectLevelCuttingAggregation ? sanitizeForProjectAggregation(summary) : summary);
        }

        WallCalculationSummary summary = calculateWallSummary(
                wallRequest.getWallType(),
                wallRequest.getWidthMm(),
                wallRequest.getHeightMm(),
                settings,
                wallRequest,
                cabinets,
                cabinetSummaries,
                wallRequest.getCountertop(),
                wallRequest.getPlinth(),
                wallRequest.getFillerPanels(),
                runTrims);
        summary.setWallType(wallRequest.getWallType());
        return summary;
    }

    private CabinetSummary sanitizeForProjectAggregation(CabinetSummary summary) {
        Set<ComponentDto> componentsWithoutWaste = summary.getComponents().stream()
                .filter(c -> !(c instanceof SheetWasteDto))
                .collect(java.util.stream.Collectors.toCollection(TreeSet::new));
        Set<JobDto> jobsWithoutCutting = summary.getJobs().stream()
                .filter(j -> !(j instanceof CuttingDto))
                .collect(java.util.stream.Collectors.toCollection(TreeSet::new));

        BigDecimal sanitizedJobCost = sumTotalPrices(jobsWithoutCutting.stream().map(JobDto::getTotalPrice));
        BigDecimal totalCost = nullSafe(summary.getBoardCost())
                .add(nullSafe(summary.getComponentCost()))
                .add(sanitizedJobCost);

        return CabinetSummary.builder()
                .cabinetId(summary.getCabinetId())
                .kitchenCabinetType(summary.getKitchenCabinetType())
                .cornerMechanism(summary.getCornerMechanism())
                .positionX(summary.getPositionX())
                .positionY(summary.getPositionY())
                .width(summary.getWidth())
                .height(summary.getHeight())
                .depth(summary.getDepth())
                .enclosureLeftOuterWidthMm(summary.getEnclosureLeftOuterWidthMm())
                .enclosureRightOuterWidthMm(summary.getEnclosureRightOuterWidthMm())
                .boards(summary.getBoards())
                .components(componentsWithoutWaste)
                .jobs(jobsWithoutCutting)
                .boardCost(summary.getBoardCost())
                .componentCost(summary.getComponentCost())
                .wasteCost(BigDecimal.ZERO)
                .jobCost(sanitizedJobCost)
                .totalCost(totalCost)
                .build();
    }

    private List<String> collectIslandWarnings(MultiWallCalculateRequest request) {
        List<String> warnings = new ArrayList<>();
        for (ProjectWallRequest wallRequest : request.getWalls()) {
            warnings.addAll(islandApplianceWarningService.collectWarnings(wallRequest));
            warnings.addAll(islandClearanceValidator.collectWarnings(
                    request.getRoomWidthMm(), request.getRoomDepthMm(), wallRequest));
        }
        return warnings.stream().distinct().toList();
    }

    private WallCalculationSummary calculateWallSummary(
            WallTypeEnum wallType,
            int wallWidthMm,
            int wallHeightMm,
            UserSettingsResponse settings,
            ProjectWallRequest wallRequest,
            List<ProjectCabinetRequest> cabinets,
            List<CabinetSummary> cabinetSummaries,
            CountertopRequest countertopRequest,
            PlinthRequest plinthRequest,
            List<FillerPanelRequest> fillerPanels,
            WallRunTrims runTrims) {

        int defaultPlinthHeightMm = defaultPlinthHeightMm(settings);
        int countertopPlinthHeightMm = resolveCountertopPlinthHeightMm(plinthRequest, defaultPlinthHeightMm);
        int countertopCutAllowanceMm = countertopCutAllowanceMm(settings);
        CountertopResponse countertopResponse = wallType == WallTypeEnum.ISLAND && wallRequest != null
                ? countertopService.calculateIslandCountertop(wallRequest, cabinets, countertopRequest,
                countertopPlinthHeightMm, countertopCutAllowanceMm)
                : countertopService.calculateCountertop(cabinets, countertopRequest, wallWidthMm,
                        countertopPlinthHeightMm, runTrims.countertop(), countertopCutAllowanceMm);
        PlinthResponse plinthResponse = wallType == WallTypeEnum.ISLAND && wallRequest != null
                ? plinthService.calculatePlinth(wallRequest, cabinets, plinthRequest)
                : plinthService.calculatePlinth(cabinets, plinthRequest, runTrims.plinth());
        List<FillerPanelResponse> fillerPanelResponses = fillerPanelService.calculateFillerPanels(fillerPanels);

        List<EnclosureResponse> enclosureResponses = enclosureService.calculateEnclosures(wallRequest, cabinets,
                settings);

        int upperFillerHeightMm = defaultUpperFillerHeightMm(settings);
        UpperFillerResponse upperFillerResponse = upperFillerService.calculateUpperFiller(cabinets,
                upperFillerHeightMm);

        int usedWidthBottom = 0;
        int usedWidthTop = 0;
        BigDecimal cabinetsCost = BigDecimal.ZERO;
        BigDecimal boardCost = BigDecimal.ZERO;
        BigDecimal componentCost = BigDecimal.ZERO;
        BigDecimal wasteCost = BigDecimal.ZERO;
        BigDecimal jobCost = BigDecimal.ZERO;

        for (CabinetSummary cabinet : cabinetSummaries) {
            if (isBottomCabinet(cabinet)) {
                usedWidthBottom += cabinet.getWidth();
            } else {
                usedWidthTop += cabinet.getWidth();
            }
            boardCost = boardCost.add(nullSafe(cabinet.getBoardCost()));
            componentCost = componentCost.add(nullSafe(cabinet.getComponentCost()));
            wasteCost = wasteCost.add(nullSafe(cabinet.getWasteCost()));
            jobCost = jobCost.add(nullSafe(cabinet.getJobCost()));
            cabinetsCost = cabinetsCost.add(nullSafe(cabinet.getTotalCost()));
        }

        BigDecimal countertopCost =
                countertopResponse.isEnabled() ? nullSafe(countertopResponse.getTotalCost()) : BigDecimal.ZERO;
        BigDecimal plinthCost = plinthResponse.isEnabled() ? nullSafe(plinthResponse.getTotalCost()) : BigDecimal.ZERO;
        BigDecimal fillerPanelsCost = fillerPanelResponses.stream()
                .map(FillerPanelResponse::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal enclosuresCost = enclosureResponses.stream()
                .map(EnclosureResponse::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal upperFillerCost = upperFillerResponse.isEnabled()
                ? nullSafe(upperFillerResponse.getTotalCost())
                : BigDecimal.ZERO;

        BigDecimal wallTotalCost = cabinetsCost
                .add(countertopCost)
                .add(plinthCost)
                .add(fillerPanelsCost)
                .add(enclosuresCost)
                .add(upperFillerCost);

        return WallCalculationSummary.builder()
                .widthMm(wallWidthMm)
                .heightMm(wallHeightMm)
                .cabinets(cabinetSummaries)
                .countertop(countertopResponse)
                .plinth(plinthResponse)
                .fillerPanels(fillerPanelResponses)
                .enclosures(enclosureResponses)
                .upperFiller(upperFillerResponse)
                .cabinetCount(cabinetSummaries.size())
                .usedWidthBottom(usedWidthBottom)
                .remainingWidthBottom(wallWidthMm - usedWidthBottom)
                .usedWidthTop(usedWidthTop)
                .remainingWidthTop(wallWidthMm - usedWidthTop)
                .fits(usedWidthBottom <= wallWidthMm && usedWidthTop <= wallWidthMm)
                .boardCost(boardCost)
                .componentCost(componentCost)
                .wasteCost(wasteCost)
                .jobCost(jobCost)
                .cabinetsCost(cabinetsCost)
                .countertopCost(countertopCost)
                .plinthCost(plinthCost)
                .fillerPanelsCost(fillerPanelsCost)
                .enclosuresCost(enclosuresCost)
                .upperFillerCost(upperFillerCost)
                .wallTotalCost(wallTotalCost)
                .build();
    }

    private boolean isBottomCabinet(CabinetSummary cabinet) {
        return cabinet.getPositionY() < 500;
    }

    private ProjectCuttingAggregation calculateProjectCutting(List<WallCalculationSummary> wallSummaries) {
        Set<BoardDto> mergedBoards = new TreeSet<>();

        for (WallCalculationSummary wallSummary : wallSummaries) {
            for (CabinetSummary cabinet : wallSummary.getCabinets()) {
                mergedBoards = boardMergeService.sumDuplicates(cabinet.getBoards(), mergedBoards);
            }
        }

        if (mergedBoards.isEmpty()) {
            return new ProjectCuttingAggregation(new TreeSet<>(), new TreeSet<>());
        }

        CuttingCalculationResult cuttingResult = optimalCuttingCalculator.calculate(mergedBoards,
                buildCuttingSettings());
        Set<JobDto> cuttingJobs = new TreeSet<>(cuttingResult.cuttingJobs());
        jobService.assignPriceInfoToJobs(cuttingJobs, priceCatalogFacade);

        return new ProjectCuttingAggregation(
                new TreeSet<>(cuttingResult.wasteComponents()),
                cuttingJobs);
    }

    private CuttingSettings buildCuttingSettings() {
        UserSettingsResponse settings = userSettingsService.getSettings();
        if (settings == null) {
            return CuttingSettings.DEFAULT;
        }
        return CuttingSettings.of(
                Boolean.TRUE.equals(settings.getWasteChipboardEnabled()),
                Boolean.TRUE.equals(settings.getWasteHdfEnabled()),
                Boolean.TRUE.equals(settings.getWasteMdfEnabled()),
                Boolean.TRUE.equals(settings.getGrainContinuityEnabled()),
                WasteSheetSizeMode.fromString(settings.getDefaultSheetSizeMode()),
                CuttingSettings.resolveKerfMm(settings.getCuttingKerfMm()),
                OptimizationPriority.fromString(settings.getCuttingOptimizationPriority()));
    }

    private BigDecimal sumTotalPrices(java.util.stream.Stream<BigDecimal> prices) {
        return prices
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private int defaultFillerWidthMm(UserSettingsResponse settings) {
        return settings != null && settings.getDefaultFillerWidthMm() != null
                ? settings.getDefaultFillerWidthMm()
                : DEFAULT_FILLER_WIDTH_MM;
    }

    private int defaultPlinthHeightMm(UserSettingsResponse settings) {
        return settings != null && settings.getDefaultPlinthHeightMm() != null
                ? settings.getDefaultPlinthHeightMm()
                : DEFAULT_PLINTH_HEIGHT_MM;
    }

    /** Zapas na docięcie każdego końca formatki blatu; bez ustawienia — brak zapasu. */
    private int countertopCutAllowanceMm(UserSettingsResponse settings) {
        return settings != null && settings.getCountertopCutAllowanceMm() != null
                ? Math.max(0, settings.getCountertopCutAllowanceMm())
                : 0;
    }

    private int defaultUpperFillerHeightMm(UserSettingsResponse settings) {
        return settings != null && settings.getDefaultUpperFillerHeightMm() != null
                ? settings.getDefaultUpperFillerHeightMm()
                : DEFAULT_UPPER_FILLER_HEIGHT_MM;
    }

    private int defaultPlinthSetbackMm(UserSettingsResponse settings) {
        return settings != null && settings.getDefaultPlinthSetbackMm() != null
                ? settings.getDefaultPlinthSetbackMm()
                : DEFAULT_PLINTH_SETBACK_MM;
    }

    private int resolveCountertopPlinthHeightMm(PlinthRequest plinthRequest, int defaultPlinthHeightMm) {
        return plinthRequest != null && plinthRequest.getHeightMm() != null
                ? plinthRequest.getHeightMm()
                : defaultPlinthHeightMm;
    }

    private int resolveWallAttachedPlinthHeightMm(PlinthRequest plinthRequest, UserSettingsResponse settings) {
        if (plinthRequest != null && !plinthRequest.isEnabled()) {
            return 0;
        }
        if (plinthRequest != null && plinthRequest.getHeightMm() != null) {
            return plinthRequest.getHeightMm();
        }
        return defaultPlinthHeightMm(settings);
    }

    private int resolveWallAttachedPlinthSetbackMm(PlinthRequest plinthRequest, UserSettingsResponse settings) {
        if (plinthRequest != null && !plinthRequest.isEnabled()) {
            return 0;
        }
        if (plinthRequest != null) {
            return plinthRequest.getSetbackMm();
        }
        return defaultPlinthSetbackMm(settings);
    }

    private Integer resolveAttachedPlinthHeightMm(KitchenCabinetTypeEnum cabinetType, int heightMm) {
        return cabinetType == KitchenCabinetTypeEnum.PANTRY_PASSAGE ? heightMm : null;
    }

    private Integer resolveAttachedPlinthSetbackMm(
            KitchenCabinetTypeEnum cabinetType,
            int attachedPlinthHeightMm,
            int setbackMm) {
        if (cabinetType != KitchenCabinetTypeEnum.PANTRY_PASSAGE) {
            return null;
        }
        return attachedPlinthHeightMm > 0 ? setbackMm : 0;
    }

    /**
     * Oblicza połączenia blatów dla wszystkich narożników projektu. Wywoływane po zakończeniu kalkulacji wszystkich
     * ścian, gdy dostępne są już wyniki blatów per ściana. Kwadrat narożny jest częścią blatu ściany-właściciela,
     * więc połączenie nie ma własnego materiału.
     *
     * <p>Projekt bez narożników (pojedyncza ściana, wyspa) zwraca pustą listę.</p>
     */
    private List<CornerCountertopResponse> calculateCornerCountertops(
            WallTopology topology,
            CornerRunTrims runTrims,
            List<WallCalculationSummary> wallSummaries) {

        List<CornerCountertopResponse> result = new ArrayList<>();
        for (WallCorner wallCorner : topology.corners()) {
            int aIdx = wallCorner.wallIndexA();
            int bIdx = wallCorner.wallIndexB();
            WallCalculationSummary wallA = wallSummaries.get(aIdx);
            WallCalculationSummary wallB = wallSummaries.get(bIdx);

            CornerCountertopResponse corner = cornerCountertopService.calculateCornerCountertop(
                    wallA, wallB, wallCorner.joint().type(), aIdx, bIdx, runTrims.countertopOwnerOf(wallCorner));
            result.add(corner);

            log.debug("Corner countertop [{}-{}]: cost={}", aIdx, bIdx, corner.getTotalCost());
        }
        return result;
    }

    private record ProjectCuttingAggregation(Set<ComponentDto> wasteComponents, Set<JobDto> cuttingJobs) {

    }
}
