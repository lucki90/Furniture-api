package pl.lucki.furniture_api.domain.cabinet;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.grain.GrainDirectionResolver;
import pl.lucki.furniture_api.domain.board.grain.GrainDirections;
import pl.lucki.furniture_api.domain.board.BoardService;
import pl.lucki.furniture_api.domain.board.merge.BoardMergeService;
import pl.lucki.furniture_api.domain.board.pricing.BoardPricingService;
import pl.lucki.furniture_api.domain.board.validation.CabinetRequestValidator;
import pl.lucki.furniture_api.domain.component.ComponentService;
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
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

@Slf4j
@Service
@RequiredArgsConstructor
public class AloneStandingCabinetService {

    private final PriceCatalogFacade priceCatalogFacade;
    private final BoardService boardService;
    private final BoardMergeService boardMergeService;
    private final BoardPricingService boardPricingService;
    private final ComponentService componentService;
    private final JobService jobService;
    private final OptimalCuttingCalculator optimalCuttingCalculator;
    private final CabinetRequestValidator cabinetRequestValidator;
    private final UserSettingsService userSettingsService;

    private static BigDecimal sumTotalPrices(Stream<BigDecimal> prices) {
        return prices
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public CabinetResponse calculate(CabinetRequest cabinetRequest) {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        cabinetRequest.setDimensionSettings(loadDimensionSettingsOrDefault());
        UserSettingsResponse userSettings = loadUserSettingsOrDefault();
        cabinetRequest.setGrainDirections(GrainDirectionResolver.resolve(
                cabinetRequest.getGrainDirections(), userGrainDirections(userSettings)));
        cabinetRequestValidator.validate(cabinetRequest);

        List<ComponentDto> componentList = new ArrayList<>();
        List<JobDto> jobList = new ArrayList<>();
        Set<BoardDto> boardSet = boardService.getAllBoards(cabinetRequest, componentList, priceCatalogFacade);
        Set<ComponentDto> componentSet = componentService.getAllComponents(
                cabinetRequest,
                boardSet,
                componentList,
                priceCatalogFacade);
        Set<JobDto> jobSet = jobService.getAllJobs(
                cabinetRequest,
                jobList,
                boardSet,
                componentSet,
                priceCatalogFacade,
                buildCuttingSettings(userSettings));

        BigDecimal boardTotalCost = sumTotalPrices(boardSet.stream().map(BoardDto::getTotalPrice));
        BigDecimal wasteTotalCost = sumTotalPrices(componentSet.stream()
                .filter(SheetWasteDto.class::isInstance)
                .map(ComponentDto::getTotalPrice));
        BigDecimal componentTotalCost = sumTotalPrices(componentSet.stream()
                .filter(c -> !(c instanceof SheetWasteDto))
                .map(ComponentDto::getTotalPrice));
        BigDecimal jobTotalCost = sumTotalPrices(jobSet.stream().map(JobDto::getTotalPrice));

        return CabinetResponse.builder()
                .boards(boardSet)
                .boardTotalCost(boardTotalCost)
                .components(componentSet)
                .componentTotalCost(componentTotalCost)
                .wasteTotalCost(wasteTotalCost)
                .jobs(jobSet)
                .jobTotalCost(jobTotalCost)
                .summaryCosts(boardTotalCost.add(componentTotalCost).add(wasteTotalCost).add(jobTotalCost))
                .build();
    }

    public CabinetResponse calculate(List<CabinetRequest> cabinetRequests) {
        Objects.requireNonNull(cabinetRequests, "cabinetRequests cannot be null");

        List<CabinetResponse> responseList = new ArrayList<>();
        for (CabinetRequest cabinetRequest : cabinetRequests) {
            responseList.add(calculate(cabinetRequest));
        }

        Set<BoardDto> boardResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            boardResult = boardMergeService.sumDuplicates(cabinetResponse.getBoards(), boardResult);
        }
        boardPricingService.assignPrices(boardResult, priceCatalogFacade);

        Set<ComponentDto> componentResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            Set<ComponentDto> withoutWaste = cabinetResponse.getComponents().stream()
                    .filter(c -> !(c instanceof SheetWasteDto))
                    .collect(Collectors.toCollection(TreeSet::new));
            componentResult = componentService.sumDuplicates(withoutWaste, componentResult);
        }
        componentService.assignPriceInfoToComponents(componentResult, priceCatalogFacade);

