package pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.CabinetPresetEntity;

public interface CabinetPresetRepository extends JpaRepository<CabinetPresetEntity, Long> {

    /** Aktywne presety wskazanych właścicieli (użytkownik i systemowy). */
    @Query("SELECT p FROM CabinetPresetEntity p WHERE p.isActive = true AND p.owner.id IN :ownerIds")
    List<CabinetPresetEntity> findActiveByOwnerIds(@Param("ownerIds") Collection<Long> ownerIds);

    Optional<CabinetPresetEntity> findByIdAndIsActiveTrue(Long id);
}
