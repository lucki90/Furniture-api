package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import pl.lucki.furniture_api.domain.board.exception.BoardServiceException;

class ProjectStateMachineTest {

    // ============ DOZWOLONE PRZEJSCIA ============

    @Nested
    @DisplayName("Dozwolone przejścia")
    class AllowedTransitions {

        @Test
        @DisplayName("DRAFT -> OFFER_SENT")
        void draftToOfferSent() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.DRAFT, ProjectStatusEnum.OFFER_SENT)).isTrue();
        }

        @Test
        @DisplayName("DRAFT -> CANCELLED")
        void draftToCancelled() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.DRAFT, ProjectStatusEnum.CANCELLED)).isTrue();
        }

        @Test
        @DisplayName("OFFER_SENT -> ACCEPTED")
        void offerSentToAccepted() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.OFFER_SENT, ProjectStatusEnum.ACCEPTED)).isTrue();
        }

        @Test
        @DisplayName("OFFER_SENT -> DRAFT (cofnięcie do edycji)")
        void offerSentToDraft() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.OFFER_SENT, ProjectStatusEnum.DRAFT)).isTrue();
        }

        @Test
        @DisplayName("OFFER_SENT -> CANCELLED")
        void offerSentToCancelled() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.OFFER_SENT, ProjectStatusEnum.CANCELLED)).isTrue();
        }

        @Test
        @DisplayName("ACCEPTED -> IN_PRODUCTION")
        void acceptedToInProduction() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.ACCEPTED, ProjectStatusEnum.IN_PRODUCTION)).isTrue();
        }

        @Test
        @DisplayName("ACCEPTED -> CANCELLED")
        void acceptedToCancelled() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.ACCEPTED, ProjectStatusEnum.CANCELLED)).isTrue();
        }

        @Test
        @DisplayName("IN_PRODUCTION -> IN_INSTALLATION")
        void inProductionToInInstallation() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.IN_PRODUCTION, ProjectStatusEnum.IN_INSTALLATION)).isTrue();
        }

        @Test
        @DisplayName("IN_PRODUCTION -> COMPLETED (bez montażu)")
        void inProductionToCompleted() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.IN_PRODUCTION, ProjectStatusEnum.COMPLETED)).isTrue();
        }

        @Test
        @DisplayName("IN_INSTALLATION -> COMPLETED")
        void inInstallationToCompleted() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.IN_INSTALLATION, ProjectStatusEnum.COMPLETED)).isTrue();
        }

        @Test
        @DisplayName("CANCELLED -> DRAFT (przywrócenie anulowanego projektu)")
        void cancelledToDraft_allowed() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.CANCELLED, ProjectStatusEnum.DRAFT)).isTrue();
        }
    }

    // ============ NIEDOZWOLONE PRZEJSCIA ============

    @Nested
    @DisplayName("Niedozwolone przejścia")
    class ForbiddenTransitions {

        @Test
        @DisplayName("DRAFT -> COMPLETED (przeskoczenie etapów)")
        void draftToCompleted() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.DRAFT, ProjectStatusEnum.COMPLETED)).isFalse();
        }

        @Test
        @DisplayName("DRAFT -> IN_PRODUCTION (przeskoczenie etapów)")
        void draftToInProduction() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.DRAFT, ProjectStatusEnum.IN_PRODUCTION)).isFalse();
        }

        @Test
        @DisplayName("COMPLETED -> DRAFT (status końcowy)")
        void completedToDraft() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.COMPLETED, ProjectStatusEnum.DRAFT)).isFalse();
        }

        @Test
        @DisplayName("COMPLETED -> dowolny status (status końcowy)")
        void completedToAny() {
            for (ProjectStatusEnum target : ProjectStatusEnum.values()) {
                assertThat(ProjectStateMachine.canTransition(
                        ProjectStatusEnum.COMPLETED, target)).isFalse();
            }
        }

        @Test
        @DisplayName("CANCELLED -> statusy inne niż DRAFT są niedozwolone")
        void cancelledToOtherStatuses_forbidden() {
            for (ProjectStatusEnum target : ProjectStatusEnum.values()) {
                if (target == ProjectStatusEnum.DRAFT) {
                    continue; // DRAFT jest dozwolone
                }
                assertThat(ProjectStateMachine.canTransition(
                        ProjectStatusEnum.CANCELLED, target))
                        .as("CANCELLED -> %s powinno być niedozwolone", target)
                        .isFalse();
            }
        }

        @Test
        @DisplayName("IN_PRODUCTION -> DRAFT (brak cofnięcia)")
        void inProductionToDraft() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.IN_PRODUCTION, ProjectStatusEnum.DRAFT)).isFalse();
        }

        @Test
        @DisplayName("IN_PRODUCTION -> CANCELLED (brak anulowania z produkcji)")
        void inProductionToCancelled() {
            assertThat(ProjectStateMachine.canTransition(
                    ProjectStatusEnum.IN_PRODUCTION, ProjectStatusEnum.CANCELLED)).isFalse();
        }
    }

    // ============ ASSERT TRANSITION ============

    @Nested
    @DisplayName("assertTransitionAllowed")
    class AssertTransition {

        @Test
        @DisplayName("Rzuca wyjątek przy niedozwolonym przejściu")
        void throwsOnIllegalTransition() {
            IllegalStatusTransitionException exception = assertThrows(IllegalStatusTransitionException.class,
                    () -> ProjectStateMachine.assertTransitionAllowed(ProjectStatusEnum.DRAFT, ProjectStatusEnum.COMPLETED));

            assertEquals("ex.validation.failed", exception.getCode());
            assertEquals("Niedozwolone przejście statusu: DRAFT -> COMPLETED", exception.getLogMessage());
        }

        @Test
        @DisplayName("Nie rzuca wyjątku przy dozwolonym przejściu")
        void doesNotThrowOnAllowedTransition() {
            ProjectStateMachine.assertTransitionAllowed(
                    ProjectStatusEnum.DRAFT, ProjectStatusEnum.OFFER_SENT);
            // no exception
        }
    }

    // ============ GET ALLOWED TRANSITIONS ============

    @Nested
    @DisplayName("getAllowedTransitions")
    class GetAllowed {

        @Test
        @DisplayName("DRAFT ma 2 dozwolone przejścia")
        void draftHasTwoTransitions() {
            assertThat(ProjectStateMachine.getAllowedTransitions(ProjectStatusEnum.DRAFT))
                    .containsExactlyInAnyOrder(ProjectStatusEnum.OFFER_SENT, ProjectStatusEnum.CANCELLED);
        }

        @Test
        @DisplayName("COMPLETED nie ma żadnych przejść")
        void completedHasNoTransitions() {
            assertThat(ProjectStateMachine.getAllowedTransitions(ProjectStatusEnum.COMPLETED))
                    .isEmpty();
        }

        @Test
        @DisplayName("CANCELLED ma dokładnie jedno przejście: DRAFT (przywrócenie)")
        void cancelledHasOnlyDraftTransition() {
            assertThat(ProjectStateMachine.getAllowedTransitions(ProjectStatusEnum.CANCELLED))
                    .containsExactlyInAnyOrder(ProjectStatusEnum.DRAFT);
        }
    }
}
