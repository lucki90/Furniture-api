package pl.lucki.furniture_api.kitchen.domain.project;

import java.time.LocalDateTime;
import java.util.Arrays;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectOfferPdfEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectOfferPdfRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

/**
 * Zapisuje i odczytuje aktualny snapshot oferty PDF powiązany z projektem.
 */
@Service
@RequiredArgsConstructor
public class ProjectOfferPdfArchiveService {

    private final KitchenProjectRepository projectRepository;
    private final KitchenProjectOfferPdfRepository offerPdfRepository;

    @Transactional
    public ProjectOfferPdfSnapshot saveLatest(Long projectId, Long ownerId, String filename, byte[] pdfBytes) {
        KitchenProjectEntity project = loadProject(projectId, ownerId);
        KitchenProjectOfferPdfEntity entity = offerPdfRepository.findByProjectId(projectId)
                .orElseGet(() -> KitchenProjectOfferPdfEntity.builder()
                        .project(project)
                        .build());

        byte[] detachedPdf = Arrays.copyOf(pdfBytes, pdfBytes.length);
        entity.setProject(project);
        entity.setFilename(filename);
        entity.setContentType(MediaType.APPLICATION_PDF_VALUE);
        entity.setFileSizeBytes((long) detachedPdf.length);
        entity.setPdfBytes(detachedPdf);
        entity.setGeneratedAt(LocalDateTime.now());

        return toSnapshot(offerPdfRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public ProjectOfferPdfSnapshot getLatest(Long projectId, Long ownerId) {
        KitchenProjectOfferPdfEntity entity = offerPdfRepository.findByProjectIdAndProjectOwnerId(projectId, ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        "ex.project.offer.pdf.not.found",
                        "Offer PDF not found for projectId=" + projectId + ", ownerId=" + ownerId));
        return toSnapshot(entity);
    }

    private KitchenProjectEntity loadProject(Long projectId, Long ownerId) {
        return projectRepository.findByIdAndOwnerIdAndIsActiveTrue(projectId, ownerId)
                .orElseThrow(() -> new KitchenLayoutException(
                        "ex.project.not.found",
                        "Project not found or access denied: projectId=" + projectId + ", ownerId=" + ownerId));
    }

    private ProjectOfferPdfSnapshot toSnapshot(KitchenProjectOfferPdfEntity entity) {
        byte[] pdfBytes = entity.getPdfBytes();
        return new ProjectOfferPdfSnapshot(
                entity.getFilename(),
                entity.getContentType(),
                Arrays.copyOf(pdfBytes, pdfBytes.length),
                entity.getFileSizeBytes(),
                entity.getGeneratedAt());
    }

    public record ProjectOfferPdfSnapshot(
            String filename,
            String contentType,
            byte[] pdfBytes,
            Long fileSizeBytes,
            LocalDateTime generatedAt) {
    }
}
