package pl.lucki.furniture_api.kitchen.api;

import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.response.ProjectEventResponse;
import pl.lucki.furniture_api.kitchen.domain.project.history.ProjectHistoryService;

/**
 * Historia projektu kuchni: oś czasu zdarzeń i wersje projektu.
 */
@RestController
@RequestMapping("/kitchen/projects/{projectId}/history")
@RequiredArgsConstructor
@Slf4j
public class ProjectHistoryController {

    private final ProjectHistoryService historyService;
    private final CurrentUserProvider currentUserProvider;

    /**
     * Oś czasu projektu od najnowszego zdarzenia.
     *
     * @param projectId identyfikator projektu
     * @return zdarzenia z podsumowaniem i informacją, czy wersję można otworzyć
     */
    @GetMapping
    public ResponseEntity<List<ProjectEventResponse>> getHistory(@PathVariable Long projectId) {
        Long userId = currentUserProvider.getCurrentUserId();
        log.debug("Fetching history of project {} for user {}", projectId, userId);
        return ResponseEntity.ok(historyService.getHistory(projectId, userId));
    }
}
