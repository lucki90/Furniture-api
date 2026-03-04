package pl.lucki.furniture_api.kitchen.domain.project;

import java.util.Map;
import java.util.Set;

/**
 * Maszyna stanow dla projektu kuchennego. Definiuje dozwolone przejscia miedzy statusami.
 * <p>
 * Dozwolone przejscia:
 * DRAFT              -> OFFER_SENT, CANCELLED
 * OFFER_SENT         -> ACCEPTED, DRAFT, CANCELLED
 * ACCEPTED           -> IN_PRODUCTION, CANCELLED
 * IN_PRODUCTION      -> IN_INSTALLATION, COMPLETED
 * IN_INSTALLATION    -> COMPLETED
 * COMPLETED          -> (brak — status terminalny)
 * CANCELLED          -> DRAFT (przywrocenie anulowanego projektu do edycji)
 */
public final class ProjectStateMachine {

    private static final Map<ProjectStatusEnum, Set<ProjectStatusEnum>> ALLOWED_TRANSITIONS = Map.of(
            ProjectStatusEnum.DRAFT, Set.of(ProjectStatusEnum.OFFER_SENT, ProjectStatusEnum.CANCELLED),
            ProjectStatusEnum.OFFER_SENT,
            Set.of(ProjectStatusEnum.ACCEPTED, ProjectStatusEnum.DRAFT, ProjectStatusEnum.CANCELLED),
            ProjectStatusEnum.ACCEPTED, Set.of(ProjectStatusEnum.IN_PRODUCTION, ProjectStatusEnum.CANCELLED),
            ProjectStatusEnum.IN_PRODUCTION, Set.of(ProjectStatusEnum.IN_INSTALLATION, ProjectStatusEnum.COMPLETED),
            ProjectStatusEnum.IN_INSTALLATION, Set.of(ProjectStatusEnum.COMPLETED),
            ProjectStatusEnum.COMPLETED, Set.of(),
            ProjectStatusEnum.CANCELLED, Set.of(ProjectStatusEnum.DRAFT)
    );

    private ProjectStateMachine() {
        // utility class
    }

    /**
     * Sprawdza czy przejscie z jednego statusu na drugi jest dozwolone.
     */
    public static boolean canTransition(ProjectStatusEnum from, ProjectStatusEnum to) {
        return ALLOWED_TRANSITIONS.getOrDefault(from, Set.of()).contains(to);
    }

    /**
     * Waliduje przejscie i rzuca wyjatek jesli jest niedozwolone.
     */
    public static void assertTransitionAllowed(ProjectStatusEnum from, ProjectStatusEnum to) {
        if (!canTransition(from, to)) {
            throw new IllegalStatusTransitionException(from, to);
        }
    }

    /**
     * Zwraca zbior dozwolonych statusow docelowych z danego statusu.
     */
    public static Set<ProjectStatusEnum> getAllowedTransitions(ProjectStatusEnum from) {
        return ALLOWED_TRANSITIONS.getOrDefault(from, Set.of());
    }
}
