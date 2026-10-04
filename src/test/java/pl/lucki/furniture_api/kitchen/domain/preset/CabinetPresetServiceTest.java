package pl.lucki.furniture_api.kitchen.domain.preset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.CabinetPresetEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.CabinetPresetRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.user.AppUserRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateCabinetPresetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.RenameCabinetPresetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPlacementResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPresetResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectCabinetCalculator;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectCabinetCalculator.CalculationSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectResponseMapper;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

@ExtendWith(MockitoExtension.class)
@DisplayName("CabinetPresetService")
class CabinetPresetServiceTest {

    private static final Long USER_ID = 5L;
    private static final Long OTHER_USER_ID = 6L;

    @Mock
    private CabinetPresetRepository presetRepository;
    @Mock
    private AppUserRepository userRepository;
    @Mock
    private ProjectCabinetCalculator cabinetCalculator;
    @Mock
    private ProjectResponseMapper responseMapper;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private CabinetPresetService service;

    @BeforeEach
    void setUp() {
        service = new CabinetPresetService(presetRepository, userRepository, objectMapper, cabinetCalculator,
                responseMapper);
        lenient().when(cabinetCalculator.currentSettings())
                .thenReturn(new CalculationSettings(null, UserDimensionSettings.defaults()));
        lenient().when(responseMapper.toCabinetResponses(anyList())).thenAnswer(invocation -> {
            List<KitchenCabinetPlacementEntity> cabinets = invocation.getArgument(0);
            return cabinets.stream()
                    .map(cabinet -> CabinetPlacementResponse.builder().cabinetType(cabinet.getCabinetType()).build())
                    .toList();
        });
    }

