package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pl.lucki.furniture_api.domain.document.pdf.OfferCabinetItem;
import pl.lucki.furniture_api.domain.document.pdf.OfferContext;
import pl.lucki.furniture_api.domain.document.pdf.OfferOptionsRequest;
import pl.lucki.furniture_api.domain.document.pdf.OfferPdfService;
import pl.lucki.furniture_api.domain.document.pdf.OfferView;
import pl.lucki.furniture_api.domain.document.pdf.OfferViewImage;
import pl.lucki.furniture_api.domain.document.pdf.TestPngs;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenCabinetPlacementEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenWallEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.UserSettingsEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateProjectPricingRequest;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectHistoryService;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;
import pl.lucki.furniture_api.kitchen.domain.cabinet.KitchenCabinetTypeEnum;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectPricingService")
class ProjectPricingServiceTest {

    @Mock
    private KitchenProjectRepository projectRepository;

    @Mock
    private UserSettingsService userSettingsService;

    @Mock
    private OfferPdfService offerPdfService;

    @Mock
    private ProjectHistoryService historyService;

    @InjectMocks
    private ProjectPricingService service;

    private KitchenProjectEntity project;
    private UserSettingsEntity settings;

    @BeforeEach
    void setUp() {
        project = KitchenProjectEntity.builder()
                .id(1L)
                .isActive(true)
                .totalBoardsCost(new BigDecimal("1000.00"))
                .totalComponentsCost(new BigDecimal("200.00"))
                .totalJobsCost(new BigDecimal("100.00"))
                .discountPct(BigDecimal.ZERO)
                .build();

        settings = UserSettingsEntity.builder()
                .userId(1L)
                .markupMaterialsPct(BigDecimal.ZERO)
                .markupComponentsPct(BigDecimal.ZERO)
                .markupJobsPct(BigDecimal.ZERO)
                .defaultDiscountPct(BigDecimal.ZERO)
                .build();

        when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(1L, 1L)).thenReturn(Optional.of(project));
        when(userSettingsService.getSettingsEntity(anyLong())).thenReturn(settings);
    }

    @Nested
    @DisplayName("getBreakdown()")
    class GetBreakdownTests {

        @Test
        @DisplayName("zero markup + zero discount → finalPrice = sum of net costs")
        void zeroMarkupZeroDiscount() {
            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            assertThat(result.getBoardsNet()).isEqualByComparingTo("1000.00");
            assertThat(result.getComponentsNet()).isEqualByComparingTo("200.00");
            assertThat(result.getJobsNet()).isEqualByComparingTo("100.00");
            assertThat(result.getBoardsMarkupAmount()).isEqualByComparingTo("0.00");
            assertThat(result.getSubtotal()).isEqualByComparingTo("1300.00");
            assertThat(result.getDiscountAmount()).isEqualByComparingTo("0.00");
            assertThat(result.getFinalPrice()).isEqualByComparingTo("1300.00");
        }

        @Test
        @DisplayName("30% material markup increases boards cost correctly")
        void materialMarkup30Percent() {
            settings.setMarkupMaterialsPct(new BigDecimal("30"));

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            assertThat(result.getBoardsMarkupAmount()).isEqualByComparingTo("300.00");
            assertThat(result.getBoardsTotal()).isEqualByComparingTo("1300.00");
            assertThat(result.getSubtotal()).isEqualByComparingTo("1600.00");
            assertThat(result.getFinalPrice()).isEqualByComparingTo("1600.00");
        }

        @Test
        @DisplayName("10% discount applied after markup")
        void discountAfterMarkup() {
            settings.setMarkupMaterialsPct(new BigDecimal("30"));
            project.setDiscountPct(new BigDecimal("10"));

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            // subtotal = 1000×1.30 + 200 + 100 = 1600
            // discount = 1600 × 10% = 160
            // afterDiscount = 1440
            assertThat(result.getSubtotal()).isEqualByComparingTo("1600.00");
            assertThat(result.getDiscountAmount()).isEqualByComparingTo("160.00");
            assertThat(result.getAfterDiscount()).isEqualByComparingTo("1440.00");
            assertThat(result.getFinalPrice()).isEqualByComparingTo("1440.00");
        }

        @Test
        @DisplayName("manual override replaces calculated price")
        void manualOverrideReplacesCalculated() {
            settings.setMarkupMaterialsPct(new BigDecimal("30"));
            project.setDiscountPct(new BigDecimal("10"));
            project.setManualPriceOverride(new BigDecimal("9999.00"));

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            assertThat(result.getAfterDiscount()).isEqualByComparingTo("1440.00");
            assertThat(result.getManualPriceOverride()).isEqualByComparingTo("9999.00");
            assertThat(result.getFinalPrice()).isEqualByComparingTo("9999.00");
        }

        @Test
        @DisplayName("null manual override → finalPrice = afterDiscount")
        void nullOverrideUsesCalculated() {
            project.setManualPriceOverride(null);

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            assertThat(result.getManualPriceOverride()).isNull();
            assertThat(result.getFinalPrice()).isEqualByComparingTo(result.getAfterDiscount());
        }

        @Test
        @DisplayName("null costs treated as zero — no NPE")
        void nullCostsAreZeroSafe() {
            project.setTotalBoardsCost(null);
            project.setTotalComponentsCost(null);
            project.setTotalJobsCost(null);

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            assertThat(result.getBoardsNet()).isEqualByComparingTo("0");
            assertThat(result.getSubtotal()).isEqualByComparingTo("0");
            assertThat(result.getFinalPrice()).isEqualByComparingTo("0");
        }

        @Test
        @DisplayName("all three markups applied independently")
        void allThreeMarkupsApplied() {
            settings.setMarkupMaterialsPct(new BigDecimal("10"));   // 1000 → +100
            settings.setMarkupComponentsPct(new BigDecimal("20"));  // 200  → +40
            settings.setMarkupJobsPct(new BigDecimal("50"));        // 100  → +50

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            assertThat(result.getBoardsMarkupAmount()).isEqualByComparingTo("100.00");
            assertThat(result.getComponentsMarkupAmount()).isEqualByComparingTo("40.00");
            assertThat(result.getJobsMarkupAmount()).isEqualByComparingTo("50.00");
            assertThat(result.getSubtotal()).isEqualByComparingTo("1490.00");
        }
    }

    @Nested
    @DisplayName("getBreakdown() — null settings i zaokrąglanie")
    class NullSafetyAndRoundingTests {

        @Test
        @DisplayName("Null marże w UserSettingsEntity traktowane jako zero — brak narzutu")
        void nullMarkupsInSettings_treatedAsZero() {
            UserSettingsEntity settingsWithNulls = new UserSettingsEntity();
            // markupMaterialsPct / Components / Jobs — wszystkie null

            when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(1L, 1L)).thenReturn(Optional.of(project));
            when(userSettingsService.getSettingsEntity(anyLong())).thenReturn(settingsWithNulls);

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            assertThat(result.getBoardsMarkupAmount()).isEqualByComparingTo("0.00");
            assertThat(result.getComponentsMarkupAmount()).isEqualByComparingTo("0.00");
            assertThat(result.getJobsMarkupAmount()).isEqualByComparingTo("0.00");
            assertThat(result.getSubtotal()).isEqualByComparingTo("1300.00");
        }

        @Test
        @DisplayName("Marże zaokrąglane HALF_UP do 2 miejsc po przecinku")
        void markupRounding_halfUp() {
            settings.setMarkupMaterialsPct(new BigDecimal("33.33")); // 1000 × 33.33% = 333.30
            project.setTotalComponentsCost(BigDecimal.ZERO);
            project.setTotalJobsCost(BigDecimal.ZERO);

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            // 1000 × 33.33 / 100 = 333.30 (nie 333.3 — scale=2)
            assertThat(result.getBoardsMarkupAmount()).isEqualByComparingTo("333.30");
        }

        @Test
        @DisplayName("Nadpisanie = BigDecimal.ZERO (nie null) → finalPrice = 0, nie afterDiscount")
        void zeroValueOverride_finalPriceIsZeroNotAfterDiscount() {
            project.setManualPriceOverride(BigDecimal.ZERO);

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            // override = 0.00 != null, więc używamy go zamiast afterDiscount
            assertThat(result.getFinalPrice()).isEqualByComparingTo("0.00");
            assertThat(result.getAfterDiscount()).isEqualByComparingTo("1300.00"); // inne niż finalPrice
        }

        @Test
        @DisplayName("offerNotes z projektu zwracane w breakdown")
        void offerNotesReturnedInBreakdown() {
            project.setOfferNotes("Klient VIP — 30 dni płatności");

            PricingBreakdownResponse result = service.getBreakdown(1L, 1L);

            assertThat(result.getOfferNotes()).isEqualTo("Klient VIP — 30 dni płatności");
        }
    }

    @Nested
    @DisplayName("getBreakdown() — obsługa błędów")
    @MockitoSettings(strictness = Strictness.LENIENT)
    class ErrorHandlingTests {

        @Test
        @DisplayName("niepoprawny widok kończy się kodem błędu zanim powstanie PDF")
        void invalidViewRejectedBeforePdf() {
            OfferOptionsRequest options = OfferOptionsRequest.builder()
                    .views(List.of(OfferViewImage.builder().title("Rzut z góry").pngBase64("bm90LWEtcG5n").build()))
                    .build();

            BaseValidationException exception = assertThrows(BaseValidationException.class,
                    () -> service.generateOfferPdfDocument(1L, 1L, options));

            assertEquals("ex.offer.view.invalid", exception.getCode());
            verify(offerPdfService, never()).generate(any());
        }

        @Test
        @DisplayName("Projekt nie istnieje — rzuca KitchenLayoutException")
        void projectNotFound_throwsException() {
            when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(999L, 1L)).thenReturn(Optional.empty());

            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> service.getBreakdown(999L, 1L));

            assertEquals("ex.project.not.found", exception.getCode());
            assertTrue(exception.getLogMessage().contains("Project not found or access denied"));
        }

        @Test
        @DisplayName("Projekt nieaktywny (isActive=false) — rzuca KitchenLayoutException")
        void inactiveProject_throwsException() {
            project.setIsActive(false);
            when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(1L, 1L)).thenReturn(Optional.empty());

            KitchenLayoutException exception = assertThrows(KitchenLayoutException.class,
                    () -> service.getBreakdown(1L, 1L));

            assertEquals("ex.project.not.found", exception.getCode());
            assertTrue(exception.getLogMessage().contains("Project not found or access denied"));
        }

        @Test
        @DisplayName("updatePricingSettings — projekt nie istnieje — rzuca KitchenLayoutException")
        void updatePricingSettings_projectNotFound_throwsException() {
            when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(999L, 1L)).thenReturn(Optional.empty());

            UpdateProjectPricingRequest request = UpdateProjectPricingRequest.builder()
                    .discountPct(BigDecimal.ZERO)
                    .build();

            KitchenLayoutException exception = assertThrows(
                    KitchenLayoutException.class,
                    () -> service.updatePricingSettings(999L, request, 1L));

            assertEquals("ex.project.not.found", exception.getCode());
            assertTrue(exception.getLogMessage().contains("Project not found or access denied"));
        }
    }

    @Nested
    @DisplayName("updatePricingSettings()")
    class UpdatePricingSettingsTests {

        @Test
        @DisplayName("saves discount, override and notes to project entity")
        void savesAllFields() {
            when(projectRepository.save(any())).thenReturn(project);

            UpdateProjectPricingRequest request = UpdateProjectPricingRequest.builder()
                    .discountPct(new BigDecimal("15"))
                    .manualPriceOverride(new BigDecimal("500.00"))
                    .offerNotes("Uwagi testowe")
                    .build();

            service.updatePricingSettings(1L, request, 1L);

            assertThat(project.getDiscountPct()).isEqualByComparingTo("15");
            assertThat(project.getManualPriceOverride()).isEqualByComparingTo("500.00");
            assertThat(project.getOfferNotes()).isEqualTo("Uwagi testowe");
            verify(projectRepository).save(project);
        }

        @Test
        @DisplayName("null manualPriceOverride clears the override")
        void nullOverrideClearsField() {
            project.setManualPriceOverride(new BigDecimal("999.00"));
            when(projectRepository.save(any())).thenReturn(project);

            UpdateProjectPricingRequest request = UpdateProjectPricingRequest.builder()
                    .discountPct(BigDecimal.ZERO)
                    .manualPriceOverride(null)
                    .build();

            PricingBreakdownResponse result = service.updatePricingSettings(1L, request, 1L);

            assertThat(project.getManualPriceOverride()).isNull();
            assertThat(result.getManualPriceOverride()).isNull();
        }
    }

    @Nested
    @DisplayName("historia projektu (H4, H5 planu Fazy 19)")
    class HistoryTests {

        @Test
        @DisplayName("zmiana wyceny zapisuje zmienione pola")
        void pricingChangeRecorded() {
            service.updatePricingSettings(1L, UpdateProjectPricingRequest.builder()
                    .discountPct(new BigDecimal("10"))
                    .build(), 1L);

            verify(historyService).recordPricingChanged(project, List.of("discountPct"), 1L);
        }

        @Test
        @DisplayName("wygenerowanie oferty zapisuje cenę końcową")
        void offerRecorded() {
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(1L, 1L)).thenReturn(Optional.of(project));
            when(offerPdfService.generate(any(OfferContext.class))).thenReturn(new byte[]{1});

            service.generateOfferPdfDocument(1L, 1L, null);

            verify(historyService).recordOfferGenerated(eq(project), any(BigDecimal.class), eq(1L));
        }
    }

    @Nested
    @DisplayName("generateOfferPdfDocument()")
    class GenerateOfferPdfDocumentTests {

        @Test
        @DisplayName("widoki poglądowe z opcji trafiają do oferty w kolejności wysłania (Faza 18.6)")
        void offerCarriesProjectViews() {
            byte[] png = TestPngs.drawing(160, 120);
            String base64 = Base64.getEncoder().encodeToString(png);
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(1L, 1L))
                    .thenReturn(Optional.of(project));
            when(offerPdfService.generate(any(OfferContext.class))).thenReturn(new byte[]{1});

            service.generateOfferPdfDocument(1L, 1L, OfferOptionsRequest.builder()
                    .views(List.of(
                            OfferViewImage.builder().title("Rzut z góry").pngBase64(base64).build(),
                            OfferViewImage.builder().title("Ściana główna — 3000 × 2600 mm").pngBase64(base64).build()))
                    .build());

            ArgumentCaptor<OfferContext> contextCaptor = ArgumentCaptor.forClass(OfferContext.class);
            verify(offerPdfService).generate(contextCaptor.capture());
            assertThat(contextCaptor.getValue().getViews())
                    .extracting(OfferView::title)
                    .containsExactly("Rzut z góry", "Ściana główna — 3000 × 2600 mm");
            assertThat(contextCaptor.getValue().getViews().get(0).png()).isEqualTo(png);
        }

        @Test
        @DisplayName("blat, cokół i łączenie blatów są wierszami oferty obok szafek (BE-28)")
        void offerListsWallExtrasNextToCabinets() {
            KitchenWallEntity wall = KitchenWallEntity.builder()
                    .wallType(WallTypeEnum.MAIN)
                    .widthMm(3000)
                    .heightMm(2600)
                    .build();
            wall.addCabinetPlacement(KitchenCabinetPlacementEntity.builder()
                    .cabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .widthMm(600)
                    .boardsCost(new BigDecimal("600.00"))
                    .componentsCost(new BigDecimal("150.00"))
                    .jobsCost(new BigDecimal("60.00"))
                    .build());
            project.setName("Kuchnia z blatem");
            project.setWalls(new LinkedHashSet<>(List.of(wall)));
            project.setExtraCostItems(new ArrayList<>(List.of(
                    new ProjectExtraCostItem(ExtraCostKind.COUNTERTOP, WallTypeEnum.MAIN,
                            new BigDecimal("300.00"), new BigDecimal("50.00"), new BigDecimal("20.00")),
                    new ProjectExtraCostItem(ExtraCostKind.CORNER_COUNTERTOP_JOINT, null,
                            new BigDecimal("100.00"), BigDecimal.ZERO, new BigDecimal("20.00")))));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(1L, 1L))
                    .thenReturn(Optional.of(project));
            when(offerPdfService.generate(any(OfferContext.class))).thenReturn(new byte[]{1});

            service.generateOfferPdfDocument(1L, 1L, OfferOptionsRequest.builder().build());

            ArgumentCaptor<OfferContext> contextCaptor = ArgumentCaptor.forClass(OfferContext.class);
            verify(offerPdfService).generate(contextCaptor.capture());
            OfferContext context = contextCaptor.getValue();
            assertThat(context.getCabinets())
                    .extracting(OfferCabinetItem::displayName, OfferCabinetItem::zone, OfferCabinetItem::unit,
                            OfferCabinetItem::unitPrice)
                    .containsExactly(
                            tuple("Szafka dolna 1-drzwiowa 60 cm", "BASE", "szt.", new BigDecimal("810.00")),
                            tuple("Blat — ściana główna", "EXTRA", "kpl.", new BigDecimal("370.00")),
                            tuple("Łączenie blatów w narożniku", "EXTRA", "kpl.", new BigDecimal("120.00")));
            assertThat(context.getCabinets().stream().map(OfferCabinetItem::unitPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add))
                    .isEqualByComparingTo(context.getPricing().getSubtotal());
        }

        @Test
        @DisplayName("pozycje oferty mają ceny z narzutami, które sumują się do „Sumy netto”")
        void offerItemsUseMarkedUpPricesSummingToSubtotal() {
            KitchenWallEntity wall = KitchenWallEntity.builder()
                    .wallType(WallTypeEnum.MAIN)
                    .widthMm(3000)
                    .heightMm(2600)
                    .build();
            wall.addCabinetPlacement(KitchenCabinetPlacementEntity.builder()
                    .cabinetType(KitchenCabinetTypeEnum.BASE_ONE_DOOR)
                    .widthMm(600)
                    .boardsCost(new BigDecimal("600.00"))
                    .componentsCost(new BigDecimal("150.00"))
                    .jobsCost(new BigDecimal("60.00"))
                    .build());
            wall.addCabinetPlacement(KitchenCabinetPlacementEntity.builder()
                    .cabinetType(KitchenCabinetTypeEnum.UPPER_TWO_DOOR)
                    .widthMm(800)
                    .boardsCost(new BigDecimal("400.00"))
                    .componentsCost(new BigDecimal("50.00"))
                    .jobsCost(new BigDecimal("40.00"))
                    .build());
            project.setName("Kuchnia z narzutami");
            project.setWalls(new LinkedHashSet<>(List.of(wall)));
            settings.setMarkupMaterialsPct(new BigDecimal("20"));
            settings.setMarkupComponentsPct(new BigDecimal("10"));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(1L, 1L))
                    .thenReturn(Optional.of(project));
            when(offerPdfService.generate(any(OfferContext.class))).thenReturn(new byte[]{1});

            service.generateOfferPdfDocument(1L, 1L, OfferOptionsRequest.builder().build());

            ArgumentCaptor<OfferContext> contextCaptor = ArgumentCaptor.forClass(OfferContext.class);
            verify(offerPdfService).generate(contextCaptor.capture());
            OfferContext context = contextCaptor.getValue();
            // płyty 1200 → 720/480, komponenty 220 → 165/55, prace 100 → 60/40
            assertThat(context.getCabinets())
                    .extracting(OfferCabinetItem::displayName, OfferCabinetItem::unitPrice)
                    .containsExactly(
                            tuple("Szafka dolna 1-drzwiowa 60 cm", new BigDecimal("945.00")),
                            tuple("Szafka wisząca 2-drzwiowa 80 cm", new BigDecimal("575.00")));
            assertThat(context.getPricing().getSubtotal()).isEqualByComparingTo("1520.00");
        }

        @Test
        @DisplayName("przekazuje aktualny PricingBreakdownResponse do generatora PDF")
        void passesCurrentPricingBreakdownToPdfGenerator() {
            project.setName("Kuchnia testowa");
            project.setWalls(new LinkedHashSet<>());
            project.setDiscountPct(new BigDecimal("10"));
            project.setOfferNotes("Warunki dla klienta");
            settings.setMarkupMaterialsPct(new BigDecimal("20"));
            when(projectRepository.findByIdWithWallsAndCabinetsAndOwnerId(1L, 1L))
                    .thenReturn(Optional.of(project));
            when(offerPdfService.generate(any(OfferContext.class))).thenReturn(new byte[]{1, 2, 3});

            service.generateOfferPdfDocument(
                    1L,
                    1L,
                    OfferOptionsRequest.builder().showCostDetails(true).build());

            ArgumentCaptor<OfferContext> contextCaptor = ArgumentCaptor.forClass(OfferContext.class);
            verify(offerPdfService).generate(contextCaptor.capture());
            PricingBreakdownResponse pricing = contextCaptor.getValue().getPricing();

            assertThat(pricing).isNotNull();
            assertThat(pricing.getBoardsNet()).isEqualByComparingTo("1000.00");
            assertThat(pricing.getMarkupMaterialsPct()).isEqualByComparingTo("20");
            assertThat(pricing.getBoardsTotal()).isEqualByComparingTo("1200.00");
            assertThat(pricing.getSubtotal()).isEqualByComparingTo("1500.00");
            assertThat(pricing.getDiscountAmount()).isEqualByComparingTo("150.00");
            assertThat(pricing.getFinalPrice()).isEqualByComparingTo("1350.00");
            assertThat(pricing.getOfferNotes()).isEqualTo("Warunki dla klienta");
        }
    }
}
