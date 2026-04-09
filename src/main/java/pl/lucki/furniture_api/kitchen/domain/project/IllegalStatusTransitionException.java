package pl.lucki.furniture_api.kitchen.domain.project;

import pl.lucki.furniture_api.infrastructure.exception.BaseValidationException;

/**
 * Wyjatek rzucany przy probie niedozwolonego przejscia miedzy statusami projektu.
 */
public class IllegalStatusTransitionException extends BaseValidationException {

    public IllegalStatusTransitionException(ProjectStatusEnum from, ProjectStatusEnum to) {
        super("ex.validation.failed", String.format(
                "Niedozwolone przejście statusu: %s -> %s", from.name(), to.name()
        ));
    }
}
