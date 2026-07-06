package pl.lucki.furniture_api.domain.material;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.material.dto.response.MaterialPresetResponse;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialPresetEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialPresetRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("MaterialPresetService")
class MaterialPresetServiceTest {

    @Mock
    private MaterialPresetRepository materialPresetRepository;

    @InjectMocks
    private MaterialPresetService service;

    @Test
    @DisplayName("Should map active preset to material request")
    void shouldMapActivePresetToMaterialRequest() {
        when(materialPresetRepository.findAllActiveWithVariants()).thenReturn(List.of(MaterialPresetEntity.builder()
                .code("WHITE_LACQUER_PREMIUM")
                .translationKey("MATERIAL_PRESET.WHITE_LACQUER_PREMIUM")
                .descriptionTranslationKey("MATERIAL_PRESET.WHITE_LACQUER_PREMIUM.DESCRIPTION")
                .boxBoardVariant(board("CHIPBOARD", 18, "WHITE"))
                .frontBoardVariant(board("MDF", 18, "WHITE"))
                .backBoardVariant(board("HDF", 3, "NATURAL"))
                .boxVeneerColorCode("WHITE")
                .frontVeneerColorCode(null)
                .varnishedFront(true)
                .sortOrder(30)
                .build()));

        List<MaterialPresetResponse> result = service.listActivePresets();

        assertThat(result).hasSize(1);
        MaterialPresetResponse preset = result.get(0);
        assertThat(preset.getCode()).isEqualTo("WHITE_LACQUER_PREMIUM");
        assertThat(preset.isVarnishedFront()).isTrue();
        assertThat(preset.getMaterialRequest().getBoxMaterial()).isEqualTo("CHIPBOARD");
        assertThat(preset.getMaterialRequest().getFrontMaterial()).isEqualTo("MDF");
        assertThat(preset.getMaterialRequest().getFrontVeneerColor()).isNull();
        assertThat(preset.getBackMaterial()).isEqualTo("HDF");
        assertThat(preset.getBackBoardThickness()).isEqualTo(3);
    }

    @Test
    @DisplayName("Should map default non-varnished preset")
    void shouldMapDefaultNonVarnishedPreset() {
        when(materialPresetRepository.findAllActiveWithVariants()).thenReturn(List.of(MaterialPresetEntity.builder()
                .code("WHITE_STANDARD")
                .translationKey("MATERIAL_PRESET.WHITE_STANDARD")
                .descriptionTranslationKey("MATERIAL_PRESET.WHITE_STANDARD.DESCRIPTION")
                .boxBoardVariant(board("CHIPBOARD", 18, "WHITE"))
                .frontBoardVariant(board("CHIPBOARD", 18, "WHITE"))
                .backBoardVariant(board("HDF", 3, "NATURAL"))
                .boxVeneerColorCode("WHITE")
                .frontVeneerColorCode(null)
                .varnishedFront(false)
                .defaultPreset(true)
                .sortOrder(10)
                .build()));

        List<MaterialPresetResponse> result = service.listActivePresets();

        assertThat(result).hasSize(1);
        MaterialPresetResponse preset = result.get(0);
        assertThat(preset.getCode()).isEqualTo("WHITE_STANDARD");
        assertThat(preset.isDefaultPreset()).isTrue();
        assertThat(preset.isVarnishedFront()).isFalse();
        assertThat(preset.getSortOrder()).isEqualTo(10);
        assertThat(preset.getTranslationKey()).isEqualTo("MATERIAL_PRESET.WHITE_STANDARD");
        assertThat(preset.getDescriptionTranslationKey()).isEqualTo("MATERIAL_PRESET.WHITE_STANDARD.DESCRIPTION");
        assertThat(preset.getMaterialRequest().getFrontVeneerColor()).isEqualTo("WHITE");
        assertThat(preset.getMaterialRequest().getBoxVeneerColor()).isEqualTo("WHITE");
        assertThat(preset.getBackMaterial()).isEqualTo("HDF");
        assertThat(preset.getBackColor()).isEqualTo("NATURAL");
    }

    @Test
    @DisplayName("Should return empty list when there are no active presets")
    void shouldReturnEmptyListWhenThereAreNoActivePresets() {
        when(materialPresetRepository.findAllActiveWithVariants()).thenReturn(List.of());

        List<MaterialPresetResponse> result = service.listActivePresets();

        assertThat(result).isEmpty();
    }

    private BoardVariantEntity board(String materialCode, int thicknessMm, String colorCode) {
        return BoardVariantEntity.builder()
                .material(MaterialEntity.builder().code(materialCode).build())
                .thicknessMm(thicknessMm)
                .colorCode(colorCode)
                .build();
    }
}
