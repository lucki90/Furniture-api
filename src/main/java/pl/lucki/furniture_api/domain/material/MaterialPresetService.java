package pl.lucki.furniture_api.domain.material;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.api.material.dto.response.MaterialPresetResponse;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialPresetEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialPresetRepository;

@Service
@RequiredArgsConstructor
public class MaterialPresetService {

    private final MaterialPresetRepository materialPresetRepository;

    @Transactional(readOnly = true)
    public List<MaterialPresetResponse> listActivePresets() {
        return materialPresetRepository.findAllActiveWithVariants().stream()
                .map(this::toResponse)
                .toList();
    }

    private MaterialPresetResponse toResponse(MaterialPresetEntity entity) {
        return MaterialPresetResponse.builder()
                .code(entity.getCode())
                .translationKey(entity.getTranslationKey())
                .descriptionTranslationKey(entity.getDescriptionTranslationKey())
                .defaultPreset(entity.isDefaultPreset())
                .sortOrder(entity.getSortOrder())
                .varnishedFront(entity.isVarnishedFront())
                .materialRequest(toMaterialRequest(entity))
                .backMaterial(entity.getBackBoardVariant().getMaterial().getCode())
                .backBoardThickness(entity.getBackBoardVariant().getThicknessMm())
                .backColor(entity.getBackBoardVariant().getColorCode())
                .build();
    }

    private MaterialRequest toMaterialRequest(MaterialPresetEntity entity) {
        BoardVariantEntity box = entity.getBoxBoardVariant();
        BoardVariantEntity front = entity.getFrontBoardVariant();

        return MaterialRequest.builder()
                .boxMaterial(box.getMaterial().getCode())
                .boxBoardThickness(box.getThicknessMm())
                .boxColor(box.getColorCode())
                .boxVeneerColor(firstNonBlank(entity.getBoxVeneerColorCode(), box.getColorCode()))
                .frontMaterial(front.getMaterial().getCode())
                .frontBoardThickness(front.getThicknessMm())
                .frontColor(front.getColorCode())
                .frontVeneerColor(entity.isVarnishedFront()
                        ? null
                        : firstNonBlank(entity.getFrontVeneerColorCode(), front.getColorCode()))
                .build();
    }

    private String firstNonBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
