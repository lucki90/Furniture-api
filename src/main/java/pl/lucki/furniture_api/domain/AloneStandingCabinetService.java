package pl.lucki.furniture_api.domain;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.BoardService;
import pl.lucki.furniture_api.domain.component.ComponentService;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.rest.dto.CabinetResponse;
import pl.lucki.furniture_api.domain.exception.GeneralAloneCabinetException;
import pl.lucki.furniture_api.domain.jobs.JobService;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class AloneStandingCabinetService {
    private final ScrapedElementFacade scrapedElementFacade;
    private final BoardService boardService;
    private final ComponentService componentService;
    private final JobService jobService;

    /*todo
     * Dodac aktualne linki i ceny pod scraping
     * validacja i logi
     * tworzenie excela/pdfa z zamowieniem
     * otwory do wiercenia, puszki, trasowania
     * uchwyty meblowe
     * nóżki ? zawieszki?
     * ilosc konfirmatów // mimosrodow // ilosc srubek i jakie // kołkow // lameli
     * informacje o dobrych praktykach projektowania
     * potrzebne przyrządy
     * linki do krótkich filmików jak wykonac dana czynnosc
     */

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
        Set<BoardDto> boardSet = boardService.getAllBoards(cabinetRequest, componentList, scrapedElementFacade);
        Set<ComponentDto> componentSet = componentService.getAllComponents(cabinetRequest, boardSet, componentList, scrapedElementFacade);
        Set<JobDto> jobSet = jobService.getAllJobs(cabinetRequest, jobList, boardSet, componentSet, scrapedElementFacade);

        //zliczenie kosztow symarycznych
        BigDecimal boardTotalCost = sumTotalPrices(boardSet.stream().map(BoardDto::getTotalPrice));
        BigDecimal componentTotalCost = sumTotalPrices(componentSet.stream().map(ComponentDto::getTotalPrice));
        BigDecimal jobTotalCost = sumTotalPrices(jobSet.stream().map(JobDto::getTotalPrice));

        return CabinetResponse.builder()
                .boards(boardSet)
                .boardTotalCost(boardTotalCost)
                .components(componentSet)
                .componentTotalCost(componentTotalCost)
                .jobs(jobSet)
                .jobTotalCost(jobTotalCost)
                .summaryCosts(boardTotalCost.add(componentTotalCost).add(jobTotalCost))
                .build();
    }

    public CabinetResponse calculate(List<CabinetRequest> cabinetRequests) {
        List<CabinetResponse> responseList = new ArrayList<>();
        for (CabinetRequest cabinetRequest : cabinetRequests) {
            responseList.add(calculate(cabinetRequest));
        }
        Set<BoardDto> boardResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            boardResult = boardService.sumDuplicates(cabinetResponse.getBoards(), boardResult);
        }
        boardService.assignPriceInfoToBoards(boardResult, scrapedElementFacade);
        //TODO docelowo tak nie moze byc, bo odpad i ciecia moga byc zle liczone
        Set<ComponentDto> componentResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            componentResult = componentService.sumDuplicates(cabinetResponse.getComponents(), componentResult);
        }
        componentService.assignPriceInfoToComponents(componentResult, scrapedElementFacade);
        Set<JobDto> jobResult = new TreeSet<>();
        for (CabinetResponse cabinetResponse : responseList) {
            jobResult = jobService.sumDuplicates(cabinetResponse.getJobs(), jobResult);
        }
        jobService.assignPriceInfoToJobs(jobResult, scrapedElementFacade);

        BigDecimal boardTotalCost = sumTotalPrices(boardResult.stream().map(BoardDto::getTotalPrice));
        BigDecimal componentTotalCost = sumTotalPrices(componentResult.stream().map(ComponentDto::getTotalPrice));
        BigDecimal jobTotalCost = sumTotalPrices(jobResult.stream().map(JobDto::getTotalPrice));

        return CabinetResponse.builder()
                .boards(boardResult)
                .boardTotalCost(boardTotalCost)
                .components(componentResult)
                .componentTotalCost(componentTotalCost)
                .jobs(jobResult)
                .jobTotalCost(jobTotalCost)
                .summaryCosts(boardTotalCost.add(componentTotalCost).add(jobTotalCost))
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
            String msg = String.format("Cabinet height must be between %s and %s mm|actual=%s", MIN_HEIGHT, MAX_HEIGHT, cabinetRequest.getHeight());
            log.error(msg);
            throw new GeneralAloneCabinetException(msg);
        }
        if (cabinetRequest.getWidth() < MIN_WIDTH || cabinetRequest.getWidth() > MAX_WIDTH) {
            String msg = String.format("Cabinet width must be between %s and %s mm|actual=%s", MIN_WIDTH, MAX_WIDTH, cabinetRequest.getWidth());
            throw new GeneralAloneCabinetException(msg);
        }
        if (cabinetRequest.getDepth() < MIN_DEPTH || cabinetRequest.getDepth() > MAX_DEPTH) {
            String msg = String.format("Cabinet boards depth must be between %s and %s mm|actual=%s", MIN_DEPTH, MAX_DEPTH, cabinetRequest.getHeight());
            throw new GeneralAloneCabinetException(msg);
        }
    }

}
