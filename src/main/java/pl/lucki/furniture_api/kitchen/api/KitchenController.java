package pl.lucki.furniture_api.kitchen.api;

import jakarta.validation.Valid;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.domain.document.pdf.OfferOptionsRequest;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.ChangeProjectStatusRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CloneProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenLayoutRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateProjectPricingRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenLayoutResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectListResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectManagementService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectOfferPdfArchiveService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectOfferPdfArchiveService.ProjectOfferPdfSnapshot;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectPricingService;

/**
 * Kontroler REST obsługujący kalkulacje kuchni, zarządzanie projektami oraz wycenę.
 */
@RestController
@RequestMapping("/kitchen")
@RequiredArgsConstructor
@Slf4j
@Validated
public class KitchenController {

    private final KitchenService kitchenService;
    private final KitchenProjectService kitchenProjectService;
    private final KitchenProjectManagementService projectManagementService;
    private final ProjectPricingService projectPricingService;
    private final ProjectOfferPdfArchiveService offerPdfArchiveService;
    private final CurrentUserProvider currentUserProvider;

    /**
     * Oblicza parametry i koszt pojedynczej szafki na podstawie przekazanej konfiguracji.
     *
     * @param request dane wejściowe szafki
     * @return wynik kalkulacji szafki
     */
    @PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> calculate(@Valid @RequestBody CabinetRequest request) {
        return ResponseEntity.ok(kitchenService.calculate(request));
    }

    /**
     * Oblicza układ dla jednej ściany kuchennej.
     *
     * @param request dane ściany i elementów układu
     * @return wyliczony układ ściany
     */
    @PostMapping("/layout")
    public KitchenLayoutResponse calculateLayout(
            @Valid @RequestBody KitchenLayoutRequest request) {

        return kitchenService.calculateLayout(request);
    }

    /**
     * Kalkuluje projekt kuchni dla jednej ściany bez zapisu do bazy. Waliduje rozmieszczenie szafek, oblicza każdą
     * pozycję i zwraca podsumowanie kosztów.
     *
     * @param request wymiary ściany oraz lista szafek z pozycjami
     * @return wynik kalkulacji projektu dla jednej ściany
     */
    @PostMapping(value = "/project/calculate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<KitchenProjectResponse> calculateProject(
            @Valid @RequestBody KitchenProjectRequest request) {

        log.info("Received kitchen project calculation request with {} cabinets",
                request.getCabinets().size());

        KitchenProjectResponse response = kitchenProjectService.calculateProject(request);

        return ResponseEntity.ok(response);
    }

    /**
     * Kalkuluje projekt kuchni dla wielu ścian bez zapisu do bazy. Waliduje rozmieszczenie szafek na każdej ścianie i
     * agreguje łączny wynik.
     *
     * @param request lista ścian wraz z przypisanymi szafkami
     * @return kalkulacja dla każdej ściany oraz podsumowanie globalne
     */
    @PostMapping(value = "/project/calculate-all", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MultiWallCalculateResponse> calculateMultiWall(
            @Valid @RequestBody MultiWallCalculateRequest request) {

        log.info("Received multi-wall calculation request with {} walls",
                request.getWalls().size());

        MultiWallCalculateResponse response = kitchenProjectService.calculateMultiWall(request);

        return ResponseEntity.ok(response);
    }

    // ============ PROJECT MANAGEMENT CRUD ============

    /**
     * Tworzy nowy projekt kuchni dla zalogowanego użytkownika i zapisuje go w bazie.
     *
     * @param request dane projektu (m.in. ściany i szafki)
     * @return utworzony projekt z pełnymi wyliczeniami
     */
    @PostMapping(value = "/projects", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<KitchenProjectDetailResponse> createProject(
            @Valid @RequestBody CreateKitchenProjectRequest request) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.info("Creating kitchen project '{}' for user {}", request.getName(), userId);

        KitchenProjectDetailResponse response = projectManagementService.createProject(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Zwraca listę projektów zalogowanego użytkownika.
     *
     * @return lista projektów w widoku uproszczonym
     */
    @GetMapping("/projects")
    public ResponseEntity<List<KitchenProjectListResponse>> getProjects() {

        Long userId = currentUserProvider.getCurrentUserId();
        log.debug("Fetching projects for user {}", userId);

        List<KitchenProjectListResponse> projects = projectManagementService.getProjectsForUser(userId);

        return ResponseEntity.ok(projects);
    }

    /**
     * Zwraca szczegóły wskazanego projektu.
     *
     * @param projectId identyfikator projektu
     * @return pełne dane projektu (ściany, szafki, kalkulacje)
     */
    @GetMapping("/projects/{projectId}")
    public ResponseEntity<KitchenProjectDetailResponse> getProject(
            @PathVariable Long projectId) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.debug("Fetching project {} for user {}", projectId, userId);

        KitchenProjectDetailResponse response = projectManagementService.getProjectById(projectId, userId);

        return ResponseEntity.ok(response);
    }

    /**
     * Aktualizuje istniejący projekt i przelicza jego elementy.
     *
     * @param projectId identyfikator projektu
     * @param request   zaktualizowane dane projektu
     * @return zaktualizowany projekt po ponownej kalkulacji
     */
    @PutMapping(value = "/projects/{projectId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<KitchenProjectDetailResponse> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateKitchenProjectRequest request) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.info("Updating kitchen project {} for user {}", projectId, userId);

        KitchenProjectDetailResponse response = projectManagementService.updateProject(projectId, request, userId);

        return ResponseEntity.ok(response);
    }

    /**
     * Zmienia status projektu zgodnie z dozwolonymi przejściami w logice domenowej.
     *
     * @param projectId identyfikator projektu
     * @param request   żądanie zawierające nowy status
     * @return projekt po zmianie statusu
     */
    @PatchMapping(value = "/projects/{projectId}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<KitchenProjectDetailResponse> changeProjectStatus(
            @PathVariable Long projectId,
            @Valid @RequestBody ChangeProjectStatusRequest request) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.info("Changing status of project {} to {} for user {}", projectId, request.getStatus(), userId);

        KitchenProjectDetailResponse response = projectManagementService.changeProjectStatus(
                projectId, request.getStatus(), userId);

        return ResponseEntity.ok(response);
    }

    // ============ PROJECT PRICING ============

    /**
     * Zwraca pełne rozbicie wyceny projektu. Obejmuje m.in. koszty bazowe, narzuty, rabat i cenę końcową.
     *
     * @param projectId identyfikator projektu
     * @return szczegółowe dane wyceny projektu
     */
    @GetMapping("/projects/{projectId}/pricing")
    public ResponseEntity<PricingBreakdownResponse> getProjectPricing(
            @PathVariable Long projectId) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.debug("Fetching pricing for project {} and user {}", projectId, userId);

        return ResponseEntity.ok(projectPricingService.getBreakdown(projectId, userId));
    }

