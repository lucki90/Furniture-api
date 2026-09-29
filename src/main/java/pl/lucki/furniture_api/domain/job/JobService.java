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
import pl.lucki.furniture_api.domain.board.front.FrontTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetTypeEnum;
import pl.lucki.furniture_api.domain.cabinet.CabinetCalculationProfileResolver;
import pl.lucki.furniture_api.domain.cabinet.FrontMountingTypeEnum;
import pl.lucki.furniture_api.domain.component.hinge.HingeComponent;
import pl.lucki.furniture_api.domain.component.hinge.HingeModelResolver;
import pl.lucki.furniture_api.domain.component.model.ComponentDto;
import pl.lucki.furniture_api.domain.job.assembly.AssemblyDto;
import pl.lucki.furniture_api.domain.job.assembly.AssemblyTypeEnum;
import pl.lucki.furniture_api.domain.job.cutting.CuttingCalculationResult;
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
    private final CabinetCalculationProfileResolver profileResolver;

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
            jobList.addAll(generateCuttingJobs(boardSet, componentSet, cuttingSettings));
            jobList.addAll(generateGrooveMillingJobs(cabinetRequest));
            jobList.addAll(generateHingeMillingJobs(cabinetRequest, componentSet));
            jobList.addAll(generateAssemblyJobs(cabinetRequest));
            jobList.addAll(generateVeneerJobs(boardSet));

            Set<JobDto> jobSet = sumDuplicatesAndCastToSet(jobList);
            assignPriceInfoToJobs(jobSet, priceCatalogFacade);
            log.info("Generated {} jobs.", jobSet.size());
            return jobSet;
        } catch (JobServiceException e) {
            throw e;
        } catch (RuntimeException e) {
            throw handleUnexpectedGenerationFailure(cabinetRequest, e);
        }
    }

    List<JobDto> generateHingeMillingJobs(Set<ComponentDto> componentSet) {
        return generateHingeMillingJobs(null, componentSet);
    }

    List<JobDto> generateHingeMillingJobs(CabinetRequest cabinetRequest, Set<ComponentDto> componentSet) {
        List<JobDto> jobs = new ArrayList<>();
        double quantity = componentSet.stream()
                .filter(HingeComponent.class::isInstance)
                .mapToDouble(ComponentDto::getQuantity)
                .sum();
        if (quantity > 0) {
            String jobCode = JobCategoryEnum.MILLING.name();
            boolean inset = cabinetRequest != null
                    && profileResolver.resolve(cabinetRequest).frontMountingType() == FrontMountingTypeEnum.INSET;
            String variantCode = inset
                    ? MillingTypeEnum.HINGE_MILLING_INSET.name()
                    : MillingTypeEnum.HINGE_MILLING.name();
            MillingDto.MillingDtoBuilder<?, ?> builder = MillingDto.builder()
                    .category(jobCode)
                    .type(variantCode)
                    .translationKey(getJobTranslationKey(jobCode, variantCode))
                    .quantity(quantity);
            if (inset) {
                builder.additionalInfo(buildInsetHingeMillingInfo(cabinetRequest));
            }
            jobs.add(builder.build());
            log.debug("Added hinge milling: quantity={}", quantity);
        }
        return jobs;
    }

    List<JobDto> generateGrooveMillingJobs(CabinetRequest cabinetRequest) {
        List<JobDto> jobs = new ArrayList<>();
        if (cabinetRequest.isHangingOnRail() || cabinetRequest.isBackInGroove()) {
            if (cabinetRequest.getCabinetType() == null) {
                throw new JobServiceException(
                        "ex.job.groove.cabinet.type.required",
                        "Cabinet type is required to generate groove milling jobs for cabinet: "
                                + summarizeRequest(cabinetRequest)
                );
            }

            CabinetTypeCalcFormulaInterface boardCalculator = profileResolver.resolve(cabinetRequest)
                    .createCalculator(cabinetRequest.getDimensionSettings());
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

    List<JobDto> generateAssemblyJobs(CabinetRequest cabinetRequest) {
        List<JobDto> jobs = new ArrayList<>();
        if (cabinetRequest.getCabinetType() != CabinetTypeEnum.PANTRY_PASSAGE) {
            return jobs;
        }
        if (cabinetRequest.getAttachedPlinthHeightMm() == null || cabinetRequest.getAttachedPlinthHeightMm() <= 0) {
            return jobs;
        }

        String jobCode = JobCategoryEnum.ASSEMBLY.name();
        String variantCode = AssemblyTypeEnum.ATTACHED_PLINTH_TO_DOOR.name();
        int doorLeafCount = cabinetRequest.getFrontType() == FrontTypeEnum.ONE_DOOR ? 1 : 2;
        jobs.add(AssemblyDto.builder()
                .category(jobCode)
                .type(variantCode)
                .translationKey(getJobTranslationKey(jobCode, variantCode))
                .quantity(doorLeafCount)
                .build());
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

    private List<String> buildInsetHingeMillingInfo(CabinetRequest cabinetRequest) {
        int frontThicknessMm = cabinetRequest.getMaterialRequest().getFrontBoardThickness();
        String setbackMm = BigDecimal.valueOf(frontThicknessMm)
                .add(new BigDecimal("1.5"))
                .stripTrailingZeros()
                .toPlainString();
        return List.of(
                "application=INSET",
                "frontThicknessMm=" + frontThicknessMm,
                "mountingPlateSetbackMm=" + setbackMm,
                "hingeSetCode=" + HingeModelResolver.INSET_MODEL);
    }

    private List<JobDto> generateVeneerJobs(Set<BoardDto> boardSet) {
        List<JobDto> jobs = new ArrayList<>();

        long totalVeneerLengthMm = boardSet.stream()
                .mapToLong(b -> b.getQuantity() * ((long) b.getVeneerX() * b.getSideX()
                        + (long) b.getVeneerY() * b.getSideY()))
                .sum();

        if (totalVeneerLengthMm > 0) {
            double lengthMeters = Math.ceil(totalVeneerLengthMm / 1000.0);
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
        return new ArrayList<>(result.cuttingJobs());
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
        Objects.requireNonNull(newJobs, "newJobs cannot be null");
        Objects.requireNonNull(existingJobs, "existingJobs cannot be null");

        List<JobDto> all = new ArrayList<>(existingJobs.size() + newJobs.size());
        all.addAll(existingJobs);
        all.addAll(newJobs);
        Set<JobDto> merged = mergeDuplicates(all);
        existingJobs.clear();
        existingJobs.addAll(merged);
        return existingJobs;
    }

    private Set<JobDto> mergeDuplicates(Collection<JobDto> jobs) {
        Map<JobDto, JobDto> map = new HashMap<>();
        for (JobDto job : jobs) {
            if (job == null) {
                log.warn("Skipping null job in mergeDuplicates");
                continue;
            }
            JobDto acc = map.get(job);
            if (acc == null) {
                map.put(job, job.copy());
            } else {
                acc.setQuantity(acc.getQuantity() + job.getQuantity());
            }
        }
        return new TreeSet<>(map.values());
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

        Map<JobPriceKey, PriceEntryDto> cache = new HashMap<>(Math.max(16, jobSet.size()));

        for (JobDto jobDto : jobSet) {
            JobPriceKey priceKey = createPriceKey(jobDto);
            PriceEntryDto priceEntry = resolvePriceEntry(priceCatalogFacade, cache, priceKey, jobDto);

            jobDto.setPriceEntry(priceEntry);
            jobDto.setTotalPrice(BigDecimal.ZERO);

            if (priceEntry.hasPrice()) {
                jobDto.setTotalPrice(
                        priceEntry.getPrice()
                                .multiply(BigDecimal.valueOf(jobDto.getQuantity()))
                                .setScale(2, RoundingMode.HALF_UP)
                );
            }
        }
        log.debug("Assigned prices to jobs.");
    }

    private JobPriceKey createPriceKey(JobDto jobDto) {
        try {
            return JobPriceKey.from(jobDto);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new JobServiceException(
                    "ex.job.price.invalid.key",
                    "Cannot build job price key for job: " + summarizeJob(jobDto),
                    e
            );
        }
    }

    private PriceEntryDto resolvePriceEntry(PriceCatalogFacade priceCatalogFacade,
            Map<JobPriceKey, PriceEntryDto> cache,
            JobPriceKey priceKey, JobDto jobDto) {
        try {
            return cache.computeIfAbsent(priceKey,
                    key -> priceCatalogFacade.getPrice(key).orElse(PriceEntryDto.empty()));
        } catch (RuntimeException e) {
            throw new JobServiceException(
                    "ex.job.price.lookup.failed",
                    "Failed to resolve price for job: " + summarizeJob(jobDto),
                    e
            );
        }
    }

    private JobServiceException handleUnexpectedGenerationFailure(CabinetRequest cabinetRequest, RuntimeException e) {
        String logMessage = "Failed to generate jobs for cabinet: " + summarizeRequest(cabinetRequest);
        log.error(logMessage, e);
        return new JobServiceException("ex.job.generation.failed", logMessage, e);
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

    private String summarizeJob(JobDto jobDto) {
        return "category=" + jobDto.getCategory()
                + ", type=" + jobDto.getType()
                + ", quantity=" + jobDto.getQuantity();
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
