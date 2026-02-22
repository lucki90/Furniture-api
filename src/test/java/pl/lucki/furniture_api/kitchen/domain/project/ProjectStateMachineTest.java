package pl.lucki.furniture_api.kitchen.domain.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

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
        @DisplayName("CANCELLED -> dowolny status (status końcowy)")
        void cancelledToAny() {
            for (ProjectStatusEnum target : ProjectStatusEnum.values()) {
                assertThat(ProjectStateMachine.canTransition(
                        ProjectStatusEnum.CANCELLED, target)).isFalse();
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
            assertThatThrownBy(() ->
                    ProjectStateMachine.assertTransitionAllowed(
                            ProjectStatusEnum.DRAFT, ProjectStatusEnum.COMPLETED))
                    .isInstanceOf(IllegalStatusTransitionException.class)
                    .hasMessageContaining("DRAFT")
                    .hasMessageContaining("COMPLETED");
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
    }
}