    /**
     * Generuje, zapisuje przy projekcie i zwraca plik PDF z ofertą. Opcje dokumentu są opcjonalne, a nazwa pliku jest
     * budowana z nazwy projektu i daty.
     *
     * @param projectId identyfikator projektu
     * @param options   opcjonalne ustawienia zawartości oferty
     * @return zawartość PDF do pobrania
     */
    @PostMapping(value = "/projects/{projectId}/offer/pdf",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.ALL_VALUE})
    public ResponseEntity<ByteArrayResource> downloadOfferPdf(
            @PathVariable Long projectId,
            @RequestBody(required = false) OfferOptionsRequest options) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.info("Generating offer PDF for project {} and user {}", projectId, userId);

        ProjectPricingService.ProjectOfferPdfDocument pdfDocument =
                projectPricingService.generateOfferPdfDocument(projectId, userId, options);
        String filename = buildOfferPdfFilename(pdfDocument.projectName());
        ProjectOfferPdfSnapshot snapshot =
                offerPdfArchiveService.saveLatest(projectId, userId, filename, pdfDocument.pdfBytes());

        return offerPdfResponse(snapshot);
    }

    /**
     * Pobiera ostatni PDF oferty zapisany przy projekcie bez ponownego generowania dokumentu.
     *
     * @param projectId identyfikator projektu
     * @return ostatni zapisany PDF oferty
     */
    @GetMapping(value = "/projects/{projectId}/offer/pdf/latest")
    public ResponseEntity<ByteArrayResource> downloadLatestOfferPdf(@PathVariable Long projectId) {
        Long userId = currentUserProvider.getCurrentUserId();
        log.debug("Downloading latest saved offer PDF for project {} and user {}", projectId, userId);

        return offerPdfResponse(offerPdfArchiveService.getLatest(projectId, userId));
    }

    /**
     * Aktualizuje ustawienia wyceny projektu (np. rabat, ręczne nadpisanie ceny, notatki).
     *
     * @param projectId identyfikator projektu
     * @param request   nowe ustawienia wyceny
     * @return zaktualizowane rozbicie wyceny
     */
    @PutMapping(value = "/projects/{projectId}/pricing", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PricingBreakdownResponse> updateProjectPricing(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectPricingRequest request) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.info("Updating pricing for project {} and user {}", projectId, userId);

        return ResponseEntity.ok(projectPricingService.updatePricingSettings(projectId, request, userId));
    }

    private ResponseEntity<ByteArrayResource> offerPdfResponse(ProjectOfferPdfSnapshot snapshot) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + snapshot.filename() + "\"")
                .header("X-Offer-Pdf-Generated-At", snapshot.generatedAt().toString())
                .header("X-Offer-Pdf-Size", String.valueOf(snapshot.fileSizeBytes()))
                .contentType(MediaType.parseMediaType(snapshot.contentType()))
                .body(new ByteArrayResource(snapshot.pdfBytes()));
    }

    private String buildOfferPdfFilename(String projectName) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        String safeName = Normalizer.normalize(projectName, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}", "")
                .replaceAll("[^A-Za-z0-9_\\- ]", "")
                .trim()
                .replaceAll("\\s+", "_");
        if (safeName.isEmpty()) {
            safeName = "projekt";
        }
        return safeName + "_oferta_" + dateStr + ".pdf";
    }

    /**
     * Klonuje istniejący projekt — tworzy nowy DRAFT z kopią ścian i szafek.
     *
     * @param projectId identyfikator projektu źródłowego
     * @param request   opcjonalna nowa nazwa (puste = "Kopia — <oryginał>")
     * @return sklonowany projekt ze statusem DRAFT
     */
    @PostMapping(value = "/projects/{projectId}/clone",
            consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.ALL_VALUE})
    public ResponseEntity<KitchenProjectDetailResponse> cloneProject(
            @PathVariable Long projectId,
            @Valid @RequestBody(required = false) CloneProjectRequest request) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.info("Cloning project {} for user {}", projectId, userId);

        KitchenProjectDetailResponse response = projectManagementService.cloneProject(projectId, userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Usuwa projekt w trybie soft delete.
     *
     * @param projectId identyfikator projektu
     * @return odpowiedź bez treści
     */
    @DeleteMapping("/projects/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId) {

        Long userId = currentUserProvider.getCurrentUserId();
        log.info("Deleting kitchen project {} for user {}", projectId, userId);

        projectManagementService.deleteProject(projectId, userId);

        return ResponseEntity.noContent().build();
    }

}
