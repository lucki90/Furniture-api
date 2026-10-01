package pl.lucki.furniture_api.api.material;

import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pl.lucki.furniture_api.api.admin.material.dto.response.BoardColorOptionResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.ComponentOptionResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.JobOptionResponse;
import pl.lucki.furniture_api.api.admin.material.dto.response.MaterialOptionResponse;
import pl.lucki.furniture_api.infrastructure.aspect.LogExecutionTime;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.component.ComponentRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.job.JobRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.BoardVariantRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.material.MaterialRepository;

/**
 * Authenticated read-only endpoints used to populate material-related selectors.
 */
@RestController
@RequestMapping("/materials/options")
@RequiredArgsConstructor
@LogExecutionTime(thresholdMs = 100)
public class MaterialOptionsController {

    private final BoardVariantRepository boardVariantRepository;
    private final MaterialRepository materialRepository;
    private final ComponentRepository componentRepository;
    private final JobRepository jobRepository;

    /**
     * Returns available board colors for the selected material.
     *
     * @param materialCode material code, for example {@code CHIPBOARD}
     */
    @GetMapping("/board-colors")
    public ResponseEntity<List<BoardColorOptionResponse>> getBoardColorOptions(
            @RequestParam String materialCode) {
        List<BoardColorOptionResponse> options = boardVariantRepository
                .searchByMaterialCode(materialCode, Pageable.unpaged())
                .getContent().stream()
                .filter(BoardVariantEntity::isActive)
                .map(variant -> new BoardColorOptionResponse(
                        variant.getColorCode(),
                        variant.getColorName(),
                        variant.getColorHex(),
                        variant.isVarnished()))
                .distinct()
                .sorted(Comparator.comparing(
                        BoardColorOptionResponse::colorName,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        return ResponseEntity.ok(options);
    }

    @GetMapping("/materials")
    public ResponseEntity<List<MaterialOptionResponse>> getMaterialOptions() {
        List<MaterialOptionResponse> options = materialRepository.findAllActive().stream()
                .map(material -> MaterialOptionResponse.builder()
                        .id(material.getId())
                        .code(material.getCode())
                        .translationKey(material.getTranslationKey())
                        .active(true)
                        .build())
                .toList();
        return ResponseEntity.ok(options);
    }

    @GetMapping("/components")
    public ResponseEntity<List<ComponentOptionResponse>> getComponentOptions() {
        List<ComponentOptionResponse> options = componentRepository.findAllActive().stream()
                .map(component -> ComponentOptionResponse.builder()
                        .id(component.getId())
                        .code(component.getCode())
                        .category(component.getCategory())
                        .translationKey(component.getTranslationKey())
                        .build())
                .toList();
        return ResponseEntity.ok(options);
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobOptionResponse>> getJobOptions() {
        List<JobOptionResponse> options = jobRepository.findAllActive().stream()
                .map(job -> JobOptionResponse.builder()
                        .id(job.getId())
                        .code(job.getCode())
                        .category(job.getCategory())
                        .translationKey(job.getTranslationKey())
                        .build())
                .toList();
        return ResponseEntity.ok(options);
    }
}
