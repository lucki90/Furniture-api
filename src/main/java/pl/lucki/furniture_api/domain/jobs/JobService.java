package pl.lucki.furniture_api.domain.jobs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.jobs.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;
import pl.lucki.furniture_api.infrastructure.mapper.ModelMapperFactory;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {
    private static final ModelMapper modelMapper = createModelMapper();

    private static ModelMapper createModelMapper() {
        return ModelMapperFactory.getStrictMapper();
    }

    private final OptimalCuttingCalculator optimalCuttingCalculator = new OptimalCuttingCalculator();

    public Set<JobDto> getAllJobs(List<JobDto> jobList, Set<BoardDto> boardSet, ScrapedElementFacade scrapedElementFacade) {
        //dodanie ciec do listy prac
        calculateCuttingJob(jobList, boardSet);
        // konwersja do setu i sumowanie ilosci
        Set<JobDto> jobSet = sumDuplicatesAndCastToSet(jobList);
        //dodanie cen do pracy
        assignPriceInfoToJobs(jobSet, scrapedElementFacade);
        return jobSet;
    }

    private void calculateCuttingJob(List<JobDto> jobList, Set<BoardDto> boardSet) {
        jobList.addAll(optimalCuttingCalculator.calculateToCuttingDto(boardSet));
    }

    private static Set<JobDto> sumDuplicatesAndCastToSet(List<JobDto> jobList) {
        Set<JobDto> jobSet = new HashSet<>();
        jobList.stream().filter(job -> jobSet.stream()
                        .noneMatch(job2 -> job2.equals(job)))
                .forEach(job -> {
                    JobDto mappedJob = modelMapper.map(job, JobDto.class);
                    mappedJob.setQuantity(jobList.stream()
                            .filter(currentJob -> currentJob.equals(job))
                            .mapToDouble(JobDto::getQuantity)
                            .sum());
                    jobSet.add(mappedJob);
                });
        return jobSet;
    }

    private void assignPriceInfoToJobs(Set<JobDto> jobSet, ScrapedElementFacade scrapedElementFacade) {
        jobSet.forEach(jobDto -> {
                    jobDto.setScrapedElement(scrapedElementFacade.getScrapedElementById(jobDto.getCategory(), jobDto.getType()));
                    if (jobDto.getScrapedElement().getPrice() != null) {
                        jobDto.setTotalPrice(jobDto.getScrapedElement().getPrice().multiply(BigDecimal.valueOf(jobDto.getQuantity()))
                                .setScale(2, RoundingMode.HALF_UP));
                    }
                }
        );
    }
}