    @Test
    @DisplayName("P1: lista — najpierw wbudowane wg kolejności, potem własne; szukane tylko dla użytkownika i systemu")
    void listsBuiltInFirst() {
        when(presetRepository.findActiveByOwnerIds(List.of(1L, USER_ID))).thenReturn(List.of(
                preset(31L, USER_ID, "Moja szuflada", null, 0),
                preset(3L, 1L, null, "CABINET_PRESET.UPPER_ONE_DOOR_600", 30),
                preset(1L, 1L, null, "CABINET_PRESET.BASE_WITH_DRAWERS_600", 10)));

        List<CabinetPresetResponse> presets = service.list(USER_ID);

        assertThat(presets).extracting(CabinetPresetResponse::getId).containsExactly(1L, 3L, 31L);
        assertThat(presets.get(0).isSystem()).isTrue();
        assertThat(presets.get(0).getTranslationKey()).isEqualTo("CABINET_PRESET.BASE_WITH_DRAWERS_600");
        assertThat(presets.get(2).isSystem()).isFalse();
        assertThat(presets.get(2).getName()).isEqualTo("Moja szuflada");
        assertThat(presets.get(2).getWidthMm()).isEqualTo(600);
        assertThat(presets.get(2).getCabinet().getCabinetType()).isEqualTo(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
    }

    @Test
    @DisplayName("P1: szafka presetu przez prawdziwy mapper odpowiedzi projektu — konfiguracja z JSON-u, bez pozycji")
    void builtInThroughRealResponseMapper() {
        UserSettingsService userSettingsService = mock(UserSettingsService.class);
        CabinetPresetService realMapperService = new CabinetPresetService(presetRepository, userRepository,
                objectMapper, cabinetCalculator, new ProjectResponseMapper(objectMapper,
                mock(EnclosureCalculationService.class), userSettingsService));
        CabinetPresetEntity drawers = preset(1L, 1L, null, "CABINET_PRESET.BASE_WITH_DRAWERS_600", 10);
        drawers.setConfigurationJson("{\"kitchenCabinetType\":\"BASE_WITH_DRAWERS\",\"openingType\":\"HANDLE\","
                + "\"width\":600,\"height\":720,\"depth\":500,\"shelfQuantity\":0,\"drawerLayoutType\":\"EQUAL\","
                + "\"drawerRequest\":{\"drawerModel\":\"ANTARO_TANDEMBOX\",\"drawerQuantity\":3,\"drawerBaseHdf\":false},"
                + "\"frontMountingType\":\"OVERLAY\"}");
        when(presetRepository.findActiveByOwnerIds(List.of(1L, USER_ID))).thenReturn(List.of(drawers));

        CabinetPlacementResponse cabinet = realMapperService.list(USER_ID).get(0).getCabinet();

        assertThat(cabinet.getCabinetType()).isEqualTo(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
        assertThat(cabinet.getWidthMm()).isEqualTo(600);
        assertThat(cabinet.getPositionX()).isZero();
        assertThat(cabinet.getDrawerQuantity()).isEqualTo(3);
        assertThat(cabinet.getDrawerModel()).isEqualTo("ANTARO_TANDEMBOX");
        assertThat(cabinet.getOpeningType()).isEqualTo("HANDLE");
        assertThat(cabinet.getBoxMaterialCode()).isEqualTo("CHIPBOARD");
        assertThat(cabinet.getMaterialRequest()).isNull();
    }

    @Test
    @DisplayName("P2: zapis bez pozycji i materiałów, po udanej kalkulacji konfiguracji")
    void createsSanitizedPreset() throws Exception {
        when(userRepository.getReferenceById(USER_ID)).thenReturn(user(USER_ID));
        when(presetRepository.save(any())).thenAnswer(invocation -> {
            CabinetPresetEntity saved = invocation.getArgument(0);
            saved.setId(40L);
            return saved;
        });

        CabinetPresetResponse response = service.create(CreateCabinetPresetRequest.builder()
                .name("  Szuflady 800  ")
                .cabinet(CabinetPresetFixtures.placedDrawerCabinet())
                .build(), USER_ID);

        ArgumentCaptor<ProjectCabinetRequest> calculated = ArgumentCaptor.forClass(ProjectCabinetRequest.class);
        verify(cabinetCalculator).calculate(calculated.capture());
        assertThat(calculated.getValue().getMaterialRequest()).isNull();
        assertThat(calculated.getValue().getCabinetId()).isNotBlank();

        ArgumentCaptor<CabinetPresetEntity> saved = ArgumentCaptor.forClass(CabinetPresetEntity.class);
        verify(presetRepository).save(saved.capture());
        ProjectCabinetRequest stored = objectMapper.readValue(saved.getValue().getConfigurationJson(),
                ProjectCabinetRequest.class);
        assertThat(stored.getPositionX()).isZero();
        assertThat(stored.getMaterialRequest()).isNull();
        assertThat(stored.getCabinetId()).isNull();
        assertThat(stored.getWidth()).isEqualTo(800);
        assertThat(saved.getValue().getName()).isEqualTo("Szuflady 800");
        assertThat(saved.getValue().getKitchenCabinetType()).isEqualTo(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS);
        assertThat(response.getId()).isEqualTo(40L);
        assertThat(response.isSystem()).isFalse();
    }

    @Test
    @DisplayName("P2: konfiguracja, która się nie liczy — kod domenowy, bez zapisu")
    void rejectsInvalidConfiguration() {
        when(cabinetCalculator.calculate(any())).thenThrow(new KitchenLayoutException("ex.cabinet.width.max", "x"));

        KitchenLayoutException error = catchThrowableOfType(() -> service.create(CreateCabinetPresetRequest.builder()
                .name("Za szeroka")
                .cabinet(CabinetPresetFixtures.placedDrawerCabinet())
                .build(), USER_ID), KitchenLayoutException.class);

        assertThat(error.getCode()).isEqualTo("ex.cabinet.width.max");
        verify(presetRepository, never()).save(any());
    }

    @Test
    @DisplayName("P3: wbudowanego nie można zmienić ani usunąć")
    void builtInIsReadOnly() {
        when(presetRepository.findByIdAndIsActiveTrue(1L))
                .thenReturn(Optional.of(preset(1L, 1L, null, "CABINET_PRESET.BASE_ONE_DOOR_600", 20)));

        KitchenLayoutException rename = catchThrowableOfType(
                () -> service.rename(1L, new RenameCabinetPresetRequest("Nowa"), USER_ID), KitchenLayoutException.class);
        KitchenLayoutException delete = catchThrowableOfType(
                () -> service.delete(1L, USER_ID), KitchenLayoutException.class);

        assertThat(rename.getCode()).isEqualTo("ex.cabinet.preset.system.readonly");
        assertThat(delete.getCode()).isEqualTo("ex.cabinet.preset.system.readonly");
        verify(presetRepository, never()).delete(any());
    }

    @Test
    @DisplayName("P3: cudzy preset jak nieistniejący; własny — zmiana nazwy i usunięcie")
    void ownPresetsOnly() {
        CabinetPresetEntity foreign = preset(50L, OTHER_USER_ID, "Cudzy", null, 0);
        CabinetPresetEntity own = preset(51L, USER_ID, "Mój", null, 0);
        when(presetRepository.findByIdAndIsActiveTrue(50L)).thenReturn(Optional.of(foreign));
        when(presetRepository.findByIdAndIsActiveTrue(51L)).thenReturn(Optional.of(own));
        when(presetRepository.findByIdAndIsActiveTrue(52L)).thenReturn(Optional.empty());

        assertThat(catchThrowableOfType(() -> service.delete(50L, USER_ID), KitchenLayoutException.class).getCode())
                .isEqualTo("ex.cabinet.preset.not.found");
        assertThat(catchThrowableOfType(() -> service.delete(52L, USER_ID), KitchenLayoutException.class).getCode())
                .isEqualTo("ex.cabinet.preset.not.found");

        assertThat(service.rename(51L, new RenameCabinetPresetRequest(" Mój nowy "), USER_ID).getName())
                .isEqualTo("Mój nowy");
        service.delete(51L, USER_ID);
        verify(presetRepository).delete(own);
        verify(presetRepository, never()).delete(foreign);
    }

    private static CabinetPresetEntity preset(Long id, Long ownerId, String name, String translationKey,
            int sortOrder) {
        return CabinetPresetEntity.builder()
                .id(id)
                .owner(user(ownerId))
                .name(name)
                .translationKey(translationKey)
                .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS)
                .configurationJson("{\"kitchenCabinetType\":\"BASE_WITH_DRAWERS\",\"openingType\":\"HANDLE\","
                        + "\"width\":600,\"height\":720,\"depth\":500,\"futureField\":1}")
                .sortOrder(sortOrder)
                .build();
    }

    private static AppUserEntity user(Long id) {
        AppUserEntity user = new AppUserEntity();
        user.setId(id);
        return user;
    }
}