        Set<JobDto> jobResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            Set<JobDto> withoutCutting = cabinetResponse.getJobs().stream()
                    .filter(j -> !(j instanceof CuttingDto))
                    .collect(Collectors.toCollection(TreeSet::new));
            jobResult = jobService.sumDuplicates(withoutCutting, jobResult);
        }

        CuttingCalculationResult cuttingResult = optimalCuttingCalculator.calculate(boardResult,
                buildCuttingSettings());
        componentResult.addAll(cuttingResult.wasteComponents());
        componentService.assignPriceInfoToComponents(new TreeSet<>(cuttingResult.wasteComponents()),
                priceCatalogFacade);
        jobResult.addAll(cuttingResult.cuttingJobs());
        jobService.assignPriceInfoToJobs(new TreeSet<>(cuttingResult.cuttingJobs()), priceCatalogFacade);

        BigDecimal boardTotalCost = sumTotalPrices(boardResult.stream().map(BoardDto::getTotalPrice));
        BigDecimal wasteTotalCost = sumTotalPrices(componentResult.stream()
                .filter(SheetWasteDto.class::isInstance)
                .map(ComponentDto::getTotalPrice));
        BigDecimal componentTotalCost = sumTotalPrices(componentResult.stream()
                .filter(c -> !(c instanceof SheetWasteDto))
                .map(ComponentDto::getTotalPrice));
        BigDecimal jobTotalCost = sumTotalPrices(jobResult.stream().map(JobDto::getTotalPrice));

        return CabinetResponse.builder()
                .boards(boardResult)
                .boardTotalCost(boardTotalCost)
                .components(componentResult)
                .componentTotalCost(componentTotalCost)
                .wasteTotalCost(wasteTotalCost)
                .jobs(jobResult)
                .jobTotalCost(jobTotalCost)
                .summaryCosts(boardTotalCost.add(componentTotalCost).add(wasteTotalCost).add(jobTotalCost))
                .build();
    }

    private CuttingSettings buildCuttingSettings() {
        return buildCuttingSettings(loadUserSettingsOrDefault());
    }

    private static GrainDirections userGrainDirections(UserSettingsResponse settings) {
        return new GrainDirections(
                settings.getFrontGrainDirection(),
                settings.getSideGrainDirection(),
                settings.getPanelGrainDirection());
    }

    private CuttingSettings buildCuttingSettings(UserSettingsResponse settings) {
        return CuttingSettings.of(
                Boolean.TRUE.equals(settings.getWasteChipboardEnabled()),
                Boolean.TRUE.equals(settings.getWasteHdfEnabled()),
                Boolean.TRUE.equals(settings.getWasteMdfEnabled()),
                Boolean.TRUE.equals(settings.getGrainContinuityEnabled()),
                WasteSheetSizeMode.fromString(settings.getDefaultSheetSizeMode()),
                CuttingSettings.resolveKerfMm(settings.getCuttingKerfMm()),
                OptimizationPriority.fromString(settings.getCuttingOptimizationPriority()));
    }

    private UserSettingsResponse loadUserSettingsOrDefault() {
        try {
            UserSettingsResponse settings = userSettingsService.getSettings();
            if (settings == null) {
                log.warn("Could not load user settings for cutting because settings are null - using defaults");
                return defaultUserSettings();
            }
            return settings;
        } catch (RuntimeException e) {
            log.warn("Could not load user settings for cutting - using defaults: {}", e.getMessage());
            return defaultUserSettings();
        }
    }

    private UserDimensionSettings loadDimensionSettingsOrDefault() {
        try {
            UserDimensionSettings settings = userSettingsService.getDimensionSettings();
            if (settings != null) {
                return settings;
            }
            log.warn("Could not load dimension settings because settings are null - using defaults");
        } catch (RuntimeException e) {
            log.warn("Could not load dimension settings - using defaults: {}", e.getMessage());
        }
        return UserDimensionSettings.defaults();
    }

    private UserSettingsResponse defaultUserSettings() {
        return UserSettingsResponse.builder()
                .wasteChipboardEnabled(CuttingSettings.DEFAULT.wasteFilter().chipboardEnabled())
                .wasteHdfEnabled(CuttingSettings.DEFAULT.wasteFilter().hdfEnabled())
                .wasteMdfEnabled(CuttingSettings.DEFAULT.wasteFilter().mdfEnabled())
                .grainContinuityEnabled(CuttingSettings.DEFAULT.grainContinuityEnabled())
                .defaultSheetSizeMode(CuttingSettings.DEFAULT.sheetSizeMode().name())
                .cuttingKerfMm(CuttingSettings.DEFAULT.kerfMm())
                .cuttingOptimizationPriority(CuttingSettings.DEFAULT.optimizationPriority().name())
                .build();
    }
}
