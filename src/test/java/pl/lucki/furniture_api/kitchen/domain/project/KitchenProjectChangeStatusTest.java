package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.infrastructure.persistence.entity.kitchen.KitchenProjectEntity;

class KitchenProjectChangeStatusTest {

    private KitchenProjectEntity createProjectWithStatus(ProjectStatusEnum status) {
        return KitchenProjectEntity.builder()
                .name("Test project")
                .status(status)
                .build();
    }

    @Test
    @DisplayName("Pełna ścieżka: DRAFT -> OFFER_SENT -> ACCEPTED -> IN_PRODUCTION -> IN_INSTALLATION -> COMPLETED")
    void fullWorkflowPath() {
        KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.DRAFT);

        project.changeStatus(ProjectStatusEnum.OFFER_SENT);
        assertThat(project.getOfferSentAt()).isNotNull();

        project.changeStatus(ProjectStatusEnum.ACCEPTED);
        assertThat(project.getAcceptedAt()).isNotNull();

        project.changeStatus(ProjectStatusEnum.IN_PRODUCTION);
        assertThat(project.getProductionStartedAt()).isNotNull();

        project.changeStatus(ProjectStatusEnum.IN_INSTALLATION);
        assertThat(project.getInstallationStartedAt()).isNotNull();

        project.changeStatus(ProjectStatusEnum.COMPLETED);
        assertThat(project.getCompletedAt()).isNotNull();

        assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.COMPLETED);
    }

    @Nested
    @DisplayName("changeStatus - pozytywne scenariusze")
    class PositiveScenarios {

        @Test
        @DisplayName("DRAFT -> OFFER_SENT ustawia offerSentAt")
        void draftToOfferSent_setsTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.DRAFT);

            project.changeStatus(ProjectStatusEnum.OFFER_SENT);

            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.OFFER_SENT);
            assertThat(project.getOfferSentAt()).isNotNull();
        }

        @Test
        @DisplayName("OFFER_SENT -> ACCEPTED ustawia acceptedAt")
        void offerSentToAccepted_setsTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.OFFER_SENT);

            project.changeStatus(ProjectStatusEnum.ACCEPTED);

            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.ACCEPTED);
            assertThat(project.getAcceptedAt()).isNotNull();
        }

        @Test
        @DisplayName("ACCEPTED -> IN_PRODUCTION ustawia productionStartedAt")
        void acceptedToInProduction_setsTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.ACCEPTED);

            project.changeStatus(ProjectStatusEnum.IN_PRODUCTION);

            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.IN_PRODUCTION);
            assertThat(project.getProductionStartedAt()).isNotNull();
        }

        @Test
        @DisplayName("IN_PRODUCTION -> IN_INSTALLATION ustawia installationStartedAt")
        void inProductionToInInstallation_setsTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.IN_PRODUCTION);

            project.changeStatus(ProjectStatusEnum.IN_INSTALLATION);

            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.IN_INSTALLATION);
            assertThat(project.getInstallationStartedAt()).isNotNull();
        }

        @Test
        @DisplayName("IN_INSTALLATION -> COMPLETED ustawia completedAt")
        void inInstallationToCompleted_setsTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.IN_INSTALLATION);

            project.changeStatus(ProjectStatusEnum.COMPLETED);

            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.COMPLETED);
            assertThat(project.getCompletedAt()).isNotNull();
        }

        @Test
        @DisplayName("IN_PRODUCTION -> COMPLETED (bez montażu) ustawia completedAt")
        void inProductionToCompleted_setsTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.IN_PRODUCTION);

            project.changeStatus(ProjectStatusEnum.COMPLETED);

            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.COMPLETED);
            assertThat(project.getCompletedAt()).isNotNull();
        }

        @Test
        @DisplayName("DRAFT -> CANCELLED ustawia cancelledAt")
        void draftToCancelled_setsTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.DRAFT);

            project.changeStatus(ProjectStatusEnum.CANCELLED);

            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.CANCELLED);
            assertThat(project.getCancelledAt()).isNotNull();
        }

        @Test
        @DisplayName("OFFER_SENT -> DRAFT (cofnięcie) nie ustawia dodatkowego timestampu")
        void offerSentToDraft_noTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.OFFER_SENT);

            project.changeStatus(ProjectStatusEnum.DRAFT);

            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.DRAFT);
        }
    }

    @Nested
    @DisplayName("changeStatus - nie nadpisuje istniejących timestampów")
    class TimestampPreservation {

        @Test
        @DisplayName("Ponowne wejście w OFFER_SENT nie nadpisuje offerSentAt")
        void reenteringOfferSent_preservesTimestamp() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.DRAFT);

            // Pierwsze przejście do OFFER_SENT
            project.changeStatus(ProjectStatusEnum.OFFER_SENT);
            var firstTimestamp = project.getOfferSentAt();

            // Cofnij do DRAFT
            project.changeStatus(ProjectStatusEnum.DRAFT);

            // Ponowne przejście do OFFER_SENT
            project.changeStatus(ProjectStatusEnum.OFFER_SENT);

            // Timestamp nie powinien się zmienić
            assertThat(project.getOfferSentAt()).isEqualTo(firstTimestamp);
        }
    }

    // ============ PEŁNA ŚCIEŻKA WORKFLOW ============

    @Nested
    @DisplayName("changeStatus - negatywne scenariusze")
    class NegativeScenarios {

        @Test
        @DisplayName("DRAFT -> COMPLETED rzuca wyjątek")
        void draftToCompleted_throws() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.DRAFT);

            IllegalStatusTransitionException exception = assertThrows(
                    IllegalStatusTransitionException.class,
                    () -> project.changeStatus(ProjectStatusEnum.COMPLETED));

            assertEquals("ex.project.status.transition.invalid", exception.getCode());
            assertThat(exception.getLogMessage()).contains("DRAFT -> COMPLETED");

            // Status nie powinien się zmienić
            assertThat(project.getStatus()).isEqualTo(ProjectStatusEnum.DRAFT);
        }

        @Test
        @DisplayName("COMPLETED -> DRAFT rzuca wyjątek")
        void completedToDraft_throws() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.COMPLETED);

            IllegalStatusTransitionException exception = assertThrows(
                    IllegalStatusTransitionException.class,
                    () -> project.changeStatus(ProjectStatusEnum.DRAFT));

            assertEquals("ex.project.status.transition.invalid", exception.getCode());
            assertThat(exception.getLogMessage()).contains("COMPLETED -> DRAFT");
        }

        @Test
        @DisplayName("IN_PRODUCTION -> DRAFT rzuca wyjątek")
        void inProductionToDraft_throws() {
            KitchenProjectEntity project = createProjectWithStatus(ProjectStatusEnum.IN_PRODUCTION);

            IllegalStatusTransitionException exception = assertThrows(
                    IllegalStatusTransitionException.class,
                    () -> project.changeStatus(ProjectStatusEnum.DRAFT));

            assertEquals("ex.project.status.transition.invalid", exception.getCode());
            assertThat(exception.getLogMessage()).contains("IN_PRODUCTION -> DRAFT");
        }
    }
}
