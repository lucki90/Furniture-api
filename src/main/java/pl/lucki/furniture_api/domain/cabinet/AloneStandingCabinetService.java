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
import pl.lucki.furniture_api.domain.job.cutting.SheetWasteDto;
import pl.lucki.furniture_api.domain.job.cutting.WasteSheetSizeMode;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;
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

    public CabinetResponse calculate(CabinetRequest cabinetRequest) {
        cabinetRequestValidator.validate(cabinetRequest);
        List<ComponentDto> componentList = new ArrayList<>();
        List<JobDto> jobList = new ArrayList<>();
        Set<BoardDto> boardSet = boardService.getAllBoards(cabinetRequest, componentList, priceCatalogFacade);
        Set<ComponentDto> componentSet = componentService.getAllComponents(cabinetRequest, boardSet, componentList,
                priceCatalogFacade);
        Set<JobDto> jobSet = jobService.getAllJobs(cabinetRequest, jobList, boardSet, componentSet,
                priceCatalogFacade, buildCuttingSettings());

        // Zliczenie kosztów — odpad (SheetWasteDto) wydzielony z kosztów komponentów
        BigDecimal boardTotalCost = sumTotalPrices(boardSet.stream().map(BoardDto::getTotalPrice));
        BigDecimal wasteTotalCost = sumTotalPrices(componentSet.stream()
                .filter(c -> c instanceof SheetWasteDto)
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
        List<CabinetResponse> responseList = new ArrayList<>();
        for (CabinetRequest cabinetRequest : cabinetRequests) {
            responseList.add(calculate(cabinetRequest));
        }

        // Krok 1: scalenie płyt ze wszystkich szafek
        Set<BoardDto> boardResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            boardResult = boardMergeService.sumDuplicates(cabinetResponse.getBoards(), boardResult);
        }
        boardPricingService.assignPrices(boardResult, priceCatalogFacade);

        // Krok 2: scalenie komponentów BEZ odpadów (SheetWasteDto) — odpad zostanie przeliczony globalnie
        Set<ComponentDto> componentResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            Set<ComponentDto> withoutWaste = cabinetResponse.getComponents().stream()
                    .filter(c -> !(c instanceof SheetWasteDto))
                    .collect(Collectors.toCollection(TreeSet::new));
            componentResult = componentService.sumDuplicates(withoutWaste, componentResult);
        }
        componentService.assignPriceInfoToComponents(componentResult, priceCatalogFacade);

        // Krok 3: scalenie jobów BEZ cięć (CuttingDto) — cięcia zostaną przeliczone globalnie
        Set<JobDto> jobResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            Set<JobDto> withoutCutting = cabinetResponse.getJobs().stream()
                    .filter(j -> !(j instanceof CuttingDto))
                    .collect(Collectors.toCollection(TreeSet::new));
            jobResult = jobService.sumDuplicates(withoutCutting, jobResult);
        }

        // Krok 4: przeliczenie odpadu i cięć RAZ na połączonym zestawie płyt
        // — bin-packing jest bardziej efektywny przy większej liczbie płyt, więc wynik jest dokładniejszy
        CuttingCalculationResult cuttingResult = optimalCuttingCalculator.calculate(boardResult,
                buildCuttingSettings());
        componentResult.addAll(cuttingResult.wasteComponents());
        componentService.assignPriceInfoToComponents(
                new TreeSet<>(cuttingResult.wasteComponents()), priceCatalogFacade);
        jobResult.addAll(cuttingResult.cuttingJobs());
        jobService.assignPriceInfoToJobs(
                new TreeSet<>(cuttingResult.cuttingJobs()), priceCatalogFacade);

        BigDecimal boardTotalCost = sumTotalPrices(boardResult.stream().map(BoardDto::getTotalPrice));
        BigDecimal wasteTotalCost = sumTotalPrices(componentResult.stream()
                .filter(c -> c instanceof SheetWasteDto)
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

    private static BigDecimal sumTotalPrices(Stream<BigDecimal> prices) {
        return prices
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Reads current user's waste/grain settings and returns a {@link CuttingSettings} object. Falls back to application
     * defaults if the settings service is unavailable.
     */
    private CuttingSettings buildCuttingSettings() {
        try {
            var s = userSettingsService.getSettings();
            return CuttingSettings.of(
                    Boolean.TRUE.equals(s.getWasteChipboardEnabled()),
                    Boolean.TRUE.equals(s.getWasteHdfEnabled()),
                    Boolean.TRUE.equals(s.getWasteMdfEnabled()),
                    Boolean.TRUE.equals(s.getGrainContinuityEnabled()),
                    WasteSheetSizeMode.fromString(s.getDefaultSheetSizeMode())
            );
        } catch (Exception e) {
            log.warn("Could not load user settings for cutting — using defaults: {}", e.getMessage());
            return CuttingSettings.DEFAULT;
        }
    }
}
