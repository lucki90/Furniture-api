package pl.lucki.furniture_api.infrastructure.service.component;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.component.ComponentVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentVariantRepository;

/**
 * Service for accessing component catalog data (categories, variants, prices). Uses in-memory cache loaded at startup
 * for fast access.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComponentCatalogService {

    private final ComponentRepository componentRepository;
    private final ComponentVariantRepository componentVariantRepository;

    private final Map<String, ComponentDto> componentCache = new ConcurrentHashMap<>();
    // Key: "COMPONENT_CODE:MODEL_CODE" -> variant
    private final Map<String, ComponentVariantDto> variantCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void loadCache() {
        componentCache.clear();
        variantCache.clear();

        List<ComponentEntity> components = componentRepository.findAllActiveWithVariants();
        int variantCount = 0;

        for (ComponentEntity component : components) {
            componentCache.put(component.getCode(), toDto(component));

            for (ComponentVariantEntity variant : component.getVariants()) {
                if (Boolean.TRUE.equals(variant.getIsActive())) {
                    String key = buildVariantKey(component.getCode(), variant.getModelCode());
                    variantCache.put(key, toVariantDto(variant, component.getCode()));
                    variantCount++;
                }
            }
        }

        log.info("ComponentCatalogService: Loaded {} components, {} variants",
                componentCache.size(), variantCount);
    }

    /**
     * Returns component by code.
     */
    public Optional<ComponentDto> getComponent(String componentCode) {
        return Optional.ofNullable(componentCache.get(componentCode));
    }

    /**
     * Returns all active components.
     */
    public List<ComponentDto> getAllComponents() {
        return List.copyOf(componentCache.values());
    }

    /**
     * Returns component variant by component code and model code.
     */
    public Optional<ComponentVariantDto> getVariant(String componentCode, String modelCode) {
        return Optional.ofNullable(variantCache.get(buildVariantKey(componentCode, modelCode)));
    }

    /**
     * Returns all variants for a given component code.
     */
    public List<ComponentVariantDto> getVariantsByComponent(String componentCode) {
        String prefix = componentCode + ":";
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

    private String buildVariantKey(String componentCode, String modelCode) {
        return componentCode + ":" + modelCode;
    }

    private ComponentDto toDto(ComponentEntity entity) {
        return new ComponentDto(
                entity.getId(),
                entity.getCode(),
                entity.getCategory(),
                entity.getTranslationKey()
        );
    }

    private ComponentVariantDto toVariantDto(ComponentVariantEntity entity, String componentCode) {
        return new ComponentVariantDto(
                entity.getId(),
                componentCode,
                entity.getModelCode(),
                entity.getAdditionalInfo(),
                entity.getPriceEntryId(),
                entity.getTranslationKey()
        );
    }

    public record ComponentDto(
            Long id,
            String code,
            String category,
            String translationKey
    ) {

    }

    public record ComponentVariantDto(
            Long id,
            String componentCode,
            String modelCode,
            String additionalInfo,
            Long priceEntryId,
            String translationKey
    ) {

    }
}
