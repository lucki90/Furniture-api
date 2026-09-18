package pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectOfferPdfEntity;

@Repository
public interface KitchenProjectOfferPdfRepository extends JpaRepository<KitchenProjectOfferPdfEntity, Long> {

    Optional<KitchenProjectOfferPdfEntity> findByProjectId(Long projectId);

    Optional<KitchenProjectOfferPdfEntity> findByProjectIdAndProjectOwnerId(Long projectId, Long ownerId);
}
