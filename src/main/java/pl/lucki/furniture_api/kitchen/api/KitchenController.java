package pl.lucki.furniture_api.kitchen.api;

import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.cabinet.dto.request.CabinetRequest;
import pl.lucki.furniture_api.api.cabinet.dto.response.CabinetResponse;
import pl.lucki.furniture_api.kitchen.api.dto.request.ChangeProjectStatusRequest;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import pl.lucki.furniture_api.domain.document.pdf.OfferOptionsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateProjectPricingRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenLayoutRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenLayoutResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.PricingBreakdownResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectListResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectManagementService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectService;
import pl.lucki.furniture_api.kitchen.domain.project.ProjectPricingService;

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

    @PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> calculate(@Valid @RequestBody CabinetRequest request) {
        return ResponseEntity.ok(kitchenService.calculate(request));
    }

    ///  kitchen wall
    @PostMapping("/layout")
    public KitchenLayoutResponse calculateLayout(
            @Valid @RequestBody KitchenLayoutRequest request) {

        return kitchenService.calculateLayout(request);
    }

    /**
     * Kalkuluje cały projekt kuchni - waliduje placement szafek, oblicza każdą szafkę i agreguje wyniki.
     *
     * @param request wymiary ściany + lista szafek z pozycjami
     * @return layout + podsumowanie kosztów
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
     * Kalkuluje projekt kuchni z wieloma ścianami - bez zapisu do bazy. Waliduje placement szafek na każdej ścianie,
     * oblicza koszty i agreguje wyniki.
     *
     * @param request lista ścian z szafkami
     * @return kalkulacja per ściana + zagregowane podsumowanie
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
     * Creates a new kitchen project with multiple walls. Calculates all cabinets and saves to database.
     *
     * @param request project details with walls and cabinets
     * @param userId  owner ID (from auth header - temporary solution)
     * @return created project with costs
     */
    @PostMapping(value = "/projects", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<KitchenProjectDetailResponse> createProject(
            @Valid @RequestBody CreateKitchenProjectRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {

        log.info("Creating kitchen project '{}' for user {}", request.getName(), userId);

        KitchenProjectDetailResponse response = projectManagementService.createProject(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Gets all projects for a user.
     *
     * @param userId owner ID
     * @return list of projects (summary)
     */
    @GetMapping("/projects")
    public ResponseEntity<List<KitchenProjectListResponse>> getProjects(
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {

        log.debug("Fetching projects for user {}", userId);

        List<KitchenProjectListResponse> projects = projectManagementService.getProjectsForUser(userId);

        return ResponseEntity.ok(projects);
    }

    /**
     * Gets a single project with full details.
     *
     * @param projectId project ID
     * @return project with all walls and cabinets
     */
    @GetMapping("/projects/{projectId}")
    public ResponseEntity<KitchenProjectDetailResponse> getProject(
            @PathVariable Long projectId) {

        log.debug("Fetching project {}", projectId);

        KitchenProjectDetailResponse response = projectManagementService.getProjectById(projectId);

        return ResponseEntity.ok(response);
    }

    /**
     * Updates an existing kitchen project. Recalculates all cabinets and updates database.
     *
     * @param projectId project ID
     * @param request   updated project details
     * @param userId    owner ID
     * @return updated project
     */
    @PutMapping(value = "/projects/{projectId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<KitchenProjectDetailResponse> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateKitchenProjectRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {

        log.info("Updating kitchen project {} for user {}", projectId, userId);

        KitchenProjectDetailResponse response = projectManagementService.updateProject(projectId, request, userId);

        return ResponseEntity.ok(response);
    }

    /**
     * Changes the status of a kitchen project. Uses state machine to validate allowed transitions.
     *
     * @param projectId project ID
     * @param request   new status
     * @param userId    owner ID
     * @return updated project
     */
    @PatchMapping(value = "/projects/{projectId}/status", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<KitchenProjectDetailResponse> changeProjectStatus(
            @PathVariable Long projectId,
            @Valid @RequestBody ChangeProjectStatusRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {

        log.info("Changing status of project {} to {} for user {}", projectId, request.getStatus(), userId);

        KitchenProjectDetailResponse response = projectManagementService.changeProjectStatus(
                projectId, request.getStatus(), userId);

        return ResponseEntity.ok(response);
    }

    // ============ PROJECT PRICING ============

    /**
     * Returns full pricing breakdown for a project.
     * Includes: net costs → markup per category → discount → final price (or manual override).
     */
    @GetMapping("/projects/{projectId}/pricing")
    public ResponseEntity<PricingBreakdownResponse> getProjectPricing(
            @PathVariable Long projectId) {

        return ResponseEntity.ok(projectPricingService.getBreakdown(projectId));
    }

    /**
     * Generates and downloads a PDF offer document for the given project.
     * Accepts optional offer options (showCostDetails flag, descriptions for fronts/countertop/hardware).
     * Filename: {projectName}_oferta_{dd-MM-yyyy}.pdf (Polish diacritics stripped).
     */
    @PostMapping(value = "/projects/{projectId}/offer/pdf",
                 consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.ALL_VALUE})
    public ResponseEntity<ByteArrayResource> downloadOfferPdf(
            @PathVariable Long projectId,
            @RequestBody(required = false) OfferOptionsRequest options) {

        byte[] pdfBytes = projectPricingService.generateOfferPdf(projectId, options);
        String dateStr  = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));

        // Build filename from project name (sanitized) + date
        String rawName = projectPricingService.getProjectName(projectId);
        String safeName = Normalizer.normalize(rawName, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}", "")
                .replaceAll("[^A-Za-z0-9_\\- ]", "")
                .trim()
                .replaceAll("\\s+", "_");
        if (safeName.isEmpty()) safeName = "projekt";
        String filename = safeName + "_oferta_" + dateStr + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(new ByteArrayResource(pdfBytes));
    }

    /**
     * Updates project-level pricing settings: discount %, manual price override, offer notes.
     * Returns updated breakdown.
     */
    @PutMapping(value = "/projects/{projectId}/pricing", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PricingBreakdownResponse> updateProjectPricing(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectPricingRequest request) {

        return ResponseEntity.ok(projectPricingService.updatePricingSettings(projectId, request));
    }

    /**
     * Deletes (soft delete) a kitchen project.
     *
     * @param projectId project ID
     * @param userId    owner ID
     * @return no content
     */
    @DeleteMapping("/projects/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId) {

        log.info("Deleting kitchen project {} for user {}", projectId, userId);

        projectManagementService.deleteProject(projectId, userId);

        return ResponseEntity.noContent().build();
    }

}
