package pl.lucki.furniture_api.domain.job;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.domain.board.BoardDto;
import pl.lucki.furniture_api.domain.board.calculationFormula.CabinetTypeCalcFormulaInterface;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.cutting.CuttingCalculationResult;
import pl.lucki.furniture_api.domain.job.cutting.CuttingDto;
import pl.lucki.furniture_api.domain.job.cutting.CuttingSettings;
import pl.lucki.furniture_api.domain.job.cutting.OptimalCuttingCalculator;
import pl.lucki.furniture_api.domain.job.edgebanding.EdgeBandingDto;
import pl.lucki.furniture_api.domain.job.edgebanding.EdgeBandingTypeEnum;
import pl.lucki.furniture_api.domain.job.exception.JobServiceException;
import pl.lucki.furniture_api.domain.job.milling.MillingDto;
import pl.lucki.furniture_api.domain.job.milling.MillingTypeEnum;
import pl.lucki.furniture_api.domain.job.model.JobDto;
import pl.lucki.furniture_api.domain.pricing.dto.PriceEntryDto;
import pl.lucki.furniture_api.domain.pricing.key.JobPriceKey;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.service.config.SheetConfigProvider;
import pl.lucki.furniture_api.infrastructure.service.job.JobCatalogService;
import pl.lucki.furniture_api.infrastructure.service.pricing.catalog.PriceCatalogFacade;

