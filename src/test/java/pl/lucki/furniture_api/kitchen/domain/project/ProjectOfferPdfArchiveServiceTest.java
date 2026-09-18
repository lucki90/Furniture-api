package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectOfferPdfEntity;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectOfferPdfRepository;
import pl.lucki.furniture_api.infrastructure.persistence.repository.kitchen.KitchenProjectRepository;
import pl.lucki.furniture_api.kitchen.exception.KitchenLayoutException;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProjectOfferPdfArchiveService")
class ProjectOfferPdfArchiveServiceTest {

    @Mock
    private KitchenProjectRepository projectRepository;
    @Mock
    private KitchenProjectOfferPdfRepository offerPdfRepository;
    @InjectMocks
    private ProjectOfferPdfArchiveService service;

    @Test
    @DisplayName("saveLatest() zapisuje nowy snapshot PDF dla projektu użytkownika")
    void saveLatestCreatesSnapshotForOwnedProject() {
        KitchenProjectEntity project = KitchenProjectEntity.builder().id(10L).build();
        byte[] pdfBytes = "%PDF-test".getBytes();
        when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(10L, 1L)).thenReturn(Optional.of(project));
        when(offerPdfRepository.findByProjectId(10L)).thenReturn(Optional.empty());
        when(offerPdfRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ProjectOfferPdfArchiveService.ProjectOfferPdfSnapshot result =
                service.saveLatest(10L, 1L, "oferta.pdf", pdfBytes);

        ArgumentCaptor<KitchenProjectOfferPdfEntity> captor =
                ArgumentCaptor.forClass(KitchenProjectOfferPdfEntity.class);
        verify(offerPdfRepository).save(captor.capture());
        KitchenProjectOfferPdfEntity saved = captor.getValue();
        assertThat(saved.getProject()).isSameAs(project);
        assertThat(saved.getFilename()).isEqualTo("oferta.pdf");
        assertThat(saved.getFileSizeBytes()).isEqualTo((long) pdfBytes.length);
        assertThat(saved.getGeneratedAt()).isNotNull();
        assertThat(result.filename()).isEqualTo("oferta.pdf");
        assertThat(result.pdfBytes()).containsExactly(pdfBytes);
    }

    @Test
    @DisplayName("saveLatest() zastępuje istniejący snapshot zamiast tworzyć drugi")
    void saveLatestUpdatesExistingSnapshot() {
        KitchenProjectEntity project = KitchenProjectEntity.builder().id(10L).build();
        KitchenProjectOfferPdfEntity existing = KitchenProjectOfferPdfEntity.builder()
                .project(project)
                .filename("stara.pdf")
                .fileSizeBytes(3L)
                .pdfBytes(new byte[]{1, 2, 3})
                .generatedAt(LocalDateTime.of(2026, 1, 1, 10, 0))
                .build();
        byte[] updatedBytes = new byte[]{9, 8, 7, 6};
        when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(10L, 1L)).thenReturn(Optional.of(project));
        when(offerPdfRepository.findByProjectId(10L)).thenReturn(Optional.of(existing));
        when(offerPdfRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        service.saveLatest(10L, 1L, "nowa.pdf", updatedBytes);

        assertThat(existing.getFilename()).isEqualTo("nowa.pdf");
        assertThat(existing.getPdfBytes()).containsExactly(updatedBytes);
        assertThat(existing.getFileSizeBytes()).isEqualTo(4L);
        verify(offerPdfRepository).save(existing);
    }

    @Test
    @DisplayName("saveLatest() odrzuca projekt spoza użytkownika")
    void saveLatestRejectsProjectFromAnotherOwner() {
        when(projectRepository.findByIdAndOwnerIdAndIsActiveTrue(404L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.saveLatest(404L, 1L, "oferta.pdf", new byte[]{1}))
                .isInstanceOf(KitchenLayoutException.class)
                .hasMessageContaining("ex.project.not.found");
    }

    @Test
    @DisplayName("getLatest() zwraca zapisaną ofertę i kopiuje tablicę bajtów")
    void getLatestReturnsDetachedSnapshot() {
        byte[] storedBytes = new byte[]{1, 2, 3};
        KitchenProjectOfferPdfEntity entity = KitchenProjectOfferPdfEntity.builder()
                .filename("oferta.pdf")
                .contentType("application/pdf")
                .fileSizeBytes(3L)
                .pdfBytes(storedBytes)
                .generatedAt(LocalDateTime.of(2026, 7, 8, 12, 30))
                .build();
        when(offerPdfRepository.findByProjectIdAndProjectOwnerId(10L, 1L)).thenReturn(Optional.of(entity));

        ProjectOfferPdfArchiveService.ProjectOfferPdfSnapshot result = service.getLatest(10L, 1L);
        result.pdfBytes()[0] = 99;

        assertThat(result.filename()).isEqualTo("oferta.pdf");
        assertThat(storedBytes).containsExactly(1, 2, 3);
    }

    @Test
    @DisplayName("getLatest() zgłasza kod ex.project.offer.pdf.not.found dla projektu bez zapisanego PDF-a")
    void getLatestThrowsWhenSnapshotDoesNotExist() {
        when(offerPdfRepository.findByProjectIdAndProjectOwnerId(10L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getLatest(10L, 1L))
                .isInstanceOf(KitchenLayoutException.class)
                .hasMessageContaining("ex.project.offer.pdf.not.found");
    }
}
