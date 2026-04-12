package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenWallRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.ProjectCabinetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CountertopResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.EnclosureResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.FillerPanelResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PlinthResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.countertop.CountertopCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.EnclosureCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.FillerPanelCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerCalculationService;
import pl.lucki.furniture_api.kitchen.domain.filler.UpperFillerResponse;
import pl.lucki.furniture_api.kitchen.domain.plinth.PlinthCalculationService;
import pl.lucki.furniture_api.kitchen.domain.user.UserDimensionSettings;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenProjectService")
class KitchenProjectServiceTest {

    @Mock
    private PlacementValidator placementValidator;
    @Mock
    private KitchenService kitchenService;
    @Mock
    private CountertopCalculationService countertopService;
    @Mock
    private PlinthCalculationService plinthService;
    @Mock
    private FillerPanelCalculationService fillerPanelService;
    @Mock
    private EnclosureCalculationService enclosureService;
    @Mock
    private UpperFillerCalculationService upperFillerService;
    @Mock
    private UserSettingsService userSettingsService;

    @InjectMocks
    private KitchenProjectService service;

    private KitchenProjectRequest request;

    @BeforeEach
    void setUp() {
        request = KitchenProjectRequest.builder()
                .wall(KitchenWallRequest.builder().length(3000).height(2600).build())
                .cabinets(List.of(ProjectCabinetRequest.builder()
                        .cabinetId("C1")
                        .kitchenCabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                        .positionX(0)
                        .positionY(0)
                        .width(600)
                        .height(720)
                        .depth(560)
                        .build()))
                .build();

        doNothing().when(placementValidator).validate(any(), anyList());
        when(userSettingsService.getDimensionSettings()).thenReturn(UserDimensionSettings.defaults());
        when(userSettingsService.getSettings()).thenReturn(UserSettingsResponse.builder()
                .defaultUpperFillerHeightMm(100)
                .build());
        when(kitchenService.calculate(any())).thenReturn(CabinetResponse.builder()
                .boardTotalCost(new BigDecimal("100.00"))
                .componentTotalCost(new BigDecimal("50.00"))
                .wasteTotalCost(new BigDecimal("10.00"))
                .jobTotalCost(new BigDecimal("25.00"))
                .summaryCosts(new BigDecimal("185.00"))
                .boards(new TreeSet<>())
                .components(new TreeSet<>())
                .jobs(new TreeSet<>())
                .build());
        when(countertopService.calculateCountertop(anyList(), any(), anyInt())).thenReturn(CountertopResponse.builder()
                .enabled(true)
                .totalCost(new BigDecimal("40.00"))
                .build());
        when(plinthService.calculatePlinth(anyList(), any())).thenReturn(PlinthResponse.builder()
                .enabled(true)
                .totalCost(new BigDecimal("20.00"))
                .build());
        when(fillerPanelService.calculateFillerPanels(any())).thenReturn(List.of(
                FillerPanelResponse.builder().totalCost(new BigDecimal("15.00")).build()));
        when(enclosureService.calculateEnclosures(anyList(), any())).thenReturn(List.of(
                EnclosureResponse.builder().totalCost(new BigDecimal("30.00")).build()));
        when(upperFillerService.calculateUpperFiller(anyList(), anyInt())).thenReturn(UpperFillerResponse.builder()
                .enabled(true)
                .totalCost(new BigDecimal("12.00"))
                .build());
    }

    @Test
    void shouldIncludeAdditionalKitchenElementsInSingleWallProjectCalculation() {
        // arrange / act
        KitchenProjectResponse result = service.calculateProject(request);

        // assert
        assertThat(result)
                .extracting(
                        KitchenProjectResponse::getTotalBoardCost,
                        KitchenProjectResponse::getTotalComponentCost,
                        KitchenProjectResponse::getTotalJobCost,
                        KitchenProjectResponse::getTotalWasteCost,
                        KitchenProjectResponse::getTotalCountertopCost,
                        KitchenProjectResponse::getTotalPlinthCost,
                        KitchenProjectResponse::getTotalFillerPanelsCost,
                        KitchenProjectResponse::getTotalEnclosuresCost,
                        KitchenProjectResponse::getTotalUpperFillerCost,
                        KitchenProjectResponse::getTotalProjectCost)
                .containsExactly(
                        new BigDecimal("100.00"),
                        new BigDecimal("50.00"),
                        new BigDecimal("25.00"),
                        new BigDecimal("10.00"),
                        new BigDecimal("40.00"),
                        new BigDecimal("20.00"),
                        new BigDecimal("15.00"),
                        new BigDecimal("30.00"),
                        new BigDecimal("12.00"),
                        new BigDecimal("302.00"));

        assertThat(result.getCountertop()).isNotNull();
        assertThat(result.getPlinth()).isNotNull();
        assertThat(result.getFillerPanels()).hasSize(1);
        assertThat(result.getEnclosures()).hasSize(1);
        assertThat(result.getUpperFiller()).isNotNull();
    }
}
