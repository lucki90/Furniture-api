package pl.lucki.furniture_api.infrastructure.persistance.repository.job;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistance.entity.job.JobVariantEntity;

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
}
