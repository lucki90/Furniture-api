package pl.lucki.furniture_api.kitchen.domain.project;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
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
 * Serwis do kalkulacji całego projektu kuchni. Orchestruje walidację placementu, kalkulację poszczególnych szafek,
 * blatów, cokołów i blend oraz agregację wyników.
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

    /**
     * Kalkuluje cały projekt kuchni.
     *
     * @param request żądanie z wymiarami ściany i listą szafek
     * @return odpowiedź z layoutem i kosztami
     */
    public KitchenProjectResponse calculateProject(KitchenProjectRequest request) {
        log.info("Starting kitchen project calculation for {} cabinets on wall {}x{}mm",
                request.getCabinets().size(),
                request.getWall().getLength(),
                request.getWall().getHeight());

        // 1. Walidacja placementu - rzuci wyjątek jeśli szafki się nie mieszczą
        placementValidator.validate(request.getWall(), request.getCabinets());

        // 2. Kalkulacja każdej szafki
        UserDimensionSettings dimSettings = userSettingsService.getDimensionSettings();
        List<CabinetSummary> cabinetSummaries = new ArrayList<>();
        for (ProjectCabinetRequest cabinetRequest : request.getCabinets()) {
            CabinetSummary summary = calculateSingleCabinet(cabinetRequest, dimSettings);
            cabinetSummaries.add(summary);
        }

        // 3. Agregacja wyników
        return buildProjectResponse(request.getWall(), cabinetSummaries);
    }

    /**
     * Kalkuluje pojedynczą szafkę i tworzy jej podsumowanie. Public version for use by other services.
     */
    public CabinetSummary calculateSingleCabinetPublic(ProjectCabinetRequest cabinetRequest) {
        return calculateSingleCabinet(cabinetRequest, userSettingsService.getDimensionSettings());
    }

    /**
     * Kalkuluje pojedynczą szafkę i tworzy jej podsumowanie.
     *
     * <p><b>TODO [odpad per-szafka]:</b> Odpad i cięcia są tutaj obliczane <em>osobno dla każdej szafki</em>
     * (bin-packing per-szafka). W rzeczywistości hurtownia/tartak tnie cały materiał naraz, więc wspólne pakowanie
     * dałoby mniejszy odpad i dokładniejsze cięcia.
     *
     * <p>Żeby to naprawić, trzeba zmienić architekturę przepływu danych w {@link #calculateSingleWall}:
     * <ol>
     *   <li>Zebrać {@code BoardDto} ze wszystkich szafek ściany (bez uruchamiania cięcia).</li>
     *   <li>Uruchomić {@link pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator#calculate}
     *       raz na połączonym zestawie płyt.</li>
     *   <li>Przepisać wyniki (odpad, długość cięcia) z powrotem do {@code CabinetSummary}
     *       proporcjonalnie do udziału płyt każdej szafki — lub trzymać globalny odpad per-ściana.</li>
     * </ol>
     * Uwaga: zmiana wpłynie na granularność BOM — obecnie każda szafka ma własny {@code wasteCost}.
     * Przy globalnym packingu trzeba zdecydować, czy rozbijamy odpad per-szafka (proporcjonalnie),
     * czy pokazujemy tylko jeden wiersz odpadu na całą ścianę.
     */
    private CabinetSummary calculateSingleCabinet(ProjectCabinetRequest cabinetRequest,
            UserDimensionSettings dimensionSettings) {
        log.debug("Calculating cabinet '{}' of type {}",
                cabinetRequest.getCabinetId(),
                cabinetRequest.getKitchenCabinetType());

        // Konwertuj na CabinetRequest używany przez istniejący serwis
        CabinetRequest request = mapToCabinetRequest(cabinetRequest, dimensionSettings);

        // Wykonaj kalkulację przez istniejący serwis
        CabinetResponse response = kitchenService.calculate(request);

        // Zmapuj wynik na CabinetSummary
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

    /**
     * Mapuje ProjectCabinetRequest na CabinetRequest z ustawieniami wymiarów technicznych.
     */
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
                .segments(pcr.getSegments())  // dla TALL_CABINET
                .cornerRequest(pcr.getCornerRequest())  // dla CORNER_CABINET
                .bottomWreathOnFloor(pcr.isBottomWreathOnFloor())
                .sinkFrontType(pcr.getSinkFrontType())        // dla BASE_SINK
                .sinkApronEnabled(pcr.isSinkApronEnabled())   // dla BASE_SINK
                .sinkApronHeightMm(pcr.getSinkApronHeightMm()) // dla BASE_SINK
                .cooktopType(pcr.getCooktopType())            // dla BASE_COOKTOP
                .cooktopFrontType(pcr.getCooktopFrontType())  // dla BASE_COOKTOP
                .hoodFrontType(pcr.getHoodFrontType())        // dla UPPER_HOOD
                .hoodScreenEnabled(pcr.isHoodScreenEnabled()) // dla UPPER_HOOD
                .hoodScreenHeightMm(pcr.getHoodScreenHeightMm()) // dla UPPER_HOOD
                .ovenHeightType(pcr.getOvenHeightType())      // dla BASE_OVEN
                .ovenLowerSectionType(pcr.getOvenLowerSectionType()) // dla BASE_OVEN
                .ovenApronEnabled(pcr.isOvenApronEnabled())   // dla BASE_OVEN
                .ovenApronHeightMm(pcr.getOvenApronHeightMm()) // dla BASE_OVEN
                .fridgeSectionType(pcr.getFridgeSectionType())      // dla BASE_FRIDGE
                .lowerFrontHeightMm(pcr.getLowerFrontHeightMm())    // dla BASE_FRIDGE (TWO_DOORS)
                .fridgeFreestandingType(pcr.getFridgeFreestandingType()) // dla BASE_FRIDGE_FREESTANDING
                .liftUp(pcr.isLiftUp())                       // dla UPPER_ONE_DOOR / UPPER_TWO_DOOR
                .isFrontExtended(pcr.isFrontExtended())       // dla UPPER_ONE_DOOR / UPPER_TWO_DOOR
                .cascadeSegments(pcr.getCascadeSegments())    // dla UPPER_CASCADE — per-segment H/D/frontType
                .dimensionSettings(dimensionSettings)
                .build();
    }

    /**
     * Buduje odpowiedź projektu z agregacją kosztów.
     */
    private KitchenProjectResponse buildProjectResponse(
            KitchenWallRequest wall,
            List<CabinetSummary> cabinets) {

        // Oblicz zużycie szerokości dla szafek dolnych (Y = 0) i górnych (Y > 0)
        int usedWidthBottom = 0;
        int usedWidthTop = 0;

        for (CabinetSummary cabinet : cabinets) {
            if (isBottomCabinet(cabinet)) {
                usedWidthBottom += cabinet.getWidth();
            } else {
                usedWidthTop += cabinet.getWidth();
            }
        }

        // Agregacja kosztów
        BigDecimal totalBoardCost = BigDecimal.ZERO;
        BigDecimal totalComponentCost = BigDecimal.ZERO;
        BigDecimal totalJobCost = BigDecimal.ZERO;
        BigDecimal totalProjectCost = BigDecimal.ZERO;

        for (CabinetSummary cabinet : cabinets) {
            totalBoardCost = totalBoardCost.add(nullSafe(cabinet.getBoardCost()));
            totalComponentCost = totalComponentCost.add(nullSafe(cabinet.getComponentCost()));
            totalJobCost = totalJobCost.add(nullSafe(cabinet.getJobCost()));
            totalProjectCost = totalProjectCost.add(nullSafe(cabinet.getTotalCost()));
        }

        // Sprawdź czy wszystko się mieści
        boolean fits = usedWidthBottom <= wall.getLength() && usedWidthTop <= wall.getLength();

        log.info("Kitchen project calculated: {} cabinets, total cost: {}, fits: {}",
                cabinets.size(), totalProjectCost, fits);

        return KitchenProjectResponse.builder()
                .wall(WallSummary.builder()
                        .length(wall.getLength())
                        .height(wall.getHeight())
                        .build())
                .cabinets(cabinets)
                .usedWidthBottom(usedWidthBottom)
                .remainingWidthBottom(wall.getLength() - usedWidthBottom)
                .usedWidthTop(usedWidthTop)
                .remainingWidthTop(wall.getLength() - usedWidthTop)
                .fits(fits)
                .totalBoardCost(totalBoardCost)
                .totalComponentCost(totalComponentCost)
                .totalJobCost(totalJobCost)
                .totalProjectCost(totalProjectCost)
                .build();
    }

    /**
     * Szafka dolna ma pozycję Y = 0 (stoi na podłodze).
     */
    private boolean isBottomCabinet(CabinetSummary cabinet) {
        // Przyjmujemy że szafki z Y < 500mm są dolne (stojące)
        // Szafki górne mają Y >= 500mm (np. 1400mm od podłogi)
        return cabinet.getPositionY() < 500;
    }

    private BigDecimal nullSafe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    // ============ Multi-wall calculation ============

    /**
     * Kalkuluje projekt kuchni z wieloma ścianami.
     *
     * @param request żądanie z listą ścian i ich szafkami
     * @return odpowiedź z kalkulacją per ściana i agregacją
     */
    public MultiWallCalculateResponse calculateMultiWall(MultiWallCalculateRequest request) {
        log.info("Starting multi-wall kitchen calculation for {} walls",
                request.getWalls().size());

        List<WallCalculationSummary> wallSummaries = new ArrayList<>();

        // Agregacja globalna
        BigDecimal totalBoardCost = BigDecimal.ZERO;
        BigDecimal totalComponentCost = BigDecimal.ZERO;
        BigDecimal totalWasteCost = BigDecimal.ZERO;
        BigDecimal totalJobCost = BigDecimal.ZERO;
        BigDecimal totalEnclosureCost = BigDecimal.ZERO;
        BigDecimal totalUpperFillerCost = BigDecimal.ZERO;
        BigDecimal totalProjectCost = BigDecimal.ZERO;
        int totalCabinetCount = 0;
        boolean allFit = true;

        // Kalkuluj każdą ścianę
        for (ProjectWallRequest wallRequest : request.getWalls()) {
            WallCalculationSummary wallSummary = calculateSingleWall(wallRequest);
            wallSummaries.add(wallSummary);

            // Agreguj koszty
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

    /**
     * Kalkuluje pojedynczą ścianę z jej szafkami, blatem, cokołem i blendami.
     */
    private WallCalculationSummary calculateSingleWall(ProjectWallRequest wallRequest) {
        log.debug("Calculating wall {} with {} cabinets",
                wallRequest.getWallType(),
                wallRequest.getCabinets() != null ? wallRequest.getCabinets().size() : 0);

        List<ProjectCabinetRequest> cabinets = wallRequest.getCabinets();
        if (cabinets == null) {
            cabinets = new ArrayList<>();
        }

        // Walidacja placementu dla tej ściany
        placementValidator.validateForWall(
                wallRequest.getWallType(),
                wallRequest.getWidthMm(),
                wallRequest.getHeightMm(),
                cabinets);

        // Kalkulacja każdej szafki
        UserDimensionSettings dimSettings = userSettingsService.getDimensionSettings();
        List<CabinetSummary> cabinetSummaries = new ArrayList<>();
        for (ProjectCabinetRequest cabinetRequest : cabinets) {
            CabinetSummary summary = calculateSingleCabinet(cabinetRequest, dimSettings);
            cabinetSummaries.add(summary);
        }

        // Kalkulacja blatu
        CountertopResponse countertopResponse = countertopService.calculateCountertop(
                cabinets,
                wallRequest.getCountertop(),
                wallRequest.getWidthMm());

        // Kalkulacja cokołu
        PlinthResponse plinthResponse = plinthService.calculatePlinth(
                cabinets,
                wallRequest.getPlinth());

        // Kalkulacja blend
        List<FillerPanelResponse> fillerPanelResponses = fillerPanelService.calculateFillerPanels(
                wallRequest.getFillerPanels());

        // Kalkulacja obudów bocznych
        UserSettingsResponse settings = userSettingsService.getSettings();
        List<EnclosureResponse> enclosureResponses = enclosureService.calculateEnclosures(cabinets, settings);

        // Kalkulacja blendy górnej (listwa nad szafkami wiszącymi, z podziałem przy > 2800mm)
        int upperFillerHeightMm = settings.getDefaultUpperFillerHeightMm() != null
                ? settings.getDefaultUpperFillerHeightMm()
                : 0;
        UpperFillerResponse upperFillerResponse = upperFillerService.calculateUpperFiller(
                cabinets, upperFillerHeightMm);

        // Oblicz zużycie szerokości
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
            wasteCost = wasteCost.add(nullSafe(
                    cabinet.getWasteCost())); // TODO [odpad per-szafka]: suma per-szafka — patrz Javadoc calculateSingleCabinet()
            jobCost = jobCost.add(nullSafe(cabinet.getJobCost()));
            cabinetsCost = cabinetsCost.add(nullSafe(cabinet.getTotalCost()));
        }

        // Koszt blatu
        BigDecimal countertopCost = countertopResponse.isEnabled()
                ? nullSafe(countertopResponse.getTotalCost())
                : BigDecimal.ZERO;

        // Koszt cokołu
        BigDecimal plinthCost = plinthResponse.isEnabled()
                ? nullSafe(plinthResponse.getTotalCost())
                : BigDecimal.ZERO;

        // Koszt blend
        BigDecimal fillerPanelsCost = fillerPanelResponses.stream()
                .map(FillerPanelResponse::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Koszt obudów bocznych
        BigDecimal enclosuresCost = enclosureResponses.stream()
                .map(EnclosureResponse::getTotalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Koszt blendy górnej
        BigDecimal upperFillerCost = upperFillerResponse.isEnabled()
                ? nullSafe(upperFillerResponse.getTotalCost())
                : BigDecimal.ZERO;

        // Całkowity koszt ściany
        BigDecimal wallTotalCost = cabinetsCost
                .add(countertopCost)
                .add(plinthCost)
                .add(fillerPanelsCost)
                .add(enclosuresCost)
                .add(upperFillerCost);

        boolean fits = usedWidthBottom <= wallRequest.getWidthMm()
                && usedWidthTop <= wallRequest.getWidthMm();

        return WallCalculationSummary.builder()
                .wallType(wallRequest.getWallType())
                .widthMm(wallRequest.getWidthMm())
                .heightMm(wallRequest.getHeightMm())
                .cabinets(cabinetSummaries)
                .countertop(countertopResponse)
                .plinth(plinthResponse)
                .fillerPanels(fillerPanelResponses)
                .enclosures(enclosureResponses)
                .upperFiller(upperFillerResponse)
                .cabinetCount(cabinetSummaries.size())
                .usedWidthBottom(usedWidthBottom)
                .remainingWidthBottom(wallRequest.getWidthMm() - usedWidthBottom)
                .usedWidthTop(usedWidthTop)
                .remainingWidthTop(wallRequest.getWidthMm() - usedWidthTop)
                .fits(fits)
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
}
