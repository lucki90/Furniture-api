package pl.lucki.furniture_api.infrastructure.persistence.repository.job;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobVariantEntity;

@Repository
public interface JobVariantRepository extends JpaRepository<JobVariantEntity, Long> {

    @Query("SELECT jv FROM JobVariantEntity jv JOIN jv.job j "
            + "WHERE j.code = :jobCode AND jv.variantCode = :variantCode AND jv.isActive = true")
    Optional<JobVariantEntity> findByJobCodeAndVariantCode(String jobCode, String variantCode);

    @Query("SELECT jv FROM JobVariantEntity jv WHERE jv.job.id = :jobId AND jv.isActive = true")
    List<JobVariantEntity> findByJobId(Long jobId);

    @Query("SELECT jv FROM JobVariantEntity jv JOIN jv.job j "
            + "WHERE j.code = :jobCode AND jv.isActive = true")
    List<JobVariantEntity> findByJobCode(String jobCode);

    /**
     * Finds all job variants with pagination.
     */
    @Query("SELECT jv FROM JobVariantEntity jv JOIN FETCH jv.job ORDER BY jv.job.code, jv.variantCode")
    Page<JobVariantEntity> findAllPaged(Pageable pageable);

    /**
     * Finds active job variants with pagination.
     */
    @Query("SELECT jv FROM JobVariantEntity jv JOIN FETCH jv.job WHERE jv.isActive = true ORDER BY jv.job.code, jv.variantCode")
    Page<JobVariantEntity> findAllActivePaged(Pageable pageable);

    /**
     * Searches job variants by job code or variant code.
     */
    @Query("SELECT jv FROM JobVariantEntity jv JOIN FETCH jv.job j "
            + "WHERE LOWER(j.code) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(jv.variantCode) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "ORDER BY j.code, jv.variantCode")
    Page<JobVariantEntity> searchByCodeOrVariant(@Param("search") String search, Pageable pageable);

    /**
     * Searches active job variants by job code or variant code. The active flag is applied to both alternatives of the
     * text match, in the query, before pagination.
     */
    @Query("SELECT jv FROM JobVariantEntity jv JOIN FETCH jv.job j "
            + "WHERE (LOWER(j.code) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR LOWER(jv.variantCode) LIKE LOWER(CONCAT('%', :search, '%'))) "
            + "AND jv.isActive = true "
            + "ORDER BY j.code, jv.variantCode")
    Page<JobVariantEntity> searchActiveByCodeOrVariant(@Param("search") String search, Pageable pageable);

    /**
     * Returns all job variants with job eagerly loaded (avoids N+1). Ordered by category, job code, variant code — for
     * user price panel display.
     */
    @Query("SELECT jv FROM JobVariantEntity jv JOIN FETCH jv.job j "
            + "ORDER BY j.category, j.code, jv.variantCode")
    List<JobVariantEntity> findAllWithJob();
}
