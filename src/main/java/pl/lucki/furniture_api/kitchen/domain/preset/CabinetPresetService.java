package pl.lucki.furniture_api.kitchen.domain.preset;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.api.cabinet.dto.request.MaterialRequest;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.CabinetPresetEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.CabinetPresetRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateCabinetPresetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.RenameCabinetPresetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPlacementResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPresetResponse;
import pl.lucki.furniture_api.kitchen.domain.project.CabinetSideEnum;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectCabinetCalculator;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectResponseMapper;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectSettingsDefaults;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Presety szafek: wbudowane (użytkownik systemowy, tylko do odczytu) i własne użytkownika.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CabinetPresetService {

    static final Long SYSTEM_USER_ID = 1L;
    private static final String EX_NOT_FOUND = "ex.cabinet.preset.not.found";
    private static final String EX_SYSTEM_READONLY = "ex.cabinet.preset.system.readonly";

    private final CabinetPresetRepository presetRepository;
    private final AppUserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final ProjectCabinetCalculator cabinetCalculator;
    private final ProjectResponseMapper responseMapper;

    /** Wbudowane, potem własne; w grupie wg kolejności i daty utworzenia. */
    @Transactional(readOnly = true)
    public List<CabinetPresetResponse> list(Long userId) {
        List<CabinetPresetEntity> presets = presetRepository.findActiveByOwnerIds(List.of(SYSTEM_USER_ID, userId))
                .stream()
                .sorted(Comparator.comparing((CabinetPresetEntity preset) -> !isSystem(preset))
                        .thenComparing(CabinetPresetEntity::getSortOrder)
                        .thenComparing(CabinetPresetEntity::getId))
                .toList();
        return toResponses(presets);
    }

    /**
     * Zapisuje własny preset. Konfiguracja musi się policzyć jak szafka w projekcie (z materiałami domyślnymi
     * użytkownika) — błąd kalkulacji wraca jako kod domenowy, a preset nie powstaje.
     */
    @Transactional
    public CabinetPresetResponse create(CreateCabinetPresetRequest request, Long userId) {
        ProjectCabinetRequest configuration = CabinetPresetConfigurationSanitizer.strip(copy(request.getCabinet()));
        cabinetCalculator.calculate(withCalculationId(configuration));

        CabinetPresetEntity preset = presetRepository.save(CabinetPresetEntity.builder()
                .owner(userRepository.getReferenceById(userId))
                .name(request.getName().trim())
                .kitchenCabinetType(configuration.getKitchenCabinetType())
                .configurationJson(serialize(configuration))
                .build());
        log.info("Cabinet preset {} ({}) created for user {}", preset.getId(), preset.getKitchenCabinetType(), userId);
        return toResponses(List.of(preset)).get(0);
    }

    @Transactional
    public CabinetPresetResponse rename(Long presetId, RenameCabinetPresetRequest request, Long userId) {
        CabinetPresetEntity preset = loadOwnPreset(presetId, userId);
        preset.setName(request.getName().trim());
        return toResponses(List.of(preset)).get(0);
    }

    @Transactional
    public void delete(Long presetId, Long userId) {
        presetRepository.delete(loadOwnPreset(presetId, userId));
        log.info("Cabinet preset {} deleted by user {}", presetId, userId);
    }

    private CabinetPresetEntity loadOwnPreset(Long presetId, Long userId) {
        CabinetPresetEntity preset = presetRepository.findByIdAndIsActiveTrue(presetId)
                .orElseThrow(() -> notFound(presetId, userId));
        if (isSystem(preset)) {
            throw new KitchenLayoutException(EX_SYSTEM_READONLY, "Built-in cabinet preset " + presetId + " is read-only");
        }
        if (!preset.getOwner().getId().equals(userId)) {
            throw notFound(presetId, userId);
        }
        return preset;
    }

    private List<CabinetPresetResponse> toResponses(List<CabinetPresetEntity> presets) {
        List<ProjectCabinetRequest> configurations = presets.stream().map(this::deserialize).toList();
        // Preset nie ma materiałów; szafka w odpowiedzi ma materiały domyślne użytkownika (front stosuje materiały
        // projektu, do którego wstawia preset).
        MaterialRequest materials = ProjectSettingsDefaults.materials(cabinetCalculator.currentSettings().user());
        List<CabinetPlacementResponse> cabinets = responseMapper.toCabinetResponses(
                IntStream.range(0, presets.size())
                        .mapToObj(index -> toCabinetEntity(presets.get(index), configurations.get(index), materials))
                        .toList());
        return IntStream.range(0, presets.size())
                .mapToObj(index -> toResponse(presets.get(index), configurations.get(index), cabinets.get(index)))
                .toList();
    }

    private static CabinetPresetResponse toResponse(CabinetPresetEntity preset, ProjectCabinetRequest configuration,
            CabinetPlacementResponse cabinet) {
        return CabinetPresetResponse.builder()
                .id(preset.getId())
                .name(preset.getName())
                .translationKey(preset.getTranslationKey())
                .system(isSystem(preset))
                .kitchenCabinetType(preset.getKitchenCabinetType())
                .widthMm(configuration.getWidth())
                .heightMm(configuration.getHeight())
                .depthMm(configuration.getDepth())
                .cabinet(cabinet)
                .build();
    }

    /** Szafka przejściowa jak zapisana w projekcie — odczyt konfiguracji idzie przez mapper odpowiedzi projektu. */
    private static KitchenCabinetPlacementEntity toCabinetEntity(CabinetPresetEntity preset,
            ProjectCabinetRequest configuration, MaterialRequest materials) {
        return KitchenCabinetPlacementEntity.builder()
                .positionX(0)
                .positionY(0)
                .cabinetType(preset.getKitchenCabinetType())
                .widthMm(configuration.getWidth())
                .heightMm(configuration.getHeight())
                .depthMm(configuration.getDepth())
                .boxMaterialCode(materials.getBoxMaterial())
                .boxThicknessMm(materials.getBoxBoardThickness())
                .boxColorCode(materials.getBoxColor())
                .frontMaterialCode(materials.getFrontMaterial())
                .frontThicknessMm(materials.getFrontBoardThickness())
                .frontColorCode(materials.getFrontColor())
                .openingType(configuration.getOpeningType() != null ? configuration.getOpeningType().name() : null)
                .blockUpperAbove(Boolean.TRUE.equals(configuration.getBlockUpperAbove()))
                .gapBeforeMm(0)
                .cabinetSide(CabinetSideEnum.FRONT)
                .configurationJson(preset.getConfigurationJson())
                .displayOrder(0)
                .build();
    }

    private ProjectCabinetRequest withCalculationId(ProjectCabinetRequest configuration) {
        ProjectCabinetRequest calculation = copy(configuration);
        calculation.setCabinetId("preset");
        return calculation;
    }

    private ProjectCabinetRequest copy(ProjectCabinetRequest source) {
        return objectMapper.convertValue(source, ProjectCabinetRequest.class);
    }

    private String serialize(ProjectCabinetRequest configuration) {
        try {
            return objectMapper.writeValueAsString(configuration);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize cabinet preset configuration", e);
        }
    }

    private ProjectCabinetRequest deserialize(CabinetPresetEntity preset) {
        try {
            return objectMapper.readerFor(ProjectCabinetRequest.class)
                    .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                    .readValue(preset.getConfigurationJson());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot read cabinet preset " + preset.getId(), e);
        }
    }

    private static boolean isSystem(CabinetPresetEntity preset) {
        return SYSTEM_USER_ID.equals(preset.getOwner().getId());
    }

    private static KitchenLayoutException notFound(Long presetId, Long userId) {
        return new KitchenLayoutException(EX_NOT_FOUND,
                "Cabinet preset not found or access denied: presetId=" + presetId + ", userId=" + userId);
    }
}
