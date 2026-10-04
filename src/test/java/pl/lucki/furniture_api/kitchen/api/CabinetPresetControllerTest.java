package pl.lucki.furniture_api.kitchen.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.domain.component.opening.OpeningModelEnum;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateCabinetPresetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.RenameCabinetPresetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPresetResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.preset.CabinetPresetService;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

@ExtendWith(MockitoExtension.class)
@DisplayName("CabinetPresetController")
class CabinetPresetControllerTest {

    private static final Long USER_ID = 5L;
    private static final String BASE_URL = "/kitchen/cabinet-presets";

    @Mock
    private CabinetPresetService presetService;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CabinetPresetController(presetService, currentUserProvider))
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET — wbudowane z kluczem tłumaczenia i własne z nazwą")
    void list() throws Exception {
        when(currentUserProvider.getCurrentUserId()).thenReturn(USER_ID);
        when(presetService.list(USER_ID)).thenReturn(List.of(
                CabinetPresetResponse.builder().id(1L).system(true)
                        .translationKey("CABINET_PRESET.BASE_WITH_DRAWERS_600")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_WITH_DRAWERS).widthMm(600).build(),
                CabinetPresetResponse.builder().id(40L).name("Moja").build()));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].system").value(true))
                .andExpect(jsonPath("$[0].translationKey").value("CABINET_PRESET.BASE_WITH_DRAWERS_600"))
                .andExpect(jsonPath("$[0].widthMm").value(600))
                .andExpect(jsonPath("$[1].name").value("Moja"))
                .andExpect(jsonPath("$[1].system").value(false));
    }

    @Test
    @DisplayName("POST — 201 z utworzonym presetem; pusta nazwa — 400 bez wywołania serwisu")
    void create() throws Exception {
        when(currentUserProvider.getCurrentUserId()).thenReturn(USER_ID);
        when(presetService.create(any(CreateCabinetPresetRequest.class), eq(USER_ID)))
                .thenReturn(CabinetPresetResponse.builder().id(40L).name("Szuflady").build());

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request("Szuflady"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(40));

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request(" "))))
                .andExpect(status().isBadRequest());
        verify(presetService, org.mockito.Mockito.times(1)).create(any(), any());
    }

    @Test
    @DisplayName("PATCH i DELETE — wbudowany zwraca kod ex.cabinet.preset.system.readonly")
    void readOnlyBuiltIn() throws Exception {
        when(currentUserProvider.getCurrentUserId()).thenReturn(USER_ID);
        when(presetService.rename(eq(1L), any(RenameCabinetPresetRequest.class), eq(USER_ID)))
                .thenThrow(new KitchenLayoutException("ex.cabinet.preset.system.readonly", "read-only"));
        doThrow(new KitchenLayoutException("ex.cabinet.preset.system.readonly", "read-only"))
                .when(presetService).delete(1L, USER_ID);

        mockMvc.perform(patch(BASE_URL + "/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RenameCabinetPresetRequest("Nowa"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].code").value("ex.cabinet.preset.system.readonly"));
        mockMvc.perform(delete(BASE_URL + "/{id}", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].code").value("ex.cabinet.preset.system.readonly"));
    }

    @Test
    @DisplayName("DELETE własnego — 204")
    void deleteOwn() throws Exception {
        when(currentUserProvider.getCurrentUserId()).thenReturn(USER_ID);

        mockMvc.perform(delete(BASE_URL + "/{id}", 40L)).andExpect(status().isNoContent());

        verify(presetService).delete(40L, USER_ID);
        verify(presetService, never()).delete(1L, USER_ID);
    }

    private static CreateCabinetPresetRequest request(String name) {
        return CreateCabinetPresetRequest.builder()
                .name(name)
                .cabinet(ProjectCabinetRequest.builder()
                        .cabinetId("cab-1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .openingType(OpeningModelEnum.HANDLE)
                        .width(600).height(720).depth(500)
                        .build())
                .build();
    }
}
