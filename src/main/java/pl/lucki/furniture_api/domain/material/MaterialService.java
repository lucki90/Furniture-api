package pl.lucki.furniture_api.domain.material;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.domain.material.dto.BoardVariantDto;
import pl.lucki.furniture_api.domain.material.dto.MaterialDto;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;

/**
 * Service for accessing material data (materials, board variants). Veneer is now a component (see ComponentService).
 * Uses in-memory cache loaded at startup for fast access.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialService {

    private static final Long SYSTEM_USER_ID = 1L;

    private final MaterialRepository materialRepository;
    private final BoardVariantRepository boardVariantRepository;
    private final EntityDtoMapper mapper;

    private final Map<String, MaterialDto> materialCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void loadCache() {
        materialCache.clear();
        List<MaterialEntity> materials = materialRepository.findAllActive();
        materials.forEach(m -> materialCache.put(m.getCode(), mapper.toDto(m)));
        log.info("MaterialService: Loaded {} materials", materialCache.size());
    }

    /**
     * Returns the density for a given material code. Density is a physical property of the material, stored in the
     * material table (not board_variant). Missing density is treated as configuration error.
     */
    public BigDecimal getBoardVariantDensity(String materialCode) {
        MaterialDto material = materialCache.get(materialCode);
        if (material == null) {
            throw new BaseValidationException(
                    "ex.material.density.not.configured",
                    "Material density is not configured because material was not found for code=" + materialCode
            );
        }

        BigDecimal density = material.getDensityKgDm3();
        if (density == null) {
            throw new BaseValidationException(
                    "ex.material.density.not.configured",
                    "Material density is not configured for code=" + materialCode
            );
        }
        return density;
    }

    /**
     * Returns all active materials.
     */
    public List<MaterialDto> getAllMaterials() {
        return materialCache.values().stream()
                .sorted((left, right) -> left.getCode().compareToIgnoreCase(right.getCode()))
                .toList();
    }

    /**
     * Returns material by code.
     */
    public Optional<MaterialDto> getMaterial(String materialCode) {
        return Optional.ofNullable(materialCache.get(materialCode));
    }

    /**
     * Finds a board variant by material code, thickness, color, and varnish flag. Returns system variant or user's own
     * variant.
     */
    public Optional<BoardVariantEntity> findBoardVariant(
            String materialCode, int thickness, String colorCode, boolean isVarnished, Long userId) {
        // First try to find user's own variant
        if (userId != null && !userId.equals(SYSTEM_USER_ID)) {
            Optional<BoardVariantEntity> userVariant = boardVariantRepository
                    .findByMaterialCodeAndParams(materialCode, thickness, colorCode, isVarnished, userId);
            if (userVariant.isPresent()) {
                return userVariant;
            }
        }
        // Fall back to system variant
        return boardVariantRepository
                .findByMaterialCodeAndParams(materialCode, thickness, colorCode, isVarnished, SYSTEM_USER_ID);
    }

    /**
     * Returns all board variants for a user (system + user's own).
     */
    public List<BoardVariantDto> getBoardVariantsForUser(Long userId) {
        List<BoardVariantEntity> variants = boardVariantRepository.findAllForUser(userId, SYSTEM_USER_ID);
        return variants.stream().map(mapper::toDto).toList();
    }

    /**
     * Refreshes the cache from database.
     */
    public void refreshCache() {
        loadCache();
    }
}
