package pl.lucki.furniture_api.domain.jobs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalcFactory;
import pl.lucki.furniture_api.domain.board.calculator.BoardCalculatorInterface;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.jobs.cutting.CuttingDto;
import pl.lucki.furniture_api.domain.jobs.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.jobs.exception.JobServiceException;
import pl.lucki.furniture_api.domain.jobs.milling.MillingDto;
import pl.lucki.furniture_api.domain.jobs.milling.MillingTypeEnum;
import pl.lucki.furniture_api.domain.rest.dto.CabinetRequest;
import pl.lucki.furniture_api.infrastructure.data.dto.ComponentDto;
import pl.lucki.furniture_api.infrastructure.data.dto.JobDto;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.ScrapedElementFacade;
import pl.lucki.furniture_api.infrastructure.service.scrapedElement.model.ScrapedElementDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * Service responsible for generating and processing jobs for cabinet production.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {
    private final OptimalCuttingCalculator optimalCuttingCalculator = new OptimalCuttingCalculator();

    // Klucz cache cen (immutowalny, equals/hashCode generowane przez record).
    private static record PriceKey(String category, String type) {
        static PriceKey of(JobDto j) {
            return new PriceKey(j.getCategory(), j.getType());
        }
    }

    /**
     * Generates a set of jobs for a given cabinet request, including cutting, milling, and price assignment.
     */
    public Set<JobDto> getAllJobs(CabinetRequest cabinetRequest, List<JobDto> jobList, Set<BoardDto> boardSet,
                                  Set<ComponentDto> componentSet, ScrapedElementFacade scrapedElementFacade) {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        Objects.requireNonNull(jobList, "jobList cannot be null");
        Objects.requireNonNull(boardSet, "boardSet cannot be null");
        Objects.requireNonNull(componentSet, "componentSet cannot be null");
        Objects.requireNonNull(scrapedElementFacade, "scrapedElementFacade cannot be null");

        try {
            log.info("Starting job generation for cabinet: {}", cabinetRequest);
            // cięcie płyt
            jobList.addAll(generateCuttingJobs(boardSet, componentSet));
            // frezowanie wpustów pod HDF
            jobList.addAll(generateGrooveMillingJobs(cabinetRequest));
            // frezy pod zawiasy
            jobList.addAll(generateHingeMillingJobs(componentSet));

            // konwersja do setu i sumowanie ilości (z zachowaniem kolejności dzięki TreeSet)
            Set<JobDto> jobSet = sumDuplicatesAndCastToSet(jobList);
            // dodanie cen do pracy
            assignPriceInfoToJobs(jobSet, scrapedElementFacade);
            log.info("Generated {} jobs.", jobSet.size());
            return jobSet;
        } catch (Exception e) {
            throw handleException("Failed to generate jobs.", e);
        }
    }

    List<JobDto> generateHingeMillingJobs(Set<ComponentDto> componentSet) {
        List<JobDto> jobs = new ArrayList<>();
        double quantity = componentSet.stream()
                .filter(HingeComponent.class::isInstance)
                .mapToDouble(ComponentDto::getQuantity)
                .sum();
        if (quantity > 0) {
            jobs.add(
                    MillingDto.builder()
                            .category(JobCategoryEnum.MILLING.getCategory())
                            .type(MillingTypeEnum.HINGE_MILLING.getType())
                            .quantity(quantity)
                            .build());
            log.debug("Added hinge milling: quantity={}", quantity);
        }
        return jobs;
    }

    List<JobDto> generateGrooveMillingJobs(CabinetRequest cabinetRequest) {
        List<JobDto> jobs = new ArrayList<>();
        if (cabinetRequest.isHangingOnRail() || cabinetRequest.isBackInGroove()) {
            BoardCalculatorInterface boardCalculator = BoardCalcFactory.getCalculator(cabinetRequest.getCabinetType());
            jobs.add(
                    MillingDto.builder()
                            .category(JobCategoryEnum.MILLING.getCategory())
                            .type(MillingTypeEnum.GROOVE_FOR_HDF.getType())
                            .quantity(BigDecimal.valueOf(boardCalculator.sideHeight(cabinetRequest))
                                    .multiply(BigDecimal.valueOf(2))
                                    .divide(BigDecimal.valueOf(1000), 0, RoundingMode.CEILING)
                                    .doubleValue())
                            // .additionalInfo(...) // Docelowo można wskazać, której szafki dotyczy
                            .build());
            log.debug("Added groove milling for HDF for cabinet: {}", cabinetRequest);
        }
        return jobs;
    }

    private List<JobDto> generateCuttingJobs(Set<BoardDto> boardSet, Set<ComponentDto> componentSet) {
        List<CuttingDto> cuttings = optimalCuttingCalculator.calculateToCuttingDto(boardSet, componentSet);
        return new ArrayList<>(cuttings);
    }

    /**
     * Sums duplicate jobs from the provided list and returns a set with unique jobs (TreeSet keeps order).
     */
    Set<JobDto> sumDuplicatesAndCastToSet(List<JobDto> jobList) {
        return mergeDuplicates(jobList);
    }

    /**
     * Sums duplicate jobs from the provided set and adds them to the existing set.
     * It is recommended that existingJobs is a TreeSet to preserve ordering.
     */
    public Set<JobDto> sumDuplicates(Set<JobDto> newJobs, Set<JobDto> existingJobs) {
        List<JobDto> all = new ArrayList<>(existingJobs.size() + newJobs.size());
        all.addAll(existingJobs);
        all.addAll(newJobs);
        Set<JobDto> merged = mergeDuplicates(all); // TreeSet
        existingJobs.clear();
        existingJobs.addAll(merged);
        return existingJobs;
    }

    // O(n) agregacja ilości + finalne uporządkowanie przez TreeSet (O(n log n))
    private Set<JobDto> mergeDuplicates(Collection<JobDto> jobs) {
        Map<JobDto, JobDto> map = new HashMap<>();
        for (JobDto j : jobs) {
            JobDto acc = map.get(j);
            if (acc == null) {
                map.put(j, j.copy());
            } else {
                acc.setQuantity(acc.getQuantity() + j.getQuantity());
            }
        }
        return new TreeSet<>(map.values()); // zachowuje pożądany porządek (compareTo w JobDto)
    }

    /**
     * Assigns price information to each job in the set using the provided facade (with negative cache).
     */
    public void assignPriceInfoToJobs(Set<JobDto> jobSet, ScrapedElementFacade scrapedElementFacade) {
        Objects.requireNonNull(jobSet, "jobSet cannot be null");
        Objects.requireNonNull(scrapedElementFacade, "scrapedElementFacade cannot be null");
        if (jobSet.isEmpty()) {
            log.debug("No jobs to price.");
            return;
        }

        // Negatywny cache: Optional.empty() oznacza brak rekordu — nie pytamy ponownie fasady.
        Map<PriceKey, Optional<ScrapedElementDto>> cache =
                new HashMap<>(Math.max(16, jobSet.size()));

        for (JobDto jobDto : jobSet) {
            try {
                PriceKey key = PriceKey.of(jobDto);
                Optional<ScrapedElementDto> opt = cache.computeIfAbsent(
                        key, k -> Optional.ofNullable(scrapedElementFacade.getScrapedElementById(k.category(), k.type()))
                );

                ScrapedElementDto scraped = opt.orElse(null);
                jobDto.setScrapedElement(scraped);

                if (scraped != null && scraped.getPrice() != null) {
                    jobDto.setTotalPrice(
                            scraped.getPrice()
                                    .multiply(BigDecimal.valueOf(jobDto.getQuantity()))
                                    .setScale(2, RoundingMode.HALF_UP)
                    );
                }
            } catch (Exception e) {
                log.warn("Błąd przypisywania ceny do pracy '{}': {}", jobDto.getType(), e.getMessage());
            }
        }
        log.debug("Assigned prices to jobs.");
    }

    private JobServiceException handleException(String message, Exception e) {
        log.error("{}: {}", message, e.getMessage(), e);
        return new JobServiceException(message, e);
    }
}
