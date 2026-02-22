package pl.lucki.furniture_api.infrastructure.service.job;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobVariantRepository;

/**
 * Service for accessing job catalog data (cutting types, milling types, prices). Uses in-memory cache loaded at startup
 * for fast access.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobCatalogService {

    private final JobRepository jobRepository;
    private final JobVariantRepository jobVariantRepository;

    private final Map<String, JobDto> jobCache = new ConcurrentHashMap<>();
    // Key: "JOB_CODE:VARIANT_CODE" -> variant
    private final Map<String, JobVariantDto> variantCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void loadCache() {
        jobCache.clear();
        variantCache.clear();

        List<JobEntity> jobs = jobRepository.findAllActiveWithVariants();
        int variantCount = 0;

        for (JobEntity job : jobs) {
            jobCache.put(job.getCode(), toDto(job));

            for (JobVariantEntity variant : job.getVariants()) {
                if (Boolean.TRUE.equals(variant.getIsActive())) {
                    String key = buildVariantKey(job.getCode(), variant.getVariantCode());
                    variantCache.put(key, toVariantDto(variant, job.getCode()));
                    variantCount++;
                }
            }
        }

        log.info("JobCatalogService: Loaded {} jobs, {} variants", jobCache.size(), variantCount);
    }

    /**
     * Returns job by code.
     */
    public Optional<JobDto> getJob(String jobCode) {
        return Optional.ofNullable(jobCache.get(jobCode));
    }

    /**
     * Returns all active jobs.
     */
    public List<JobDto> getAllJobs() {
        return List.copyOf(jobCache.values());
    }

    /**
     * Returns job variant by job code and variant code.
     */
    public Optional<JobVariantDto> getVariant(String jobCode, String variantCode) {
        return Optional.ofNullable(variantCache.get(buildVariantKey(jobCode, variantCode)));
    }

    /**
     * Returns all variants for a given job code.
     */
    public List<JobVariantDto> getVariantsByJob(String jobCode) {
        String prefix = jobCode + ":";
        return variantCache.entrySet().stream()
                .filter(e -> e.getKey().startsWith(prefix))
                .map(Map.Entry::getValue)
                .toList();
    }

    /**
     * Refreshes the cache from database.
     */
    public void refreshCache() {
        loadCache();
    }

    private String buildVariantKey(String jobCode, String variantCode) {
        return jobCode + ":" + variantCode;
    }

    private JobDto toDto(JobEntity entity) {
        return new JobDto(
                entity.getId(),
                entity.getCode(),
                entity.getCategory(),
                entity.getTranslationKey()
        );
    }

    private JobVariantDto toVariantDto(JobVariantEntity entity, String jobCode) {
        return new JobVariantDto(
                entity.getId(),
                jobCode,
                entity.getVariantCode(),
                entity.getUnit(),
                entity.getMaterialId(),
                entity.getThicknessThresholdMm(),
                entity.getPriceEntryId(),
                entity.getTranslationKey()
        );
    }

    public record JobDto(
            Long id,
            String code,
            String category,
            String translationKey
    ) {

    }

    public record JobVariantDto(
            Long id,
            String jobCode,
            String variantCode,
            String unit,
            Long materialId,
            Integer thicknessThresholdMm,
            Long priceEntryId,
            String translationKey
    ) {

    }
}
