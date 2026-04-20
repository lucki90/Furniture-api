package pl.lucki.furniture_api.kitchen.domain.project;

import java.util.Map;
import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

/**
 * Wyjatek rzucany przy probie niedozwolonego przejscia miedzy statusami projektu.
 */
@SuppressWarnings("java:S110") // S110: exception hierarchy intentionally deep
public class IllegalStatusTransitionException extends BaseValidationException {

    public IllegalStatusTransitionException(ProjectStatusEnum from, ProjectStatusEnum to) {
        super(
                "ex.project.status.transition.invalid",
                String.format("Niedozwolone przejście statusu: %s -> %s", from.name(), to.name()),
                Map.of(
                        "from", from.name(),
                        "to", to.name()));
    }
}
