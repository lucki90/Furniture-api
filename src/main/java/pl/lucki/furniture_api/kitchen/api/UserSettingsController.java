package pl.lucki.furniture_api.kitchen.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateUserSettingsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;

/**
 * REST controller for user global settings.
 *
 * <p>GET  /api/furniture/settings  — returns current user settings
 * <p>PUT  /api/furniture/settings  — updates current user settings
 */
@RestController
@RequestMapping("/settings")
@RequiredArgsConstructor
@Slf4j
@Validated
public class UserSettingsController {

    private final UserSettingsService userSettingsService;

    /**
     * Returns global settings for the current user.
     */
    @GetMapping
    public ResponseEntity<UserSettingsResponse> getSettings() {
        log.debug("Fetching user settings");
        return ResponseEntity.ok(userSettingsService.getSettings());
    }

    /**
     * Updates global settings for the current user.
     */
    @PutMapping
    public ResponseEntity<UserSettingsResponse> updateSettings(
            @Valid @RequestBody UpdateUserSettingsRequest request) {
        log.info("Updating user settings: {}", request);
        return ResponseEntity.ok(userSettingsService.updateSettings(request));
    }
}
