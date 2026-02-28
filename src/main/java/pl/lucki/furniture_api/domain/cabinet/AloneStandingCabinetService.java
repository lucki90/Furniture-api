package pl.lucki.furniture_api.domain.cabinet;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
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
import pl.lucki.furniture_api.domain.cabinet.exception.GeneralAloneCabinetException;
import pl.lucki.furniture_api.domain.component.ComponentService;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.JobService;
import pl.lucki.furniture_api.domain.job.cutting.SheetWasteDto;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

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

    private static final int MIN_HEIGHT = 100;
    private static final int MAX_HEIGHT = 2600;
    private static final int MIN_WIDTH = 100;
    private static final int MAX_WIDTH = 1000;
    private static final int MIN_DEPTH = 100;
    private static final int MAX_DEPTH = 1000;

    public CabinetResponse calculate(CabinetRequest cabinetRequest) {
        validate(cabinetRequest);
        List<ComponentDto> componentList = new ArrayList<>();
        List<JobDto> jobList = new ArrayList<>();
        Set<BoardDto> boardSet = boardService.getAllBoards(cabinetRequest, componentList, priceCatalogFacade);
        Set<ComponentDto> componentSet = componentService.getAllComponents(cabinetRequest, boardSet, componentList,
                priceCatalogFacade);
        Set<JobDto> jobSet = jobService.getAllJobs(cabinetRequest, jobList, boardSet, componentSet, priceCatalogFacade);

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
        Set<BoardDto> boardResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            boardResult = boardMergeService.sumDuplicates(cabinetResponse.getBoards(), boardResult);
        }
        boardPricingService.assignPrices(boardResult, priceCatalogFacade);
        //TODO docelowo tak nie moze byc, bo odpad i ciecia moga byc zle liczone
        Set<ComponentDto> componentResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            componentResult = componentService.sumDuplicates(cabinetResponse.getComponents(), componentResult);
        }
        componentService.assignPriceInfoToComponents(componentResult, priceCatalogFacade);
        Set<JobDto> jobResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            jobResult = jobService.sumDuplicates(cabinetResponse.getJobs(), jobResult);
        }
        jobService.assignPriceInfoToJobs(jobResult, priceCatalogFacade);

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

    private void validate(CabinetRequest cabinetRequest) {
        if (cabinetRequest.getHeight() < MIN_HEIGHT || cabinetRequest.getHeight() > MAX_HEIGHT) {
            String msg = String.format("Cabinet height must be between %s and %s mm|actual=%s", MIN_HEIGHT, MAX_HEIGHT,
                    cabinetRequest.getHeight());
            log.error(msg);
            throw new GeneralAloneCabinetException(msg);
        }
        if (cabinetRequest.getWidth() < MIN_WIDTH || cabinetRequest.getWidth() > MAX_WIDTH) {
            String msg = String.format("Cabinet width must be between %s and %s mm|actual=%s", MIN_WIDTH, MAX_WIDTH,
                    cabinetRequest.getWidth());
            throw new GeneralAloneCabinetException(msg);
        }
        if (cabinetRequest.getDepth() < MIN_DEPTH || cabinetRequest.getDepth() > MAX_DEPTH) {
            String msg = String.format("Cabinet boards depth must be between %s and %s mm|actual=%s", MIN_DEPTH,
                    MAX_DEPTH,
                    cabinetRequest.getHeight());
            throw new GeneralAloneCabinetException(msg);
        }
    }

}
