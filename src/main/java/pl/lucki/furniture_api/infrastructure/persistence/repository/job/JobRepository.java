package pl.lucki.furniture_api.infrastructure.persistence.repository.job;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.job.JobEntity;

@Repository
public interface JobRepository extends JpaRepository<JobEntity, Long> {

    Optional<JobEntity> findByCode(String code);

    @Query("SELECT j FROM JobEntity j WHERE j.isActive = true ORDER BY j.code")
    List<JobEntity> findAllActive();

    @Query("SELECT j FROM JobEntity j LEFT JOIN FETCH j.variants WHERE j.code = :code AND j.isActive = true")
    Optional<JobEntity> findByCodeWithVariants(String code);

    @Query("SELECT DISTINCT j FROM JobEntity j LEFT JOIN FETCH j.variants WHERE j.isActive = true")
    List<JobEntity> findAllActiveWithVariants();
}
