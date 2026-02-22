package pl.lucki.furniture_api.kitchen.api;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenLayoutRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.KitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.MultiWallCalculateRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateKitchenProjectRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenLayoutResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectDetailResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectListResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.KitchenProjectResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.MultiWallCalculateResponse;
import pl.lucki.furniture_api.kitchen.domain.KitchenService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectManagementService;
import pl.lucki.furniture_api.kitchen.domain.project.KitchenProjectService;

@RestController
@RequestMapping("/kitchen")
@RequiredArgsConstructor
@Slf4j
public class KitchenController {

    private final KitchenService kitchenService;
    private final KitchenProjectService kitchenProjectService;
    private final KitchenProjectManagementService projectManagementService;

    @PostMapping(value = "/add", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> calculate(@RequestBody CabinetRequest request) {
        return ResponseEntity.ok(kitchenService.calculate(request));
    }

    //todo
    @GetMapping(value = "/list", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> list(@RequestBody CabinetRequest request) {
        return ResponseEntity.ok(kitchenService.calculate(request));
    }

    //todo
    @DeleteMapping(value = "/remove", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CabinetResponse> remove(@RequestBody CabinetRequest request) {
        return ResponseEntity.ok(kitchenService.calculate(request));
    }

    ///  kitchen wall
    @PostMapping("/layout")
    public KitchenLayoutResponse calculateLayout(
            @RequestBody KitchenLayoutRequest request) {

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
