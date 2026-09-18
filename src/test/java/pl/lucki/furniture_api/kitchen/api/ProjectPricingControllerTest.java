package pl.lucki.furniture_api.kitchen.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.lucki.furniture_api.infrastructure.exception.GeneralRestExceptionHandler;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateProjectPricingRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectManagementService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectOfferPdfArchiveService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectOfferPdfArchiveService.ProjectOfferPdfSnapshot;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectPricingService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectPricingService.ProjectOfferPdfDocument;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenController pricing endpoints")
class ProjectPricingControllerTest {

    @Mock
    private KitchenService kitchenService;
    @Mock
    private KitchenProjectService kitchenProjectService;
    @Mock
    private KitchenProjectManagementService projectManagementService;
    @Mock
    private ProjectPricingService projectPricingService;
    @Mock
    private ProjectOfferPdfArchiveService offerPdfArchiveService;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(1L);

        KitchenController controller = new KitchenController(
                kitchenService,
                kitchenProjectService,
                projectManagementService,
                projectPricingService,
                offerPdfArchiveService,
                currentUserProvider
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GeneralRestExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    private PricingBreakdownResponse sampleBreakdown() {
        return PricingBreakdownResponse.builder()
                .boardsNet(new BigDecimal("1000.00"))
                .markupMaterialsPct(new BigDecimal("30"))
                .boardsMarkupAmount(new BigDecimal("300.00"))
                .boardsTotal(new BigDecimal("1300.00"))
                .componentsNet(new BigDecimal("500.00"))
                .markupComponentsPct(new BigDecimal("20"))
                .componentsMarkupAmount(new BigDecimal("100.00"))
                .componentsTotal(new BigDecimal("600.00"))
                .jobsNet(new BigDecimal("200.00"))
                .markupJobsPct(new BigDecimal("10"))
                .jobsMarkupAmount(new BigDecimal("20.00"))
                .jobsTotal(new BigDecimal("220.00"))
                .subtotal(new BigDecimal("2120.00"))
                .discountPct(new BigDecimal("5"))
                .discountAmount(new BigDecimal("106.00"))
                .afterDiscount(new BigDecimal("2014.00"))
                .manualPriceOverride(null)
                .finalPrice(new BigDecimal("2014.00"))
                .offerNotes(null)
                .build();
    }

    private UpdateProjectPricingRequest validUpdateRequest() {
        return UpdateProjectPricingRequest.builder()
                .discountPct(new BigDecimal("5.00"))
                .build();
    }

    @Nested
    @DisplayName("GET /kitchen/projects/{projectId}/pricing")
    class GetProjectPricingTests {

        @Test
        void shouldReturnFullBreakdown() throws Exception {
            // arrange
            when(projectPricingService.getBreakdown(1L, 1L)).thenReturn(sampleBreakdown());

            // act / assert
            mockMvc.perform(get("/kitchen/projects/1/pricing"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.boardsNet").value(1000.00))
                    .andExpect(jsonPath("$.boardsTotal").value(1300.00))
                    .andExpect(jsonPath("$.subtotal").value(2120.00))
                    .andExpect(jsonPath("$.afterDiscount").value(2014.00))
                    .andExpect(jsonPath("$.finalPrice").value(2014.00));
        }

        @Test
        void shouldPassProjectIdAndCurrentUserIdToService() throws Exception {
            // arrange
            when(projectPricingService.getBreakdown(99L, 1L)).thenReturn(sampleBreakdown());

            // act
            mockMvc.perform(get("/kitchen/projects/99/pricing"))
                    .andExpect(status().isOk());

            // assert
            verify(projectPricingService).getBreakdown(99L, 1L);
        }

        @Test
        void shouldReturnValidationErrorWhenProjectBelongsToAnotherUser() throws Exception {
            // arrange
            when(projectPricingService.getBreakdown(999L, 1L))
                    .thenThrow(new KitchenLayoutException(
                            "ex.project.not.found",
                            "Project not found or access denied: projectId=999, ownerId=1"));

            // act / assert
            mockMvc.perform(get("/kitchen/projects/999/pricing"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.project.not.found"));
        }
    }

    @Nested
    @DisplayName("PUT /kitchen/projects/{projectId}/pricing")
    class UpdateProjectPricingTests {

        @Test
        void shouldReturnUpdatedBreakdownForValidRequest() throws Exception {
            // arrange
            when(projectPricingService.updatePricingSettings(eq(1L), any(), eq(1L))).thenReturn(sampleBreakdown());

            // act / assert
            mockMvc.perform(put("/kitchen/projects/1/pricing")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validUpdateRequest())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.finalPrice").exists());
        }

        @Test
        void shouldPassProjectIdRequestAndCurrentUserIdToService() throws Exception {
            // arrange
            when(projectPricingService.updatePricingSettings(eq(5L), any(), eq(1L))).thenReturn(sampleBreakdown());
            UpdateProjectPricingRequest request = UpdateProjectPricingRequest.builder()
                    .discountPct(new BigDecimal("7.50"))
                    .offerNotes("Test")
                    .build();

            // act
            mockMvc.perform(put("/kitchen/projects/5/pricing")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            // assert
            verify(projectPricingService).updatePricingSettings(
                    eq(5L),
                    argThat(updateRequest -> updateRequest.getDiscountPct().compareTo(new BigDecimal("7.50")) == 0
                            && "Test".equals(updateRequest.getOfferNotes())),
                    eq(1L));
        }

        @Test
        void shouldReturnValidationErrorWhenUpdatedProjectBelongsToAnotherUser() throws Exception {
            // arrange
            when(projectPricingService.updatePricingSettings(eq(77L), any(), eq(1L)))
                    .thenThrow(new KitchenLayoutException(
                            "ex.project.not.found",
                            "Project not found or access denied: projectId=77, ownerId=1"));

            // act / assert
            mockMvc.perform(put("/kitchen/projects/77/pricing")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validUpdateRequest())))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.project.not.found"));
        }
    }

    @Nested
    @DisplayName("POST /kitchen/projects/{projectId}/offer/pdf")
    class DownloadOfferPdfTests {

        @Test
        void shouldReturnPdfResponseWithAttachmentHeaders() throws Exception {
            // arrange
            byte[] pdfBytes = samplePdfBytes();
            when(projectPricingService.generateOfferPdfDocument(eq(1L), eq(1L), any()))
                    .thenReturn(new ProjectOfferPdfDocument("Kuchnia testowa", pdfBytes));
            when(offerPdfArchiveService.saveLatest(eq(1L), eq(1L), any(), eq(pdfBytes)))
                    .thenReturn(sampleSnapshot("Kuchnia_testowa_oferta_08-07-2026.pdf", pdfBytes));

            // act / assert
            mockMvc.perform(post("/kitchen/projects/1/offer/pdf")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType("application/pdf"))
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                            org.hamcrest.Matchers.containsString("attachment")))
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                            org.hamcrest.Matchers.containsString("oferta_")))
                    .andExpect(header().string("X-Offer-Pdf-Generated-At", "2026-07-08T12:30"))
                    .andExpect(header().string("X-Offer-Pdf-Size", String.valueOf(pdfBytes.length)));
        }

        @Test
        void shouldPassProjectIdAndCurrentUserIdToPdfService() throws Exception {
            // arrange
            byte[] pdfBytes = samplePdfBytes();
            when(projectPricingService.generateOfferPdfDocument(eq(42L), eq(1L), any()))
                    .thenReturn(new ProjectOfferPdfDocument("Projekt", pdfBytes));
            when(offerPdfArchiveService.saveLatest(eq(42L), eq(1L), any(), eq(pdfBytes)))
                    .thenReturn(sampleSnapshot("Projekt_oferta_08-07-2026.pdf", pdfBytes));

            // act
            mockMvc.perform(post("/kitchen/projects/42/offer/pdf")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isOk());

            // assert
            verify(projectPricingService).generateOfferPdfDocument(eq(42L), eq(1L), any());
            verify(offerPdfArchiveService).saveLatest(eq(42L), eq(1L), any(), eq(pdfBytes));
        }

        @Test
        void shouldAcceptMissingRequestBody() throws Exception {
            // arrange
            byte[] pdfBytes = samplePdfBytes();
            when(projectPricingService.generateOfferPdfDocument(eq(1L), eq(1L), any()))
                    .thenReturn(new ProjectOfferPdfDocument("Projekt", pdfBytes));
            when(offerPdfArchiveService.saveLatest(eq(1L), eq(1L), any(), eq(pdfBytes)))
                    .thenReturn(sampleSnapshot("Projekt_oferta_08-07-2026.pdf", pdfBytes));

            // act / assert
            mockMvc.perform(post("/kitchen/projects/1/offer/pdf"))
                    .andExpect(status().isOk());
        }

        @Test
        void shouldReturnValidationErrorWhenPdfProjectBelongsToAnotherUser() throws Exception {
            // arrange
            when(projectPricingService.generateOfferPdfDocument(eq(88L), eq(1L), any()))
                    .thenThrow(new KitchenLayoutException(
                            "ex.project.not.found",
                            "Project not found or access denied: projectId=88, ownerId=1"));

            // act / assert
            mockMvc.perform(post("/kitchen/projects/88/offer/pdf")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.project.not.found"));
        }

        @Test
        void shouldReturnNonEmptyPdfBytes() throws Exception {
            // arrange
            byte[] pdfBytes = samplePdfBytes();
            when(projectPricingService.generateOfferPdfDocument(eq(1L), eq(1L), any()))
                    .thenReturn(new ProjectOfferPdfDocument("Projekt", pdfBytes));
            when(offerPdfArchiveService.saveLatest(eq(1L), eq(1L), any(), eq(pdfBytes)))
                    .thenReturn(sampleSnapshot("Projekt_oferta_08-07-2026.pdf", pdfBytes));

            // act
            byte[] body = mockMvc.perform(post("/kitchen/projects/1/offer/pdf")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsByteArray();

            // assert
            assertThat(body).isNotEmpty().hasSize(pdfBytes.length);
        }

        @Test
        void shouldDownloadLatestSavedOfferPdfWithoutRegeneratingDocument() throws Exception {
            // arrange
            byte[] pdfBytes = samplePdfBytes();
            when(offerPdfArchiveService.getLatest(7L, 1L))
                    .thenReturn(sampleSnapshot("ostatnia_oferta.pdf", pdfBytes));

            // act / assert
            mockMvc.perform(get("/kitchen/projects/7/offer/pdf/latest"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType("application/pdf"))
                    .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                            org.hamcrest.Matchers.containsString("ostatnia_oferta.pdf")))
                    .andExpect(content().bytes(pdfBytes));
        }

        @Test
        void shouldReturnValidationErrorWhenLatestOfferPdfDoesNotExist() throws Exception {
            // arrange
            when(offerPdfArchiveService.getLatest(7L, 1L))
                    .thenThrow(new KitchenLayoutException(
                            "ex.project.offer.pdf.not.found",
                            "Offer PDF not found for projectId=7, ownerId=1"));

            // act / assert
            mockMvc.perform(get("/kitchen/projects/7/offer/pdf/latest"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.code").value("ex.validation.failed"))
                    .andExpect(jsonPath("$.errors[0].code").value("ex.project.offer.pdf.not.found"));
        }

        private byte[] samplePdfBytes() {
            return "%PDF-1.4 fake content".getBytes();
        }

        private ProjectOfferPdfSnapshot sampleSnapshot(String filename, byte[] pdfBytes) {
            return new ProjectOfferPdfSnapshot(
                    filename,
                    "application/pdf",
                    pdfBytes,
                    (long) pdfBytes.length,
                    LocalDateTime.of(2026, 7, 8, 12, 30));
        }
    }
}