/**
 * Service responsible for generating and processing jobs for cabinet production.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@LogExecutionTime
public class JobService {

    private static final int SIDES_COUNT = 2;
    private static final String GROOVE_DETAIL_SIDES = "sides=2";
    private static final String GROOVE_DETAIL_KIND = "kind=back_panel_groove";

    private final OptimalCuttingCalculator optimalCuttingCalculator;
    private final SheetConfigProvider sheetConfigProvider;
    private final JobCatalogService jobCatalogService;

    /**
     * Generates a set of jobs for a given cabinet request, including cutting, milling, and price assignment.
     */
    public Set<JobDto> getAllJobs(CabinetRequest cabinetRequest, List<JobDto> jobList, Set<BoardDto> boardSet,
            Set<ComponentDto> componentSet, PriceCatalogFacade priceCatalogFacade) {
        return getAllJobs(cabinetRequest, jobList, boardSet, componentSet, priceCatalogFacade,
                CuttingSettings.ALL_ENABLED);
    }

    /**
     * Generates a set of jobs for a given cabinet request, including cutting, milling, and price assignment. Accepts
     * {@link CuttingSettings} to control waste filtering and grain-continuity behaviour.
     */
    public Set<JobDto> getAllJobs(CabinetRequest cabinetRequest, List<JobDto> jobList, Set<BoardDto> boardSet,
            Set<ComponentDto> componentSet, PriceCatalogFacade priceCatalogFacade, CuttingSettings cuttingSettings) {
        Objects.requireNonNull(cabinetRequest, "cabinetRequest cannot be null");
        Objects.requireNonNull(jobList, "jobList cannot be null");
        Objects.requireNonNull(boardSet, "boardSet cannot be null");
        Objects.requireNonNull(componentSet, "componentSet cannot be null");
        Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");

        try {
            log.info("Starting job generation for cabinet|summary={}", summarizeRequest(cabinetRequest));
            // cięcie płyt
            jobList.addAll(generateCuttingJobs(boardSet, componentSet, cuttingSettings));
            // frezowanie wpustów pod HDF
            jobList.addAll(generateGrooveMillingJobs(cabinetRequest));
            // frezy pod zawiasy
            jobList.addAll(generateHingeMillingJobs(componentSet));
            // oklejanie krawędzi
            jobList.addAll(generateVeneerJobs(boardSet));

            // konwersja do setu i sumowanie ilości (z zachowaniem kolejności dzięki TreeSet)
            Set<JobDto> jobSet = sumDuplicatesAndCastToSet(jobList);
            // dodanie cen do pracy
            assignPriceInfoToJobs(jobSet, priceCatalogFacade);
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
            String jobCode = JobCategoryEnum.MILLING.name();
            String variantCode = MillingTypeEnum.HINGE_MILLING.name();
            jobs.add(
                    MillingDto.builder()
                            .category(jobCode)
                            .type(variantCode)
                            .translationKey(getJobTranslationKey(jobCode, variantCode))
                            .quantity(quantity)
                            .build());
            log.debug("Added hinge milling: quantity={}", quantity);
        }
        return jobs;
    }

    List<JobDto> generateGrooveMillingJobs(CabinetRequest cabinetRequest) {
        List<JobDto> jobs = new ArrayList<>();
        if (cabinetRequest.isHangingOnRail() || cabinetRequest.isBackInGroove()) {
            CabinetTypeCalcFormulaInterface boardCalculator = cabinetRequest.getCabinetType()
                    .createCalculator(cabinetRequest.getDimensionSettings() != null
                            ? cabinetRequest.getDimensionSettings()
                            : pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings.defaults());
            int sideHeightMm = boardCalculator.sideHeight(cabinetRequest);
            double grooveLengthMeters = calculateGrooveLengthMeters(sideHeightMm);
            if (grooveLengthMeters <= 0) {
                log.debug("Skipping groove milling because computed groove length is not positive|summary={}",
                        summarizeRequest(cabinetRequest));
                return jobs;
            }

            String jobCode = JobCategoryEnum.MILLING.name();
            String variantCode = MillingTypeEnum.GROOVE_FOR_HDF.name();
            jobs.add(
                    MillingDto.builder()
                            .category(jobCode)
                            .type(variantCode)
                            .translationKey(getJobTranslationKey(jobCode, variantCode))
                            .quantity(grooveLengthMeters)
                            .additionalInfo(buildGrooveAdditionalInfo(sideHeightMm))
                            .build());
            log.debug("Added groove milling for HDF|summary={}|sideHeightMm={}|grooveLengthMeters={}",
                    summarizeRequest(cabinetRequest), sideHeightMm, grooveLengthMeters);
        }
        return jobs;
    }

    private double calculateGrooveLengthMeters(int sideHeightMm) {
        if (sideHeightMm <= 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(sideHeightMm)
                .multiply(BigDecimal.valueOf(SIDES_COUNT))
                .divide(BigDecimal.valueOf(sheetConfigProvider.getMmInMeter()), 0, RoundingMode.CEILING)
                .doubleValue();
    }

    private List<String> buildGrooveAdditionalInfo(int sideHeightMm) {
        return List.of(
                GROOVE_DETAIL_KIND,
                GROOVE_DETAIL_SIDES,
                "sideHeightMm=" + sideHeightMm
        );
    }

    private List<JobDto> generateVeneerJobs(Set<BoardDto> boardSet) {
        List<JobDto> jobs = new ArrayList<>();

        // Sum total veneer length across all boards (in mm)
        long totalVeneerLengthMm = boardSet.stream()
                .mapToLong(b -> (long) b.getQuantity() * ((long) b.getVeneerX() * b.getSideX()
                        + (long) b.getVeneerY() * b.getSideY()))
                .sum();

        if (totalVeneerLengthMm > 0) {
            double lengthMeters = Math.ceil((double) totalVeneerLengthMm / 1000.0);
            String jobCode = JobCategoryEnum.EDGE_BANDING.name();
            String variantCode = EdgeBandingTypeEnum.EDGE_BANDING.name();
            jobs.add(
                    EdgeBandingDto.builder()
                            .category(jobCode)
                            .type(variantCode)
                            .translationKey(getJobTranslationKey(jobCode, variantCode))
                            .quantity(lengthMeters)
                            .build());
            log.debug("generateVeneerJobs: totalVeneerLength={}mm -> {}m", totalVeneerLengthMm, lengthMeters);
        }
        return jobs;
    }

    private List<JobDto> generateCuttingJobs(Set<BoardDto> boardSet, Set<ComponentDto> componentSet,
            CuttingSettings cuttingSettings) {
        CuttingCalculationResult result = optimalCuttingCalculator.calculate(boardSet, cuttingSettings);
        componentSet.addAll(result.wasteComponents());
        List<CuttingDto> cuttings = result.cuttingJobs();
        return new ArrayList<>(cuttings);
    }

    /**
     * Sums duplicate jobs from the provided list and returns a set with unique jobs (TreeSet keeps order).
     */
    Set<JobDto> sumDuplicatesAndCastToSet(List<JobDto> jobList) {
        return mergeDuplicates(jobList);
    }

    /**
     * Sums duplicate jobs from the provided set and adds them to the existing set. It is recommended that existingJobs
     * is a TreeSet to preserve ordering.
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
            if (j == null) {
                log.warn("Skipping null job in mergeDuplicates");
                continue;
            }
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
     * Assigns price information to each job in the set using the price catalog (with negative cache).
     */
    public void assignPriceInfoToJobs(Set<JobDto> jobSet, PriceCatalogFacade priceCatalogFacade) {
        Objects.requireNonNull(jobSet, "jobSet cannot be null");
        Objects.requireNonNull(priceCatalogFacade, "priceCatalogFacade cannot be null");
        if (jobSet.isEmpty()) {
            log.debug("No jobs to price.");
            return;
        }

        // Cache to avoid repeated lookups - stores PriceEntryDto (never null, use empty())
        Map<JobPriceKey, PriceEntryDto> cache = new HashMap<>(Math.max(16, jobSet.size()));

        for (JobDto jobDto : jobSet) {
            try {
                JobPriceKey priceKey = JobPriceKey.from(jobDto);
                PriceEntryDto priceEntry = cache.computeIfAbsent(
                        priceKey, k -> priceCatalogFacade.getPrice(k).orElse(PriceEntryDto.empty())
                );

                jobDto.setPriceEntry(priceEntry);

                if (priceEntry.hasPrice()) {
                    jobDto.setTotalPrice(
                            priceEntry.getPrice()
                                    .multiply(BigDecimal.valueOf(jobDto.getQuantity()))
                                    .setScale(2, RoundingMode.HALF_UP)
                    );
                }
            } catch (Exception e) {
                log.warn("Błąd przypisywania ceny do pracy '{}': {}", jobDto.getType(), e.getMessage());
                // Ensure priceEntry is never null for frontend compatibility
                if (jobDto.getPriceEntry() == null) {
                    jobDto.setPriceEntry(PriceEntryDto.empty());
                }
            }
        }
        log.debug("Assigned prices to jobs.");
    }

    private JobServiceException handleException(String message, Exception e) {
        log.error("{}: {}", message, e.getMessage(), e);
        return new JobServiceException("ex.validation.failed", message, e);
    }

    private String summarizeRequest(CabinetRequest cabinetRequest) {
        int segmentCount = cabinetRequest.getSegments() == null ? 0 : cabinetRequest.getSegments().size();
        return "type=" + cabinetRequest.getCabinetType()
                + ", kitchenType=" + cabinetRequest.getKitchenCabinetType()
                + ", width=" + cabinetRequest.getWidth()
                + ", height=" + cabinetRequest.getHeight()
                + ", depth=" + cabinetRequest.getDepth()
                + ", shelves=" + cabinetRequest.getShelfQuantity()
                + ", segments=" + segmentCount
                + ", frontType=" + cabinetRequest.getFrontType();
    }

    /**
     * Gets translation key from job catalog for given job code and variant code. Returns null if not found.
     */
    private String getJobTranslationKey(String jobCode, String variantCode) {
        return jobCatalogService.getVariant(jobCode, variantCode)
                .map(JobCatalogService.JobVariantDto::translationKey)
                .orElse(null);
    }
}
