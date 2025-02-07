package pl.lucki.furniture_api.domain.jobs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalcFactory;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.dto.CabinetRequest;
import pl.lucki.furniture_api.domain.jobs.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.jobs.milling.MillingDto;
import pl.lucki.furniture_api.domain.jobs.milling.MillingTypeEnum;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;
import pl.lucki.furniture_api.infrastructure.mapper.ModelMapperFactory;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {
    private static final ModelMapper modelMapper = createModelMapper();

    private static ModelMapper createModelMapper() {
        return ModelMapperFactory.getStrictMapper();
    }

    private final OptimalCuttingCalculator optimalCuttingCalculator = new OptimalCuttingCalculator();

    public Set<JobDto> getAllJobs(CabinetRequest cabinetRequest, List<JobDto> jobList, Set<BoardDto> boardSet,
                                  Set<ComponentDto> componentSet, ScrapedElementFacade scrapedElementFacade) {
        //ciecie plyt
        calculateCuttingJob(jobList, boardSet, componentSet);
        //frezowanie wpustow pod hdf
        millingGroove(cabinetRequest, jobList);

        //todo frezy pod zawiasy
        hingeMilling(jobList, componentSet);
        // konwersja do setu i sumowanie ilosci
        Set<JobDto> jobSet = sumDuplicatesAndCastToSet(jobList);
        //dodanie cen do pracy
        assignPriceInfoToJobs(jobSet, scrapedElementFacade);
        return jobSet;
    }

    private void hingeMilling(List<JobDto> jobList, Set<ComponentDto> componentSet) {
        double quantity = componentSet.stream()
                .filter(HingeComponent.class::isInstance)
                .mapToDouble(ComponentDto::getQuantity)
                .sum();
        if (quantity > 0) {

            jobList.add(
                    MillingDto.builder()
                            .category(JobCategoryEnum.MILLING.getCategory())
                            .type(MillingTypeEnum.HINGE_MILLING.getType())
                            .quantity(quantity)
                            .build());
        }

    }

    private void millingGroove(CabinetRequest cabinetRequest, List<JobDto> jobList) {
        if (cabinetRequest.isHangingOnRail() || cabinetRequest.isBackInGroove()) {
            BoardCalculatorInterface boardCalculator = BoardCalcFactory.getCalculator(cabinetRequest.getCabinetType());

            jobList.add(
                    MillingDto.builder()
                            .category(JobCategoryEnum.MILLING.getCategory())
                            .type(MillingTypeEnum.GROOVE_FOR_HDF.getType())
                            .quantity(BigDecimal.valueOf(boardCalculator.sideHeight(cabinetRequest))
                                    .multiply(BigDecimal.valueOf(2))
                                    .divide(BigDecimal.valueOf(1000), 0, RoundingMode.CEILING)
                                    .doubleValue())
//                    .additionalInfo() //Docelowo moze przekazywac tutaj ktorej szafki to dotyczy?
                            .build());
        }
    }

    private void calculateCuttingJob(List<JobDto> jobList, Set<BoardDto> boardSet, Set<ComponentDto> componentSet) {
        jobList.addAll(optimalCuttingCalculator.calculateToCuttingDto(boardSet, componentSet));
    }

    private Set<JobDto> sumDuplicatesAndCastToSet(List<JobDto> jobList) {
        Set<JobDto> existsJobs = new TreeSet<>();
        handleDuplicates(jobList, existsJobs);
        return existsJobs;
    }

    public  Set<JobDto> sumDuplicates(Set<JobDto> newJobs, Set<JobDto> existsJobs) {
        handleDuplicates(newJobs, existsJobs);
        return existsJobs;
    }

    private static void handleDuplicates(Collection<JobDto> newJobs, Set<JobDto> existsJobs) {
        for (JobDto newJob : newJobs) {
            // Szukamy czy w existsJobs już istnieje taki sam element
            Optional<JobDto> existingJob = existsJobs.stream()
                    .filter(item -> item.equals(newJob))
                    .findFirst();

            if (existingJob.isPresent()) {
                // Jeśli istnieje, zwiększamy quantity
                existingJob.get().setQuantity(existingJob.get().getQuantity() + newJob.getQuantity());
            } else {
                // Jeśli nie istnieje, dodajemy nowy element
                existsJobs.add(newJob.copy());
            }
        }
    }

    public void assignPriceInfoToJobs(Set<JobDto> jobSet, ScrapedElementFacade scrapedElementFacade) {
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
