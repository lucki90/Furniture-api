package pl.lucki.furniture_api.kitchen.api;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.infrastructure.security.CurrentUserProvider;
import pl.lucki.furniture_api.kitchen.api.dto.request.CreateCabinetPresetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.request.RenameCabinetPresetRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.CabinetPresetResponse;
import pl.lucki.furniture_api.kitchen.domain.preset.CabinetPresetService;

/**
 * Presety szafek: wbudowane i własne użytkownika.
 */
@RestController
@RequestMapping("/kitchen/cabinet-presets")
@RequiredArgsConstructor
@Slf4j
public class CabinetPresetController {

    private final CabinetPresetService presetService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    public ResponseEntity<List<CabinetPresetResponse>> list() {
        return ResponseEntity.ok(presetService.list(currentUserProvider.getCurrentUserId()));
    }

    /**
     * Zapis szafki projektu jako własnego presetu (bez pozycji i materiałów).
     */
    @PostMapping
    public ResponseEntity<CabinetPresetResponse> create(@Valid @RequestBody CreateCabinetPresetRequest request) {
        Long userId = currentUserProvider.getCurrentUserId();
        log.debug("Creating cabinet preset '{}' for user {}", request.getName(), userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(presetService.create(request, userId));
    }

    @PatchMapping("/{presetId}")
    public ResponseEntity<CabinetPresetResponse> rename(@PathVariable Long presetId,
            @Valid @RequestBody RenameCabinetPresetRequest request) {
        return ResponseEntity.ok(presetService.rename(presetId, request, currentUserProvider.getCurrentUserId()));
    }

    @DeleteMapping("/{presetId}")
    public ResponseEntity<Void> delete(@PathVariable Long presetId) {
        presetService.delete(presetId, currentUserProvider.getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}
