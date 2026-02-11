package pl.lucki.furniture_api.kitchen.domain.project;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enum representing the status of a kitchen project.
 */
@AllArgsConstructor
@Getter
public enum ProjectStatusEnum {
    DRAFT("Draft - work in progress"),
    CALCULATED("Calculated - ready for review"),
    CONFIRMED("Confirmed by customer"),
    IN_PRODUCTION("In production"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String description;
}
