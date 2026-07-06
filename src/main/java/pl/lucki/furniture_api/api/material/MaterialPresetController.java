package pl.lucki.furniture_api.api.material;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.material.dto.response.MaterialPresetResponse;
import pl.lucki.furniture_api.domain.material.MaterialPresetService;

@RestController
@RequestMapping("/material-presets")
@RequiredArgsConstructor
public class MaterialPresetController {

    private final MaterialPresetService materialPresetService;

    @GetMapping
    public ResponseEntity<List<MaterialPresetResponse>> listActivePresets() {
        return ResponseEntity.ok(materialPresetService.listActivePresets());
    }
}
