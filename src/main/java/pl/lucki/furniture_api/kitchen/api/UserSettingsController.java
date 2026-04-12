package pl.lucki.furniture_api.kitchen.api;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pl.lucki.furniture_api.infrastructure.exception.FileValidationException;
import pl.lucki.furniture_api.kitchen.api.dto.request.UpdateUserSettingsRequest;
import pl.lucki.furniture_api.kitchen.api.dto.response.SettingsOptionsResponse;
import pl.lucki.furniture_api.kitchen.api.dto.response.UserSettingsResponse;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService;
import pl.lucki.furniture_api.kitchen.domain.user.UserSettingsService.LogoData;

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
     * Returns available option values for settings dropdowns. Frontend uses this to populate plinth, countertop, etc.
     * selects without hardcoding values.
     */
    @GetMapping("/options")
    public ResponseEntity<SettingsOptionsResponse> getOptions() {
        SettingsOptionsResponse options = SettingsOptionsResponse.builder()
                .plinthHeights(List.of(80, 100, 120, 150, 200))
                .countertopThicknesses(List.of(18, 28, 38, 40, 60))
                .upperFillerHeights(List.of(0, 50, 80, 100, 120, 150))
                .distanceFromWallOptions(List.of(400, 450, 480, 510, 540, 560, 600, 650, 700))
                .build();
        return ResponseEntity.ok(options);
    }

    /**
     * Updates global settings for the current user.
     */
    @PutMapping
    public ResponseEntity<UserSettingsResponse> updateSettings(
            @Valid @RequestBody UpdateUserSettingsRequest request) {
        log.info("Updating user settings: plinth={}mm, countertop={}mm, upperFiller={}mm, distanceFromWall={}mm,"
                        + " markups=[materials={}, components={}, jobs={}]",
                request.getDefaultPlinthHeightMm(),
                request.getDefaultCountertopThicknessMm(),
                request.getDefaultUpperFillerHeightMm(),
                request.getDefaultDistanceFromWallMm(),
                request.getMarkupMaterialsPct(),
                request.getMarkupComponentsPct(),
                request.getMarkupJobsPct());
        return ResponseEntity.ok(userSettingsService.updateSettings(request));
    }

    // ── Logo firmy ─────────────────────────────────────────────────────────────

    /**
     * Uploads a company logo (PNG or JPEG, max 500 KB). Logo will appear in the PDF offer header.
     */
    @PostMapping("/logo")
    public ResponseEntity<Void> uploadLogo(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileValidationException(
                    "ex.file.empty",
                    "Logo upload rejected: empty file",
                    java.util.Map.of("field", "file"));
        }
        userSettingsService.uploadLogo(readFileBytes(file), file.getContentType());
        return ResponseEntity.ok().build();
    }

    /**
     * Returns the current user's company logo, or 204 No Content if no logo is set.
     */
    @GetMapping("/logo")
    public ResponseEntity<ByteArrayResource> getLogo() {
        LogoData data = userSettingsService.getLogoData();
        if (data == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(data.contentType()))
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .body(new ByteArrayResource(data.bytes()));
    }

    /**
     * Removes the current user's company logo.
     */
    @DeleteMapping("/logo")
    public ResponseEntity<Void> deleteLogo() {
        userSettingsService.deleteLogo();
        return ResponseEntity.ok().build();
    }

    private byte[] readFileBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (java.io.IOException e) {
            throw new FileValidationException(
                    "ex.file.read.failed",
                    "Failed to read uploaded logo bytes",
                    e);
        }
    }
}
