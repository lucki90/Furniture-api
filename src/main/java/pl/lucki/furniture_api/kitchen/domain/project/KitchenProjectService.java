package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.CountertopRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.FillerPanelRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.PlinthRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.FillerPanelResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallCalculationSummary;
import pl.lucki.furniture_api.kitchen.api.dto.response.WallSummary;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerResponse;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthCalculationService;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

/**
 * Serwis do kalkulacji calego projektu kuchni. Orchestruje walidacje placementu, kalkulacje poszczegolnych szafek,
 * blatow, cokolow i blend oraz agregacje wynikow.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class KitchenProjectService {

    private final PlacementValidator placementValidator;
    private final KitchenService kitchenService;
    private final CountertopCalculationService countertopService;
    private final PlinthCalculationService plinthService;
    private final FillerPanelCalculationService fillerPanelService;
    private final EnclosureCalculationService enclosureService;
    private final UpperFillerCalculationService upperFillerService;
    private final UserSettingsService userSettingsService;

    public KitchenProjectResponse calculateProject(KitchenProjectRequest request) {
        log.info("Starting kitchen project calculation for {} cabinets on wall {}x{}mm",
                request.getCabinets().size(),
                request.getWall().getLength(),
                request.getWall().getHeight());

        placementValidator.validate(request.getWall(), request.getCabinets());

        UserDimensionSettings dimSettings = userSettingsService.getDimensionSettings();
        List<CabinetSummary> cabinetSummaries = new ArrayList<>();
        for (ProjectCabinetRequest cabinetRequest : request.getCabinets()) {
            cabinetSummaries.add(calculateSingleCabinet(cabinetRequest, dimSettings));
        }

        WallCalculationSummary wallSummary = calculateWallSummary(
                request.getWall().getLength(),
                request.getWall().getHeight(),
                request.getCabinets(),
                cabinetSummaries,
                null,
                null,
                null);

        return buildProjectResponse(request.getWall(), wallSummary);
    }

    public CabinetSummary calculateSingleCabinetPublic(ProjectCabinetRequest cabinetRequest) {
        return calculateSingleCabinet(cabinetRequest, userSettingsService.getDimensionSettings());
    }

    /**
     * TODO [odpad per-szafka]:
     * Odpad i ciecia sa tutaj obliczane osobno dla kazdej szafki. Wspolny bin-packing dla calej sciany dalby
     * dokladniejsze wyniki i mniejszy odpad.
     */
    private CabinetSummary calculateSingleCabinet(
            ProjectCabinetRequest cabinetRequest,
            UserDimensionSettings dimensionSettings) {
        log.debug("Calculating cabinet '{}' of type {}",
                cabinetRequest.getCabinetId(),
                cabinetRequest.getKitchenCabinetType());

        CabinetRequest request = mapToCabinetRequest(cabinetRequest, dimensionSettings);
        CabinetResponse response = kitchenService.calculate(request);

        return CabinetSummary.builder()
                .cabinetId(cabinetRequest.getCabinetId())
                .kitchenCabinetType(cabinetRequest.getKitchenCabinetType().name())
                .positionX(cabinetRequest.getPositionX())
                .positionY(cabinetRequest.getPositionY())
                .width(cabinetRequest.getWidth())
                .height(cabinetRequest.getHeight())
                .depth(cabinetRequest.getDepth())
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

    private CabinetRequest mapToCabinetRequest(ProjectCabinetRequest pcr, UserDimensionSettings dimensionSettings) {
        return CabinetRequest.builder()
                .kitchenCabinetType(pcr.getKitchenCabinetType())
                .openingType(pcr.getOpeningType())
                .height(pcr.getHeight())
                .width(pcr.getWidth())
                .depth(pcr.getDepth())
                .shelfQuantity(pcr.getShelfQuantity())
                .varnishedFront(pcr.isVarnishedFront())
                .materialRequest(pcr.getMaterialRequest())
                .drawerRequest(pcr.getDrawerRequest())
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
                .ovenHeightType(pcr.getOvenHeightType())
                .ovenLowerSectionType(pcr.getOvenLowerSectionType())
                .ovenApronEnabled(pcr.isOvenApronEnabled())
                .ovenApronHeightMm(pcr.getOvenApronHeightMm())
                .fridgeSectionType(pcr.getFridgeSectionType())
                .lowerFrontHeightMm(pcr.getLowerFrontHeightMm())
                .fridgeFreestandingType(pcr.getFridgeFreestandingType())
                .liftUp(pcr.isLiftUp())
                .isFrontExtended(pcr.isFrontExtended())
                .cascadeSegments(pcr.getCascadeSegments())
                .dimensionSettings(dimensionSettings)
                .build();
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
        log.info("Starting multi-wall kitchen calculation for {} walls", request.getWalls().size());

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

        for (ProjectWallRequest wallRequest : request.getWalls()) {
            WallCalculationSummary wallSummary = calculateSingleWall(wallRequest);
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

        log.info("Multi-wall calculation completed: {} walls, {} cabinets, total cost: {}, all fit: {}",
                wallSummaries.size(), totalCabinetCount, totalProjectCost, allFit);

        return MultiWallCalculateResponse.builder()
                .walls(wallSummaries)
                .wallCount(wallSummaries.size())
                .totalCabinetCount(totalCabinetCount)
                .allFit(allFit)
                .totalBoardCost(totalBoardCost)
                .totalComponentCost(totalComponentCost)
                .totalWasteCost(totalWasteCost)
                .totalJobCost(totalJobCost)
                .totalEnclosureCost(totalEnclosureCost)
                .totalUpperFillerCost(totalUpperFillerCost)
                .totalProjectCost(totalProjectCost)
                .build();
    }

    private WallCalculationSummary calculateSingleWall(ProjectWallRequest wallRequest) {
        log.debug("Calculating wall {} with {} cabinets",
                wallRequest.getWallType(),
                wallRequest.getCabinets() != null ? wallRequest.getCabinets().size() : 0);

        List<ProjectCabinetRequest> cabinets = wallRequest.getCabinets();
        if (cabinets == null) {
            cabinets = new ArrayList<>();
        }

        placementValidator.validateForWall(
                wallRequest.getWallType(),
                wallRequest.getWidthMm(),
                wallRequest.getHeightMm(),
                cabinets);

        UserDimensionSettings dimSettings = userSettingsService.getDimensionSettings();
        List<CabinetSummary> cabinetSummaries = new ArrayList<>();
        for (ProjectCabinetRequest cabinetRequest : cabinets) {
            cabinetSummaries.add(calculateSingleCabinet(cabinetRequest, dimSettings));
        }

        WallCalculationSummary summary = calculateWallSummary(
                wallRequest.getWidthMm(),
                wallRequest.getHeightMm(),
                cabinets,
                cabinetSummaries,
                wallRequest.getCountertop(),
                wallRequest.getPlinth(),
                wallRequest.getFillerPanels());
        summary.setWallType(wallRequest.getWallType());
        return summary;
    }

    private WallCalculationSummary calculateWallSummary(
            int wallWidthMm,
            int wallHeightMm,
            List<ProjectCabinetRequest> cabinets,
            List<CabinetSummary> cabinetSummaries,
            CountertopRequest countertopRequest,
            PlinthRequest plinthRequest,
            List<FillerPanelRequest> fillerPanels) {

        CountertopResponse countertopResponse = countertopService.calculateCountertop(cabinets, countertopRequest, wallWidthMm);
        PlinthResponse plinthResponse = plinthService.calculatePlinth(cabinets, plinthRequest);
        List<FillerPanelResponse> fillerPanelResponses = fillerPanelService.calculateFillerPanels(fillerPanels);

        UserSettingsResponse settings = userSettingsService.getSettings();
        List<EnclosureResponse> enclosureResponses = enclosureService.calculateEnclosures(cabinets, settings);

        int upperFillerHeightMm = settings.getDefaultUpperFillerHeightMm() != null
                ? settings.getDefaultUpperFillerHeightMm()
                : 0;
        UpperFillerResponse upperFillerResponse = upperFillerService.calculateUpperFiller(cabinets, upperFillerHeightMm);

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

        BigDecimal countertopCost = countertopResponse.isEnabled() ? nullSafe(countertopResponse.getTotalCost()) : BigDecimal.ZERO;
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

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
